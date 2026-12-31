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
}
