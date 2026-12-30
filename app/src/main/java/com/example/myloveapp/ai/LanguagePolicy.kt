package com.example.myloveapp.ai

/**
 * Application-level English-only rule. The hosted model is not claimed to be English-only.
 * Lingua is the established detector. Romanized South Asian text is also rejected
 * because standard language models are trained on native scripts.
 */
class LanguagePolicy(
    private val identifier: LanguageIdentifier
) {
    fun decide(text: String): LanguageDecision {
        if (hasNonLatinLetter(text)) return LanguageDecision.REJECT
        if (isNumericReference(text)) return LanguageDecision.ALLOW
        if (isShortClearEnglish(text)) return LanguageDecision.ALLOW
        if (RomanizedSouthAsianSignal.isStrong(text)) return LanguageDecision.REJECT

        val identified = try {
            identifier.identify(text)
        } catch (_: Exception) {
            null
        } ?: return LanguageDecision.UNCERTAIN

        if (identified.language != "ENGLISH") return LanguageDecision.REJECT
        if (identified.otherConfidence >= MIXED_OTHER_THRESHOLD) return LanguageDecision.REJECT
        if (identified.englishConfidence < ENGLISH_CONFIDENCE_THRESHOLD) return LanguageDecision.UNCERTAIN
        return LanguageDecision.ALLOW
    }

    fun message(decision: LanguageDecision): String = when (decision) {
        LanguageDecision.REJECT -> ENGLISH_ONLY_MESSAGE
        LanguageDecision.UNCERTAIN -> UNCERTAIN_MESSAGE
        LanguageDecision.ALLOW -> ""
    }

    private fun isNumericReference(text: String): Boolean {
        val trimmed = text.trim()
        return trimmed.isNotEmpty() && trimmed.length <= 40 && trimmed.matches(Regex("""[0-9\s:/.#-]+"""))
    }

    private fun isShortClearEnglish(text: String): Boolean {
        val words = words(text)
        return words.size == 1 && words[0] in SHORT_ENGLISH
    }

    private fun hasNonLatinLetter(text: String): Boolean {
        return text.any { ch ->
            if (!ch.isLetter()) return@any false
            val block = Character.UnicodeBlock.of(ch) ?: return@any false
            block != Character.UnicodeBlock.BASIC_LATIN &&
                block != Character.UnicodeBlock.LATIN_1_SUPPLEMENT &&
                block != Character.UnicodeBlock.LATIN_EXTENDED_A
        }
    }

    companion object {
        const val ENGLISH_CONFIDENCE_THRESHOLD = 0.80
        const val MIXED_OTHER_THRESHOLD = 0.20
        const val ENGLISH_ONLY_MESSAGE =
            "This companion currently supports English only. Please write in English."
        const val UNCERTAIN_MESSAGE =
            "I could not confirm this is English. Please rephrase in English."
        const val SYSTEM_INSTRUCTION =
            "Respond exclusively in English. If the user writes in another language, reply only in English that this companion currently supports English only. Do not translate and do not reply in Urdu, Arabic, Hindi, or any other language. Be calm, brief, and respectful. Do not claim to be a person, a friend, a doctor, a therapist, or a religious scholar. Do not invent Quranic verses, Hadith, duas, grades, or religious rulings. Do not give medical diagnoses or contraceptive guarantees. If recorded facts are supplied, use only those facts, call estimates estimates, and do not fill in missing values."

        private val SHORT_ENGLISH = setOf("hi", "hello", "hey", "ok", "okay", "yes", "no", "thanks", "thank", "help")
    }
}

enum class LanguageDecision { ALLOW, REJECT, UNCERTAIN }

object RomanizedSouthAsianSignal {
    private val tokens = setOf(
        "kya", "kaise", "kahan", "kyun", "kyoon", "nahi", "nahin", "hoon", "hain",
        "tum", "aap", "mera", "meri", "mere", "acha", "achha", "theek", "thik",
        "shukriya", "lekin", "magar", "bilkul", "bohot", "bahut", "yaar",
        "namaste", "namaskar", "haan", "ghar", "khana", "paani", "pani",
        "subah", "shaam", "raat", "aaj", "abhi", "wahan", "yahan", "kyunki", "hai"
    )

    fun isStrong(text: String): Boolean {
        val words = words(text)
        if (words.isEmpty()) return false
        val hits = words.count { it in tokens }
        return hits >= 2 || (hits >= 1 && hits.toDouble() / words.size >= 0.4)
    }

    private fun words(text: String) =
        text.lowercase().split(Regex("[^a-z]+")).filter { it.isNotBlank() }
}

private fun words(text: String) =
    text.lowercase().split(Regex("[^a-z]+")).filter { it.isNotBlank() }
