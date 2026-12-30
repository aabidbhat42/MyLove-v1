package com.example.myloveapp.hadith

import java.io.File
import java.security.MessageDigest
import java.sql.DriverManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HadithAssetTest {
    @Test
    fun bundledFilesMatchTheHadeethEncEditions() {
        assertEquals("20e794ba8a0549dee3e08f3ab96dcd80b467e681ab165839faee3b30dfd9cabb", sha(asset("en.sqlite")))
        assertEquals("0eaec8283524c4d2bf9fb8cf1d0c0a77c753d472ac962cb51413a2c3cd8da70a", sha(asset("ar.sqlite")))
        val library = load()
        assertEquals(2328, library.records.count { it.englishEdition })
        assertEquals(1254, library.records.count { !it.englishEdition })
        assertEquals(2, library.records.count { it.arabicEditionDiffers })
        val record = library.record(2750)!!
        assertEquals("Authentic hadith", record.grade)
        assertEquals("Narrated by Bukhari", record.attribution)
        assertTrue(record.english!!.startsWith("As-Sā’ib ibn Yazīd"))
        assertTrue(record.arabic.startsWith("عن السَّائب بن يزيد"))
        assertTrue(record.reference.isNotBlank())
        assertFalse(record.grade.isBlank())
        assertTrue(library.inCategory(3).isNotEmpty())
        assertTrue(library.search("2750").any { it.id == 2750 })
        assertTrue(library.records.filter { it.englishEdition }.all { it.grade.isNotBlank() && it.attribution.isNotBlank() })
    }

    private fun load(): HadithLibrary {
        Class.forName("org.sqlite.JDBC")
        val english = readEdition(asset("en.sqlite"), english = true)
        val arabic = readEdition(asset("ar.sqlite"), english = false)
        return HadithMerge.library(
            englishRows = english.englishRows,
            arabicRows = arabic.arabicRows,
            englishCategories = english.categories,
            arabicCategories = arabic.categories,
            links = english.links + arabic.links
        )
    }

    private class Edition(
        val englishRows: List<EnglishHadithRow>,
        val arabicRows: List<ArabicHadithRow>,
        val categories: List<HadithCategory>,
        val links: List<Pair<Int, Int>>
    )

    private fun readEdition(file: File, english: Boolean): Edition {
        val connection = DriverManager.getConnection("jdbc:sqlite:${file.absolutePath}")
        connection.use { db ->
            val categories = mutableListOf<HadithCategory>()
            db.createStatement().executeQuery("SELECT id, title, parent_id FROM categories").use { rows ->
                while (rows.next()) categories += HadithCategory(rows.getInt(1), rows.getString(2), rows.getInt(3))
            }
            val links = mutableListOf<Pair<Int, Int>>()
            db.createStatement().executeQuery("SELECT category_id, hadeeth_id FROM category_hadeeth").use { rows ->
                while (rows.next()) links += rows.getInt(1) to rows.getInt(2)
            }
            val englishRows = mutableListOf<EnglishHadithRow>()
            val arabicRows = mutableListOf<ArabicHadithRow>()
            if (english) {
                db.createStatement().executeQuery(
                    "SELECT id, title, hadeeth, hadeeth_ar, explanation, hints, grade, attribution, ar_version FROM hadeeths"
                ).use { rows ->
                    while (rows.next()) {
                        englishRows += EnglishHadithRow(
                            rows.getInt(1),
                            rows.getString(2),
                            rows.getString(3),
                            rows.getString(4),
                            rows.getString(5).orEmpty(),
                            rows.getString(6).orEmpty(),
                            rows.getString(7),
                            rows.getString(8),
                            rows.getInt(9)
                        )
                    }
                }
            } else {
                db.createStatement().executeQuery(
                    "SELECT id, title, hadeeth, explanation, hints, grade, attribution, reference, version FROM hadeeths"
                ).use { rows ->
                    while (rows.next()) {
                        arabicRows += ArabicHadithRow(
                            rows.getInt(1),
                            rows.getString(2),
                            rows.getString(3),
                            rows.getString(4).orEmpty(),
                            rows.getString(5).orEmpty(),
                            rows.getString(6),
                            rows.getString(7),
                            rows.getString(8).orEmpty(),
                            rows.getInt(9)
                        )
                    }
                }
            }
            return Edition(englishRows, arabicRows, categories, links)
        }
    }

    private fun asset(name: String): File {
        val direct = File("src/main/assets/hadith/$name")
        if (direct.exists()) return direct
        return File("app/src/main/assets/hadith/$name")
    }

    private fun sha(file: File): String {
        return MessageDigest.getInstance("SHA-256").digest(file.readBytes()).joinToString("") { "%02x".format(it) }
    }
}
