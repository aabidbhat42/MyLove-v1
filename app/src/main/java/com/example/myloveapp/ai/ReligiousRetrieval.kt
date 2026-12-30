package com.example.myloveapp.ai

import com.example.myloveapp.dua.DuaCatalog
import com.example.myloveapp.dua.DuaEntry
import com.example.myloveapp.hadith.HadithLibrary
import com.example.myloveapp.hadith.HadithRecord
import com.example.myloveapp.quran.QuranCatalog
import com.example.myloveapp.quran.QuranSurah
import com.example.myloveapp.quran.QuranText
import com.example.myloveapp.quran.QuranTranslation
import com.example.myloveapp.quran.QuranTranslationText

/**
 * Reads Quran, Hadith, and dua text that is already on the device.
 * Displayed wording is copied from those files. Search text is not a substitute for it.
 */
object ReligiousRetrieval {
    private val pair = Regex("""(\d{1,3})\s*[:/]\s*(\d{1,3})""")
    private val surahThenAyah = Regex("""(?:surah|chapter)\s+(\d{1,3})\s*(?:ayah|verse)\s*(\d{1,3})""", RegexOption.IGNORE_CASE)
    private val ayahThenSurah = Regex("""(?:ayah|verse)\s+(\d{1,3})\D+(?:surah|chapter)\s+(\d{1,3})""", RegexOption.IGNORE_CASE)
    private val surahWord = Regex("""(?:surah|chapter)\s+(\d{1,3})""", RegexOption.IGNORE_CASE)
    private val hadithIdAtEnd = Regex("""(?:hadith|hadeeth|narration|id)\s+(?:number\s+)?#?(\d{1,6})\s*$""", RegexOption.IGNORE_CASE)

    const val NOT_FOUND =
        "That was not found in the verified collection on this phone. The model will not invent a verse, Hadith, or dua."

    fun quran(catalog: QuranCatalog, translation: QuranTranslation, query: String): String {
        explicitAyah(query)?.let { (surah, ayah) ->
            return ayahText(catalog, translation, surah, ayah)
        }
        surahWord.find(query)?.groupValues?.get(1)?.toIntOrNull()?.let { number ->
            if (queryHasAyahNumber(query, number)) return@let
            return surahSummary(catalog.surah(number))
        }
        val cleaned = stripReligiousWords(query)
        val named = if (cleaned.isBlank()) null else surahByName(catalog, cleaned)
        if (named != null) return surahSummary(named)

        val englishHits = QuranTranslationText.search(translation, cleaned).take(3)
        val arabicHits = QuranText.search(catalog, query).ayahs.take(3)
        if (englishHits.isEmpty() && arabicHits.isEmpty()) return NOT_FOUND
        return buildString {
            append("Search matches from the files on this phone. These are not generated verses.\n")
            englishHits.forEach { hit ->
                val arabic = catalog.ayah(hit.surah, hit.ayah)?.text.orEmpty()
                append("\n")
                append(formatAyah(hit.surah, hit.ayah, catalog.surah(hit.surah)?.englishName ?: "Surah ${hit.surah}", arabic, hit.text))
            }
            arabicHits.forEach { ayah ->
                if (englishHits.none { it.surah == ayah.surah && it.ayah == ayah.number }) {
                    append("\n")
                    append(
                        formatAyah(
                            ayah.surah,
                            ayah.number,
                            catalog.surah(ayah.surah)?.englishName ?: "Surah ${ayah.surah}",
                            ayah.text,
                            translation.line(ayah.surah, ayah.number)
                        )
                    )
                }
            }
        }
    }

    fun hadith(library: HadithLibrary, query: String): String {
        val id = hadithId(query)
        if (id != null) {
            val direct = library.record(id) ?: return NOT_FOUND
            return formatHadith(direct)
        }
        val rows = library.search(stripReligiousWords(query)).take(3)
        if (rows.isEmpty()) return NOT_FOUND
        return "Search matches from the HadeethEnc file on this phone. These are text matches, not a chosen or generated narration.\n\n" +
            rows.joinToString("\n\n") { formatHadith(it) }
    }

    fun dua(entries: List<DuaEntry>, query: String): String {
        val stripped = stripReligiousWords(query)
        val byText = DuaCatalog.search(entries, query) + if (stripped.isBlank()) emptyList() else DuaCatalog.search(entries, stripped)
        val words = stripped.split(Regex("\\s+")).filter { it.length >= 3 }
        val byCategory = entries.filter { entry ->
            entry.categories.any { category -> words.any { word -> category.label.equals(word, ignoreCase = true) } }
        }
        val rows = (byText + byCategory).distinctBy { it.key }.take(3)
        if (rows.isEmpty()) return NOT_FOUND
        val body = rows.joinToString("\n\n") { entry ->
            buildString {
                append(entry.title)
                append("\nArabic:\n")
                append(entry.arabic)
                append("\nEnglish:\n")
                append(entry.english)
                append("\nReference: ")
                append(entry.reference)
                entry.grade?.let { append("\nGrade, as supplied with this entry: $it") }
                append("\n")
                append(entry.attribution)
                append("\nThis wording is from the app's existing dua collection. It was not written by the model.")
            }
        }
        val cited = explicitAyah(query)
        val exactCitation = cited != null && rows.size == 1 &&
            rows.single().reference.contains("${cited.first}:${cited.second}")
        return if (exactCitation) {
            body
        } else {
            "Search matches from the dua collection on this phone. These are stored entries, not a new dua.\n\n$body"
        }
    }

    private fun explicitAyah(query: String): Pair<Int, Int>? {
        pair.find(query)?.let { return it.groupValues[1].toInt() to it.groupValues[2].toInt() }
        surahThenAyah.find(query)?.let { return it.groupValues[1].toInt() to it.groupValues[2].toInt() }
        ayahThenSurah.find(query)?.let { return it.groupValues[2].toInt() to it.groupValues[1].toInt() }
        return null
    }

    private fun queryHasAyahNumber(query: String, surah: Int): Boolean {
        val found = explicitAyah(query) ?: return false
        return found.first == surah
    }

    private fun ayahText(catalog: QuranCatalog, translation: QuranTranslation, surah: Int, ayah: Int): String {
        val arabic = catalog.ayah(surah, ayah) ?: return NOT_FOUND
        val name = catalog.surah(surah)?.englishName ?: "Surah $surah"
        return formatAyah(surah, ayah, name, arabic.text, translation.line(surah, ayah))
    }

    private fun surahSummary(surah: QuranSurah?): String {
        surah ?: return NOT_FOUND
        return "Surah ${surah.number}: ${surah.englishName} (${surah.transliteration}), ${surah.ayahCount} ayahs. Ask for a surah and ayah, such as ${surah.number}:1, to see the exact text. Arabic text: Tanzil Uthmani. English: Talal Itani, ClearQuran."
    }

    private fun surahByName(catalog: QuranCatalog, cleaned: String): QuranSurah? {
        if (cleaned.split(Regex("\\s+")).size > 3) return null
        val matches = QuranText.search(catalog, cleaned).surahs
        if (matches.size != 1) return null
        val surah = matches.single()
        val names = listOf(surah.englishName, surah.transliteration, surah.arabicName)
        val looksLikeName = names.any { name ->
            name.equals(cleaned, ignoreCase = true) || (cleaned.length >= 4 && name.contains(cleaned, ignoreCase = true))
        }
        return if (looksLikeName) surah else null
    }

    private fun hadithId(query: String): Int? {
        hadithIdAtEnd.find(query.trim())?.groupValues?.get(1)?.toIntOrNull()?.let { return it }
        val stripped = stripReligiousWords(query)
        return if (stripped.matches(Regex("""\d{1,6}"""))) stripped.toInt() else null
    }

    private fun formatAyah(surah: Int, ayah: Int, name: String, arabic: String, english: String?): String {
        val translation = english ?: "No English translation is available for this ayah in the bundled file."
        return "$name $surah:$ayah\nArabic:\n$arabic\nEnglish translation:\n$translation\nArabic: Tanzil Uthmani text, unchanged. English: Talal Itani, ClearQuran, unchanged. This is the stored text, not a model quotation."
    }

    private fun formatHadith(record: HadithRecord): String {
        val english = record.english ?: "No English translation is in the bundled English edition for this id."
        val reference = record.reference.ifBlank { "No separate reference field is stored for this edition." }
        return "HadeethEnc id ${record.id}\nArabic:\n${record.arabic}\nEnglish:\n$english\nGrade, as worded by HadeethEnc: ${record.grade.ifBlank { "No grade is stored for this entry." }}\nAttribution: ${record.attribution.ifBlank { "No attribution field is stored." }}\nReference: $reference\nThis wording is from the bundled HadeethEnc file. The model did not write it, and the grade is not an app-created ruling."
    }

    private fun stripReligiousWords(query: String): String {
        return query.replace(Regex("(?i)\\b(quran|qur'an|hadith|hadeeth|dua|du'a|surah|ayah|verse|show|find|quote|about|the|a|an)\\b"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
