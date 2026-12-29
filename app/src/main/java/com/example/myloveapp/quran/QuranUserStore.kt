package com.example.myloveapp.quran

import com.example.myloveapp.data.dao.QuranDao
import com.example.myloveapp.data.entity.QuranBookmarkEntity
import com.example.myloveapp.data.entity.QuranProgressEntity
import javax.inject.Inject

data class QuranPlace(val surah: Int, val ayah: Int, val savedAt: Long)

interface QuranUserStore {
    suspend fun bookmarks(): List<QuranPlace>
    suspend fun saveBookmark(surah: Int, ayah: Int, savedAt: Long)
    suspend fun deleteBookmark(surah: Int, ayah: Int)
    suspend fun progress(): QuranPlace?
    suspend fun saveProgress(surah: Int, ayah: Int, savedAt: Long)
}

class RoomQuranUserStore @Inject constructor(
    private val dao: QuranDao
) : QuranUserStore {
    override suspend fun bookmarks(): List<QuranPlace> {
        return dao.bookmarks().map { QuranPlace(it.surah, it.ayah, it.createdAt) }
    }

    override suspend fun saveBookmark(surah: Int, ayah: Int, savedAt: Long) {
        dao.insertBookmark(QuranBookmarkEntity(surah = surah, ayah = ayah, createdAt = savedAt))
    }

    override suspend fun deleteBookmark(surah: Int, ayah: Int) {
        dao.deleteBookmark(surah, ayah)
    }

    override suspend fun progress(): QuranPlace? {
        return dao.progress()?.let { QuranPlace(it.surah, it.ayah, it.updatedAt) }
    }

    override suspend fun saveProgress(surah: Int, ayah: Int, savedAt: Long) {
        dao.saveProgress(QuranProgressEntity(id = 1, surah = surah, ayah = ayah, updatedAt = savedAt))
    }
}
