package com.example.myloveapp.ai

import com.example.myloveapp.dua.DuaCatalog
import com.example.myloveapp.dua.DuaCategory
import com.example.myloveapp.dua.DuaRef
import com.example.myloveapp.hadith.HadithLibrary
import com.example.myloveapp.hadith.HadithRecord
import com.example.myloveapp.quran.QuranCatalog
import com.example.myloveapp.quran.QuranText
import com.example.myloveapp.quran.QuranTranslation
import com.example.myloveapp.quran.QuranTranslationText
import java.io.File
import java.sql.DriverManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReligiousRetrievalTest {
    private val catalog: QuranCatalog = QuranText.parse(lines("quran/quran-uthmani.txt"), text("quran/quran-data.xml"))
    private val translation: QuranTranslation = QuranTranslationText.parse(lines("quran/clearquran-allah-edition.txt"))

    @Test
    fun exactAyahIsTheBundledText() {
        val arabic = catalog.ayah(1, 1)!!.text
        val english = translation.line(1, 1)!!
        val answer = ReligiousRetrieval.quran(catalog, translation, "1:1")
        assertTrue(answer.contains(arabic))
        assertTrue(answer.contains(english))
        assertTrue(answer.contains("1:1"))
        assertTrue(answer.contains("Tanzil Uthmani text, unchanged"))
        assertTrue(answer.contains("Talal Itani, ClearQuran, unchanged"))
        assertFalse(answer.contains(catalog.ayah(114, 6)!!.text))
    }

    @Test
    fun surahAndAyahWordsUseTheSameStoredLine() {
        val answer = ReligiousRetrieval.quran(catalog, translation, "surah 2 ayah 255")
        assertTrue(answer.contains(catalog.ayah(2, 255)!!.text))
        assertTrue(answer.contains(translation.line(2, 255)!!))
        assertEquals(ReligiousRetrieval.NOT_FOUND, ReligiousRetrieval.quran(catalog, translation, "1:999"))
    }

    @Test
    fun surahNameDoesNotDumpOrRewriteTheText() {
        val byNumber = ReligiousRetrieval.quran(catalog, translation, "surah 114")
        assertTrue(byNumber.contains(catalog.surah(114)!!.englishName))
        assertTrue(byNumber.contains(catalog.surah(114)!!.transliteration))
        assertFalse(byNumber.contains(catalog.ayah(114, 6)!!.text))
        val byName = ReligiousRetrieval.quran(catalog, translation, "surah Al-Faatiha")
        assertTrue(byName.contains("The Opening"))
        assertFalse(byName.contains(catalog.ayah(1, 1)!!.text))
    }

    @Test
    fun englishAndArabicSearchReturnStoredLinesOnly() {
        val english = translation.line(2, 201)!!
        assertTrue(english.contains("goodness in this world"))
        val fromEnglish = ReligiousRetrieval.quran(catalog, translation, "quran goodness in this world")
        assertTrue(fromEnglish.contains(catalog.ayah(2, 201)!!.text))
        assertTrue(fromEnglish.contains(english))
        val arabic = catalog.ayah(114, 6)!!.text
        val fromArabic = ReligiousRetrieval.quran(catalog, translation, arabic)
        assertTrue(fromArabic.contains(arabic))
        assertTrue(fromArabic.contains("114:6"))
    }

    @Test
    fun hadithKeepsTheBundledWordingAndGrade() {
        val record = hadeeth(2750)
        val library = HadithLibrary(listOf(record), emptyList())
        val answer = ReligiousRetrieval.hadith(library, "hadith 2750")
        assertTrue(answer.contains(record.arabic))
        assertTrue(answer.contains(record.english!!))
        assertTrue(answer.contains("Grade, as worded by HadeethEnc: ${record.grade}"))
        assertTrue(answer.contains(record.attribution))
        assertFalse(answer.contains("Sahih al-Bukhari 1"))
        val snippet = record.english.take(16)
        val searched = ReligiousRetrieval.hadith(library, "find hadith about $snippet")
        assertTrue(searched.contains("Search matches"))
        assertTrue(searched.contains(record.arabic))
        assertFalse(answer.contains("Search matches"))
        assertEquals(ReligiousRetrieval.NOT_FOUND, ReligiousRetrieval.hadith(library, "hadith 12"))
        assertEquals(ReligiousRetrieval.NOT_FOUND, ReligiousRetrieval.hadith(library, "hadith 999999"))
    }

    @Test
    fun duaUsesResolvedEntriesAndDoesNotInventOne() {
        val entries = DuaCatalog.resolve(catalog, translation, duaHadiths())
        val ayah = entries.first { it.key == "quran-2-201" }
        val answer = ReligiousRetrieval.dua(entries, "dua 2:201")
        assertTrue(answer.contains(ayah.arabic))
        assertTrue(answer.contains(ayah.english))
        assertFalse(answer.contains("Search matches"))
        assertEquals(catalog.ayah(2, 201)!!.text, ayah.arabic)
        val morning = ReligiousRetrieval.dua(entries, "morning dua")
        assertTrue(morning.contains("Search matches"))
        val morningArabic = entries.filter { DuaCategory.MORNING in it.categories }.map { it.arabic }
        assertTrue(morningArabic.any { morning.contains(it) })
        assertEquals(
            ReligiousRetrieval.NOT_FOUND,
            ReligiousRetrieval.dua(entries, "dua transliteration that was never bundled")
        )
    }

    private fun hadeeth(id: Int): HadithRecord {
        Class.forName("org.sqlite.JDBC")
        val connection = DriverManager.getConnection("jdbc:sqlite:${asset("hadith/en.sqlite").absolutePath}")
        connection.use { db ->
            val rows = db.createStatement().executeQuery(
                "SELECT id, title, hadeeth, hadeeth_ar, grade, attribution FROM hadeeths WHERE id = $id"
            )
            rows.use {
                check(it.next())
                return HadithRecord(
                    id = it.getInt(1),
                    title = it.getString(2),
                    arabic = it.getString(4),
                    english = it.getString(3),
                    explanation = "",
                    hints = "",
                    grade = it.getString(5),
                    attribution = it.getString(6),
                    reference = "",
                    version = 0,
                    englishEdition = true,
                    arabicEditionDiffers = false,
                    categoryIds = emptyList()
                )
            }
        }
    }

    private fun duaHadiths(): Map<Int, HadithRecord> {
        return DuaCatalog.refs.filterIsInstance<DuaRef.Hadith>().associate { ref ->
            ref.hadithId to hadeeth(ref.hadithId)
        }
    }

    private fun lines(name: String) = asset(name).readLines()
    private fun text(name: String) = asset(name).readText()

    private fun asset(name: String): File {
        val direct = File("src/main/assets/$name")
        if (direct.exists()) return direct
        return File("app/src/main/assets/$name")
    }
}
