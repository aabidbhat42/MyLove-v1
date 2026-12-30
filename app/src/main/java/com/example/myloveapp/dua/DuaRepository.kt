package com.example.myloveapp.dua

import com.example.myloveapp.data.dao.DuaDao
import com.example.myloveapp.data.entity.DuaBookmarkEntity
import com.example.myloveapp.hadith.HadithRepository
import com.example.myloveapp.quran.QuranRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class DuaRepository @Inject constructor(
    private val quran: QuranRepository,
    private val hadith: HadithRepository,
    private val bookmarks: DuaDao
) {
    private val lock = Mutex()
    private var cached: List<DuaEntry>? = null

    suspend fun entries(): List<DuaEntry> {
        cached?.let { return it }
        return lock.withLock {
            cached ?: DuaCatalog.resolve(
                catalog = quran.catalog(),
                translation = quran.translation(),
                hadiths = hadith.library().records.associateBy { it.id }
            ).also { cached = it }
        }
    }

    suspend fun savedKeys(): Set<String> = bookmarks.bookmarks().map { it.duaKey }.toSet()

    suspend fun setSaved(key: String, saved: Boolean, savedAt: Long) {
        if (saved) bookmarks.save(DuaBookmarkEntity(key, savedAt)) else bookmarks.delete(key)
    }
}
