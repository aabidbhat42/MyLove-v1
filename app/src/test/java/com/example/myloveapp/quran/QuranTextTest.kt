package com.example.myloveapp.quran

import java.io.File
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranTextTest {
    private val catalog = load()

    @Test
    fun bundledFileIsTheVerifiedTanzilCopy() {
        val bytes = textFile().readBytes()
        assertEquals(
            "6933e133dd56db778c801bf738848454e43648105a151e8d84d86a7cae39ec5f",
            sha256(bytes)
        )
        assertEquals(
            "8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a",
            sha256(metaFile().readBytes())
        )
        assertTrue(catalog.notice.contains("Copyright (C) 2007-2026 Tanzil Project"))
        assertTrue(catalog.notice.contains("Creative Commons Attribution 3.0"))
        assertTrue(catalog.notice.contains("CHANGING IT IS NOT ALLOWED"))
    }

    @Test
    fun countsOrderingAndIdentifiersMatchTheSource() {
        assertEquals(114, catalog.surahs.size)
        assertEquals(6236, catalog.ayahCount)
        assertEquals((1..114).toList(), catalog.surahs.map { it.number })
        val seen = HashSet<String>()
        catalog.surahs.forEach { surah ->
            val numbers = catalog.ayahs(surah.number).map { it.number }
            assertEquals((1..surah.ayahCount).toList(), numbers)
            numbers.forEach { ayah ->
                assertTrue(seen.add("${surah.number}:$ayah"))
            }
        }
        assertEquals(6236, seen.size)
        assertEquals(7, catalog.surah(1)!!.ayahCount)
        assertEquals(286, catalog.surah(2)!!.ayahCount)
        assertEquals(129, catalog.surah(9)!!.ayahCount)
        assertEquals(6, catalog.surah(114)!!.ayahCount)
    }

    @Test
    fun arabicTextIsTheUnchangedSourceLine() {
        assertEquals("بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ", catalog.ayah(1, 1)!!.text)
        assertEquals("بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ الٓمٓ", catalog.ayah(2, 1)!!.text)
        assertEquals("بَرَآءَةٌ مِّنَ ٱللَّهِ وَرَسُولِهِۦٓ إِلَى ٱلَّذِينَ عَـٰهَدتُّم مِّنَ ٱلْمُشْرِكِينَ", catalog.ayah(9, 1)!!.text)
        assertEquals("مِنَ ٱلْجِنَّةِ وَٱلنَّاسِ", catalog.ayah(114, 6)!!.text)
        assertEquals("الفاتحة", catalog.surah(1)!!.arabicName)
        assertEquals("الناس", catalog.surah(114)!!.arabicName)
        assertEquals(1, catalog.ayah(1, 1)!!.juz)
        assertEquals(1, catalog.ayah(1, 1)!!.hizb)
        assertEquals(2, catalog.ayah(2, 142)!!.juz)
        catalog.ayahsBySurah.values.flatten().forEach { ayah ->
            assertFalse(ayah.text.any { it in 'A'..'Z' || it in 'a'..'z' })
        }
    }

    @Test
    fun navigationAndSearchUseSurahBoundaries() {
        assertNull(QuranText.previousSurah(1))
        assertEquals(2, QuranText.nextSurah(1))
        assertEquals(113, QuranText.previousSurah(114))
        assertNull(QuranText.nextSurah(114))
        val byNumber = QuranText.search(catalog, "114")
        assertTrue(byNumber.surahs.any { it.number == 114 })
        val byName = QuranText.search(catalog, "An-Naas")
        assertEquals(114, byName.surahs.single().number)
        val phrase = catalog.ayah(114, 6)!!.text
        val byArabic = QuranText.search(catalog, phrase)
        val hit = byArabic.ayahs.first { it.surah == 114 && it.number == 6 }
        assertEquals(phrase, hit.text)
    }

    private fun load(): QuranCatalog {
        return QuranText.parse(textFile().readLines(), metaFile().readText())
    }

    private fun textFile(): File {
        val direct = File("src/main/assets/quran/quran-uthmani.txt")
        if (direct.exists()) return direct
        return File("app/src/main/assets/quran/quran-uthmani.txt")
    }

    private fun metaFile(): File {
        val direct = File("src/main/assets/quran/quran-data.xml")
        if (direct.exists()) return direct
        return File("app/src/main/assets/quran/quran-data.xml")
    }

    private fun sha256(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }
}
