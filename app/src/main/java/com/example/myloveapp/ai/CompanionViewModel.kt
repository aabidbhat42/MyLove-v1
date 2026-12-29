package com.example.myloveapp.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloveapp.cycle.CycleEngine
import com.example.myloveapp.cycle.CycleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import javax.inject.Inject

@HiltViewModel
class CompanionViewModel @Inject constructor(
    coordinator: AiCoordinator,
    private val cycleRepository: CycleRepository,
    languagePolicy: LanguagePolicy,
    private val conversationStore: ConversationStore
) : ViewModel() {

    private val interactor = CompanionInteractor(
        coordinator = coordinator,
        cycleStatus = { describeCycle() },
        logSymptom = { text -> cycleRepository.logSymptom(java.time.LocalDate.now(), text, 3) },
        languagePolicy = languagePolicy
    )

    private val _state = MutableStateFlow(CompanionState())
    val state: StateFlow<CompanionState> = _state.asStateFlow()

    private val historyReady = CompletableDeferred<Unit>()
    private var requestJob: Job? = null

    init {
        viewModelScope.launch {
            try {
                val stored = conversationStore.load()
                interactor.adoptExistingIds(stored)
                _state.value = _state.value.copy(messages = stored, historyReady = true)
            } catch (error: Exception) {
                if (error is kotlinx.coroutines.CancellationException) throw error
                _state.value = _state.value.copy(historyReady = true)
            } finally {
                if (!historyReady.isCompleted) historyReady.complete(Unit)
            }
        }
    }

    fun send(text: String) {
        if (_state.value.isLoading) return
        requestJob = viewModelScope.launch {
            historyReady.await()
            if (_state.value.isLoading) return@launch
            _state.value = interactor.send(_state.value, text) { partial ->
                _state.value = partial
            }
            persist()
        }
    }

    fun confirm() {
        viewModelScope.launch {
            historyReady.await()
            _state.value = interactor.confirm(_state.value)
            persist()
        }
    }

    fun decline() {
        viewModelScope.launch {
            historyReady.await()
            _state.value = interactor.decline(_state.value)
            persist()
        }
    }

    fun cancel() {
        requestJob?.cancel()
        _state.value = interactor.cancel(_state.value)
        viewModelScope.launch {
            historyReady.await()
            persist()
        }
    }

    private suspend fun persist() {
        runCatching { conversationStore.replace(_state.value.messages) }
    }

    private suspend fun describeCycle(): String {
        val entries = cycleRepository.observePeriods().first()
        val prediction = CycleEngine.predict(entries)
        if (entries.isEmpty()) {
            return "No period data yet. Log a period in the Cycle tab to see predictions. This is not medical advice."
        }
        val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        return buildString {
            append("From your logged periods: ")
            append("cycle day ${prediction.currentCycleDay ?: "unknown"}. ")
            append(if (prediction.isOnPeriod) "You are on your period. " else "You are not on your period. ")
            append("Average cycle ${prediction.averageCycleLength ?: "unknown"} days. ")
            append("Next period ${prediction.nextPeriodStart?.format(formatter) ?: "unknown"}. ")
            append("This comes from the cycle engine, not the language model. This is not medical advice.")
        }
    }
}
