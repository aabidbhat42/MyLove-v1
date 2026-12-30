package com.example.myloveapp.memories

import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpecialDateRulesTest {
    private val zone = ZoneId.of("Asia/Kolkata")

    @Test
    fun oneTimeDatesDoNotCountDownwardsAfterTheyPass() {
        val date = LocalDate.of(2024, 5, 1)
        assertNull(SpecialDateRules.nextOccurrence(date, annual = false, today = LocalDate.of(2024, 5, 2)))
        assertNull(SpecialDateRules.daysUntil(null, LocalDate.of(2024, 5, 2)))
        assertEquals(0, SpecialDateRules.daysUntil(LocalDate.of(2024, 5, 2), LocalDate.of(2024, 5, 2)))
    }

    @Test
    fun annualDatesRollForwardAndLeapDayStaysInFebruary() {
        val leap = LocalDate.of(2020, 2, 29)
        assertEquals(LocalDate.of(2024, 2, 29), SpecialDateRules.nextOccurrence(leap, true, LocalDate.of(2024, 1, 1)))
        assertEquals(LocalDate.of(2025, 2, 28), SpecialDateRules.nextOccurrence(leap, true, LocalDate.of(2025, 1, 1)))
        assertEquals(LocalDate.of(2025, 2, 28), SpecialDateRules.nextOccurrence(leap, true, LocalDate.of(2024, 3, 1)))
        val yearEnd = LocalDate.of(2020, 12, 31)
        assertEquals(LocalDate.of(2026, 12, 31), SpecialDateRules.nextOccurrence(yearEnd, true, LocalDate.of(2026, 1, 1)))
    }

    @Test
    fun remindersUseNineInTheMorningAndSkipATimeThatHasPassed() {
        val event = LocalDate.of(2026, 4, 2)
        val before = ZonedDateTime.of(2026, 4, 1, 8, 0, 0, 0, zone)
        val at = SpecialDateRules.reminderAt(event, 1, zone, before)
        assertEquals(ZonedDateTime.of(2026, 4, 1, 9, 0, 0, 0, zone), at)
        val after = ZonedDateTime.of(2026, 4, 1, 10, 0, 0, 0, zone)
        assertNull(SpecialDateRules.reminderAt(event, 1, zone, after))
        assertNull(SpecialDateRules.reminderAt(event, 3, zone, before))
    }

    @Test
    fun sameDayAndWeekBeforeStayAtNineAndEditingMovesTheTime() {
        val event = LocalDate.of(2026, 4, 2)
        val now = ZonedDateTime.of(2026, 3, 1, 8, 0, 0, 0, zone)
        assertEquals(ZonedDateTime.of(2026, 4, 2, 9, 0, 0, 0, zone), SpecialDateRules.reminderAt(event, 0, zone, now))
        assertEquals(ZonedDateTime.of(2026, 3, 26, 9, 0, 0, 0, zone), SpecialDateRules.reminderAt(event, 7, zone, now))
        val morningOf = ZonedDateTime.of(2026, 4, 2, 8, 0, 0, 0, zone)
        assertEquals(LocalDate.of(2026, 4, 2), SpecialDateRules.reminderAt(event, 0, zone, morningOf)!!.toLocalDate())
        assertNull(SpecialDateRules.reminderAt(event, 1, zone, morningOf))
    }

    @Test
    fun leapDayReminderUsesTheAdjustedFebruaryDate() {
        val next = SpecialDateRules.nextOccurrence(LocalDate.of(2020, 2, 29), true, LocalDate.of(2025, 1, 1))
        val at = SpecialDateRules.reminderAt(next!!, 0, zone, ZonedDateTime.of(2025, 1, 1, 0, 0, 0, 0, zone))
        assertEquals(LocalDate.of(2025, 2, 28), at!!.toLocalDate())
        assertEquals(9, at.hour)
    }
}
