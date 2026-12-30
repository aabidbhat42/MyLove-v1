package com.example.myloveapp.sleep

import com.example.myloveapp.data.entity.SleepEntry
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object SleepRules {
    val clock: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    fun durationMinutes(bedtime: LocalDateTime, wake: LocalDateTime?): Long? {
        if (wake == null) return null
        val minutes = Duration.between(bedtime, wake).toMinutes()
        if (minutes <= 0) return null
        return minutes
    }

    fun formatDuration(minutes: Long): String {
        val hours = minutes / 60
        val rest = minutes % 60
        return "${hours}h ${rest}m"
    }

    fun problem(bedtime: LocalDateTime, wake: LocalDateTime?, now: LocalDateTime): String? {
        if (bedtime.isAfter(now)) return "Bedtime cannot be in the future."
        if (wake != null && wake.isAfter(now)) return "Wake time cannot be in the future."
        if (wake != null && !wake.isAfter(bedtime)) return "Wake time must be after bedtime."
        val minutes = wake?.let { durationMinutes(bedtime, it) }
        if (wake != null && minutes == null) return "Wake time must be after bedtime."
        if (minutes != null && minutes > 24 * 60) return "This entry is longer than 24 hours. Check the times."
        return null
    }

    fun overlaps(
        existing: List<SleepEntry>,
        bedtime: LocalDateTime,
        wake: LocalDateTime?,
        now: LocalDateTime,
        ignoreId: Long = 0
    ): Boolean {
        if (wake == null && existing.any { it.id != ignoreId && it.wakeTime == null }) return true
        val end = wake ?: now
        return existing.any { other ->
            if (other.id == ignoreId) return@any false
            val otherEnd = other.wakeTime ?: now
            bedtime < otherEnd && other.bedtime < end
        }
    }

    fun completedInLastWeek(entries: List<SleepEntry>, now: LocalDateTime): List<SleepEntry> {
        val from = now.minusDays(7)
        return entries.filter { entry ->
            val wake = entry.wakeTime ?: return@filter false
            !wake.isBefore(from) && !wake.isAfter(now) && durationMinutes(entry.bedtime, wake) != null
        }
    }

    fun averageMinutes(entries: List<SleepEntry>, now: LocalDateTime): Long? {
        val minutes = completedInLastWeek(entries, now).mapNotNull { durationMinutes(it.bedtime, it.wakeTime) }
        if (minutes.isEmpty()) return null
        return minutes.sum() / minutes.size
    }

    fun averageQuality(entries: List<SleepEntry>, now: LocalDateTime): Double? {
        val scores = completedInLastWeek(entries, now).mapNotNull { it.quality?.takeIf { score -> score in 1..5 } }
        if (scores.isEmpty()) return null
        return scores.sum().toDouble() / scores.size
    }
}
