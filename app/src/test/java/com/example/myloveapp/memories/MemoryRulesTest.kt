package com.example.myloveapp.memories

import com.example.myloveapp.data.entity.Album
import com.example.myloveapp.data.entity.Memory
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MemoryRulesTest {
    private val trip = Album(id = 1, name = "Trip", description = "", createdAt = 1)
    private val rows = listOf(
        memory(1, LocalDate.of(2024, 1, 2), "Winter", "Cold morning", "snow", album = 1),
        memory(2, LocalDate.of(2024, 3, 4), "Spring", "First flowers", "garden", album = null, favourite = true),
        memory(3, LocalDate.of(2023, 12, 1), "Older", "Quiet", "home", album = null)
    )

    @Test
    fun timelineSortsByDateAndSkipsEmptyMonths() {
        val months = MemoryRules.months(rows)
        assertEquals(listOf(2024 to 3, 2024 to 1, 2023 to 12), months.map { it.year to it.month })
        assertEquals(2, months.first().memories.first().id)
        assertFalse(months.any { it.month == 2 })
    }

    @Test
    fun searchFiltersTitleCaptionAlbumTagsDatesAndFavourites() {
        val byTitle = MemoryRules.filter(rows, listOf(trip), MemoryFilter(text = "winter"))
        assertEquals(listOf(1L), byTitle.map { it.id })
        val byCaption = MemoryRules.filter(rows, listOf(trip), MemoryFilter(text = "flowers"))
        assertEquals(listOf(2L), byCaption.map { it.id })
        val byAlbum = MemoryRules.filter(rows, listOf(trip), MemoryFilter(text = "trip"))
        assertEquals(listOf(1L), byAlbum.map { it.id })
        val byTag = MemoryRules.filter(rows, listOf(trip), MemoryFilter(text = "garden"))
        assertEquals(listOf(2L), byTag.map { it.id })
        val favourites = MemoryRules.filter(rows, listOf(trip), MemoryFilter(favourites = true))
        assertEquals(listOf(2L), favourites.map { it.id })
        val range = MemoryRules.filter(rows, listOf(trip), MemoryFilter(from = LocalDate.of(2024, 1, 1), to = LocalDate.of(2024, 2, 1)))
        assertEquals(listOf(1L), range.map { it.id })
        val loose = MemoryRules.filter(rows, listOf(trip), MemoryFilter(uncategorised = true))
        assertFalse(loose.any { it.albumId != null })
    }

    @Test
    fun albumDeletionKeepsPhotosUnlessAskedAndNamesDoNotClash() {
        val kept = MemoryRules.withoutAlbum(rows, 1)
        assertTrue(kept.first { it.id == 1L }.albumId == null)
        assertEquals("Cold morning", kept.first { it.id == 1L }.caption)
        assertTrue(MemoryRules.albumNameTaken(listOf(trip), " trip "))
        assertFalse(MemoryRules.albumNameTaken(listOf(trip), "Home"))
        assertFalse(MemoryRules.albumNameTaken(listOf(trip), "Trip", ignoringId = 1))
        assertEquals(listOf("snow"), MemoryText.tags(" snow, Snow, "))
    }

    @Test
    fun photoPathsDoNotUsePersonalNames() {
        assertTrue(MemoryPaths.isStored(MemoryPaths.storedPath("11111111-1111-1111-1111-111111111111", "jpg")))
        assertFalse(MemoryPaths.isSafe("memories/../secret.jpg"))
        assertFalse(MemoryPaths.isSafe("memories/Birthday.jpg"))
        assertEquals("jpg", MemoryPaths.extension("image/jpeg"))
        assertEquals("png", MemoryPaths.extension("image/png"))
        assertEquals("webp", MemoryPaths.extension("image/webp"))
        assertEquals(null, MemoryPaths.extension("image/heic"))
        assertEquals(null, MemoryPaths.extension("image/heif"))
        assertTrue(MemoryPaths.rejection("image/heic").contains("HEIC"))
        assertTrue(MemoryPaths.rejection("image/heif").contains("HEIF"))
        assertEquals("Use a JPEG, PNG, or WebP photo.", MemoryPaths.rejection("image/gif"))
    }

    private fun memory(id: Long, date: LocalDate, title: String, caption: String, tag: String, album: Long?, favourite: Boolean = false) =
        Memory(
            id = id,
            photoPath = "memories/11111111-1111-1111-1111-111111111111.jpg",
            memoryDate = date,
            caption = caption,
            albumId = album,
            title = title,
            tags = tag,
            favourite = favourite
        )
}
