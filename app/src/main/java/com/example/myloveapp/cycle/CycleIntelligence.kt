package com.example.myloveapp.cycle

import com.example.myloveapp.data.entity.DailyCheckIn
import com.example.myloveapp.data.entity.MoodEntry
import com.example.myloveapp.data.entity.PeriodEntry
import com.example.myloveapp.data.entity.SymptomEntry
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Deterministic cycle calculations.
 *
 * Cycle length is the number of days from one period start to the next period start.
 * Period duration is the inclusive number of days from a saved start to a saved end.
 * A gap shorter than 15 days or longer than 60 days stays in history and is not used
 * for the median. A single 90-day gap is often a missed record rather than one cycle.
 * The median uses the most recent six usable gaps. Nothing here is a diagnosis,
 * a hormone measurement, or contraception.
 */
object CycleIntelligence {
    const val MIN_USABLE_DAYS = 15
    const val MAX_USABLE_DAYS = 60
    private const val LUTEAL_ASSUMPTION_DAYS = 14
    private const val FERTILE_DAYS_BEFORE_OVULATION = 5

    fun assess(
        entries: List<PeriodEntry>,
        today: LocalDate = LocalDate.now(),
        statedCycleLength: Int? = null,
        symptoms: List<SymptomEntry> = emptyList(),
        moods: List<MoodEntry> = emptyList(),
        checkIns: List<DailyCheckIn> = emptyList()
    ): CycleAssessment {
        if (entries.isEmpty()) {
            val statedOnly = usableStated(statedCycleLength)
            return CycleAssessment(
                prediction = CyclePrediction(null, null, null, null, false, null, null),
                intervals = emptyList(),
                historyLabel = "No period records yet.",
                phaseExplanation = "A cycle phase is not estimated without a recorded period.",
                fertileNote = "A fertile window is not shown. There is no recorded cycle to base it on, and a calendar estimate would not be contraception.",
                reports = emptyList(),
                insights = emptyList(),
                notices = emptyList(),
                statedLengthIgnored = statedCycleLength != null && statedOnly == null
            )
        }

        val sorted = entries.sortedBy { it.startDate }
        val intervals = intervals(sorted)
        val usable = intervals.filter { it.usedForEstimate }
        val recent = usable.takeLast(6)
        val last = sorted.last()
        val onPeriod = !today.isBefore(last.startDate) && (last.endDate == null || !today.isAfter(last.endDate))
        val dayCount = ChronoUnit.DAYS.between(last.startDate, today).toInt() + 1
        val currentDay = if (dayCount > 0) dayCount else null
        val periodLengths = periodLengths(sorted)
        val meanPeriod = if (periodLengths.isNotEmpty()) periodLengths.average().toInt() else null

        val stated = if (recent.isEmpty()) usableStated(statedCycleLength) else null
        val median = if (recent.isNotEmpty()) medianInt(recent.map { it.days }) else null
        val mean = if (recent.isNotEmpty()) recent.map { it.days }.average().toInt() else null
        val shortest = recent.minOfOrNull { it.days }
        val longest = recent.maxOfOrNull { it.days }
        val variability = if (shortest != null && longest != null) longest - shortest else null
        val mad = median?.let { center -> medianInt(recent.map { abs(it.days - center) }) }
        val variable = recent.size >= 3 && (variability ?: 0) > 9
        val centerLength = median ?: stated
        val next = centerLength?.let { last.startDate.plusDays(it.toLong()) }
        val spread = when {
            next == null -> null
            recent.size == 1 -> 2
            recent.size == 2 -> maxOf(2, (variability ?: 0) / 2)
            recent.size >= 3 && variable -> maxOf(mad ?: 1, ((variability ?: 0) + 1) / 2)
            recent.size >= 3 -> maxOf(1, mad ?: 1)
            else -> 3
        }
        val earliest = if (next != null && spread != null) next.minusDays(spread.toLong()) else null
        val latest = if (next != null && spread != null) next.plusDays(spread.toLong()) else null
        val late = next != null && next.isBefore(today)
        val daysUntil = if (next != null && !next.isBefore(today)) ChronoUnit.DAYS.between(today, next).toInt() else null

        val showFertile = recent.size >= 3 && !variable && next != null
        val ovulation = if (showFertile) next.minusDays(LUTEAL_ASSUMPTION_DAYS.toLong()) else null
        val fertileStart = ovulation?.minusDays(FERTILE_DAYS_BEFORE_OVULATION.toLong())
        val fertileEnd = ovulation
        val phase = phase(onPeriod, today, fertileStart, fertileEnd, next)
        val history = historyLabel(sorted.size, recent.size, variable, stated != null)
        val basis = when {
            median != null && variable -> "The center is the median of the last ${recent.size} usable cycles. Those lengths vary by $variability days, so the range is wide on purpose."
            median != null && recent.size == 1 -> "The center repeats the only completed cycle ($median days). One cycle cannot show your usual variation."
            median != null -> "The center is the median of the last ${recent.size} usable cycles ($median days)."
            stated != null -> "This uses the cycle length you entered ($stated days), not a length calculated from recorded cycles."
            else -> "A next period is not estimated yet. A second period start is needed before a cycle length exists."
        }
        val confidence = when {
            recent.size >= 6 && !variable -> "More stable"
            recent.size >= 3 && !variable -> "Moderate"
            recent.size == 2 -> "Limited"
            recent.size == 1 -> "Very limited"
            stated != null -> "Entered by you"
            else -> "Not estimated"
        }
        val fertileNote = if (showFertile) {
            "Estimated only. It assumes a 14-day luteal phase and the six-day fertile window ending on ovulation described by Wilcox et al., 1995. It does not confirm ovulation and it is not contraception."
        } else {
            "A narrow fertile window is not shown. There are not enough similar completed cycles for one, or the recent cycles vary by more than 9 days. A calendar estimate is not contraception."
        }
        val prediction = CyclePrediction(
            nextPeriodStart = next,
            averageCycleLength = mean,
            averagePeriodLength = meanPeriod,
            currentCycleDay = currentDay,
            isOnPeriod = onPeriod,
            fertileWindowStart = fertileStart,
            fertileWindowEnd = fertileEnd,
            predictionEarliest = earliest,
            predictionLatest = latest,
            medianCycleLength = median,
            shortestCycle = usable.minOfOrNull { it.days },
            longestCycle = usable.maxOfOrNull { it.days },
            variabilityDays = variability,
            confidenceLabel = confidence,
            basis = basis,
            phaseLabel = phase?.title,
            ovulationEstimate = ovulation,
            fertileNote = fertileNote,
            historyLabel = history,
            estimateIsLate = late
        )
        val positiveTests = checkIns.filter { it.ovulationTest == "positive" }.map { it.date }
        return CycleAssessment(
            prediction = prediction,
            intervals = intervals,
            historyLabel = history,
            phaseExplanation = phaseExplanation(phase, showFertile),
            fertileNote = fertileNote,
            daysUntilNext = daysUntil,
            reports = reports(sorted, intervals, symptoms, moods, checkIns),
            insights = CycleInsights.build(sorted, intervals, symptoms, moods, checkIns, today),
            notices = notices(sorted, intervals, checkIns),
            positiveOvulationTests = positiveTests,
            statedLengthIgnored = statedCycleLength != null && stated == null && median == null
        )
    }

    fun intervals(sorted: List<PeriodEntry>): List<CycleInterval> {
        if (sorted.size < 2) return emptyList()
        return (1 until sorted.size).map { index ->
            val days = ChronoUnit.DAYS.between(sorted[index - 1].startDate, sorted[index].startDate).toInt()
            CycleInterval(
                fromStart = sorted[index - 1].startDate,
                toStart = sorted[index].startDate,
                days = days,
                usedForEstimate = days in MIN_USABLE_DAYS..MAX_USABLE_DAYS
            )
        }
    }

    private fun periodLengths(sorted: List<PeriodEntry>): List<Int> {
        return sorted.mapNotNull { entry ->
            if (entry.flowIntensity == "spotting" || entry.flowIntensity == "unknown") return@mapNotNull null
            val end = entry.endDate ?: return@mapNotNull null
            val days = ChronoUnit.DAYS.between(entry.startDate, end).toInt() + 1
            days.takeIf { it in 1..15 }
        }
    }

    private fun usableStated(value: Int?): Int? = value?.takeIf { it in MIN_USABLE_DAYS..MAX_USABLE_DAYS }

    private fun phase(
        onPeriod: Boolean,
        today: LocalDate,
        fertileStart: LocalDate?,
        fertileEnd: LocalDate?,
        next: LocalDate?
    ): CyclePhase? {
        if (onPeriod) return CyclePhase.MENSTRUAL
        if (fertileStart == null || fertileEnd == null || next == null) return null
        return when {
            today.isBefore(fertileStart) -> CyclePhase.FOLLICULAR
            !today.isAfter(fertileEnd) -> CyclePhase.OVULATORY
            today.isBefore(next) -> CyclePhase.LUTEAL
            else -> null
        }
    }

    private fun historyLabel(periods: Int, usableRecent: Int, variable: Boolean, stated: Boolean): String {
        return when {
            periods == 0 -> "No period records yet."
            usableRecent == 0 && stated -> "No completed cycle is usable yet. The date below repeats the length you entered."
            usableRecent == 0 -> "One period is recorded, or the saved gaps fall outside 15 to 60 days. A personal cycle length is not calculated."
            usableRecent == 1 -> "One completed cycle. The next-period range is only a starting estimate."
            usableRecent == 2 -> "Two completed cycles. The range can still move when another period is saved."
            variable -> "Recent usable cycles vary by more than 9 days. A single date would look more certain than the records are."
            usableRecent >= 6 -> "The estimate uses the median of the latest six usable cycles. Older cycles stay in history."
            else -> "The estimate uses the median of $usableRecent recent usable cycles."
        }
    }

    private fun phaseExplanation(phase: CyclePhase?, fertileShown: Boolean): String {
        if (!fertileShown || phase == null) {
            return "A cycle phase is not estimated. Bleeding you recorded is shown as a period. The other phase names need a fertile-window estimate, and that estimate is withheld until several similar cycles exist. Phases here are calendar labels, not hormone levels."
        }
        return "These phase names are calendar labels from your saved bleeding and the estimated window. They are not hormone measurements, and symptoms are not inevitable in any phase. ${phase.detail}"
    }

    private fun notices(sorted: List<PeriodEntry>, intervals: List<CycleInterval>, checkIns: List<DailyCheckIn>): List<String> {
        val notes = mutableListOf<String>()
        val longBleed = sorted.any { entry ->
            val end = entry.endDate ?: return@any false
            ChronoUnit.DAYS.between(entry.startDate, end).toInt() + 1 > 8
        }
        if (longBleed) {
            notes += "A saved period lasted more than 8 days. FIGO's 2018 description treats bleeding of 8 days or less as the usual duration. That is not a diagnosis. NHS suggests speaking with a GP if heavy bleeding or severe pain affects daily life."
        }
        val odd = intervals.filter { it.usedForEstimate && (it.days < 24 || it.days > 38) }
        if (odd.isNotEmpty()) {
            notes += "Some saved cycles are shorter than 24 days or longer than 38 days. FIGO describes 24 to 38 days as typical frequency. Cycles outside that range are still kept and, when they fall between 15 and 60 days, still affect the median. This is not a diagnosis."
        }
        if (intervals.any { !it.usedForEstimate && it.days > MAX_USABLE_DAYS }) {
            notes += "A gap longer than 60 days is saved but not treated as one cycle length. A missed period can have many causes, including pregnancy. This app cannot tell those apart."
        }
        val spottingOutside = checkIns.any { check ->
            check.flow == "spotting" && sorted.none { covers(it, check.date) }
        }
        if (spottingOutside) {
            notes += "Spotting was saved on a day that is not inside a recorded period. NHS says bleeding between periods needs to be checked by a doctor. This note is information, not a diagnosis."
        }
        return notes
    }

    private fun covers(entry: PeriodEntry, date: LocalDate): Boolean {
        if (date.isBefore(entry.startDate)) return false
        val end = entry.endDate ?: return true
        return !date.isAfter(end)
    }

    fun reports(
        sorted: List<PeriodEntry>,
        intervals: List<CycleInterval>,
        symptoms: List<SymptomEntry>,
        moods: List<MoodEntry>,
        checkIns: List<DailyCheckIn>
    ): List<CycleReport> {
        if (sorted.isEmpty()) return emptyList()
        return sorted.mapIndexed { index, entry ->
            val nextStart = sorted.getOrNull(index + 1)?.startDate
            val interval = intervals.getOrNull(index)
            val windowEnd = nextStart?.minusDays(1) ?: (entry.endDate ?: entry.startDate)
            val inWindow: (LocalDate) -> Boolean = { date -> !date.isBefore(entry.startDate) && !date.isAfter(windowEnd) }
            val prior = if (index >= 1) sorted.take(index) else emptyList()
            val predicted = if (prior.size >= 2) predictedNext(prior) else null
            val error = if (predicted != null) abs(ChronoUnit.DAYS.between(predicted, entry.startDate).toInt()) else null
            val days = entry.endDate?.let { ChronoUnit.DAYS.between(entry.startDate, it).toInt() + 1 }
            val symptomCounts = symptoms.filter { inWindow(it.date) }
                .groupingBy { it.symptomType }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .take(5)
                .map { it.key to it.value }
            CycleReport(
                start = entry.startDate,
                end = entry.endDate,
                nextStart = nextStart,
                cycleLength = interval?.days,
                usedForEstimate = interval?.usedForEstimate,
                periodDays = days,
                flow = entry.flowIntensity,
                topSymptoms = symptomCounts,
                moods = moods.filter { inWindow(it.date) }.map { it.moods }.distinct(),
                predictionErrorDays = error,
                notes = entry.notes
            )
        }
    }

    fun predictedNext(sorted: List<PeriodEntry>): LocalDate? {
        val usable = intervals(sorted).filter { it.usedForEstimate }.takeLast(6)
        val median = if (usable.isNotEmpty()) medianInt(usable.map { it.days }) else return null
        return sorted.last().startDate.plusDays(median.toLong())
    }

    private fun medianInt(values: List<Int>): Int {
        val sorted = values.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 1) sorted[mid] else ((sorted[mid - 1] + sorted[mid]) / 2.0).roundToInt()
    }
}

enum class CyclePhase(val title: String, val detail: String) {
    MENSTRUAL(
        "Menstrual phase",
        "You are inside a recorded period. This label only means bleeding was saved for today."
    ),
    FOLLICULAR(
        "Follicular phase",
        "Today is after recorded bleeding and before the estimated fertile window."
    ),
    OVULATORY(
        "Ovulatory window",
        "Today falls in the estimated fertile window. This does not confirm ovulation."
    ),
    LUTEAL(
        "Luteal phase",
        "Today is after the estimated fertile window and before the next estimated period."
    )
}

data class CycleInterval(
    val fromStart: LocalDate,
    val toStart: LocalDate,
    val days: Int,
    val usedForEstimate: Boolean
)

data class CycleReport(
    val start: LocalDate,
    val end: LocalDate?,
    val nextStart: LocalDate?,
    val cycleLength: Int?,
    val usedForEstimate: Boolean?,
    val periodDays: Int?,
    val flow: String?,
    val topSymptoms: List<Pair<String, Int>>,
    val moods: List<String>,
    val predictionErrorDays: Int?,
    val notes: String?
)

data class CycleAssessment(
    val prediction: CyclePrediction,
    val intervals: List<CycleInterval>,
    val historyLabel: String,
    val phaseExplanation: String,
    val fertileNote: String,
    val daysUntilNext: Int? = null,
    val reports: List<CycleReport> = emptyList(),
    val insights: List<CycleInsight> = emptyList(),
    val notices: List<String> = emptyList(),
    val positiveOvulationTests: List<LocalDate> = emptyList(),
    val statedLengthIgnored: Boolean = false
)
