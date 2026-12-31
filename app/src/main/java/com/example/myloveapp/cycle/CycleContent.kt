package com.example.myloveapp.cycle

import com.example.myloveapp.data.entity.CycleProfile
import com.example.myloveapp.data.entity.DailyCheckIn
import com.example.myloveapp.data.entity.MoodEntry
import com.example.myloveapp.data.entity.PeriodEntry
import com.example.myloveapp.data.entity.SymptomEntry
import java.time.LocalDate

enum class SymptomGroup(val title: String) {
    PAIN("Pain"),
    PHYSICAL("Physical"),
    EMOTIONAL("Emotional"),
    DISCHARGE("Discharge"),
    WELLBEING("Energy and wellbeing"),
    LIFESTYLE("Medication and lifestyle")
}

data class SymptomOption(
    val key: String,
    val label: String,
    val group: SymptomGroup,
    val severity: Boolean = true
)

object CycleCatalog {
    val symptoms: List<SymptomOption> = listOf(
        SymptomOption("cramps", "Abdominal cramps", SymptomGroup.PAIN),
        SymptomOption("pelvic_pain", "Pelvic pain", SymptomGroup.PAIN),
        SymptomOption("back_pain", "Lower-back pain", SymptomGroup.PAIN),
        SymptomOption("headache", "Headache", SymptomGroup.PAIN),
        SymptomOption("migraine", "Migraine", SymptomGroup.PAIN),
        SymptomOption("breast_tenderness", "Breast tenderness", SymptomGroup.PAIN),
        SymptomOption("joint_pain", "Joint or muscle pain", SymptomGroup.PAIN),
        SymptomOption("bloating", "Bloating", SymptomGroup.PHYSICAL),
        SymptomOption("acne", "Acne", SymptomGroup.PHYSICAL),
        SymptomOption("nausea", "Nausea", SymptomGroup.PHYSICAL),
        SymptomOption("fatigue", "Fatigue", SymptomGroup.PHYSICAL),
        SymptomOption("dizziness", "Dizziness", SymptomGroup.PHYSICAL),
        SymptomOption("constipation", "Constipation", SymptomGroup.PHYSICAL),
        SymptomOption("diarrhoea", "Diarrhoea", SymptomGroup.PHYSICAL),
        SymptomOption("appetite_up", "Increased appetite", SymptomGroup.PHYSICAL),
        SymptomOption("cravings", "Food cravings", SymptomGroup.PHYSICAL),
        SymptomOption("skin_changes", "Skin changes", SymptomGroup.PHYSICAL),
        SymptomOption("irritability", "Irritability", SymptomGroup.EMOTIONAL, severity = true),
        SymptomOption("anxiety", "Anxiety", SymptomGroup.EMOTIONAL),
        SymptomOption("low_mood", "Low mood", SymptomGroup.EMOTIONAL),
        SymptomOption("sadness", "Sadness", SymptomGroup.EMOTIONAL),
        SymptomOption("sensitivity", "Emotional sensitivity", SymptomGroup.EMOTIONAL),
        SymptomOption("stress", "Stress", SymptomGroup.EMOTIONAL),
        SymptomOption("concentration", "Difficulty concentrating", SymptomGroup.EMOTIONAL),
        SymptomOption("mood_swings", "Mood swings", SymptomGroup.EMOTIONAL),
        SymptomOption("discharge_dry", "Dry", SymptomGroup.DISCHARGE, severity = false),
        SymptomOption("discharge_sticky", "Sticky", SymptomGroup.DISCHARGE, severity = false),
        SymptomOption("discharge_creamy", "Creamy", SymptomGroup.DISCHARGE, severity = false),
        SymptomOption("discharge_watery", "Watery", SymptomGroup.DISCHARGE, severity = false),
        SymptomOption("discharge_eggwhite", "Egg-white-like", SymptomGroup.DISCHARGE, severity = false),
        SymptomOption("discharge_unsure", "Other or unsure", SymptomGroup.DISCHARGE, severity = false),
        SymptomOption("energy_low", "Low energy", SymptomGroup.WELLBEING, severity = false),
        SymptomOption("energy_normal", "Normal energy", SymptomGroup.WELLBEING, severity = false),
        SymptomOption("energy_high", "High energy", SymptomGroup.WELLBEING, severity = false),
        SymptomOption("pain_medication", "Pain medication", SymptomGroup.LIFESTYLE, severity = false),
        SymptomOption("other_medication", "Other medication", SymptomGroup.LIFESTYLE, severity = false),
        SymptomOption("supplements", "Supplements", SymptomGroup.LIFESTYLE, severity = false),
        SymptomOption("activity", "Physical activity", SymptomGroup.LIFESTYLE, severity = false),
        SymptomOption("travel", "Travel", SymptomGroup.LIFESTYLE, severity = false),
        SymptomOption("illness", "Illness", SymptomGroup.LIFESTYLE, severity = false)
    )

    val flows = listOf("none", "spotting", "light", "medium", "heavy")
    val dischargeNote = "Discharge observations are not proof of ovulation or fertility."

    fun label(key: String): String = symptoms.firstOrNull { it.key == key }?.label ?: key
}

data class EducationArticle(
    val title: String,
    val body: String,
    val source: String
)

object CycleEducation {
    const val REVIEWED = "31 December 2026"

    val articles: List<EducationArticle> = listOf(
        EducationArticle(
            title = "How a cycle is counted",
            body = "A cycle runs from the first day of one period to the first day of the next. That is not the same as how many days the bleeding lasts. NHS describes a period as the days of vaginal bleeding in the cycle, often about 5 days and commonly between 2 and 7. MyLove uses the dates you save. It does not invent a 28-day cycle.",
            source = "NHS, Periods. Page last reviewed 5 January 2023; next review was listed as 5 January 2026. Checked $REVIEWED."
        ),
        EducationArticle(
            title = "What counts as a typical frequency",
            body = "FIGO's 2018 description of normal uterine bleeding uses a frequency of 24 to 38 days and bleeding lasting 8 days or less. Regularity, in that system, means the gap between the shortest and longest cycle is no more than about 7 to 9 days, depending on age. NHS still describes a common range of about 21 to 35 days. The two descriptions are not identical. A cycle outside either range is not, by itself, a diagnosis.",
            source = "Munro et al., FIGO systems for abnormal uterine bleeding, International Journal of Gynecology & Obstetrics, 2018. NHS, Periods, reviewed 5 January 2023. Checked $REVIEWED."
        ),
        EducationArticle(
            title = "Predictions and uncertainty",
            body = "The next-period date is the median of up to six recent usable cycles, with a range from how much those cycles differ. One recorded period is not an average. A very short or very long gap stays in the history and is left out of the median. The app does not train a machine-learning model on a handful of cycles, and it does not claim the date is certain.",
            source = "Method chosen for this app. Clinical context from FIGO 2018, as above."
        ),
        EducationArticle(
            title = "Fertile window and ovulation",
            body = "A calendar cannot confirm ovulation. When several similar cycles exist, MyLove estimates ovulation as 14 days before the median next period. That luteal length is a common approximation, not a measurement. The fertile window shown is the estimated ovulation day and the five days before it, following the window described by Wilcox and colleagues in 1995. Discharge that looks clear and stretchy is not proof of ovulation. None of this is contraception, and it is hidden when recent cycles vary widely.",
            source = "Wilcox, Weinberg, and Baird, New England Journal of Medicine, 1995;333:1517-1521. Checked $REVIEWED."
        ),
        EducationArticle(
            title = "When to speak with a clinician",
            body = "NHS says bleeding between periods, bleeding after sex, or bleeding after the menopause needs to be checked by a doctor. It also says you can see a GP if heavy periods affect your life, you have had heavy periods for some time, you have severe period pain, or heavy periods come with pain when peeing, pooing, or having sex. Missing a period can be pregnancy. This app cannot tell those situations apart and it does not diagnose PCOS, endometriosis, infertility, or a hormone condition.",
            source = "NHS, Periods, reviewed 5 January 2023. NHS, Heavy periods, reviewed 19 September 2024. Checked $REVIEWED."
        )
    )
}

object CycleExport {
    fun text(
        periods: List<PeriodEntry>,
        symptoms: List<SymptomEntry>,
        moods: List<MoodEntry>,
        checkIns: List<DailyCheckIn>,
        profile: CycleProfile?,
        assessment: CycleAssessment
    ): String {
        val lines = mutableListOf<String>()
        lines += "MyLove cycle export"
        lines += "Private record for the person who asked for it. Not a medical report."
        lines += assessment.historyLabel
        lines += assessment.prediction.basis
        lines += ""
        lines += "Periods"
        if (periods.isEmpty()) lines += "None saved."
        periods.sortedBy { it.startDate }.forEach { entry ->
            val exact = if (entry.datesExact) "exact" else "approximate"
            lines += "${entry.startDate} to ${entry.endDate ?: "open"}, flow ${entry.flowIntensity ?: "not set"}, $exact. ${entry.notes.orEmpty()}".trim()
        }
        lines += ""
        lines += "Completed-cycle lengths"
        if (assessment.intervals.isEmpty()) lines += "None yet."
        assessment.intervals.forEach { interval ->
            val used = if (interval.usedForEstimate) "used for the estimate" else "kept in history, not used for the median"
            lines += "${interval.fromStart} to ${interval.toStart}: ${interval.days} days, $used"
        }
        lines += ""
        lines += "Daily check-ins"
        if (checkIns.isEmpty()) lines += "None saved."
        checkIns.sortedBy { it.date }.forEach { day ->
            lines += "${day.date}: flow ${day.flow ?: "-"}; pain ${day.pain ?: "-"}; energy ${day.energy ?: "-"}; discharge ${day.discharge ?: "-"}; notes ${day.notes.orEmpty()}".trim()
        }
        lines += ""
        lines += "Symptoms"
        if (symptoms.isEmpty()) lines += "None saved."
        symptoms.sortedWith(compareBy({ it.date }, { it.symptomType })).forEach { symptom ->
            lines += "${symptom.date}: ${CycleCatalog.label(symptom.symptomType)}, severity ${symptom.severity}"
        }
        lines += ""
        lines += "Moods"
        if (moods.isEmpty()) lines += "None saved."
        moods.sortedBy { it.date }.forEach { mood -> lines += "${mood.date}: ${mood.moods}" }
        lines += ""
        lines += "User-reported background, not a diagnosis"
        if (profile == null) {
            lines += "No profile saved."
        } else {
            lines += "Regularity: ${profile.regularity ?: "not answered"}"
            lines += "Usual flow: ${profile.usualFlow ?: "not answered"}"
            lines += "PCOS reported by user: ${yesNo(profile.pcosReported)}"
            lines += "Endometriosis reported by user: ${yesNo(profile.endometriosisReported)}"
            lines += "Thyroid reported by user: ${yesNo(profile.thyroidReported)}"
            lines += "Other condition: ${profile.otherCondition ?: "not answered"}"
            lines += "Hormonal contraception or medication: ${profile.hormonalContraception ?: "not answered"}"
            lines += "Pregnancy or recent pregnancy: ${yesNo(profile.recentPregnancy)}"
            lines += "Postpartum or breastfeeding: ${yesNo(profile.postpartumOrBreastfeeding)}"
        }
        lines += ""
        lines += "The app did not diagnose a condition from these answers."
        return lines.joinToString("\n")
    }

    private fun yesNo(value: Boolean?): String = when (value) {
        true -> "yes, as reported by the user"
        false -> "no, as reported by the user"
        null -> "not answered"
    }
}

object CycleReminderPlanner {
    data class Plan(val kind: String, val date: LocalDate, val minuteOfDay: Int)

    fun plans(
        today: LocalDate,
        assessment: CycleAssessment,
        profile: CycleProfile,
        loggedToday: Boolean
    ): List<Plan> {
        if (!profile.remindersEnabled) return emptyList()
        val minute = profile.reminderMinutes.coerceIn(0, 23 * 60 + 59)
        val plans = mutableListOf<Plan>()
        val target = assessment.prediction.nextPeriodStart
        if (profile.remindPeriod && profile.wantPredictions && target != null && !target.isBefore(today) && !target.isAfter(today.plusDays(2))) {
            plans += Plan("period", target, minute)
        }
        if (profile.remindDailyLog && profile.wantCheckIns && !loggedToday) {
            plans += Plan("log", today, minute)
        }
        if (profile.remindCheckIn && profile.wantCheckIns) {
            plans += Plan("check-in", today, minute)
        }
        val medication = profile.otherMedication?.isNotBlank() == true || profile.hormonalContraception?.isNotBlank() == true
        if (profile.remindMedication && medication) {
            plans += Plan("medication", today, minute)
        }
        return plans.distinctBy { it.kind }
    }
}
