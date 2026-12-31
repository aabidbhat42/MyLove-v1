package com.example.myloveapp.cycle

import com.example.myloveapp.data.entity.DailyCheckIn
import com.example.myloveapp.data.entity.MoodEntry
import com.example.myloveapp.data.entity.PeriodEntry
import com.example.myloveapp.data.entity.SymptomEntry
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class CycleInsight(
    val title: String,
    val body: String,
    val evidence: String,
    val preliminary: Boolean
)

object CycleInsights {
    fun build(
        sorted: List<PeriodEntry>,
        intervals: List<CycleInterval>,
        symptoms: List<SymptomEntry>,
        moods: List<MoodEntry>,
        checkIns: List<DailyCheckIn>,
        today: LocalDate
    ): List<CycleInsight> {
        if (sorted.isEmpty()) return emptyList()
        val found = mutableListOf<CycleInsight>()
        premenstrualSymptoms(sorted, symptoms, found)
        lengthShift(intervals, found)
        durationShift(sorted, found)
        pain(sorted, checkIns, today, found)
        moodPattern(sorted, moods, found)
        return found.filter { it.evidence.isNotBlank() }
    }

    private fun premenstrualSymptoms(
        sorted: List<PeriodEntry>,
        symptoms: List<SymptomEntry>,
        found: MutableList<CycleInsight>
    ) {
        if (sorted.size < 2) return
        val windows = sorted.drop(1).map { period ->
            (1..5).map { period.startDate.minusDays(it.toLong()) }.toSet()
        }
        val names = symptoms.map { it.symptomType }.toSet()
        names.forEach { name ->
            val loggedDays = symptoms.filter { it.symptomType == name }.map { it.date }.toSet()
            val hits = windows.count { window -> window.any { it in loggedDays } }
            if (hits < 2) return@forEach
            val premenstrualDays = windows.flatten().toSet()
            val before = loggedDays.count { it in premenstrualDays }
            val elsewhere = loggedDays.count { it !in premenstrualDays }
            if (before < 3 || before <= elsewhere) return@forEach
            found += CycleInsight(
                title = "${CycleCatalog.label(name)} shows up before recorded periods",
                body = "$name was logged on $before of the five days before a recorded period start, across $hits cycles. This is a pattern in the saved logs. It does not mean the symptom is caused by the period, and it is not a diagnosis.",
                evidence = "$before premenstrual logs, $elsewhere logs on other saved days, $hits cycles.",
                preliminary = hits < 3
            )
        }
    }

    private fun lengthShift(intervals: List<CycleInterval>, found: MutableList<CycleInsight>) {
        val usable = intervals.filter { it.usedForEstimate }.map { it.days }
        if (usable.size < 6) return
        val recent = usable.takeLast(3)
        val earlier = usable.dropLast(3).takeLast(3)
        if (earlier.size < 3) return
        val recentMedian = median(recent)
        val earlierMedian = median(earlier)
        val diff = recentMedian - earlierMedian
        if (kotlin.math.abs(diff) < 3) return
        val direction = if (diff > 0) "longer" else "shorter"
        found += CycleInsight(
            title = "Recent cycles look $direction",
            body = "The median of the latest three usable cycles is $recentMedian days. The three before that had a median of $earlierMedian days. This compares saved dates only. It is not a diagnosis.",
            evidence = "Recent ${recent.joinToString(", ")}; earlier ${earlier.joinToString(", ")}.",
            preliminary = false
        )
    }

    private fun durationShift(sorted: List<PeriodEntry>, found: MutableList<CycleInsight>) {
        val lengths = sorted.mapNotNull { entry ->
            val end = entry.endDate ?: return@mapNotNull null
            if (entry.flowIntensity == "spotting" || entry.flowIntensity == "unknown") return@mapNotNull null
            (ChronoUnit.DAYS.between(entry.startDate, end).toInt() + 1).takeIf { it in 1..15 }
        }
        if (lengths.size < 4) return
        val recent = median(lengths.takeLast(2))
        val earlier = median(lengths.dropLast(2).takeLast(2))
        if (kotlin.math.abs(recent - earlier) < 2) return
        found += CycleInsight(
            title = "Period length has changed in the saved records",
            body = "The latest two completed periods have a median length of $recent days. The two before that had a median of $earlier days. Spotting-only records are not included in this comparison.",
            evidence = "Lengths ${lengths.joinToString(", ")}.",
            preliminary = lengths.size < 6
        )
    }

    private fun pain(
        sorted: List<PeriodEntry>,
        checkIns: List<DailyCheckIn>,
        today: LocalDate,
        found: MutableList<CycleInsight>
    ) {
        val painful = checkIns.filter { (it.pain ?: 0) >= 7 && sorted.any { period -> covers(period, it.date, today) } }
        if (painful.size < 3) return
        val cycles = sorted.count { period -> painful.any { covers(period, it.date, today) } }
        if (cycles < 2) return
        found += CycleInsight(
            title = "Higher pain scores were saved during periods",
            body = "Pain scores of 7 or higher were saved on ${painful.size} days inside recorded periods, across $cycles cycles. If pain is strong, getting worse, or interrupts daily life, NHS suggests speaking with a GP. This is not a diagnosis.",
            evidence = "Days: ${painful.map { it.date }.joinToString(", ")}.",
            preliminary = cycles < 3
        )
    }

    private fun moodPattern(sorted: List<PeriodEntry>, moods: List<MoodEntry>, found: MutableList<CycleInsight>) {
        if (sorted.size < 2 || moods.size < 3) return
        val windows = sorted.drop(1).map { (1..5).map { day -> it.startDate.minusDays(day.toLong()) }.toSet() }
        val hits = windows.count { window -> moods.any { it.date in window } }
        if (hits < 2) return
        found += CycleInsight(
            title = "Moods were logged in the days before periods",
            body = "A mood was saved in the five days before a period start in $hits recorded cycles. The logs do not show that the cycle caused the mood.",
            evidence = "${moods.size} mood rows saved in total.",
            preliminary = hits < 3
        )
    }

    private fun covers(entry: PeriodEntry, date: LocalDate, today: LocalDate): Boolean {
        if (date.isBefore(entry.startDate) || date.isAfter(today)) return false
        val end = entry.endDate ?: today
        return !date.isAfter(end)
    }

    private fun median(values: List<Int>): Int {
        val sorted = values.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 1) sorted[mid] else (sorted[mid - 1] + sorted[mid]) / 2
    }
}
