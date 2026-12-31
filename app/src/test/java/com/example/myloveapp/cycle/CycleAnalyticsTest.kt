package com.example.myloveapp.cycle

import com.example.myloveapp.data.entity.DailyCheckIn
import com.example.myloveapp.data.entity.SymptomEntry
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CycleAnalyticsTest {
    @Test
    fun emptyInputs_produceNoBars() {
        assertTrue(CycleAnalytics.lengthBars(emptyList()).isEmpty())
        assertTrue(CycleAnalytics.durationBars(emptyList()).isEmpty())
        assertTrue(CycleAnalytics.painBars(emptyList()).isEmpty())
        assertTrue(CycleAnalytics.symptomBars(emptyList()).isEmpty())
    }

    @Test
    fun reports_filterByYearOpenStatusAndSymptom() {
        val closed = report(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 5), "cramps")
        val open = report(LocalDate.of(2026, 3, 1), null, "headache")
        val all = listOf(closed, open)
        assertEquals(listOf(open), CycleAnalytics.reports(all, 2026, null, false))
        assertEquals(listOf(open), CycleAnalytics.reports(all, null, null, true))
        assertEquals(listOf(closed), CycleAnalytics.reports(all, null, "cramp", false))
        assertEquals(listOf(closed), CycleAnalytics.reports(all, null, "Abdominal", false))
        assertTrue(CycleAnalytics.reports(all, 2024, null, false).isEmpty())
    }

    @Test
    fun charts_useSavedValuesAndMarkExcludedLengths() {
        val intervals = listOf(
            CycleInterval(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 29), 28, true),
            CycleInterval(LocalDate.of(2026, 1, 29), LocalDate.of(2026, 6, 1), 123, false)
        )
        val lengths = CycleAnalytics.lengthBars(intervals)
        assertEquals(28, lengths[0].value)
        assertTrue(lengths[0].included)
        assertEquals(123, lengths[1].value)
        assertTrue(!lengths[1].included)

        val durations = CycleAnalytics.durationBars(
            listOf(report(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 5), "cramps", days = 5, flow = "unknown"))
        )
        assertEquals(5, durations.single().value)
        assertTrue(!durations.single().included)

        val pain = CycleAnalytics.painBars(
            listOf(
                DailyCheckIn(date = LocalDate.of(2026, 2, 2), pain = 8),
                DailyCheckIn(date = LocalDate.of(2026, 2, 1))
            )
        )
        assertEquals(listOf("2026-02-02"), pain.map { it.label })
        assertEquals(8, pain.single().value)

        val symptoms = CycleAnalytics.symptomBars(
            listOf(
                SymptomEntry(date = LocalDate.of(2026, 1, 1), symptomType = "cramps", severity = 4),
                SymptomEntry(date = LocalDate.of(2026, 1, 2), symptomType = "cramps", severity = 5),
                SymptomEntry(date = LocalDate.of(2026, 1, 2), symptomType = "acne", severity = 2)
            )
        )
        assertEquals("Abdominal cramps", symptoms.first().label)
        assertEquals(2, symptoms.first().value)
    }

    @Test
    fun energyMoodAndPhaseChartsStayEmptyWithoutSavedValues() {
        assertTrue(CycleAnalytics.energyBars(listOf(DailyCheckIn(LocalDate.of(2026, 1, 1)))).isEmpty())
        assertTrue(CycleAnalytics.moodBars(emptyList()).isEmpty())
        val symptom = SymptomEntry(date = LocalDate.of(2026, 1, 3), symptomType = "cramps", severity = 2)
        val period = com.example.myloveapp.data.entity.PeriodEntry(
            startDate = LocalDate.of(2026, 1, 1),
            endDate = LocalDate.of(2026, 1, 4)
        )
        val bars = CycleAnalytics.symptomPhaseBars(listOf(symptom), listOf(period), LocalDate.of(2026, 2, 1))
        assertEquals("During a recorded period", bars.single().label)
        assertEquals(1, bars.single().value)
        assertEquals(3, CycleAnalytics.energyBars(listOf(DailyCheckIn(date = LocalDate.of(2026, 1, 2), energy = "high"))).single().value)
    }

    private fun report(
        start: LocalDate,
        end: LocalDate?,
        symptom: String,
        days: Int? = end?.let { java.time.temporal.ChronoUnit.DAYS.between(start, it).toInt() + 1 },
        flow: String? = "medium"
    ): CycleReport {
        return CycleReport(
            start = start,
            end = end,
            nextStart = null,
            cycleLength = null,
            usedForEstimate = null,
            periodDays = days,
            flow = flow,
            topSymptoms = listOf(symptom to 1),
            moods = emptyList(),
            predictionErrorDays = null,
            notes = null
        )
    }
}
