package com.example.myloveapp.cycle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloveapp.data.entity.MoodEntry
import com.example.myloveapp.data.entity.PeriodEntry
import com.example.myloveapp.data.entity.SymptomEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class CycleViewModel @Inject constructor(
    private val repository: CycleRepository
) : ViewModel() {

    private val message = MutableStateFlow<String?>(null)

    val uiState = combine(
        repository.observePeriods(),
        repository.observeSymptoms(),
        repository.observeMoods(),
        message
    ) { periods, symptoms, moods, status ->
        CycleUiState(
            entries = periods,
            prediction = CycleEngine.predict(periods),
            symptoms = symptoms,
            moods = moods,
            message = status
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CycleUiState())

    fun logPeriodStart(date: LocalDate = LocalDate.now()) {
        viewModelScope.launch { message.value = text(repository.logPeriodStart(date)) }
    }

    fun logPeriodEnd(date: LocalDate = LocalDate.now()) {
        viewModelScope.launch { message.value = text(repository.logPeriodEnd(date)) }
    }

    fun deletePeriod(id: Long) {
        viewModelScope.launch {
            repository.deletePeriod(id)
            message.value = "That period record was deleted."
        }
    }

    fun setFlowIntensity(intensity: String) {
        viewModelScope.launch {
            val saved = repository.setFlowIntensity(intensity)
            message.value = if (saved) "Flow saved for the open period." else "Start a period before setting flow."
        }
    }

    fun logSymptom(date: LocalDate, symptom: String, severity: Int, notes: String?) {
        viewModelScope.launch {
            repository.logSymptom(date, symptom, severity, notes)
            message.value = "Symptom saved for $date."
        }
    }

    fun logMood(date: LocalDate, mood: String, intensity: Int, notes: String?) {
        viewModelScope.launch {
            repository.logMood(date, mood, intensity, notes)
            message.value = "Mood saved for $date."
        }
    }
}

data class CycleUiState(
    val entries: List<PeriodEntry> = emptyList(),
    val prediction: CyclePrediction = CyclePrediction(null, null, null, null, false, null, null),
    val symptoms: List<SymptomEntry> = emptyList(),
    val moods: List<MoodEntry> = emptyList(),
    val visibleMonth: YearMonth = YearMonth.now(),
    val message: String? = null
)

private fun text(action: PeriodAction): String = when (action) {
    PeriodAction.Started -> "Period start saved."
    is PeriodAction.Ended -> if (action.inclusiveToday) {
        "Period end saved. Today is still shown as a period day because the end date includes today."
    } else {
        "Period end saved."
    }
    PeriodAction.Deleted -> "That period record was deleted."
    is PeriodAction.Rejected -> action.message
}
