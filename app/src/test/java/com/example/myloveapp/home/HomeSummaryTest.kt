package com.example.myloveapp.home

import com.example.myloveapp.cycle.CycleEngine
import com.example.myloveapp.cycle.CyclePrediction
import com.example.myloveapp.data.entity.SleepEntry
import com.example.myloveapp.islam.PrayerDayResult
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeSummaryTest {
    @Test
    fun emptyDataDoesNotInventAResult() {
        val prediction = CycleEngine.predict(emptyList())
        assertEquals("No period logged yet.", HomeSummary.cycleLine(prediction))
        assertEquals("No sleep logged yet.", HomeSummary.sleepLine(emptyList(), LocalDateTime.of(2026, 4, 2, 10, 0)))
        val prayer = HomeSummary.prayerLine(PrayerDayResult.Unavailable("Enter a latitude and longitude, or turn on device location."), PrayerDayResult.Unavailable("missing"), 0)
        assertTrue(prayer.contains("latitude"))
    }

    @Test
    fun sleepAndReminderCardsUseStoredDataOnly() {
        val now = LocalDateTime.of(2026, 4, 2, 10, 0)
        val line = HomeSummary.sleepLine(
            listOf(SleepEntry(1, LocalDateTime.of(2026, 4, 1, 23, 0), LocalDateTime.of(2026, 4, 2, 7, 0))),
            now
        )
        assertTrue(line.contains("8h 0m"))
        val hidden = HomeSummary.soonest(listOf(UpcomingItem("Walk", 50)), 100)
        assertNull(hidden)
        val next = HomeSummary.soonest(listOf(UpcomingItem("Walk", 200), UpcomingItem("Read", 150)), 100)
        assertEquals("Read", next)
        val blank = CyclePrediction(null, null, null, null, false, null, null)
        assertEquals("No period logged yet.", HomeSummary.cycleLine(blank))
    }
}
