package com.example.myloveapp.quran

data class QuranSurah(
    val number: Int,
    val arabicName: String,
    val transliteration: String,
    val englishName: String,
    val ayahCount: Int,
    val revelation: String
)

data class QuranAyah(
    val surah: Int,
    val number: Int,
    val text: String,
    val juz: Int,
    val hizb: Int
)

data class QuranCatalog(
    val surahs: List<QuranSurah>,
    val ayahsBySurah: Map<Int, List<QuranAyah>>,
    val notice: String
) {
    val ayahCount: Int = ayahsBySurah.values.sumOf { it.size }

    fun surah(number: Int): QuranSurah? = surahs.firstOrNull { it.number == number }

    fun ayahs(surah: Int): List<QuranAyah> = ayahsBySurah[surah].orEmpty()

    fun ayah(surah: Int, number: Int): QuranAyah? = ayahs(surah).firstOrNull { it.number == number }
}

data class QuranSearch(val surahs: List<QuranSurah>, val ayahs: List<QuranAyah>)

object QuranText {
    fun parse(textLines: List<String>, metadataXml: String): QuranCatalog {
        val meta = parseMetadata(metadataXml)
        val notice = textLines.filter { it.startsWith("#") }.joinToString("\n")
        val grouped = linkedMapOf<Int, MutableList<QuranAyah>>()
        textLines.forEach { line ->
            if (line.isEmpty() || line.startsWith("#")) return@forEach
            val parts = line.split("|", limit = 3)
            require(parts.size == 3) { "A Quran line is not surah|ayah|text." }
            val surahNumber = parts[0].toInt()
            val ayahNumber = parts[1].toInt()
            val text = parts[2]
            val juz = markerAt(meta.juz, surahNumber, ayahNumber)
            val quarter = markerAt(meta.quarters, surahNumber, ayahNumber)
            val hizb = ((quarter - 1) / 4) + 1
            grouped.getOrPut(surahNumber) { mutableListOf() }.add(
                QuranAyah(
                    surah = surahNumber,
                    number = ayahNumber,
                    text = text,
                    juz = juz,
                    hizb = hizb
                )
            )
        }
        val surahs = meta.surahs.map { surah ->
            val ayahs = grouped[surah.number].orEmpty()
            require(ayahs.size == surah.ayahCount) {
                "Surah ${surah.number} has ${ayahs.size} ayahs in the text and ${surah.ayahCount} in the metadata."
            }
            QuranSurah(
                number = surah.number,
                arabicName = surah.arabicName,
                transliteration = surah.transliteration,
                englishName = surah.englishName,
                ayahCount = surah.ayahCount,
                revelation = surah.revelation
            )
        }
        return QuranCatalog(surahs = surahs, ayahsBySurah = grouped, notice = notice)
    }

    fun search(catalog: QuranCatalog, query: String): QuranSearch {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return QuranSearch(catalog.surahs, emptyList())
        val digits = trimmed.all { it.isDigit() }
        val surahs = catalog.surahs.filter { surah ->
            val number = surah.number.toString()
            (digits && (number == trimmed || number.startsWith(trimmed))) ||
                surah.arabicName.contains(trimmed) ||
                surah.transliteration.contains(trimmed, ignoreCase = true) ||
                surah.englishName.contains(trimmed, ignoreCase = true)
        }
        val arabic = trimmed.any { it.code in 0x0600..0x06FF }
        val ayahs = if (!arabic) {
            emptyList()
        } else {
            catalog.ayahsBySurah.values.asSequence()
                .flatten()
                .filter { it.text.contains(trimmed) }
                .take(40)
                .toList()
        }
        return QuranSearch(surahs, ayahs)
    }

    fun previousSurah(number: Int): Int? = if (number > 1) number - 1 else null

    fun nextSurah(number: Int): Int? = if (number < 114) number + 1 else null

    private data class SurahMeta(
        val number: Int,
        val arabicName: String,
        val transliteration: String,
        val englishName: String,
        val ayahCount: Int,
        val revelation: String
    )

    private data class Metadata(
        val surahs: List<SurahMeta>,
        val juz: List<Marker>,
        val quarters: List<Marker>
    )

    private data class Marker(val index: Int, val surah: Int, val ayah: Int)

    private fun parseMetadata(xml: String): Metadata {
        val surahs = tagAttributes(xml, "sura").map { attrs ->
            SurahMeta(
                number = attrs.getValue("index").toInt(),
                arabicName = attrs.getValue("name"),
                transliteration = attrs.getValue("tname"),
                englishName = attrs.getValue("ename"),
                ayahCount = attrs.getValue("ayas").toInt(),
                revelation = attrs.getValue("type")
            )
        }
        return Metadata(
            surahs = surahs,
            juz = tagAttributes(xml, "juz").map { it.toMarker() },
            quarters = tagAttributes(xml, "quarter").map { it.toMarker() }
        )
    }

    private fun Map<String, String>.toMarker(): Marker {
        return Marker(
            index = getValue("index").toInt(),
            surah = getValue("sura").toInt(),
            ayah = getValue("aya").toInt()
        )
    }

    private fun markerAt(markers: List<Marker>, surah: Int, ayah: Int): Int {
        var current = markers.first().index
        for (marker in markers) {
            if (marker.surah < surah || (marker.surah == surah && marker.ayah <= ayah)) {
                current = marker.index
            } else {
                break
            }
        }
        return current
    }

    private fun tagAttributes(xml: String, tag: String): List<Map<String, String>> {
        val pattern = Regex("<$tag\\s+([^>]*?)/>")
        val attribute = Regex("""([\w:]+)="([^"]*)"""")
        return pattern.findAll(xml).map { match ->
            attribute.findAll(match.groupValues[1]).associate { it.groupValues[1] to it.groupValues[2] }
        }.toList()
    }
}
