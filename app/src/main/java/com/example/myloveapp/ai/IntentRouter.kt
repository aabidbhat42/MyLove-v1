package com.example.myloveapp.ai

/**
 * Structured intent routing. Cycle calculations stay outside the LLM.
 * Direct religious lookups are answered from local files. The model does not write them.
 * Data-modifying tools require explicit confirmation.
 */
enum class Intent {
    CYCLE_STATUS,
    LOG_SYMPTOM,
    QURAN_LOOKUP,
    HADITH_LOOKUP,
    DUA_LOOKUP,
    RELIGIOUS_CONTENT,
    GENERAL
}

data class RouteDecision(
    val intent: Intent,
    val tool: AiTool?,
    val requiresConfirmation: Boolean,
    val blockReason: String? = null
)

object IntentRouter {
    val cycleStatusTool = AiTool(
        name = "cycle_status",
        description = "Read deterministic cycle status computed by CycleEngine. Does not calculate with the model.",
        parametersSchema = "{}",
        requiresConfirmation = false,
        transmitsPersonalData = false
    )

    val logSymptomTool = AiTool(
        name = "log_symptom",
        description = "Propose logging a symptom. Requires user confirmation before writing.",
        parametersSchema = "{\"symptom\":\"string\",\"severity\":\"int\"}",
        requiresConfirmation = true,
        transmitsPersonalData = false
    )

    const val FATWA_REASON =
        "This app cannot give a fatwa or a personal religious ruling, including a Hanafi ruling. Please ask a qualified scholar. A language model answer would not be a ruling."

    fun route(userText: String): RouteDecision {
        val text = userText.lowercase()

        if (isFatwa(text) || isUnsupportedExplanation(text)) {
            return RouteDecision(Intent.RELIGIOUS_CONTENT, null, false, FATWA_REASON)
        }

        lookup(text)?.let { intent ->
            return RouteDecision(intent, null, false, null)
        }

        val categories = ContextPlan.categories(text)
        if (PersonalDataKind.CYCLE in categories && categories.size == 1) {
            return RouteDecision(Intent.CYCLE_STATUS, cycleStatusTool, false)
        }

        if (text.contains("log symptom") || text.contains("add symptom")) {
            return RouteDecision(Intent.LOG_SYMPTOM, logSymptomTool, true)
        }

        return RouteDecision(Intent.GENERAL, null, false)
    }

    private fun lookup(text: String): Intent? {
        val dua = listOf("dua", "du'a", "duʿa", "supplication")
        val hadith = listOf("hadith", "hadeeth", "narration")
        val quran = listOf("quran", "qur'an", "surah", "ayah", "verse")
        return when {
            dua.any { text.contains(it) } -> Intent.DUA_LOOKUP
            hadith.any { text.contains(it) } -> Intent.HADITH_LOOKUP
            quran.any { text.contains(it) } -> Intent.QURAN_LOOKUP
            else -> null
        }
    }

    private fun isFatwa(text: String): Boolean {
        val terms = listOf(
            "fatwa", "ruling", "hanafi", "shafi", "shaafi", "maliki", "hanbali",
            "madhhab", "madhab", "jurisprudence", "is it haram", "is it halal", "tafsir"
        )
        if (terms.any { text.contains(it) }) return true
        val asks = listOf("is ", "are ", "can i", "should i", "am i", "allowed").any { text.contains(it) }
        return asks && Regex("""\b(haram|halal)\b""").containsMatchIn(text)
    }

    private fun isUnsupportedExplanation(text: String): Boolean {
        val religious = listOf("quran", "qur'an", "hadith", "hadeeth", "ayah", "surah", "dua", "verse")
        val explain = listOf("explain", "meaning of", "what does it mean", "interpret")
        return religious.any { text.contains(it) } && explain.any { text.contains(it) }
    }
}
