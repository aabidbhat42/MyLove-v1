package com.example.myloveapp.cycle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloveapp.data.entity.PeriodEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class CycleViewModel @Inject constructor(
    private val repository: CycleRepository
) : ViewModel() {

    val uiState = repository.observePeriods()
        .map { entries ->
            CycleUiState(
                entries = entries,
                prediction = CycleEngine.predict(entries)
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CycleUiState())

    fun logPeriodStart() {
        viewModelScope.launch { repository.logPeriodStart() }
    }

    fun logPeriodEnd() {
        viewModelScope.launch { repository.logPeriodEnd() }
    }

    fun logSymptom(symptom: String) {
        viewModelScope.launch { repository.logSymptom(LocalDate.now(), symptom) }
    }

    fun logMood(mood: String) {
        viewModelScope.launch { repository.logMood(LocalDate.now(), mood) }
    }
}

data class CycleUiState(
    val entries: List<PeriodEntry> = emptyList(),
    val prediction: CyclePrediction = CyclePrediction(null, null, null, null, false, null, null)
)
