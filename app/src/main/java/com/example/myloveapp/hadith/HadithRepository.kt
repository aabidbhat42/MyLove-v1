package com.example.myloveapp.hadith

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.myloveapp.data.dao.HadithDao
import com.example.myloveapp.data.entity.HadithBookmarkEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Singleton
class HadithRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val bookmarks: HadithDao
) {
    private val lock = Mutex()
    private var cached: HadithLibrary? = null

    suspend fun library(): HadithLibrary {
        cached?.let { return it }
        return lock.withLock {
            cached ?: withContext(Dispatchers.IO) { readLibrary() }.also { cached = it }
        }
    }

    suspend fun bookmarkIds(): Set<Int> = bookmarks.bookmarks().map { it.hadithId }.toSet()

    suspend fun setBookmark(id: Int, saved: Boolean, savedAt: Long) {
        if (saved) bookmarks.save(HadithBookmarkEntity(id, savedAt)) else bookmarks.delete(id)
    }

    private fun readLibrary(): HadithLibrary {
        val english = open("en.sqlite")
        val arabic = open("ar.sqlite")
        english.use { en ->
            arabic.use { ar ->
                return HadithMerge.library(
                    englishRows = en.rows("SELECT id, title, hadeeth, hadeeth_ar, explanation, hints, grade, attribution, ar_version FROM hadeeths") { cursor ->
                        EnglishHadithRow(
                            id = cursor.getInt(0),
                            title = cursor.getString(1).orEmpty(),
                            english = cursor.getString(2).orEmpty(),
                            arabic = cursor.getString(3).orEmpty(),
                            explanation = cursor.getString(4).orEmpty(),
                            hints = cursor.getString(5).orEmpty(),
                            grade = cursor.getString(6).orEmpty(),
                            attribution = cursor.getString(7).orEmpty(),
                            version = cursor.getInt(8)
                        )
                    },
                    arabicRows = ar.rows("SELECT id, title, hadeeth, explanation, hints, grade, attribution, reference, version FROM hadeeths") { cursor ->
                        ArabicHadithRow(
                            id = cursor.getInt(0),
                            title = cursor.getString(1).orEmpty(),
                            arabic = cursor.getString(2).orEmpty(),
                            explanation = cursor.getString(3).orEmpty(),
                            hints = cursor.getString(4).orEmpty(),
                            grade = cursor.getString(5).orEmpty(),
                            attribution = cursor.getString(6).orEmpty(),
                            reference = cursor.getString(7).orEmpty(),
                            version = cursor.getInt(8)
                        )
                    },
                    englishCategories = en.categories(),
                    arabicCategories = ar.categories(),
                    links = en.links() + ar.links()
                )
            }
        }
    }

    private fun open(name: String): SQLiteDatabase {
        val directory = File(context.filesDir, "hadith").apply { mkdirs() }
        val expected = mapOf("en.sqlite" to 8003584L, "ar.sqlite" to 21651456L).getValue(name)
        val target = File(directory, name)
        if (!target.isFile || target.length() != expected) {
            if (target.exists()) target.delete()
            context.assets.open("hadith/$name").use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        }
        return SQLiteDatabase.openDatabase(target.path, null, SQLiteDatabase.OPEN_READONLY)
    }

    private fun SQLiteDatabase.categories(): List<HadithCategory> {
        return rows("SELECT id, title, parent_id FROM categories") { cursor ->
            HadithCategory(cursor.getInt(0), cursor.getString(1).orEmpty(), cursor.getInt(2))
        }
    }

    private fun SQLiteDatabase.links(): List<Pair<Int, Int>> {
        return rows("SELECT category_id, hadeeth_id FROM category_hadeeth") { cursor ->
            cursor.getInt(0) to cursor.getInt(1)
        }
    }

    private fun <T> SQLiteDatabase.rows(sql: String, map: (android.database.Cursor) -> T): List<T> {
        val cursor = rawQuery(sql, null)
        cursor.use {
            val values = mutableListOf<T>()
            while (it.moveToNext()) values += map(it)
            return values
        }
    }
}
