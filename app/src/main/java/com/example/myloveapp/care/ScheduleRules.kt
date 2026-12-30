package com.example.myloveapp.care

import com.example.myloveapp.islam.PrayerDayResult
import com.example.myloveapp.islam.PrayerTime
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

data class QuietWindow(val enabled: Boolean, val startMinute: Int, val endMinute: Int)

data class PrayerPlan(val name: String, val triggerAtMillis: Long)

object ScheduleRules {
    const val ALL_DAYS = 127
    val PRAYERS = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")

    fun dayBit(day: DayOfWeek): Int = 1 shl (day.value - 1)

    fun hasDay(mask: Int, day: DayOfWeek): Boolean = mask and dayBit(day) != 0

    fun formatMinutes(minutes: Int): String = "%02d:%02d".format(minutes / 60, minutes % 60)

    fun parseMinutes(text: String): Int? {
        val parts = text.trim().split(":")
        if (parts.size != 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val minute = parts[1].toIntOrNull() ?: return null
        if (hour !in 0..23 || minute !in 0..59) return null
        return hour * 60 + minute
    }

    fun isQuiet(minuteOfDay: Int, quiet: QuietWindow): Boolean {
        if (!quiet.enabled) return false
        if (quiet.startMinute == quiet.endMinute) return false
        return if (quiet.startMinute < quiet.endMinute) {
            minuteOfDay in quiet.startMinute until quiet.endMinute
        } else {
            minuteOfDay >= quiet.startMinute || minuteOfDay < quiet.endMinute
        }
    }

    fun workName(kind: String): String = "routine-$kind"

    fun nextWeekly(now: ZonedDateTime, minuteOfDay: Int, daysMask: Int, quiet: QuietWindow): ZonedDateTime? {
        if (daysMask == 0 || minuteOfDay !in 0 until 24 * 60) return null
        val earliest = now.plusMinutes(1)
        for (offset in 0..8) {
            val day = now.toLocalDate().plusDays(offset.toLong())
            if (!hasDay(daysMask, day.dayOfWeek)) continue
            val candidate = ZonedDateTime.of(day, LocalTime.of(minuteOfDay / 60, minuteOfDay % 60), now.zone)
            if (!candidate.isAfter(earliest)) continue
            if (isQuiet(minuteOfDay, quiet)) continue
            return candidate
        }
        return null
    }

    fun nextHydration(
        now: ZonedDateTime,
        startMinute: Int,
        endMinute: Int,
        intervalHours: Int,
        daysMask: Int,
        quiet: QuietWindow
    ): ZonedDateTime? {
        if (daysMask == 0 || startMinute >= endMinute) return null
        val step = intervalHours.coerceIn(1, 4)
        val earliest = now.plusMinutes(1)
        for (offset in 0..8) {
            val day = now.toLocalDate().plusDays(offset.toLong())
            if (!hasDay(daysMask, day.dayOfWeek)) continue
            var cursor = ZonedDateTime.of(day, LocalTime.of(startMinute / 60, startMinute % 60), now.zone)
            val end = ZonedDateTime.of(day, LocalTime.of(endMinute / 60, endMinute % 60), now.zone)
            while (!cursor.isAfter(end)) {
                val minute = cursor.hour * 60 + cursor.minute
                if (cursor.isAfter(earliest) && !isQuiet(minute, quiet)) return cursor
                cursor = cursor.plusHours(step.toLong())
            }
        }
        return null
    }

    fun prayerPlans(
        days: List<PrayerDayResult>,
        enabled: Set<String>,
        minutesBefore: Int,
        quiet: QuietWindow,
        respectQuiet: Boolean,
        nowMillis: Long,
        zone: ZoneId
    ): List<PrayerPlan> {
        val offset = minutesBefore.coerceIn(0, 15) * 60_000L
        return enabled.mapNotNull { name ->
            val trigger = days.asSequence()
                .filterIsInstance<PrayerDayResult.Ready>()
                .flatMap { it.times.asSequence() }
                .filter { it.name == name }
                .map { it.epochMillis - offset }
                .filter { it > nowMillis + 60_000L }
                .filter { millis ->
                    if (!respectQuiet) true
                    else {
                        val zoned = Instant.ofEpochMilli(millis).atZone(zone)
                        !isQuiet(zoned.hour * 60 + zoned.minute, quiet)
                    }
                }
                .minOrNull()
            trigger?.let { PrayerPlan(name, it) }
        }
    }

    fun nextPrayer(times: List<PrayerTime>, nowMillis: Long): PrayerTime? {
        return times.filter { it.name != "Sunrise" && it.epochMillis > nowMillis }.minByOrNull { it.epochMillis }
    }
}
