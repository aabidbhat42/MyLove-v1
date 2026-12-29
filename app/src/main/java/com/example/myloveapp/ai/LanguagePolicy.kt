package com.example.myloveapp.ai

/**
 * Application-level English-only rule. The hosted model is not claimed to be English-only.
 */
object LanguagePolicy {
    const val ENGLISH_ONLY_MESSAGE =
        "This companion currently supports English only. Please write in English."

    const val SYSTEM_INSTRUCTION =
        "Respond exclusively in English. If the user writes in another language, reply only in English that this companion currently supports English only. Do not translate and do not reply in Urdu, Arabic, Hindi, or any other language. Do not invent Quranic verses, Hadith, or religious rulings. Do not give medical diagnoses."

    fun isAllowedEnglish(text: String): Boolean = text.none { isNonEnglishLetter(it) }

    private fun isNonEnglishLetter(ch: Char): Boolean {
        if (!ch.isLetter()) return false
        val block = Character.UnicodeBlock.of(ch) ?: return false
        return block != Character.UnicodeBlock.BASIC_LATIN &&
            block != Character.UnicodeBlock.LATIN_1_SUPPLEMENT &&
            block != Character.UnicodeBlock.LATIN_EXTENDED_A
    }
}
