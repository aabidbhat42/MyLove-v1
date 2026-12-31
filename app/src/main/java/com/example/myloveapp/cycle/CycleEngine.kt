package com.example.myloveapp.cycle

import com.example.myloveapp.data.entity.PeriodEntry
import java.time.LocalDate

data class CyclePrediction(
    val nextPeriodStart: LocalDate?,
    val averageCycleLength: Int?,
    val averagePeriodLength: Int?,
    val currentCycleDay: Int?,
    val isOnPeriod: Boolean,
    val fertileWindowStart: LocalDate?,
    val fertileWindowEnd: LocalDate?,
    val predictionEarliest: LocalDate? = null,
    val predictionLatest: LocalDate? = null,
    val medianCycleLength: Int? = null,
    val shortestCycle: Int? = null,
    val longestCycle: Int? = null,
    val variabilityDays: Int? = null,
    val confidenceLabel: String = "",
    val basis: String = "",
    val phaseLabel: String? = null,
    val ovulationEstimate: LocalDate? = null,
    val fertileNote: String = "",
    val historyLabel: String = "",
    val estimateIsLate: Boolean = false
)

object CycleEngine {
    fun predict(
        entries: List<PeriodEntry>,
        today: LocalDate = LocalDate.now(),
        statedCycleLength: Int? = null
    ): CyclePrediction {
        return CycleIntelligence.assess(entries, today, statedCycleLength).prediction
    }
}
