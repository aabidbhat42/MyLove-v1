package com.example.myloveapp.quran

data class QuranTranslation(
    val text: Map<Pair<Int, Int>, String>,
    val notice: String
) {
    fun line(surah: Int, ayah: Int): String? = text[surah to ayah]

    fun forSurah(surah: Int): Map<Int, String> {
        return text.filterKeys { it.first == surah }.mapKeys { it.key.second }
    }
}

data class QuranEnglishHit(val surah: Int, val ayah: Int, val text: String)

object QuranTranslationText {
    fun parse(lines: List<String>): QuranTranslation {
        val notice = lines.filter { it.startsWith("#") }.joinToString("\n")
        val text = linkedMapOf<Pair<Int, Int>, String>()
        lines.forEach { line ->
            if (line.isEmpty() || line.startsWith("#")) return@forEach
            val parts = line.split("|", limit = 3)
            require(parts.size == 3) { "A translation line is not surah|ayah|text." }
            val key = parts[0].toInt() to parts[1].toInt()
            require(key !in text) { "Duplicate translation for ${key.first}:${key.second}." }
            require(parts[2].isNotEmpty()) { "Empty translation for ${key.first}:${key.second}." }
            text[key] = parts[2]
        }
        return QuranTranslation(text, notice)
    }

    fun matches(catalog: QuranCatalog, translation: QuranTranslation): Boolean {
        val arabic = catalog.ayahsBySurah.values.flatten().map { it.surah to it.number }.toSet()
        return arabic == translation.text.keys
    }

    fun search(translation: QuranTranslation, query: String): List<QuranEnglishHit> {
        val trimmed = query.trim()
        val letters = trimmed.any { it.isLetter() && it.code !in 0x0600..0x06FF }
        if (trimmed.length < 2 || !letters) return emptyList()
        return translation.text.entries
            .asSequence()
            .filter { it.value.contains(trimmed, ignoreCase = true) }
            .take(40)
            .map { QuranEnglishHit(it.key.first, it.key.second, it.value) }
            .toList()
    }
}
