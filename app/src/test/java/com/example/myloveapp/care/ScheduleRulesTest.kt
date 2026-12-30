package com.example.myloveapp.care

import com.example.myloveapp.islam.AsrJuristicMethod
import com.example.myloveapp.islam.GeoPoint
import com.example.myloveapp.islam.PrayerCalculationMethod
import com.example.myloveapp.islam.PrayerCalculator
import com.example.myloveapp.islam.PrayerDayResult
import com.example.myloveapp.islam.PrayerSettings
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleRulesTest {
    private val zone = ZoneId.of("Asia/Kolkata")
    private val quietOff = QuietWindow(false, 22 * 60, 7 * 60)

    @Test
    fun weeklyReminderUsesLocalTimeAndSelectedDays() {
        val monday = ZonedDateTime.of(2026, 4, 6, 10, 0, 0, 0, zone)
        assertEquals(DayOfWeek.MONDAY, monday.dayOfWeek)
        val sameDay = ScheduleRules.nextWeekly(monday, 22 * 60 + 30, ScheduleRules.ALL_DAYS, quietOff)
        assertEquals(22, sameDay!!.hour)
        assertEquals(30, sameDay.minute)
        assertEquals(zone, sameDay.zone)
        val fridayOnly = ScheduleRules.dayBit(DayOfWeek.FRIDAY)
        val nextFriday = ScheduleRules.nextWeekly(monday, 22 * 60, fridayOnly, quietOff)
        assertEquals(DayOfWeek.FRIDAY, nextFriday!!.dayOfWeek)
        assertEquals("routine-bedtime", ScheduleRules.workName("bedtime"))
        assertEquals("routine-bedtime", ScheduleRules.workName("bedtime"))
    }

    @Test
    fun quietHoursCanCrossMidnightAndBlockThatClockTime() {
        val quiet = QuietWindow(true, 22 * 60, 7 * 60)
        assertTrue(ScheduleRules.isQuiet(23 * 60, quiet))
        assertTrue(ScheduleRules.isQuiet(6 * 60, quiet))
        assertFalse(ScheduleRules.isQuiet(8 * 60, quiet))
        assertFalse(ScheduleRules.isQuiet(21 * 60, quiet))
        val now = ZonedDateTime.of(2026, 4, 6, 10, 0, 0, 0, zone)
        assertNull(ScheduleRules.nextWeekly(now, 23 * 60, ScheduleRules.ALL_DAYS, quiet))
        val morning = ScheduleRules.nextWeekly(now, 8 * 60, ScheduleRules.ALL_DAYS, quiet)
        assertEquals(8, morning!!.hour)
    }

    @Test
    fun hydrationStaysInsideTheWindowAndMovesToTheNextDay() {
        val now = ZonedDateTime.of(2026, 4, 6, 9, 30, 0, 0, zone)
        val next = ScheduleRules.nextHydration(now, 8 * 60, 21 * 60, 2, ScheduleRules.ALL_DAYS, quietOff)
        assertEquals(10, next!!.hour)
        val late = ZonedDateTime.of(2026, 4, 6, 20, 30, 0, 0, zone)
        val tomorrow = ScheduleRules.nextHydration(late, 8 * 60, 21 * 60, 2, ScheduleRules.ALL_DAYS, quietOff)
        assertEquals(7, tomorrow!!.dayOfMonth)
        assertEquals(8, tomorrow.hour)
        assertNull(ScheduleRules.nextHydration(now, 21 * 60, 8 * 60, 2, ScheduleRules.ALL_DAYS, quietOff))
    }

    @Test
    fun changingTheTimeChangesTheNextRunAndDisablingCancelsIt() {
        val now = ZonedDateTime.of(2026, 4, 6, 10, 0, 0, 0, zone)
        val first = ScheduleRules.nextWeekly(now, 18 * 60, ScheduleRules.ALL_DAYS, quietOff)
        val edited = ScheduleRules.nextWeekly(now, 19 * 60, ScheduleRules.ALL_DAYS, quietOff)
        assertEquals(18, first!!.hour)
        assertEquals(19, edited!!.hour)
        assertNull(ScheduleRules.nextWeekly(now, 18 * 60, 0, quietOff))
    }

    @Test
    fun prayerPlansUseTheCalculatorAndCanBeIndividuallyEnabled() {
        val calculator = PrayerCalculator()
        val date = LocalDate.of(2015, 7, 12)
        val newYork = ZoneId.of("America/New_York")
        val ready = calculator.calculateAt(
            GeoPoint(35.7750, -78.6336),
            PrayerCalculationMethod.NORTH_AMERICA,
            AsrJuristicMethod.HANAFI,
            date,
            newYork,
            Locale.US
        ) as PrayerDayResult.Ready
        val fajr = ready.times.first { it.name == "Fajr" }.epochMillis
        val plans = ScheduleRules.prayerPlans(listOf(ready), setOf("Fajr"), 10, quietOff, false, fajr - 3 * 60 * 60 * 1000, newYork)
        assertEquals(1, plans.size)
        assertEquals("Fajr", plans.first().name)
        assertEquals(fajr - 10 * 60 * 1000, plans.first().triggerAtMillis)
        val missing = calculator.calculate(PrayerSettings(), null, date, newYork, Locale.US)
        assertTrue(missing is PrayerDayResult.Unavailable)
        assertTrue(ScheduleRules.prayerPlans(listOf(missing), setOf("Asr"), 0, quietOff, false, 0, newYork).isEmpty())
    }

    @Test
    fun notificationsDoNotIncludePrivateReminderText() {
        val shown = CareNotices.custom("Stretch", "secret note")
        assertEquals("Stretch", shown.title)
        assertFalse(shown.body.contains("secret"))
        assertEquals(CareCodec.decodeWeekly(CareCodec.encodeWeekly(WeeklyReminder(true, 22 * 60, 31)), 0).daysMask, 31)
    }
}
