package com.example.myloveapp.quran

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranUserRepositoryTest {
    @Test
    fun bookmarkAndProgressSurviveReopening() = runBlocking {
        val store = MemoryQuranStore()
        val clock = ManualQuranClock(100)
        val repository = QuranRepository(TinySource, store, clock)
        assertTrue(repository.toggleBookmark(2, 255))
        clock.time = 200
        assertFalse(repository.toggleBookmark(2, 255))
        clock.time = 300
        assertTrue(repository.toggleBookmark(114, 6))
        repository.remember(36, 12)
        assertEquals(QuranPlace(36, 12, 300), repository.progress())
        assertEquals(listOf(QuranPlace(114, 6, 300)), repository.bookmarks())
        val reopened = QuranRepository(TinySource, store, clock)
        assertEquals(QuranPlace(36, 12, 300), reopened.progress())
        assertEquals(114, reopened.bookmarks().single().surah)
        reopened.removeBookmark(114, 6)
        assertTrue(reopened.bookmarks().isEmpty())
        assertEquals(QuranPlace(36, 12, 300), reopened.progress())
        assertEquals(1, store.otherTables["period_entries"])
        assertEquals(1, store.otherTables["tasbih_session"])
        assertNull(store.otherTables["quran_text"])
    }
}

private object TinySource : QuranSource {
    override fun load(): QuranCatalog {
        return QuranCatalog(
            surahs = emptyList(),
            ayahsBySurah = emptyMap(),
            notice = ""
        )
    }

    override fun loadTranslation(): QuranTranslation = QuranTranslation(emptyMap(), "")
}

private class ManualQuranClock(var time: Long) : QuranClock {
    override fun now(): Long = time
}

private class MemoryQuranStore : QuranUserStore {
    private val bookmarks = linkedMapOf<Pair<Int, Int>, QuranPlace>()
    private var progress: QuranPlace? = null
    val otherTables = linkedMapOf("period_entries" to 1, "tasbih_session" to 1)

    override suspend fun bookmarks(): List<QuranPlace> = bookmarks.values.reversed()

    override suspend fun saveBookmark(surah: Int, ayah: Int, savedAt: Long) {
        bookmarks[surah to ayah] = QuranPlace(surah, ayah, savedAt)
    }

    override suspend fun deleteBookmark(surah: Int, ayah: Int) {
        bookmarks.remove(surah to ayah)
    }

    override suspend fun progress(): QuranPlace? = progress

    override suspend fun saveProgress(surah: Int, ayah: Int, savedAt: Long) {
        progress = QuranPlace(surah, ayah, savedAt)
    }
}
