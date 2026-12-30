package com.example.myloveapp.sleep

import com.example.myloveapp.data.entity.SleepEntry
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepRulesTest {
    private val now = LocalDateTime.of(2026, 4, 2, 10, 0)

    @Test
    fun overnightDurationIsPositiveAndInvalidRangesAreRejected() {
        val bed = LocalDateTime.of(2026, 4, 1, 23, 10)
        val wake = LocalDateTime.of(2026, 4, 2, 6, 40)
        assertEquals(8 * 60 + 30, SleepRules.durationMinutes(bed, wake))
        assertEquals("8h 30m", SleepRules.formatDuration(450))
        assertNull(SleepRules.durationMinutes(wake, bed))
        assertEquals("Wake time must be after bedtime.", SleepRules.problem(wake, bed, now))
        assertEquals("Bedtime cannot be in the future.", SleepRules.problem(now.plusHours(1), null, now))
        assertNull(SleepRules.durationMinutes(bed, null))
    }

    @Test
    fun anOpenSessionBlocksAnotherOpenSessionButNotAnEarlierNight() {
        val open = SleepEntry(1, LocalDateTime.of(2026, 4, 1, 23, 0), null)
        val earlier = SleepEntry(2, LocalDateTime.of(2026, 4, 1, 0, 30), LocalDateTime.of(2026, 4, 1, 7, 0))
        assertTrue(SleepRules.overlaps(listOf(open), now, null, now))
        assertTrue(!SleepRules.overlaps(listOf(open, earlier), LocalDateTime.of(2026, 3, 30, 23, 0), LocalDateTime.of(2026, 3, 31, 6, 0), now))
        assertTrue(SleepRules.overlaps(listOf(open), LocalDateTime.of(2026, 4, 1, 22, 0), LocalDateTime.of(2026, 4, 2, 8, 0), now))
    }

    @Test
    fun averagesIgnoreOpenSessionsAndMissingNights() {
        val entries = listOf(
            SleepEntry(1, LocalDateTime.of(2026, 4, 1, 23, 0), LocalDateTime.of(2026, 4, 2, 7, 0), 4),
            SleepEntry(2, LocalDateTime.of(2026, 3, 31, 23, 0), LocalDateTime.of(2026, 4, 1, 5, 0), null),
            SleepEntry(3, LocalDateTime.of(2026, 4, 2, 1, 0), null, 1),
            SleepEntry(4, LocalDateTime.of(2026, 3, 1, 23, 0), LocalDateTime.of(2026, 3, 2, 7, 0), 2)
        )
        assertEquals((8 * 60 + 6 * 60) / 2, SleepRules.averageMinutes(entries, now))
        assertEquals(4.0, SleepRules.averageQuality(entries, now)!!, 0.01)
        assertEquals(2, SleepRules.completedInLastWeek(entries, now).size)
    }

    @Test
    fun manualTimesRoundTrip() {
        val parsed = LocalDateTime.parse("2026-04-02 23:10", SleepRules.clock)
        assertEquals(LocalDateTime.of(2026, 4, 2, 23, 10), parsed)
        assertNotNull(parsed)
    }
}
