package com.example.myloveapp.dua

import com.example.myloveapp.hadith.HadithRecord
import com.example.myloveapp.quran.QuranText
import com.example.myloveapp.quran.QuranTranslationText
import java.io.File
import java.sql.DriverManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DuaCatalogTest {
    private val catalog = QuranText.parse(lines("quran/quran-uthmani.txt"), text("quran/quran-data.xml"))
    private val translation = QuranTranslationText.parse(lines("quran/clearquran-allah-edition.txt"))
    private val entries = DuaCatalog.resolve(catalog, translation, hadiths())

    @Test
    fun everyEntryUsesUnchangedSourceText() {
        assertEquals(27, entries.size)
        val ayah = entries.first { it.key == "quran-2-201" }
        assertEquals(catalog.ayah(2, 201)!!.text, ayah.arabic)
        assertEquals(translation.line(2, 201), ayah.english)
        assertNull(ayah.grade)
        assertTrue(ayah.english.startsWith("And among them is he who says"))
        val range = entries.first { it.key == "quran-20-25" }
        assertTrue(range.arabic.startsWith(catalog.ayah(20, 25)!!.text))
        assertTrue(range.arabic.endsWith(catalog.ayah(20, 28)!!.text))
        entries.filter { it.key.startsWith("quran-") }.forEach { assertNull(it.grade) }
        entries.filter { it.key.startsWith("hadith-") }.forEach {
            assertFalse(it.grade.isNullOrBlank())
            assertFalse(it.english.isBlank())
            assertFalse(it.arabic.isBlank())
        }
    }

    @Test
    fun categoriesAndSearchStayInsideTheVerifiedSet() {
        val morning = DuaCatalog.inCategory(entries, DuaCategory.MORNING).map { it.key }
        assertTrue(morning.containsAll(listOf("hadith-5490", "hadith-5485")))
        assertFalse(morning.contains("hadith-6034"))
        assertEquals(listOf("quran-2-201"), DuaCatalog.search(entries, "goodness in this world").map { it.key })
        assertTrue(DuaCatalog.search(entries, "transliteration that was never bundled").isEmpty())
        assertEquals(12, DuaCatalog.refs.count { it is DuaRef.Hadith })
        assertEquals(15, DuaCatalog.refs.count { it is DuaRef.Quran })
    }

    private fun hadiths(): Map<Int, HadithRecord> {
        Class.forName("org.sqlite.JDBC")
        val ids = DuaCatalog.refs.filterIsInstance<DuaRef.Hadith>().map { it.hadithId }
        val connection = DriverManager.getConnection("jdbc:sqlite:${asset("hadith/en.sqlite").absolutePath}")
        val records = mutableMapOf<Int, HadithRecord>()
        connection.use { db ->
            ids.forEach { id ->
                val rows = db.createStatement().executeQuery(
                    "SELECT id, title, hadeeth, hadeeth_ar, grade, attribution FROM hadeeths WHERE id = $id"
                )
                rows.use {
                    assertTrue("Missing HadeethEnc $id", it.next())
                    records[id] = HadithRecord(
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
        return records
    }

    private fun lines(name: String) = asset(name).readLines()
    private fun text(name: String) = asset(name).readText()

    private fun asset(name: String): File {
        val direct = File("src/main/assets/$name")
        if (direct.exists()) return direct
        return File("app/src/main/assets/$name")
    }
}
