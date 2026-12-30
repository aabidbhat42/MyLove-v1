package com.example.myloveapp.dua

import com.example.myloveapp.hadith.HadithRecord
import com.example.myloveapp.quran.QuranCatalog
import com.example.myloveapp.quran.QuranTranslation

enum class DuaCategory(val label: String) {
    QURAN("Quran"),
    MORNING("Morning"),
    EVENING("Evening"),
    DAILY("Daily"),
    SLEEP("Sleep"),
    TRAVEL("Travel"),
    PRAYER("Prayer"),
    DHIKR("Dhikr")
}

sealed class DuaRef {
    abstract val key: String
    abstract val categories: Set<DuaCategory>

    data class Quran(
        override val key: String,
        override val categories: Set<DuaCategory>,
        val surah: Int,
        val startAyah: Int,
        val endAyah: Int
    ) : DuaRef()

    data class Hadith(
        override val key: String,
        override val categories: Set<DuaCategory>,
        val hadithId: Int
    ) : DuaRef()
}

data class DuaEntry(
    val key: String,
    val categories: Set<DuaCategory>,
    val title: String,
    val arabic: String,
    val english: String,
    val reference: String,
    val grade: String?,
    val attribution: String,
    val sourceUrl: String
)

object DuaCatalog {
    val refs: List<DuaRef> = listOf(
        quran("2-201", 2, 201, 201),
        quran("2-286", 2, 286, 286),
        quran("3-8", 3, 8, 8),
        quran("3-16", 3, 16, 16),
        quran("7-23", 7, 23, 23),
        quran("17-24", 17, 24, 24),
        quran("20-25", 20, 25, 28),
        quran("21-83", 21, 83, 83),
        quran("23-97", 23, 97, 98),
        quran("25-74", 25, 74, 74),
        quran("26-83", 26, 83, 85),
        quran("27-19", 27, 19, 19),
        quran("59-10", 59, 10, 10),
        quran("113", 113, 1, 5),
        quran("114", 114, 1, 6),
        hadith("5490", setOf(DuaCategory.MORNING, DuaCategory.EVENING), 5490),
        hadith("5485", setOf(DuaCategory.MORNING, DuaCategory.EVENING), 5485),
        hadith("3008", setOf(DuaCategory.EVENING), 3008),
        hadith("6034", setOf(DuaCategory.SLEEP), 6034),
        hadith("6167", setOf(DuaCategory.SLEEP), 6167),
        hadith("6003", setOf(DuaCategory.TRAVEL), 6003),
        hadith("5503", setOf(DuaCategory.DAILY), 5503),
        hadith("5482", setOf(DuaCategory.DAILY), 5482),
        hadith("5507", setOf(DuaCategory.DHIKR), 5507),
        hadith("5402", setOf(DuaCategory.DHIKR), 5402),
        hadith("3518", setOf(DuaCategory.PRAYER), 3518),
        hadith("3096", setOf(DuaCategory.PRAYER), 3096)
    )

    fun resolve(
        catalog: QuranCatalog,
        translation: QuranTranslation,
        hadiths: Map<Int, HadithRecord>
    ): List<DuaEntry> {
        return refs.map { ref ->
            when (ref) {
                is DuaRef.Quran -> quranEntry(ref, catalog, translation)
                is DuaRef.Hadith -> hadithEntry(ref, hadiths)
            }
        }
    }

    fun inCategory(entries: List<DuaEntry>, category: DuaCategory): List<DuaEntry> {
        return entries.filter { category in it.categories }
    }

    fun search(entries: List<DuaEntry>, query: String): List<DuaEntry> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return entries.filter { entry ->
            entry.title.contains(trimmed, ignoreCase = true) ||
                entry.english.contains(trimmed, ignoreCase = true) ||
                entry.arabic.contains(trimmed) ||
                entry.reference.contains(trimmed, ignoreCase = true) ||
                entry.attribution.contains(trimmed, ignoreCase = true)
        }
    }

    private fun quranEntry(ref: DuaRef.Quran, catalog: QuranCatalog, translation: QuranTranslation): DuaEntry {
        require(ref.endAyah >= ref.startAyah)
        val arabic = (ref.startAyah..ref.endAyah).joinToString("\n") { number ->
            catalog.ayah(ref.surah, number)?.text
                ?: throw IllegalStateException("Quran ${ref.surah}:$number is not in the Tanzil text.")
        }
        val english = (ref.startAyah..ref.endAyah).joinToString("\n") { number ->
            translation.line(ref.surah, number)
                ?: throw IllegalStateException("Quran ${ref.surah}:$number is not in the ClearQuran text.")
        }
        val place = if (ref.startAyah == ref.endAyah) "${ref.surah}:${ref.startAyah}" else "${ref.surah}:${ref.startAyah}-${ref.endAyah}"
        return DuaEntry(
            key = ref.key,
            categories = ref.categories,
            title = "Quran $place",
            arabic = arabic,
            english = english,
            reference = "Quran $place",
            grade = null,
            attribution = "Arabic: Tanzil Uthmani. English: Talal Itani, ClearQuran.com.",
            sourceUrl = "https://tanzil.net/download/"
        )
    }

    private fun hadithEntry(ref: DuaRef.Hadith, hadiths: Map<Int, HadithRecord>): DuaEntry {
        val record = hadiths[ref.hadithId]
            ?: throw IllegalStateException("HadeethEnc ${ref.hadithId} is not in the bundled library.")
        val english = record.english
            ?: throw IllegalStateException("HadeethEnc ${ref.hadithId} has no English translation in the bundled edition.")
        return DuaEntry(
            key = ref.key,
            categories = ref.categories,
            title = record.title,
            arabic = record.arabic,
            english = english,
            reference = "HadeethEnc ${record.id}. ${record.attribution}",
            grade = record.grade,
            attribution = record.attribution,
            sourceUrl = "https://hadeethenc.com/en/browse/hadith/${record.id}"
        )
    }

    private fun quran(key: String, surah: Int, start: Int, end: Int) =
        DuaRef.Quran("quran-$key", setOf(DuaCategory.QURAN), surah, start, end)

    private fun hadith(id: String, categories: Set<DuaCategory>, hadithId: Int) =
        DuaRef.Hadith("hadith-$id", categories, hadithId)
}
