package com.example.myloveapp.cycle

import com.example.myloveapp.data.entity.PeriodEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    fun monthDays_leapYearFebruary() {
        val days = CycleCalendar.monthDays(YearMonth.of(2024, 2))
        assertEquals(29, days.size)
        assertEquals(LocalDate.of(2024, 2, 29), days.last())
    }

    @Test
    fun markerFor_marksPeriodDays() {
        val entry = PeriodEntry(
            startDate = LocalDate.of(2025, 1, 1),
            endDate = LocalDate.of(2025, 1, 5)
        )
        val prediction = CyclePrediction(null, null, 5, null, false, null, null)

        assertEquals(DayMarker.PERIOD, CycleCalendar.markerFor(LocalDate.of(2025, 1, 1), listOf(entry), prediction))
        assertEquals(DayMarker.PERIOD, CycleCalendar.markerFor(LocalDate.of(2025, 1, 5), listOf(entry), prediction))
        assertEquals(DayMarker.NONE, CycleCalendar.markerFor(LocalDate.of(2025, 1, 6), listOf(entry), prediction))
    }

    @Test
    fun markerFor_openPeriodDoesNotMarkFutureDays() {
        val entry = PeriodEntry(startDate = LocalDate.of(2025, 1, 1))
        val today = LocalDate.of(2025, 1, 4)
        val prediction = CyclePrediction(null, null, null, null, false, null, null)

        assertEquals(
            DayMarker.PERIOD,
            CycleCalendar.markerFor(LocalDate.of(2025, 1, 4), listOf(entry), prediction, today)
        )
        assertEquals(
            DayMarker.NONE,
            CycleCalendar.markerFor(LocalDate.of(2025, 1, 5), listOf(entry), prediction, today)
        )
    }

    @Test
    fun markerFor_periodTakesPriorityOverFertile() {
        val entry = PeriodEntry(
            startDate = LocalDate.of(2025, 1, 14),
            endDate = LocalDate.of(2025, 1, 16)
        )
        val prediction = CyclePrediction(
            nextPeriodStart = null,
            averageCycleLength = 28,
            averagePeriodLength = 5,
            currentCycleDay = null,
            isOnPeriod = false,
            fertileWindowStart = LocalDate.of(2025, 1, 10),
            fertileWindowEnd = LocalDate.of(2025, 1, 20)
        )

        assertEquals(DayMarker.PERIOD, CycleCalendar.markerFor(LocalDate.of(2025, 1, 15), listOf(entry), prediction))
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

        assertEquals(DayMarker.FERTILE, CycleCalendar.markerFor(LocalDate.of(2025, 1, 14), emptyList(), prediction))
        assertEquals(DayMarker.FERTILE, CycleCalendar.markerFor(LocalDate.of(2025, 1, 21), emptyList(), prediction))
        assertEquals(DayMarker.NONE, CycleCalendar.markerFor(LocalDate.of(2025, 1, 22), emptyList(), prediction))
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

        assertEquals(DayMarker.PREDICTED_PERIOD, CycleCalendar.markerFor(LocalDate.of(2025, 2, 1), emptyList(), prediction))
        assertEquals(DayMarker.PREDICTED_PERIOD, CycleCalendar.markerFor(LocalDate.of(2025, 2, 5), emptyList(), prediction))
        assertEquals(DayMarker.NONE, CycleCalendar.markerFor(LocalDate.of(2025, 2, 6), emptyList(), prediction))
    }

    @Test
    fun isInPeriod_trueForOpenPeriodUpToToday() {
        val entry = PeriodEntry(startDate = LocalDate.of(2025, 1, 1))
        val today = LocalDate.of(2025, 1, 5)

        assertTrue(CycleCalendar.isInPeriod(LocalDate.of(2025, 1, 5), listOf(entry), today))
        assertFalse(CycleCalendar.isInPeriod(LocalDate.of(2025, 1, 6), listOf(entry), today))
    }
}
