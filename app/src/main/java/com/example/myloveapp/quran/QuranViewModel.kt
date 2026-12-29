package com.example.myloveapp.quran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class QuranPage { LIST, READER, BOOKMARKS, ABOUT }

data class QuranBookmarkRow(
    val surah: Int,
    val ayah: Int,
    val title: String,
    val text: String
)

data class QuranUiState(
    val ready: Boolean = false,
    val page: QuranPage = QuranPage.LIST,
    val query: String = "",
    val surahs: List<QuranSurah> = emptyList(),
    val ayahHits: List<QuranAyah> = emptyList(),
    val openSurah: QuranSurah? = null,
    val openAyah: Int = 1,
    val ayahs: List<QuranAyah> = emptyList(),
    val bookmarks: List<QuranBookmarkRow> = emptyList(),
    val progress: QuranPlace? = null,
    val notice: String = "",
    val message: String? = null
)

@HiltViewModel
class QuranViewModel @Inject constructor(
    private val repository: QuranRepository
) : ViewModel() {
    private val _state = MutableStateFlow(QuranUiState())
    val state: StateFlow<QuranUiState> = _state.asStateFlow()
    private var catalog: QuranCatalog? = null

    init {
        viewModelScope.launch {
            val loaded = repository.catalog()
            catalog = loaded
            _state.value = _state.value.copy(
                ready = true,
                surahs = loaded.surahs,
                bookmarks = rows(repository.bookmarks()),
                progress = repository.progress(),
                notice = loaded.notice
            )
        }
    }

    fun setQuery(value: String) {
        val loaded = catalog ?: return
        val result = QuranText.search(loaded, value)
        _state.value = _state.value.copy(query = value, surahs = result.surahs, ayahHits = result.ayahs)
    }

    fun open(surahNumber: Int, ayah: Int = 1) {
        val loaded = catalog ?: return
        val surah = loaded.surah(surahNumber) ?: return
        val target = ayah.coerceIn(1, surah.ayahCount)
        viewModelScope.launch {
            repository.remember(surah.number, target)
            _state.value = _state.value.copy(
                page = QuranPage.READER,
                openSurah = surah,
                openAyah = target,
                ayahs = loaded.ayahs(surah.number),
                progress = repository.progress(),
                bookmarks = rows(repository.bookmarks()),
                message = null
            )
        }
    }

    fun jump(raw: String) {
        val surah = _state.value.openSurah ?: return
        val number = raw.toIntOrNull()
        if (number == null || number !in 1..surah.ayahCount) {
            _state.value = _state.value.copy(message = "Ayah ${raw.ifBlank { "—" }} is not in this surah.")
            return
        }
        open(surah.number, number)
    }

    fun previousSurah() {
        val number = _state.value.openSurah?.number ?: return
        QuranText.previousSurah(number)?.let { open(it, 1) }
    }

    fun nextSurah() {
        val number = _state.value.openSurah?.number ?: return
        QuranText.nextSurah(number)?.let { open(it, 1) }
    }

    fun toggleBookmark(surah: Int, ayah: Int) {
        viewModelScope.launch {
            repository.toggleBookmark(surah, ayah)
            _state.value = _state.value.copy(bookmarks = rows(repository.bookmarks()))
        }
    }

    fun removeBookmark(surah: Int, ayah: Int) {
        viewModelScope.launch {
            repository.removeBookmark(surah, ayah)
            _state.value = _state.value.copy(bookmarks = rows(repository.bookmarks()))
        }
    }

    fun rememberVisible(ayah: Int) {
        val surah = _state.value.openSurah ?: return
        if (ayah !in 1..surah.ayahCount) return
        viewModelScope.launch { repository.remember(surah.number, ayah) }
    }

    fun closeReader(ayah: Int) {
        val surah = _state.value.openSurah ?: return
        val target = ayah.coerceIn(1, surah.ayahCount)
        viewModelScope.launch {
            repository.remember(surah.number, target)
            _state.value = _state.value.copy(
                page = QuranPage.LIST,
                progress = repository.progress(),
                message = null
            )
        }
    }

    fun showList() {
        _state.value = _state.value.copy(page = QuranPage.LIST, message = null)
    }

    fun showBookmarks() {
        viewModelScope.launch {
            _state.value = _state.value.copy(page = QuranPage.BOOKMARKS, bookmarks = rows(repository.bookmarks()))
        }
    }

    fun showAbout() {
        _state.value = _state.value.copy(page = QuranPage.ABOUT)
    }

    fun clearMessage() {
        _state.value = _state.value.copy(message = null)
    }

    private fun rows(places: List<QuranPlace>): List<QuranBookmarkRow> {
        val loaded = catalog ?: return emptyList()
        return places.map { place ->
            val surah = loaded.surah(place.surah)
            QuranBookmarkRow(
                surah = place.surah,
                ayah = place.ayah,
                title = "${surah?.transliteration ?: place.surah} ${place.ayah}",
                text = loaded.ayah(place.surah, place.ayah)?.text.orEmpty()
            )
        }
    }
}
