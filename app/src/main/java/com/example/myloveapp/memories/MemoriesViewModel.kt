package com.example.myloveapp.memories

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloveapp.data.entity.Album
import com.example.myloveapp.data.entity.Memory
import com.example.myloveapp.data.entity.SpecialDate
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface MemoriesPage {
    data object Home : MemoriesPage
    data object Timeline : MemoriesPage
    data object Albums : MemoriesPage
    data class AlbumDetail(val id: Long) : MemoriesPage
    data class MemoryDetail(val id: Long) : MemoriesPage
    data object Editor : MemoriesPage
    data object Dates : MemoriesPage
    data class DateDetail(val id: Long) : MemoriesPage
    data object DateEditor : MemoriesPage
}

data class MemoryDraft(
    val existingId: Long? = null,
    val photoPath: String = "",
    val stagedPath: String? = null,
    val hash: String = "",
    val title: String = "",
    val caption: String = "",
    val date: String = "",
    val albumId: Long? = null,
    val newAlbum: String = "",
    val tags: String = "",
    val favourite: Boolean = false
)

data class DateDraft(
    val existingId: Long? = null,
    val title: String = "",
    val date: String = "",
    val description: String = "",
    val annual: Boolean = false,
    val reminderDays: Int? = null,
    val linkedMemoryId: Long? = null,
    val linkedAlbumId: Long? = null
)

data class MemoriesUiState(
    val page: MemoriesPage = MemoriesPage.Home,
    val memories: List<Memory> = emptyList(),
    val albums: List<Album> = emptyList(),
    val dates: List<SpecialDate> = emptyList(),
    val visible: List<Memory> = emptyList(),
    val filter: MemoryFilter = MemoryFilter(),
    val draft: MemoryDraft? = null,
    val dateDraft: DateDraft? = null,
    val message: String? = null,
    val askDeleteMemory: Boolean = false,
    val askDeleteAlbum: Boolean = false,
    val askDeleteAlbumPhotos: Boolean = false,
    val askDeleteDate: Boolean = false
)

@HiltViewModel
class MemoriesViewModel @Inject constructor(
    private val repository: MemoriesRepository
) : ViewModel() {
    private val stack = ArrayDeque<MemoriesPage>().apply { add(MemoriesPage.Home) }
    private val _state = MutableStateFlow(MemoriesUiState())
    val state: StateFlow<MemoriesUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { repository.refreshReminders() }
        viewModelScope.launch {
            repository.library().collect { library ->
                _state.value = _state.value.copy(
                    memories = library.memories,
                    albums = library.albums,
                    dates = library.dates,
                    visible = MemoryRules.filter(library.memories, library.albums, _state.value.filter)
                )
            }
        }
    }

    fun open(page: MemoriesPage) {
        stack.addLast(page)
        _state.value = _state.value.copy(page = page, message = null, askDeleteMemory = false, askDeleteAlbum = false, askDeleteAlbumPhotos = false, askDeleteDate = false)
    }

    private var importGeneration = 0

    fun back() {
        importGeneration++
        if (stack.size > 1) stack.removeLast()
        val draft = _state.value.draft
        if (_state.value.page == MemoriesPage.Editor && draft?.existingId == null && draft?.stagedPath != null) {
            repository.discard(draft.stagedPath)
        }
        _state.value = _state.value.copy(
            page = stack.last(),
            draft = if (stack.last() == MemoriesPage.Editor) _state.value.draft else null,
            message = null,
            askDeleteAlbum = false,
            askDeleteAlbumPhotos = false
        )
    }

    fun showMemory(id: Long) {
        stack.clear()
        stack.add(MemoriesPage.Home)
        stack.add(MemoriesPage.MemoryDetail(id))
        _state.value = _state.value.copy(page = MemoriesPage.MemoryDetail(id))
    }

    fun showDate(id: Long) {
        stack.clear()
        stack.add(MemoriesPage.Home)
        stack.add(MemoriesPage.DateDetail(id))
        _state.value = _state.value.copy(page = MemoriesPage.DateDetail(id))
    }

    fun setFilter(filter: MemoryFilter) {
        val state = _state.value
        _state.value = state.copy(filter = filter, visible = MemoryRules.filter(state.memories, state.albums, filter))
    }

    fun startNewMemory() {
        importGeneration++
        val previous = _state.value.draft
        if (previous?.existingId == null && previous?.stagedPath != null) repository.discard(previous.stagedPath)
        _state.value = _state.value.copy(draft = MemoryDraft(date = LocalDate.now().toString()))
        open(MemoriesPage.Editor)
    }

    fun editMemory(id: Long) {
        val memory = _state.value.memories.firstOrNull { it.id == id } ?: return
        _state.value = _state.value.copy(
            draft = MemoryDraft(
                existingId = memory.id,
                photoPath = memory.photoPath,
                hash = memory.contentHash,
                title = memory.title,
                caption = memory.caption.orEmpty(),
                date = memory.memoryDate.toString(),
                albumId = memory.albumId,
                tags = memory.tags,
                favourite = memory.favourite
            )
        )
        open(MemoriesPage.Editor)
    }

    fun updateDraft(draft: MemoryDraft) {
        _state.value = _state.value.copy(draft = draft, message = null)
    }

    fun stage(uri: Uri) {
        val generation = ++importGeneration
        viewModelScope.launch {
            val result = repository.stage(uri)
            val stillEditing = generation == importGeneration && _state.value.page == MemoriesPage.Editor
            if (!stillEditing) {
                if (result is PhotoImport.Staged) repository.discard(result.tempPath)
                return@launch
            }
            when (result) {
                is PhotoImport.Staged -> {
                    val draft = _state.value.draft ?: MemoryDraft(date = LocalDate.now().toString())
                    draft.stagedPath?.let { if (it != result.tempPath) repository.discard(it) }
                    _state.value = _state.value.copy(draft = draft.copy(stagedPath = result.tempPath, hash = result.hash), message = null)
                }
                is PhotoImport.Rejected -> _state.value = _state.value.copy(message = result.reason)
            }
        }
    }

    fun saveMemory() {
        val draft = _state.value.draft ?: return
        val date = runCatching { LocalDate.parse(draft.date.trim()) }.getOrNull()
        if (date == null) {
            _state.value = _state.value.copy(message = "Use a date like 2026-04-02.")
            return
        }
        viewModelScope.launch {
            val albumId = try {
                resolveAlbum(draft.albumId, draft.newAlbum)
            } catch (failed: IllegalStateException) {
                return@launch
            }
            val memory = Memory(
                id = draft.existingId ?: 0,
                photoPath = draft.photoPath,
                memoryDate = date,
                caption = draft.caption.trim().ifBlank { null },
                albumId = albumId,
                title = draft.title.trim(),
                tags = MemoryText.joinTags(draft.tags),
                favourite = draft.favourite,
                contentHash = draft.hash
            )
            repository.saveMemory(memory, draft.stagedPath).fold(
                onSuccess = { id ->
                    stack.removeLast()
                    stack.addLast(MemoriesPage.MemoryDetail(id))
                    _state.value = _state.value.copy(page = MemoriesPage.MemoryDetail(id), draft = null, message = null)
                },
                onFailure = { _state.value = _state.value.copy(message = it.message ?: "The memory could not be saved.") }
            )
        }
    }

    fun toggleFavourite(id: Long) {
        val memory = _state.value.memories.firstOrNull { it.id == id } ?: return
        viewModelScope.launch { repository.saveMemory(memory.copy(favourite = !memory.favourite), null) }
    }

    fun askDeleteMemory(show: Boolean) { _state.value = _state.value.copy(askDeleteMemory = show) }

    fun deleteMemory(id: Long) {
        viewModelScope.launch {
            repository.deleteMemory(id).fold(
                onSuccess = {
                    if (stack.last() is MemoriesPage.MemoryDetail) stack.removeLast()
                    _state.value = _state.value.copy(page = stack.last(), askDeleteMemory = false)
                },
                onFailure = { _state.value = _state.value.copy(message = it.message ?: "The memory could not be deleted.", askDeleteMemory = false) }
            )
        }
    }

    fun createAlbum(name: String, description: String) {
        viewModelScope.launch {
            repository.createAlbum(name, description).fold(
                onSuccess = { id -> open(MemoriesPage.AlbumDetail(id)) },
                onFailure = { _state.value = _state.value.copy(message = it.message ?: "The album could not be created.") }
            )
        }
    }

    fun renameAlbum(id: Long, name: String, description: String, coverId: Long?) {
        viewModelScope.launch {
            repository.renameAlbum(id, name, description, coverId).fold(
                onSuccess = { _state.value = _state.value.copy(message = null) },
                onFailure = { _state.value = _state.value.copy(message = it.message ?: "The album could not be renamed.") }
            )
        }
    }

    fun askDeleteAlbum(show: Boolean) { _state.value = _state.value.copy(askDeleteAlbum = show, askDeleteAlbumPhotos = if (show) false else _state.value.askDeleteAlbumPhotos) }

    fun askDeleteAlbumPhotos(show: Boolean) { _state.value = _state.value.copy(askDeleteAlbumPhotos = show, askDeleteAlbum = false) }

    fun deleteAlbum(id: Long, deleteMemories: Boolean) {
        viewModelScope.launch {
            repository.deleteAlbum(id, deleteMemories).fold(
                onSuccess = {
                    while (stack.last() is MemoriesPage.AlbumDetail) stack.removeLast()
                    _state.value = _state.value.copy(page = stack.last(), askDeleteAlbum = false, askDeleteAlbumPhotos = false)
                },
                onFailure = { _state.value = _state.value.copy(message = it.message ?: "The album could not be deleted.") }
            )
        }
    }

    fun startDate(existing: SpecialDate? = null) {
        _state.value = _state.value.copy(
            dateDraft = if (existing == null) {
                DateDraft(date = LocalDate.now().toString())
            } else {
                DateDraft(
                    existingId = existing.id,
                    title = existing.title,
                    date = existing.date.toString(),
                    description = existing.description.orEmpty(),
                    annual = SpecialDateRules.isAnnual(existing.recurrence),
                    reminderDays = if (existing.reminderEnabled) existing.reminderDaysBefore else null,
                    linkedMemoryId = existing.linkedMemoryId,
                    linkedAlbumId = existing.linkedAlbumId
                )
            }
        )
        open(MemoriesPage.DateEditor)
    }

    fun updateDate(draft: DateDraft) { _state.value = _state.value.copy(dateDraft = draft, message = null) }

    fun saveDate() {
        val draft = _state.value.dateDraft ?: return
        val title = draft.title.trim()
        val date = runCatching { LocalDate.parse(draft.date.trim()) }.getOrNull()
        if (title.isEmpty() || date == null) {
            _state.value = _state.value.copy(message = "Add a title and a date like 2026-04-02.")
            return
        }
        val days = draft.reminderDays
        if (days != null && days !in SpecialDateRules.reminderChoices) {
            _state.value = _state.value.copy(message = "Choose a reminder of the same day, the day before, or a week before.")
            return
        }
        viewModelScope.launch {
            val row = SpecialDate(
                id = draft.existingId ?: 0,
                title = title,
                date = date,
                type = "custom",
                recurrence = if (draft.annual) "annual" else "once",
                description = draft.description.trim().ifBlank { null },
                reminderEnabled = days != null,
                reminderDaysBefore = days ?: 0,
                linkedMemoryId = draft.linkedMemoryId,
                linkedAlbumId = draft.linkedAlbumId
            )
            repository.saveDate(row).fold(
                onSuccess = { id ->
                    stack.removeLast()
                    stack.addLast(MemoriesPage.DateDetail(id))
                    _state.value = _state.value.copy(page = MemoriesPage.DateDetail(id), dateDraft = null, message = null)
                },
                onFailure = { _state.value = _state.value.copy(message = it.message ?: "The date could not be saved.") }
            )
        }
    }

    fun askDeleteDate(show: Boolean) { _state.value = _state.value.copy(askDeleteDate = show) }

    fun deleteDate(id: Long) {
        viewModelScope.launch {
            repository.deleteDate(id)
            if (stack.last() is MemoriesPage.DateDetail) stack.removeLast()
            _state.value = _state.value.copy(page = stack.last(), askDeleteDate = false)
        }
    }

    fun clearMessage() { _state.value = _state.value.copy(message = null) }

    fun file(path: String) = repository.photoFile(path)

    private suspend fun resolveAlbum(current: Long?, newName: String): Long? {
        val clean = newName.trim()
        if (clean.isEmpty()) return current
        val created = repository.createAlbum(clean, "")
        created.onFailure { _state.value = _state.value.copy(message = it.message ?: "The album could not be created.") }
        return created.getOrElse { throw IllegalStateException("album") }
    }
}
