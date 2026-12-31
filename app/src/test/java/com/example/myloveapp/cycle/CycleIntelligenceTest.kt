package com.example.myloveapp.cycle

import com.example.myloveapp.data.entity.CycleProfile
import com.example.myloveapp.data.entity.DailyCheckIn
import com.example.myloveapp.data.entity.PeriodEntry
import com.example.myloveapp.data.entity.SymptomEntry
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CycleIntelligenceTest {
    @Test
    fun noHistory_doesNotInventADate() {
        val result = CycleIntelligence.assess(emptyList(), LocalDate.of(2026, 6, 1), statedCycleLength = 28)
        assertNull(result.prediction.nextPeriodStart)
        assertNull(result.prediction.averageCycleLength)
        assertNull(result.prediction.fertileWindowStart)
        assertTrue(result.historyLabel.contains("No period"))
        assertTrue(result.insights.isEmpty())
    }

    @Test
    fun onePeriod_hasADayAndNoAverage() {
        val result = CycleIntelligence.assess(
            listOf(PeriodEntry(startDate = LocalDate.of(2024, 2, 27))),
            LocalDate.of(2024, 3, 1)
        )
        assertEquals(4, result.prediction.currentCycleDay)
        assertTrue(result.prediction.isOnPeriod)
        assertNull(result.prediction.nextPeriodStart)
        assertNull(result.prediction.medianCycleLength)
    }

    @Test
    fun statedLength_isUsedOnlyWhenNoCompletedCycleExists() {
        val result = CycleIntelligence.assess(
            listOf(PeriodEntry(startDate = LocalDate.of(2026, 1, 1), endDate = LocalDate.of(2026, 1, 5))),
            LocalDate.of(2026, 1, 20),
            statedCycleLength = 30
        )
        assertEquals(LocalDate.of(2026, 1, 31), result.prediction.nextPeriodStart)
        assertNull(result.prediction.averageCycleLength)
        assertEquals("Entered by you", result.prediction.confidenceLabel)
        assertNull(result.prediction.fertileWindowStart)
    }

    @Test
    fun statedLengthOutsideRange_isIgnored() {
        val result = CycleIntelligence.assess(
            listOf(PeriodEntry(startDate = LocalDate.of(2026, 1, 1))),
            LocalDate.of(2026, 1, 2),
            statedCycleLength = 90
        )
        assertNull(result.prediction.nextPeriodStart)
        assertTrue(result.statedLengthIgnored)
    }

    @Test
    fun twoCompletedCycles_useTheMedianAndALimitedRange() {
        val entries = listOf(
            period(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 5)),
            period(LocalDate.of(2025, 1, 29), LocalDate.of(2025, 2, 2)),
            period(LocalDate.of(2025, 2, 28), LocalDate.of(2025, 3, 4))
        )
        val result = CycleIntelligence.assess(entries, LocalDate.of(2025, 3, 10))
        assertEquals(29, result.prediction.medianCycleLength)
        assertEquals(LocalDate.of(2025, 3, 29), result.prediction.nextPeriodStart)
        assertEquals(LocalDate.of(2025, 3, 27), result.prediction.predictionEarliest)
        assertEquals(LocalDate.of(2025, 3, 31), result.prediction.predictionLatest)
        assertEquals("Limited", result.prediction.confidenceLabel)
        assertNull(result.prediction.fertileWindowStart)
    }

    @Test
    fun sixCycles_useOnlyTheLatestSixForTheMedian() {
        val starts = listOf(
            LocalDate.of(2024, 1, 1),
            LocalDate.of(2024, 1, 31),
            LocalDate.of(2024, 3, 1),
            LocalDate.of(2024, 3, 29),
            LocalDate.of(2024, 4, 26),
            LocalDate.of(2024, 5, 24),
            LocalDate.of(2024, 6, 21),
            LocalDate.of(2024, 7, 19)
        )
        val entries = starts.map { period(it, it.plusDays(4)) }
        val result = CycleIntelligence.assess(entries, LocalDate.of(2024, 7, 25))
        assertEquals(7, result.intervals.size)
        assertEquals(28, result.prediction.medianCycleLength)
        assertEquals(starts.size, result.reports.size)
    }

    @Test
    fun outlierStaysInHistoryAndIsNotUsed() {
        val entries = listOf(
            period(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 4)),
            period(LocalDate.of(2025, 1, 10), LocalDate.of(2025, 1, 13)),
            period(LocalDate.of(2025, 4, 10), LocalDate.of(2025, 4, 14))
        )
        val result = CycleIntelligence.assess(entries, LocalDate.of(2025, 4, 20))
        assertEquals(2, result.intervals.size)
        assertFalse(result.intervals[0].usedForEstimate)
        assertFalse(result.intervals[1].usedForEstimate)
        assertNull(result.prediction.medianCycleLength)
        assertTrue(result.notices.any { it.contains("60 days") })
    }

    @Test
    fun irregularHistory_suppressesANarrowFertileWindow() {
        val starts = listOf(
            LocalDate.of(2025, 1, 1),
            LocalDate.of(2025, 1, 25),
            LocalDate.of(2025, 3, 10),
            LocalDate.of(2025, 4, 5)
        )
        val result = CycleIntelligence.assess(starts.map { period(it, it.plusDays(4)) }, LocalDate.of(2025, 4, 12))
        assertTrue((result.prediction.variabilityDays ?: 0) > 9)
        assertNull(result.prediction.ovulationEstimate)
        assertNull(result.prediction.fertileWindowStart)
        assertTrue(result.fertileNote.contains("not contraception"))
    }

    @Test
    fun stableHistory_labelsFertileWindowAsAnEstimate() {
        var day = LocalDate.of(2025, 1, 1)
        val entries = (0 until 4).map {
            val start = day
            day = day.plusDays(28)
            period(start, start.plusDays(4))
        }
        val result = CycleIntelligence.assess(entries, entries.last().startDate.plusDays(20))
        assertEquals(28, result.prediction.medianCycleLength)
        val ovulation = result.prediction.nextPeriodStart!!.minusDays(14)
        assertEquals(ovulation, result.prediction.ovulationEstimate)
        assertEquals(ovulation.minusDays(5), result.prediction.fertileWindowStart)
        assertEquals(ovulation, result.prediction.fertileWindowEnd)
        assertTrue(result.fertileNote.contains("Wilcox"))
        assertTrue(result.fertileNote.contains("not contraception"))
        assertEquals("Luteal phase", result.prediction.phaseLabel)
    }

    @Test
    fun leapYearAndMonthBoundary() {
        val result = CycleEngine.predict(
            listOf(
                period(LocalDate.of(2024, 1, 31), LocalDate.of(2024, 2, 4)),
                period(LocalDate.of(2024, 2, 29), LocalDate.of(2024, 3, 4))
            ),
            LocalDate.of(2024, 3, 10)
        )
        assertEquals(29, result.averageCycleLength)
        assertEquals(LocalDate.of(2024, 3, 29), result.nextPeriodStart)
    }

    @Test
    fun unknownEnd_isNotTreatedAsABleedingLength() {
        val result = CycleEngine.predict(
            listOf(
                PeriodEntry(startDate = LocalDate.of(2025, 1, 1), endDate = LocalDate.of(2025, 1, 1), flowIntensity = "unknown"),
                period(LocalDate.of(2025, 1, 29), LocalDate.of(2025, 2, 2))
            ),
            LocalDate.of(2025, 2, 10)
        )
        assertEquals(5, result.averagePeriodLength)
        assertEquals(28, result.averageCycleLength)
    }

    @Test
    fun symptomInsight_requiresRepeatedPremenstrualLogs() {
        val periods = listOf(
            period(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 4)),
            period(LocalDate.of(2025, 1, 29), LocalDate.of(2025, 2, 2)),
            period(LocalDate.of(2025, 2, 26), LocalDate.of(2025, 3, 2))
        )
        val symptoms = listOf(
            SymptomEntry(date = LocalDate.of(2025, 1, 27), symptomType = "headache", severity = 4),
            SymptomEntry(date = LocalDate.of(2025, 1, 28), symptomType = "headache", severity = 4),
            SymptomEntry(date = LocalDate.of(2025, 2, 24), symptomType = "headache", severity = 5),
            SymptomEntry(date = LocalDate.of(2025, 2, 25), symptomType = "headache", severity = 3)
        )
        val result = CycleIntelligence.assess(periods, LocalDate.of(2025, 3, 10), symptoms = symptoms)
        assertTrue(result.insights.any { it.title.contains("Headache") && it.body.contains("not a diagnosis") })
        val empty = CycleIntelligence.assess(periods, LocalDate.of(2025, 3, 10))
        assertTrue(empty.insights.none { it.title.contains("headache") })
    }

    @Test
    fun report_comparesAnEarlierEstimateWithTheActualStart() {
        val entries = listOf(
            period(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 5)),
            period(LocalDate.of(2025, 1, 29), LocalDate.of(2025, 2, 2)),
            period(LocalDate.of(2025, 2, 26), LocalDate.of(2025, 3, 2))
        )
        val reports = CycleIntelligence.assess(entries, LocalDate.of(2025, 3, 10)).reports
        assertNull(reports[0].predictionErrorDays)
        assertEquals(0, reports[2].predictionErrorDays)
    }

    @Test
    fun reminders_areGenericAndCanBeTurnedOff() {
        val assessment = CycleIntelligence.assess(
            listOf(period(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 5))),
            LocalDate.of(2026, 1, 28),
            28
        )
        val enabled = CycleReminderPlanner.plans(
            LocalDate.of(2026, 1, 28),
            assessment,
            CycleProfile(remindersEnabled = true, wantPredictions = true),
            loggedToday = true
        )
        assertTrue(enabled.any { it.kind == "period" })
        val off = CycleReminderPlanner.plans(
            LocalDate.of(2026, 1, 28),
            assessment,
            CycleProfile(remindersEnabled = false),
            loggedToday = false
        )
        assertTrue(off.isEmpty())
    }

    @Test
    fun export_containsSavedDatesAndNotADiagnosis() {
        val entries = listOf(period(LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 4)))
        val assessment = CycleIntelligence.assess(entries, LocalDate.of(2026, 5, 6))
        val text = CycleExport.text(entries, emptyList(), emptyList(), emptyList(), CycleProfile(pcosReported = true), assessment)
        assertTrue(text.contains("2026-05-01"))
        assertTrue(text.contains("not a diagnosis"))
        assertFalse(text.contains("You have PCOS"))
    }

    private fun period(start: LocalDate, end: LocalDate) = PeriodEntry(startDate = start, endDate = end)
}
