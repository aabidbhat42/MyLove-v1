package com.example.myloveapp.dua

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class DuaPage { LIST, DETAIL, SAVED, ABOUT }

data class DuaUiState(
    val ready: Boolean = false,
    val page: DuaPage = DuaPage.LIST,
    val category: DuaCategory = DuaCategory.QURAN,
    val query: String = "",
    val visible: List<DuaEntry> = emptyList(),
    val open: DuaEntry? = null,
    val saved: Boolean = false,
    val savedKeys: Set<String> = emptySet(),
    val message: String? = null
)

@HiltViewModel
class DuaViewModel @Inject constructor(
    private val repository: DuaRepository
) : ViewModel() {
    private val _state = MutableStateFlow(DuaUiState())
    val state: StateFlow<DuaUiState> = _state.asStateFlow()
    private var entries: List<DuaEntry> = emptyList()

    init {
        viewModelScope.launch {
            try {
                entries = repository.entries()
                val keys = repository.savedKeys()
                _state.value = _state.value.copy(ready = true, savedKeys = keys, visible = currentList(DuaCategory.QURAN, ""))
            } catch (failed: Exception) {
                _state.value = _state.value.copy(ready = true, message = failed.message ?: "The duas could not be opened.")
            }
        }
    }

    fun select(category: DuaCategory) {
        _state.value = _state.value.copy(page = DuaPage.LIST, category = category, query = "", visible = currentList(category, ""))
    }

    fun setQuery(value: String) {
        val category = _state.value.category
        _state.value = _state.value.copy(page = DuaPage.LIST, query = value, visible = currentList(category, value))
    }

    fun open(key: String) {
        val entry = entries.firstOrNull { it.key == key } ?: return
        _state.value = _state.value.copy(page = DuaPage.DETAIL, open = entry, saved = key in _state.value.savedKeys)
    }

    fun showList() {
        val state = _state.value
        _state.value = state.copy(page = DuaPage.LIST, visible = currentList(state.category, state.query))
    }

    fun showSaved() {
        val rows = entries.filter { it.key in _state.value.savedKeys }
        _state.value = _state.value.copy(page = DuaPage.SAVED, visible = rows)
    }

    fun showAbout() {
        _state.value = _state.value.copy(page = DuaPage.ABOUT)
    }

    fun toggleSaved() {
        val entry = _state.value.open ?: return
        viewModelScope.launch {
            val saved = entry.key !in _state.value.savedKeys
            repository.setSaved(entry.key, saved, System.currentTimeMillis())
            val keys = repository.savedKeys()
            _state.value = _state.value.copy(savedKeys = keys, saved = entry.key in keys)
        }
    }

    private fun currentList(category: DuaCategory, query: String): List<DuaEntry> {
        val base = DuaCatalog.inCategory(entries, category)
        if (query.isBlank()) return base
        return DuaCatalog.search(base, query)
    }
}
