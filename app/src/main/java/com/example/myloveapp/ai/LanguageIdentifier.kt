package com.example.myloveapp.ai

import com.github.pemistahl.lingua.api.Language
import com.github.pemistahl.lingua.api.LanguageDetectorBuilder

data class Identification(
    val language: String,
    val englishConfidence: Double,
    val otherConfidence: Double
)

interface LanguageIdentifier {
    fun identify(text: String): Identification?
}

/**
 * Lingua in low-accuracy mode, restricted to English, Hindi, Urdu and Arabic.
 * Offline. Apache-2.0. Not the sole signal for romanized text.
 */
class LinguaLanguageIdentifier : LanguageIdentifier {
    private val detector = LanguageDetectorBuilder
        .fromLanguages(Language.ENGLISH, Language.HINDI, Language.URDU, Language.ARABIC)
        .withLowAccuracyMode()
        .build()

    override fun identify(text: String): Identification? {
        return try {
            val values = detector.computeLanguageConfidenceValues(text)
            if (values.isEmpty()) return null
            val english = values[Language.ENGLISH] ?: 0.0
            val other = values.filterKeys { it != Language.ENGLISH }.values.maxOrNull() ?: 0.0
            val top = values.maxByOrNull { it.value }?.key?.name ?: "UNKNOWN"
            Identification(top, english, other)
        } catch (_: Exception) {
            null
        }
    }
}
