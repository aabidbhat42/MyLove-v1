package com.example.myloveapp.cycle

import com.example.myloveapp.data.entity.PeriodEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CycleEngineTest {

    @Test
    fun emptyEntries_returnsEmptyPrediction() {
        val result = CycleEngine.predict(emptyList(), LocalDate.of(2025, 1, 15))
        assertNull(result.nextPeriodStart)
        assertNull(result.averageCycleLength)
        assertFalse(result.isOnPeriod)
    }

    @Test
    fun singleOpenPeriod_isOnPeriodAndCurrentDay() {
        val start = LocalDate.of(2025, 1, 1)
        val entries = listOf(PeriodEntry(startDate = start))
        val today = LocalDate.of(2025, 1, 5)

        val result = CycleEngine.predict(entries, today)

        assertTrue(result.isOnPeriod)
        assertEquals(5, result.currentCycleDay)
        assertNull(result.averageCycleLength)
        assertNull(result.nextPeriodStart)
    }

    @Test
    fun twoPeriods_calculatesAverageAndNext() {
        val e1 = PeriodEntry(
            startDate = LocalDate.of(2025, 1, 1),
            endDate = LocalDate.of(2025, 1, 5)
        )
        val e2 = PeriodEntry(
            startDate = LocalDate.of(2025, 1, 29),
            endDate = LocalDate.of(2025, 2, 2)
        )
        val today = LocalDate.of(2025, 2, 10)

        val result = CycleEngine.predict(listOf(e1, e2), today)

        assertEquals(28, result.averageCycleLength)
        assertEquals(5, result.averagePeriodLength)
        assertEquals(LocalDate.of(2025, 2, 26), result.nextPeriodStart)
        assertFalse(result.isOnPeriod)
    }

    @Test
    fun irregularCycles_areIgnored() {
        // e1 -> e2 is 9 days (below the 15-day minimum) and must be ignored.
        // e2 -> e3 is exactly 28 days and is the only valid cycle.
        val e1 = PeriodEntry(startDate = LocalDate.of(2025, 1, 1), endDate = LocalDate.of(2025, 1, 4))
        val e2 = PeriodEntry(startDate = LocalDate.of(2025, 1, 10), endDate = LocalDate.of(2025, 1, 13))
        val e3 = PeriodEntry(startDate = LocalDate.of(2025, 2, 7), endDate = LocalDate.of(2025, 2, 11))

        val result = CycleEngine.predict(listOf(e1, e2, e3), LocalDate.of(2025, 2, 15))

        assertEquals(28, result.averageCycleLength)
    }

    @Test
    fun tooLongCycle_isIgnored() {
        val e1 = PeriodEntry(startDate = LocalDate.of(2025, 1, 1), endDate = LocalDate.of(2025, 1, 5))
        val e2 = PeriodEntry(startDate = LocalDate.of(2025, 4, 1), endDate = LocalDate.of(2025, 4, 5)) // 90 days

        val result = CycleEngine.predict(listOf(e1, e2), LocalDate.of(2025, 4, 10))

        assertNull(result.averageCycleLength)
        assertNull(result.nextPeriodStart)
    }

    @Test
    fun completedPeriod_notOnPeriodAfterEnd() {
        val entry = PeriodEntry(
            startDate = LocalDate.of(2025, 1, 1),
            endDate = LocalDate.of(2025, 1, 5)
        )
        val result = CycleEngine.predict(listOf(entry), LocalDate.of(2025, 1, 10))

        assertFalse(result.isOnPeriod)
        assertEquals(10, result.currentCycleDay)
    }

    @Test
    fun multipleValidCycles_averagesCorrectly() {
        val e1 = PeriodEntry(startDate = LocalDate.of(2025, 1, 1), endDate = LocalDate.of(2025, 1, 4))
        val e2 = PeriodEntry(startDate = LocalDate.of(2025, 1, 29), endDate = LocalDate.of(2025, 2, 1)) // 28
        val e3 = PeriodEntry(startDate = LocalDate.of(2025, 2, 26), endDate = LocalDate.of(2025, 3, 1)) // 28

        val result = CycleEngine.predict(listOf(e1, e2, e3), LocalDate.of(2025, 3, 5))

        assertEquals(28, result.averageCycleLength)
    }
}
