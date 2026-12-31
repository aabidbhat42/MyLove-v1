package com.example.myloveapp.cycle

import com.example.myloveapp.data.entity.PeriodEntry
import java.time.LocalDate
import java.time.YearMonth

enum class DayMarker {
    NONE,
    PERIOD,
    PREDICTED_PERIOD,
    FERTILE
}

object CycleCalendar {
    fun monthDays(yearMonth: YearMonth): List<LocalDate> {
        val first = yearMonth.atDay(1)
        val daysInMonth = yearMonth.lengthOfMonth()
        return (0 until daysInMonth).map { first.plusDays(it.toLong()) }
    }

    fun markerFor(
        date: LocalDate,
        entries: List<PeriodEntry>,
        prediction: CyclePrediction,
        today: LocalDate = LocalDate.now()
    ): DayMarker {
        val onPeriod = entries.any { entry ->
            val end = entry.endDate ?: today
            !date.isBefore(entry.startDate) && !date.isAfter(end)
        }
        if (onPeriod) return DayMarker.PERIOD

        val nextStart = prediction.nextPeriodStart
        val length = prediction.averagePeriodLength
        if (nextStart != null && !date.isBefore(nextStart)) {
            if (length == null) {
                if (date == nextStart) return DayMarker.PREDICTED_PERIOD
            } else {
                val predictedEnd = nextStart.plusDays((length - 1).toLong())
                if (!date.isAfter(predictedEnd)) return DayMarker.PREDICTED_PERIOD
            }
        }

        val fertileStart = prediction.fertileWindowStart
        val fertileEnd = prediction.fertileWindowEnd
        if (fertileStart != null && fertileEnd != null &&
            !date.isBefore(fertileStart) && !date.isAfter(fertileEnd)
        ) {
            return DayMarker.FERTILE
        }

        return DayMarker.NONE
    }

    fun isInPeriod(date: LocalDate, entries: List<PeriodEntry>, today: LocalDate = LocalDate.now()): Boolean {
        return entries.any { entry ->
            val end = entry.endDate ?: today
            !date.isBefore(entry.startDate) && !date.isAfter(end)
        }
    }
}
