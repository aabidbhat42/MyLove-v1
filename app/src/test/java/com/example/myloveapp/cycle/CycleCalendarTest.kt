package com.example.myloveapp.cycle

import com.example.myloveapp.data.entity.PeriodEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class CycleCalendarTest {

    @Test
    fun monthDays_returnsAllDaysInMonth() {
        val days = CycleCalendar.monthDays(YearMonth.of(2025, 2))
        assertEquals(28, days.size)
        assertEquals(LocalDate.of(2025, 2, 1), days.first())
        assertEquals(LocalDate.of(2025, 2, 28), days.last())
    }

    @Test
    fun markerFor_marksPeriodDays() {
        val entry = PeriodEntry(
            startDate = LocalDate.of(2025, 1, 1),
            endDate = LocalDate.of(2025, 1, 5)
        )
        val prediction = CyclePrediction(null, null, 5, null, false, null, null)

        assertEquals(DayMarker.PERIOD, CycleCalendar.markerFor(LocalDate.of(2025, 1, 3), listOf(entry), prediction))
        assertEquals(DayMarker.NONE, CycleCalendar.markerFor(LocalDate.of(2025, 1, 10), listOf(entry), prediction))
    }

    @Test
    fun markerFor_marksFertileWindow() {
        val prediction = CyclePrediction(
            nextPeriodStart = LocalDate.of(2025, 2, 1),
            averageCycleLength = 28,
            averagePeriodLength = 5,
            currentCycleDay = 10,
            isOnPeriod = false,
            fertileWindowStart = LocalDate.of(2025, 1, 14),
            fertileWindowEnd = LocalDate.of(2025, 1, 21)
        )

        assertEquals(DayMarker.FERTILE, CycleCalendar.markerFor(LocalDate.of(2025, 1, 16), emptyList(), prediction))
    }

    @Test
    fun markerFor_marksPredictedPeriod() {
        val prediction = CyclePrediction(
            nextPeriodStart = LocalDate.of(2025, 2, 1),
            averageCycleLength = 28,
            averagePeriodLength = 5,
            currentCycleDay = 10,
            isOnPeriod = false,
            fertileWindowStart = null,
            fertileWindowEnd = null
        )

        assertEquals(DayMarker.PREDICTED_PERIOD, CycleCalendar.markerFor(LocalDate.of(2025, 2, 3), emptyList(), prediction))
    }

    @Test
    fun isInPeriod_trueForOpenPeriod() {
        val entry = PeriodEntry(startDate = LocalDate.of(2025, 1, 1))
        assertTrue(CycleCalendar.isInPeriod(LocalDate.of(2025, 1, 5), listOf(entry)))
    }
}
