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

    fun logSymptom(symptom: String, severity: Int) {
        viewModelScope.launch {
            repository.logSymptom(LocalDate.now(), symptom, severity)
        }
    }

    fun logMood(mood: String, intensity: Int) {
        viewModelScope.launch {
            repository.logMood(LocalDate.now(), mood, intensity)
        }
    }
}

data class CycleUiState(
    val entries: List<PeriodEntry> = emptyList(),
    val prediction: CyclePrediction = CyclePrediction(null, null, null, null, false, null, null),
    val symptoms: List<SymptomEntry> = emptyList(),
    val moods: List<MoodEntry> = emptyList()
)
