package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myloveapp.data.entity.QuranBookmarkEntity
import com.example.myloveapp.data.entity.QuranProgressEntity

@Dao
interface QuranDao {
    @Query("SELECT * FROM quran_bookmark ORDER BY createdAt DESC, id DESC")
    suspend fun bookmarks(): List<QuranBookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(row: QuranBookmarkEntity): Long

    @Query("DELETE FROM quran_bookmark WHERE surah = :surah AND ayah = :ayah")
    suspend fun deleteBookmark(surah: Int, ayah: Int)

    @Query("SELECT * FROM quran_progress WHERE id = 1")
    suspend fun progress(): QuranProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgress(row: QuranProgressEntity)
}
