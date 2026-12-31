package com.example.myloveapp.cycle

import com.example.myloveapp.data.entity.CycleProfile
import com.example.myloveapp.data.entity.DailyCheckIn
import com.example.myloveapp.data.entity.MoodEntry
import com.example.myloveapp.data.entity.PeriodEntry
import com.example.myloveapp.data.entity.SymptomEntry
import java.time.LocalDate

enum class SymptomGroup(val title: String) {
    BLEEDING("Menstrual bleeding and flow"),
    PELVIC("Pelvic pain and cramps"),
    BACK("Back and muscle pain"),
    BREAST("Breast symptoms"),
    DIGESTIVE("Digestive symptoms"),
    SKIN("Skin and hair"),
    VAGINAL("Vaginal and cervical observations"),
    URINARY("Urinary symptoms"),
    MOOD("Mood and emotional wellbeing"),
    COGNITIVE("Cognitive symptoms and concentration"),
    ENERGY("Energy and fatigue"),
    SLEEP("Sleep"),
    APPETITE("Appetite and cravings"),
    SEXUAL("Sexual wellbeing"),
    GENERAL("General physical symptoms"),
    LIFESTYLE("Medication and lifestyle")
}

data class SymptomOption(
    val key: String,
    val label: String,
    val group: SymptomGroup,
    val severity: Boolean = true,
    val inPicker: Boolean = true
)

object CycleCatalog {
    val symptoms: List<SymptomOption> = listOf(
        SymptomOption("spotting_flow", "Spotting", SymptomGroup.BLEEDING),
        SymptomOption("clots", "Blood clots", SymptomGroup.BLEEDING),
        SymptomOption("heavy_bleeding", "Heavier bleeding than usual", SymptomGroup.BLEEDING),
        SymptomOption("light_bleeding", "Lighter bleeding than usual", SymptomGroup.BLEEDING),
        SymptomOption("prolonged_bleeding", "Bleeding lasting longer than usual", SymptomGroup.BLEEDING),
        SymptomOption("unexpected_bleeding", "Bleeding on an unexpected day", SymptomGroup.BLEEDING),
        SymptomOption("brown_bleeding", "Brown bleeding", SymptomGroup.BLEEDING),
        SymptomOption("cramps", "Abdominal cramps", SymptomGroup.PELVIC),
        SymptomOption("pelvic_pain", "Pelvic pain", SymptomGroup.PELVIC),
        SymptomOption("ovulation_pain", "One-sided pelvic pain", SymptomGroup.PELVIC),
        SymptomOption("pelvic_pressure", "Pelvic pressure", SymptomGroup.PELVIC),
        SymptomOption("sharp_pelvic_pain", "Sharp pelvic pain", SymptomGroup.PELVIC),
        SymptomOption("back_pain", "Lower-back pain", SymptomGroup.BACK),
        SymptomOption("neck_pain", "Neck or shoulder pain", SymptomGroup.BACK),
        SymptomOption("leg_pain", "Leg pain", SymptomGroup.BACK),
        SymptomOption("joint_pain", "Joint pain", SymptomGroup.BACK),
        SymptomOption("muscle_aches", "Muscle aches", SymptomGroup.BACK),
        SymptomOption("breast_tenderness", "Breast tenderness", SymptomGroup.BREAST),
        SymptomOption("breast_swelling", "Breast swelling", SymptomGroup.BREAST),
        SymptomOption("breast_pain", "Breast pain", SymptomGroup.BREAST),
        SymptomOption("nipple_sensitivity", "Nipple sensitivity", SymptomGroup.BREAST),
        SymptomOption("bloating", "Bloating", SymptomGroup.DIGESTIVE),
        SymptomOption("nausea", "Nausea", SymptomGroup.DIGESTIVE),
        SymptomOption("constipation", "Constipation", SymptomGroup.DIGESTIVE),
        SymptomOption("diarrhoea", "Diarrhoea", SymptomGroup.DIGESTIVE),
        SymptomOption("gas", "Gas", SymptomGroup.DIGESTIVE),
        SymptomOption("indigestion", "Indigestion", SymptomGroup.DIGESTIVE),
        SymptomOption("vomiting", "Vomiting", SymptomGroup.DIGESTIVE),
        SymptomOption("acne", "Acne", SymptomGroup.SKIN),
        SymptomOption("skin_changes", "Other skin changes", SymptomGroup.SKIN),
        SymptomOption("oily_skin", "Oily skin", SymptomGroup.SKIN),
        SymptomOption("dry_skin", "Dry skin", SymptomGroup.SKIN),
        SymptomOption("hair_shedding", "Hair shedding", SymptomGroup.SKIN),
        SymptomOption("discharge_dry", "Dry", SymptomGroup.VAGINAL, severity = false, inPicker = false),
        SymptomOption("discharge_sticky", "Sticky", SymptomGroup.VAGINAL, severity = false, inPicker = false),
        SymptomOption("discharge_creamy", "Creamy", SymptomGroup.VAGINAL, severity = false, inPicker = false),
        SymptomOption("discharge_watery", "Watery", SymptomGroup.VAGINAL, severity = false, inPicker = false),
        SymptomOption("discharge_eggwhite", "Egg-white-like", SymptomGroup.VAGINAL, severity = false, inPicker = false),
        SymptomOption("discharge_unsure", "Other or unsure", SymptomGroup.VAGINAL, severity = false, inPicker = false),
        SymptomOption("vaginal_itching", "Vaginal itching", SymptomGroup.VAGINAL),
        SymptomOption("vaginal_irritation", "Vaginal irritation", SymptomGroup.VAGINAL),
        SymptomOption("unusual_odour", "Change in vaginal odour", SymptomGroup.VAGINAL),
        SymptomOption("urinary_frequency", "Needing to pee more often", SymptomGroup.URINARY),
        SymptomOption("urinary_urgency", "Sudden urge to pee", SymptomGroup.URINARY),
        SymptomOption("discomfort_peeing", "Discomfort while peeing", SymptomGroup.URINARY),
        SymptomOption("irritability", "Irritability", SymptomGroup.MOOD),
        SymptomOption("anxiety", "Anxiety", SymptomGroup.MOOD),
        SymptomOption("low_mood", "Low mood", SymptomGroup.MOOD),
        SymptomOption("sadness", "Sadness", SymptomGroup.MOOD),
        SymptomOption("sensitivity", "Emotional sensitivity", SymptomGroup.MOOD),
        SymptomOption("stress", "Stress", SymptomGroup.MOOD),
        SymptomOption("mood_swings", "Mood swings", SymptomGroup.MOOD),
        SymptomOption("restlessness", "Restlessness", SymptomGroup.MOOD),
        SymptomOption("tearfulness", "Tearfulness", SymptomGroup.MOOD),
        SymptomOption("concentration", "Difficulty concentrating", SymptomGroup.COGNITIVE),
        SymptomOption("brain_fog", "Brain fog", SymptomGroup.COGNITIVE),
        SymptomOption("forgetfulness", "Forgetfulness", SymptomGroup.COGNITIVE),
        SymptomOption("fatigue", "Fatigue", SymptomGroup.ENERGY),
        SymptomOption("exhaustion", "Exhaustion", SymptomGroup.ENERGY),
        SymptomOption("energy_low", "Low energy", SymptomGroup.ENERGY, severity = false, inPicker = false),
        SymptomOption("energy_normal", "Normal energy", SymptomGroup.ENERGY, severity = false, inPicker = false),
        SymptomOption("energy_high", "High energy", SymptomGroup.ENERGY, severity = false, inPicker = false),
        SymptomOption("insomnia", "Difficulty falling asleep", SymptomGroup.SLEEP),
        SymptomOption("night_waking", "Waking during the night", SymptomGroup.SLEEP),
        SymptomOption("restless_sleep", "Restless sleep", SymptomGroup.SLEEP),
        SymptomOption("daytime_sleepiness", "Daytime sleepiness", SymptomGroup.SLEEP),
        SymptomOption("appetite_up", "Increased appetite", SymptomGroup.APPETITE),
        SymptomOption("low_appetite", "Low appetite", SymptomGroup.APPETITE),
        SymptomOption("cravings", "Food cravings", SymptomGroup.APPETITE),
        SymptomOption("sweet_cravings", "Sweet cravings", SymptomGroup.APPETITE),
        SymptomOption("salt_cravings", "Salty cravings", SymptomGroup.APPETITE),
        SymptomOption("low_desire", "Lower sexual desire", SymptomGroup.SEXUAL),
        SymptomOption("heightened_desire", "Higher sexual desire", SymptomGroup.SEXUAL),
        SymptomOption("discomfort_during_sex", "Discomfort during sex", SymptomGroup.SEXUAL),
        SymptomOption("headache", "Headache", SymptomGroup.GENERAL),
        SymptomOption("migraine", "Migraine", SymptomGroup.GENERAL),
        SymptomOption("dizziness", "Dizziness", SymptomGroup.GENERAL),
        SymptomOption("hot_flush", "Hot flush", SymptomGroup.GENERAL),
        SymptomOption("night_sweats", "Night sweats", SymptomGroup.GENERAL),
        SymptomOption("chills", "Chills", SymptomGroup.GENERAL),
        SymptomOption("shortness_of_breath", "Feeling short of breath", SymptomGroup.GENERAL),
        SymptomOption("pain_medication", "Pain medication", SymptomGroup.LIFESTYLE, severity = false, inPicker = false),
        SymptomOption("other_medication", "Other medication", SymptomGroup.LIFESTYLE, severity = false, inPicker = false),
        SymptomOption("supplements", "Supplements", SymptomGroup.LIFESTYLE, severity = false, inPicker = false),
        SymptomOption("activity", "Physical activity", SymptomGroup.LIFESTYLE, severity = false, inPicker = false),
        SymptomOption("travel", "Travel", SymptomGroup.LIFESTYLE, severity = false, inPicker = false),
        SymptomOption("illness", "Illness", SymptomGroup.LIFESTYLE, severity = false, inPicker = false)
    )

    val flows = listOf("none", "spotting", "light", "medium", "heavy")
    val dischargeNote = "Cervical mucus is your observation. It does not confirm ovulation or fertility."

    fun picker(): List<SymptomOption> = symptoms.filter { it.inPicker }

    fun option(key: String, customs: List<com.example.myloveapp.data.entity.CustomSymptom> = emptyList()): SymptomOption? {
        symptoms.firstOrNull { it.key == key }?.let { return it }
        val custom = customs.firstOrNull { it.key == key } ?: return null
        val group = runCatching { SymptomGroup.valueOf(custom.category) }.getOrDefault(SymptomGroup.GENERAL)
        return SymptomOption(custom.key, custom.label, group)
    }

    fun label(key: String, customs: List<com.example.myloveapp.data.entity.CustomSymptom> = emptyList()): String {
        return option(key, customs)?.label ?: key
    }

    fun customKey(label: String): String? {
        val slug = label.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
        if (slug.length < 2) return null
        val key = "custom_$slug"
        if (symptoms.any { it.key == key }) return null
        return key
    }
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
            lines += "${day.date}: flow ${day.flow ?: "-"}; pain ${day.pain ?: "-"}; energy ${day.energy ?: "-"}; hydration ${day.hydration ?: "-"}; temperature ${day.basalTemperatureC ?: "-"}; discharge ${day.discharge ?: "-"}; sexual activity ${day.sexualActivity ?: "not recorded"}; ovulation note ${day.ovulationObservation.orEmpty()}; notes ${day.notes.orEmpty()}".trim()
        }
        lines += ""
        lines += "Symptoms"
        if (symptoms.isEmpty()) lines += "None saved."
        symptoms.sortedWith(compareBy({ it.date }, { it.symptomType })).forEach { symptom ->
            lines += "${symptom.date}: ${CycleCatalog.label(symptom.symptomType)}, severity ${symptom.severity}${if (symptom.ongoing) ", ongoing" else ""}"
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
