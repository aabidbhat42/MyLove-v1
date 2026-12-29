package com.example.myloveapp.quran

import android.content.Context
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface QuranSource {
    fun load(): QuranCatalog
}

class AssetQuranSource(
    private val context: Context
) : QuranSource {
    override fun load(): QuranCatalog {
        val text = context.assets.open("quran/quran-uthmani.txt").bufferedReader(Charsets.UTF_8).use { it.readLines() }
        val metadata = context.assets.open("quran/quran-data.xml").bufferedReader(Charsets.UTF_8).use { it.readText() }
        return QuranText.parse(text, metadata)
    }
}

interface QuranClock {
    fun now(): Long
}

class SystemQuranClock @Inject constructor() : QuranClock {
    override fun now(): Long = System.currentTimeMillis()
}

@Singleton
class QuranRepository @Inject constructor(
    private val source: QuranSource,
    private val users: QuranUserStore,
    private val clock: QuranClock
) {
    private val lock = Mutex()
    private var cached: QuranCatalog? = null

    suspend fun catalog(): QuranCatalog {
        cached?.let { return it }
        return lock.withLock {
            cached ?: source.load().also { cached = it }
        }
    }

    suspend fun bookmarks(): List<QuranPlace> = users.bookmarks()

    suspend fun progress(): QuranPlace? = users.progress()

    suspend fun toggleBookmark(surah: Int, ayah: Int): Boolean = lock.withLock {
        val existing = users.bookmarks().any { it.surah == surah && it.ayah == ayah }
        if (existing) {
            users.deleteBookmark(surah, ayah)
            false
        } else {
            users.saveBookmark(surah, ayah, clock.now())
            true
        }
    }

    suspend fun removeBookmark(surah: Int, ayah: Int) = lock.withLock {
        users.deleteBookmark(surah, ayah)
    }

    suspend fun remember(surah: Int, ayah: Int) = lock.withLock {
        users.saveProgress(surah, ayah, clock.now())
    }
}
