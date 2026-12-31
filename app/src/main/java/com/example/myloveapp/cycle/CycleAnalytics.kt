package com.example.myloveapp.cycle

import com.example.myloveapp.data.entity.DailyCheckIn
import com.example.myloveapp.data.entity.SymptomEntry

data class ChartBar(
    val label: String,
    val value: Int,
    val included: Boolean = true
)

/**
 * Filters and chart series built only from saved rows.
 * An empty result stays empty. Nothing here fills in a sample cycle.
 */
object CycleAnalytics {
    fun reports(
        reports: List<CycleReport>,
        year: Int?,
        symptomQuery: String?,
        openOnly: Boolean
    ): List<CycleReport> {
        val needle = symptomQuery?.trim()?.lowercase().orEmpty()
        return reports.filter { report ->
            val yearMatches = year == null || report.start.year == year
            val statusMatches = !openOnly || report.end == null
            val symptomMatches = needle.isEmpty() || report.topSymptoms.any { (key, _) ->
                key.lowercase().contains(needle) || CycleCatalog.label(key).lowercase().contains(needle)
            }
            yearMatches && statusMatches && symptomMatches
        }
    }

    fun lengthBars(intervals: List<CycleInterval>): List<ChartBar> {
        return intervals.map { interval ->
            ChartBar(
                label = interval.toStart.toString(),
                value = interval.days,
                included = interval.usedForEstimate
            )
        }
    }

    fun durationBars(reports: List<CycleReport>): List<ChartBar> {
        return reports.mapNotNull { report ->
            val days = report.periodDays ?: return@mapNotNull null
            ChartBar(
                label = report.start.toString(),
                value = days,
                included = report.flow != "spotting" && report.flow != "unknown"
            )
        }
    }

    fun painBars(checkIns: List<DailyCheckIn>): List<ChartBar> {
        return checkIns.mapNotNull { day ->
            val pain = day.pain ?: return@mapNotNull null
            ChartBar(label = day.date.toString(), value = pain)
        }.sortedBy { it.label }
    }

    fun symptomBars(symptoms: List<SymptomEntry>, limit: Int = 6): List<ChartBar> {
        if (limit <= 0) return emptyList()
        return symptoms.groupingBy { it.symptomType }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(limit)
            .map { ChartBar(CycleCatalog.label(it.key), it.value) }
    }

    fun energyBars(checkIns: List<DailyCheckIn>): List<ChartBar> {
        return checkIns.mapNotNull { day ->
            val value = when (day.energy) {
                "low" -> 1
                "normal" -> 2
                "high" -> 3
                else -> null
            } ?: return@mapNotNull null
            ChartBar(label = day.date.toString(), value = value)
        }.sortedBy { it.label }
    }

    fun moodBars(moods: List<com.example.myloveapp.data.entity.MoodEntry>): List<ChartBar> {
        return moods.mapNotNull { mood ->
            val intensity = mood.intensity ?: return@mapNotNull null
            ChartBar(label = mood.date.toString(), value = intensity)
        }.sortedBy { it.label }
    }

    fun variabilityBars(intervals: List<CycleInterval>): List<ChartBar> {
        val usable = intervals.filter { it.usedForEstimate }
        if (usable.size < 2) return emptyList()
        val sorted = usable.map { it.days }.sorted()
        val mid = sorted.size / 2
        val median = if (sorted.size % 2 == 1) sorted[mid] else (sorted[mid - 1] + sorted[mid]) / 2
        return usable.map { interval ->
            ChartBar(label = interval.toStart.toString(), value = kotlin.math.abs(interval.days - median))
        }
    }

    fun symptomPhaseBars(
        symptoms: List<SymptomEntry>,
        periods: List<com.example.myloveapp.data.entity.PeriodEntry>,
        today: java.time.LocalDate = java.time.LocalDate.now()
    ): List<ChartBar> {
        if (symptoms.isEmpty()) return emptyList()
        var during = 0
        var before = 0
        var other = 0
        symptoms.forEach { symptom ->
            val inPeriod = CycleCalendar.isInPeriod(symptom.date, periods, today)
            val aheadOfStart = periods.any { period ->
                val days = java.time.temporal.ChronoUnit.DAYS.between(symptom.date, period.startDate)
                days in 1..5
            }
            when {
                inPeriod -> during += 1
                aheadOfStart -> before += 1
                else -> other += 1
            }
        }
        return listOf(
            ChartBar("During a recorded period", during),
            ChartBar("Within 5 days before a recorded start", before),
            ChartBar("Other logged days", other)
        ).filter { it.value > 0 }
    }
}
