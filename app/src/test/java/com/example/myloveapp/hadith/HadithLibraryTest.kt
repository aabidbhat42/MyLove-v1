package com.example.myloveapp.hadith

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HadithLibraryTest {
    private val library = HadithMerge.library(
        englishRows = listOf(
            EnglishHadithRow(10, "A title", "The English narration", "النص", "secret commentary", "", "Authentic", "Narrated by Bukhari", 1)
        ),
        arabicRows = listOf(
            ArabicHadithRow(10, "عنوان", "نص مختلف", "شرح", "", "صحيح", "رواه البخاري", "Bukhari 1", 2),
            ArabicHadithRow(11, "عربي فقط", "نص عربي", "", "", "حسن", "رواه مسلم", "", 1)
        ),
        englishCategories = listOf(HadithCategory(1, "Creed", 0), HadithCategory(2, "Faith", 1)),
        arabicCategories = listOf(HadithCategory(9, "زائد", 0)),
        links = listOf(2 to 10, 9 to 11)
    )

    @Test
    fun mergeKeepsTheEnglishEditionWordingAndDoesNotInventATranslation() {
        val bilingual = library.record(10)!!
        assertEquals("The English narration", bilingual.english)
        assertEquals("النص", bilingual.arabic)
        assertTrue(bilingual.arabicEditionDiffers)
        assertEquals("Authentic", bilingual.grade)
        assertEquals("Narrated by Bukhari", bilingual.attribution)
        assertEquals("Bukhari 1", bilingual.reference)
        val arabicOnly = library.record(11)!!
        assertNull(arabicOnly.english)
        assertEquals("حسن", arabicOnly.grade)
        assertEquals("رواه مسلم", arabicOnly.attribution)
    }

    @Test
    fun searchUsesTextNumberAndSourceButNotCommentary() {
        assertEquals(listOf(10), library.search("10").map { it.id })
        assertEquals(listOf(10), library.search("Bukhari").map { it.id })
        assertEquals(listOf(10), library.search("النص").map { it.id })
        assertTrue(library.search("secret commentary").isEmpty())
        assertEquals(listOf(10), library.inCategory(1).map { it.id })
        assertFalse(library.inCategory(1).any { it.id == 11 })
    }
}
