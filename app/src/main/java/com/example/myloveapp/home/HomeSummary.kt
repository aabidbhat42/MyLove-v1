package com.example.myloveapp.home

import com.example.myloveapp.cycle.CyclePrediction
import com.example.myloveapp.data.entity.SleepEntry
import com.example.myloveapp.islam.PrayerDayResult
import com.example.myloveapp.islam.PrayerTime
import com.example.myloveapp.sleep.SleepRules
import java.time.LocalDateTime

data class UpcomingItem(val label: String, val atMillis: Long)

object HomeSummary {
    fun cycleLine(prediction: CyclePrediction): String {
        if (prediction.currentCycleDay == null && prediction.nextPeriodStart == null && !prediction.isOnPeriod) {
            return "No period logged yet."
        }
        val state = if (prediction.isOnPeriod) "On a period" else "Not on a period"
        val day = prediction.currentCycleDay?.let { " · day $it" }.orEmpty()
        val next = when {
            prediction.nextPeriodStart == null -> ""
            prediction.predictionEarliest != null && prediction.predictionLatest != null &&
                prediction.predictionEarliest != prediction.predictionLatest ->
                " · next expected ${prediction.nextPeriodStart} (${prediction.predictionEarliest}–${prediction.predictionLatest})"
            else -> " · next expected ${prediction.nextPeriodStart}"
        }
        return state + day + next
    }

    fun sleepLine(entries: List<SleepEntry>, now: LocalDateTime): String {
        val open = entries.firstOrNull { it.wakeTime == null }
        if (open != null) return "Sleep in progress since ${open.bedtime.format(SleepRules.clock)}."
        val average = SleepRules.averageMinutes(entries, now)
        val latest = entries.filter { it.wakeTime != null }.maxByOrNull { it.bedtime }
        val latestText = latest?.let { entry ->
            SleepRules.durationMinutes(entry.bedtime, entry.wakeTime)?.let { SleepRules.formatDuration(it) }
        }
        return when {
            latestText == null && average == null -> "No sleep logged yet."
            average == null -> "Last completed night: $latestText."
            latestText == null -> "Recent average: ${SleepRules.formatDuration(average)}."
            else -> "Last completed night: $latestText. Recent average: ${SleepRules.formatDuration(average)}."
        }
    }

    fun prayerCopy(today: PrayerDayResult, tomorrow: PrayerDayResult, nowMillis: Long): Pair<String, String> {
        if (today is PrayerDayResult.Unavailable) {
            return "Prayer times need a place" to "Open prayer times to use this phone or save coordinates."
        }
        val readyToday = today as? PrayerDayResult.Ready
        val next = readyToday?.let { nextClock(it.times, nowMillis) }
        if (next != null && readyToday != null) {
            return "Next · ${next.name}" to "${next.label} · ${readyToday.methodLabel}, ${readyToday.asrLabel}"
        }
        val readyTomorrow = tomorrow as? PrayerDayResult.Ready
        val tomorrowNext = readyTomorrow?.let { nextClock(it.times, Long.MIN_VALUE) }
        if (readyTomorrow != null && tomorrowNext != null) {
            return "Next · ${tomorrowNext.name}" to "${tomorrowNext.label} tomorrow · ${readyTomorrow.methodLabel}"
        }
        return "Prayer times" to "No later prayer time is available for this date."
    }

    fun prayerLine(today: PrayerDayResult, tomorrow: PrayerDayResult, nowMillis: Long): String {
        if (today is PrayerDayResult.Unavailable) return today.message
        val readyToday = today as? PrayerDayResult.Ready
        val next = readyToday?.let { HomeSummary.nextClock(it.times, nowMillis) }
        if (next != null && readyToday != null) {
            return "Next is ${next.name} at ${next.label}. ${readyToday.methodLabel}, ${readyToday.asrLabel}. Calculated estimate, not a mosque timetable."
        }
        val readyTomorrow = tomorrow as? PrayerDayResult.Ready ?: return "No later prayer time is available for this date."
        val tomorrowNext = nextClock(readyTomorrow.times, Long.MIN_VALUE)
            ?: return "No later prayer time is available for this date."
        return "Next is ${tomorrowNext.name} at ${tomorrowNext.label} tomorrow. ${readyTomorrow.methodLabel}, ${readyTomorrow.asrLabel}."
    }

    fun nextClock(times: List<PrayerTime>, nowMillis: Long): PrayerTime? {
        return times.filter { it.name != "Sunrise" && it.epochMillis > nowMillis }.minByOrNull { it.epochMillis }
    }

    fun soonest(items: List<UpcomingItem>, nowMillis: Long): String? {
        return items.filter { it.atMillis > nowMillis }.minByOrNull { it.atMillis }?.label
    }
}
