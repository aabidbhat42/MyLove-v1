package com.example.myloveapp.cycle

import com.example.myloveapp.data.entity.PeriodEntry
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class CyclePrediction(
    val nextPeriodStart: LocalDate?,
    val averageCycleLength: Int?,
    val averagePeriodLength: Int?,
    val currentCycleDay: Int?,
    val isOnPeriod: Boolean,
    val fertileWindowStart: LocalDate?,
    val fertileWindowEnd: LocalDate?
)

object CycleEngine {
    fun predict(entries: List<PeriodEntry>, today: LocalDate = LocalDate.now()): CyclePrediction {
        if (entries.isEmpty()) {
            return CyclePrediction(null, null, null, null, false, null, null)
        }

        val sorted = entries.sortedBy { it.startDate }
        val completed = sorted.filter { it.endDate != null }

        val cycleLengths = mutableListOf<Int>()
        for (i in 1 until sorted.size) {
            val days = ChronoUnit.DAYS.between(sorted[i - 1].startDate, sorted[i].startDate).toInt()
            if (days in 15..60) cycleLengths.add(days)
        }

        val avgCycle = if (cycleLengths.isNotEmpty()) cycleLengths.average().toInt() else null

        val periodLengths = completed.mapNotNull { entry ->
            entry.endDate?.let { ChronoUnit.DAYS.between(entry.startDate, it).toInt() + 1 }
        }.filter { it in 1..15 }

        val avgPeriod = if (periodLengths.isNotEmpty()) periodLengths.average().toInt() else null

        val last = sorted.last()
        val nextStart = avgCycle?.let { last.startDate.plusDays(it.toLong()) }

        val isOnPeriod = last.endDate == null || !today.isAfter(last.endDate)
        val currentDay = ChronoUnit.DAYS.between(last.startDate, today).toInt() + 1

        val fertileStart = avgCycle?.let { last.startDate.plusDays((it - 18).toLong()) }
        val fertileEnd = avgCycle?.let { last.startDate.plusDays((it - 11).toLong()) }

        return CyclePrediction(
            nextPeriodStart = nextStart,
            averageCycleLength = avgCycle,
            averagePeriodLength = avgPeriod,
            currentCycleDay = if (currentDay > 0) currentDay else null,
            isOnPeriod = isOnPeriod && !today.isBefore(last.startDate),
            fertileWindowStart = fertileStart,
            fertileWindowEnd = fertileEnd
        )
    }
}
