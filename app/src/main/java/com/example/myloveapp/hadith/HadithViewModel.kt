package com.example.myloveapp.hadith

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class HadithPage { CATEGORIES, LIST, DETAIL, BOOKMARKS, ABOUT }

data class HadithUiState(
    val ready: Boolean = false,
    val page: HadithPage = HadithPage.CATEGORIES,
    val query: String = "",
    val heading: String = "Hadith",
    val categories: List<HadithCategory> = emptyList(),
    val results: List<HadithRecord> = emptyList(),
    val open: HadithRecord? = null,
    val bookmarked: Boolean = false,
    val savedIds: Set<Int> = emptySet(),
    val englishCount: Int = 0,
    val arabicOnlyCount: Int = 0
)

@HiltViewModel
class HadithViewModel @Inject constructor(
    private val repository: HadithRepository
) : ViewModel() {
    private val _state = MutableStateFlow(HadithUiState())
    val state: StateFlow<HadithUiState> = _state.asStateFlow()
    private var library: HadithLibrary? = null

    init {
        viewModelScope.launch {
            val loaded = repository.library()
            library = loaded
            _state.value = _state.value.copy(
                ready = true,
                categories = loaded.topCategories(),
                savedIds = repository.bookmarkIds(),
                englishCount = loaded.records.count { it.english != null },
                arabicOnlyCount = loaded.records.count { it.english == null }
            )
        }
    }

    fun showCategories() {
        val loaded = library ?: return
        _state.value = _state.value.copy(page = HadithPage.CATEGORIES, categories = loaded.topCategories(), heading = "Hadith")
    }

    fun openCategory(id: Int) {
        val loaded = library ?: return
        val category = loaded.categories.firstOrNull { it.id == id } ?: return
        _state.value = _state.value.copy(
            page = HadithPage.LIST,
            heading = category.title,
            results = loaded.inCategory(id),
            categories = loaded.childCategories(id)
        )
    }

    fun setQuery(value: String) {
        val loaded = library ?: return
        val found = loaded.search(value)
        _state.value = _state.value.copy(
            query = value,
            page = if (value.isBlank()) HadithPage.CATEGORIES else HadithPage.LIST,
            heading = if (value.isBlank()) "Hadith" else "Search",
            results = found,
            categories = if (value.isBlank()) loaded.topCategories() else emptyList()
        )
    }

    fun openHadith(id: Int) {
        val loaded = library ?: return
        val record = loaded.record(id) ?: return
        _state.value = _state.value.copy(
            page = HadithPage.DETAIL,
            open = record,
            bookmarked = id in _state.value.savedIds,
            heading = "Hadith ${record.id}"
        )
    }

    fun toggleBookmark() {
        val record = _state.value.open ?: return
        viewModelScope.launch {
            val saved = record.id !in _state.value.savedIds
            repository.setBookmark(record.id, saved, System.currentTimeMillis())
            val ids = repository.bookmarkIds()
            _state.value = _state.value.copy(savedIds = ids, bookmarked = record.id in ids)
        }
    }

    fun showBookmarks() {
        val loaded = library ?: return
        val rows = _state.value.savedIds.mapNotNull { loaded.record(it) }
        _state.value = _state.value.copy(page = HadithPage.BOOKMARKS, results = rows, heading = "Saved")
    }

    fun showAbout() {
        _state.value = _state.value.copy(page = HadithPage.ABOUT, heading = "Source")
    }
}
