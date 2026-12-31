package com.example.myloveapp.cycle

import com.example.myloveapp.data.entity.PeriodEntry
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CycleRulesTest {
    private val today = LocalDate.of(2026, 12, 30)

    @Test
    fun startIsRejectedWhileAPeriodIsOpen() {
        val open = PeriodEntry(id = 1, startDate = today)
        val decision = CycleRules.start(listOf(open), today.minusDays(2))
        assertTrue(decision is PeriodAction.Rejected)
    }

    @Test
    fun startIsRejectedInsideAnExistingPeriod() {
        val closed = PeriodEntry(id = 1, startDate = today.minusDays(5), endDate = today.minusDays(2))
        val decision = CycleRules.start(listOf(closed), today.minusDays(3))
        assertTrue(decision is PeriodAction.Rejected)
    }

    @Test
    fun startIsAllowedOnAFreeDate() {
        assertEquals(PeriodAction.Started, CycleRules.start(emptyList(), today))
    }

    @Test
    fun endBeforeStartIsRejected() {
        val open = PeriodEntry(id = 1, startDate = today)
        val decision = CycleRules.end(open, today.minusDays(1), today)
        assertTrue(decision is PeriodAction.Rejected)
    }

    @Test
    fun endingTodayStillCountsAsAPeriodDay() {
        val open = PeriodEntry(id = 1, startDate = today.minusDays(2))
        val decision = CycleRules.end(open, today, today)
        assertEquals(PeriodAction.Ended(inclusiveToday = true), decision)
    }

    @Test
    fun endingWithNoOpenPeriodIsRejected() {
        assertTrue(CycleRules.end(null, today, today) is PeriodAction.Rejected)
    }

    @Test
    fun updateRejectsOverlapAndEndBeforeStart() {
        val entries = listOf(
            PeriodEntry(id = 1, startDate = LocalDate.of(2026, 1, 1), endDate = LocalDate.of(2026, 1, 5)),
            PeriodEntry(id = 2, startDate = LocalDate.of(2026, 2, 1), endDate = LocalDate.of(2026, 2, 4))
        )
        assertTrue(CycleRules.update(entries, 2, LocalDate.of(2026, 2, 3), LocalDate.of(2026, 2, 1)) is PeriodAction.Rejected)
        assertTrue(CycleRules.update(entries, 2, LocalDate.of(2026, 1, 4), LocalDate.of(2026, 1, 8)) is PeriodAction.Rejected)
        assertTrue(CycleRules.update(entries, 2, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 4)) is PeriodAction.Updated)
    }
}
