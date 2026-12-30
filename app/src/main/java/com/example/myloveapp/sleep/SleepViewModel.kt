package com.example.myloveapp.sleep

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloveapp.data.entity.SleepEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDateTime
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SleepDraft(
    val id: Long = 0,
    val bedtime: String = "",
    val wake: String = "",
    val quality: Int? = null,
    val notes: String = ""
)

data class SleepUiState(
    val entries: List<SleepEntry> = emptyList(),
    val active: SleepEntry? = null,
    val averageLabel: String = "No completed nights in the last 7 days.",
    val qualityLabel: String = "No quality recorded in that period.",
    val editing: Boolean = false,
    val draft: SleepDraft = SleepDraft(),
    val message: String? = null,
    val pendingDelete: Long? = null
)

@HiltViewModel
class SleepViewModel @Inject constructor(
    private val repository: SleepRepository
) : ViewModel() {
    private val _state = MutableStateFlow(SleepUiState())
    val state: StateFlow<SleepUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observe().collect { entries ->
                val now = LocalDateTime.now()
                val average = SleepRules.averageMinutes(entries, now)
                val quality = SleepRules.averageQuality(entries, now)
                val count = SleepRules.completedInLastWeek(entries, now).size
                _state.update {
                    it.copy(
                        entries = entries,
                        active = entries.firstOrNull { entry -> entry.wakeTime == null },
                        averageLabel = if (average == null) "No completed nights in the last 7 days." else "Average of $count completed nights in the last 7 days: ${SleepRules.formatDuration(average)}.",
                        qualityLabel = if (quality == null) "No quality recorded in that period." else "Average quality in that period: ${"%.1f".format(quality)} of 5."
                    )
                }
            }
        }
    }

    fun start() = launchResult { repository.start() }
    fun wake() = launchResult { repository.wake() }

    fun beginEdit(entry: SleepEntry? = null) {
        val draft = if (entry == null) {
            SleepDraft()
        } else {
            SleepDraft(
                id = entry.id,
                bedtime = entry.bedtime.format(SleepRules.clock),
                wake = entry.wakeTime?.format(SleepRules.clock).orEmpty(),
                quality = entry.quality,
                notes = entry.notes.orEmpty()
            )
        }
        _state.update { it.copy(editing = true, draft = draft, message = null) }
    }

    fun updateDraft(draft: SleepDraft) = _state.update { it.copy(draft = draft, message = null) }

    fun cancelEdit() = _state.update { it.copy(editing = false, message = null) }

    fun saveDraft() {
        val draft = _state.value.draft
        val bedtime = runCatching { LocalDateTime.parse(draft.bedtime.trim(), SleepRules.clock) }.getOrNull()
        val wake = draft.wake.trim().takeIf { it.isNotEmpty() }?.let {
            runCatching { LocalDateTime.parse(it, SleepRules.clock) }.getOrNull()
        }
        if (bedtime == null || (draft.wake.isNotBlank() && wake == null)) {
            _state.update { it.copy(message = "Use times like 2026-04-02 23:10.") }
            return
        }
        if (wake == null) {
            _state.update { it.copy(message = "A past entry needs both a bedtime and a wake time.") }
            return
        }
        val entry = SleepEntry(
            id = draft.id,
            bedtime = bedtime,
            wakeTime = wake,
            quality = draft.quality?.takeIf { score -> score in 1..5 },
            notes = draft.notes.trim().ifBlank { null }
        )
        viewModelScope.launch {
            repository.save(entry).fold(
                onSuccess = { _state.update { it.copy(editing = false, message = null) } },
                onFailure = { error -> _state.update { it.copy(message = error.message) } }
            )
        }
    }

    fun askDelete(id: Long?) = _state.update { it.copy(pendingDelete = id) }

    fun delete(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
            _state.update { it.copy(pendingDelete = null, editing = false) }
        }
    }

    private fun launchResult(block: suspend () -> Result<*>) {
        viewModelScope.launch {
            block().fold(
                onSuccess = { _state.update { it.copy(message = null) } },
                onFailure = { error -> _state.update { it.copy(message = error.message) } }
            )
        }
    }
}
