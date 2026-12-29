package com.example.myloveapp.cycle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloveapp.data.entity.MoodEntry
import com.example.myloveapp.data.entity.PeriodEntry
import com.example.myloveapp.data.entity.SymptomEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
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

    val uiState = combine(
        repository.observePeriods(),
        repository.observeSymptoms(),
        repository.observeMoods()
    ) { periods, symptoms, moods ->
        CycleUiState(
            entries = periods,
            prediction = CycleEngine.predict(periods),
            symptoms = symptoms,
            moods = moods
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CycleUiState())

    fun logPeriodStart() {
        viewModelScope.launch { repository.logPeriodStart() }
    }

    fun logPeriodEnd() {
        viewModelScope.launch { repository.logPeriodEnd() }
    }

    fun setFlowIntensity(intensity: String) {
        viewModelScope.launch { repository.setFlowIntensity(intensity) }
    }

    fun logSymptom(symptom: String, severity: Int, notes: String?) {
        viewModelScope.launch {
            repository.logSymptom(LocalDate.now(), symptom, severity, notes)
        }
    }

    fun logMood(mood: String, intensity: Int, notes: String?) {
        viewModelScope.launch {
            repository.logMood(LocalDate.now(), mood, intensity, notes)
        }
    }
}

data class CycleUiState(
    val entries: List<PeriodEntry> = emptyList(),
    val prediction: CyclePrediction = CyclePrediction(null, null, null, null, false, null, null),
    val symptoms: List<SymptomEntry> = emptyList(),
    val moods: List<MoodEntry> = emptyList(),
    val visibleMonth: YearMonth = YearMonth.now()
)
