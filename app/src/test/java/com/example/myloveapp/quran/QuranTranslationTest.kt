package com.example.myloveapp.quran

import java.io.File
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranTranslationTest {
    private val translation = QuranTranslationText.parse(translationFile().readLines())
    private val catalog = QuranText.parse(arabicFile().readLines(), metaFile().readText())

    @Test
    fun fileIsTheClearQuranAllahEdition() {
        assertEquals(
            "138b00041d6013f2dd96e84038529044da53748e8c534942af37edd2a4ca3eb5",
            sha256(translationFile().readBytes())
        )
        assertTrue(translation.notice.contains("Talal Itani"))
        assertTrue(translation.notice.contains("CC BY-ND 4.0"))
        assertTrue(translation.notice.contains("Allah Edition"))
    }

    @Test
    fun everyArabicAyahHasOneUnchangedEnglishLine() {
        assertEquals(6236, translation.text.size)
        assertEquals(114, translation.text.keys.map { it.first }.toSet().size)
        assertTrue(QuranTranslationText.matches(catalog, translation))
        assertEquals("In the name of Allah, the Gracious, the Merciful.", translation.line(1, 1))
        assertEquals("Alif, Lam, Meem.", translation.line(2, 1))
        assertEquals("A declaration of immunity from Allah and His Messenger to the polytheists with whom you had made a treaty.", translation.line(9, 1))
        assertEquals("From among jinn and among people.”", translation.line(114, 6))
        assertFalse(translation.line(2, 1)!!.contains("In the name of Allah"))
        translation.text.values.forEach { assertTrue(it.isNotEmpty()) }
    }

    @Test
    fun englishSearchReturnsTheOriginalLine() {
        val phrase = translation.line(1, 1)!!
        val hits = QuranTranslationText.search(translation, phrase)
        val hit = hits.first { it.surah == 1 && it.ayah == 1 }
        assertEquals(phrase, hit.text)
        assertTrue(QuranTranslationText.search(translation, "1").isEmpty())
    }

    private fun translationFile(): File = asset("clearquran-allah-edition.txt")
    private fun arabicFile(): File = asset("quran-uthmani.txt")
    private fun metaFile(): File = asset("quran-data.xml")

    private fun asset(name: String): File {
        val direct = File("src/main/assets/quran/$name")
        if (direct.exists()) return direct
        return File("app/src/main/assets/quran/$name")
    }

    private fun sha256(bytes: ByteArray): String {
        return MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }
}
