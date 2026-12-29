package com.example.myloveapp.islam

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloveapp.data.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class TasbihUiState(
    val dhikr: List<TasbihDhikr> = emptyList(),
    val selectedId: Long? = null,
    val session: TasbihSessionState? = null,
    val todayForDhikr: Int = 0,
    val todayOverall: Int = 0,
    val savedSessions: Int = 0,
    val vibration: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class TasbihViewModel @Inject constructor(
    private val repository: TasbihRepository,
    private val preferences: UserPreferences,
    private val feedback: TasbihFeedback
) : ViewModel() {
    private val _state = MutableStateFlow(TasbihUiState())
    val state: StateFlow<TasbihUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureReady()
            val savedId = preferences.tasbihSelectedId.first()
            val vibration = preferences.tasbihVibration.first()
            publish(savedId, vibration, message = null)
        }
    }

    fun select(id: Long) {
        viewModelScope.launch {
            preferences.setTasbihSelectedId(id)
            publish(id, _state.value.vibration, message = null)
        }
    }

    fun increment() {
        val id = _state.value.selectedId ?: return
        viewModelScope.launch {
            val result = repository.increment(id)
            if (result.changed && _state.value.vibration) feedback.tap()
            publish(id, _state.value.vibration, message = null)
        }
    }

    fun undo() {
        val id = _state.value.selectedId ?: return
        viewModelScope.launch {
            repository.undo(id)
            publish(id, _state.value.vibration, message = null)
        }
    }

    fun reset() {
        val id = _state.value.selectedId ?: return
        viewModelScope.launch {
            repository.reset(id)
            publish(id, _state.value.vibration, message = null)
        }
    }

    fun setTarget(target: Int) {
        val id = _state.value.selectedId ?: return
        viewModelScope.launch {
            when (val result = repository.setTarget(id, target)) {
                is TasbihEditResult.Saved -> publish(id, _state.value.vibration, message = null)
                is TasbihEditResult.Invalid -> _state.value = _state.value.copy(message = result.message)
            }
        }
    }

    fun addCustom(label: String, arabic: String, transliteration: String, meaning: String, target: Int) {
        viewModelScope.launch {
            when (val result = repository.addCustom(label, arabic, transliteration, meaning, target)) {
                is TasbihEditResult.Saved -> {
                    preferences.setTasbihSelectedId(result.id)
                    publish(result.id, _state.value.vibration, message = null)
                }
                is TasbihEditResult.Invalid -> _state.value = _state.value.copy(message = result.message)
            }
        }
    }

    fun setVibration(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setTasbihVibration(enabled)
            _state.value = _state.value.copy(vibration = enabled)
        }
    }

    fun clearMessage() {
        _state.value = _state.value.copy(message = null)
    }

    private suspend fun publish(preferredId: Long?, vibration: Boolean, message: String?) {
        val dhikr = repository.dhikr()
        val selected = dhikr.firstOrNull { it.id == preferredId } ?: dhikr.firstOrNull()
        val session = selected?.let { repository.openSession(it.id) }
        val today = selected?.let { repository.today(it.id) } ?: (0 to 0)
        _state.value = TasbihUiState(
            dhikr = dhikr,
            selectedId = selected?.id,
            session = session,
            todayForDhikr = today.first,
            todayOverall = today.second,
            savedSessions = repository.savedSessions().size,
            vibration = vibration,
            message = message
        )
    }
}
