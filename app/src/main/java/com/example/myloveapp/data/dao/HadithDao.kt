package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myloveapp.data.entity.HadithBookmarkEntity

@Dao
interface HadithDao {
    @Query("SELECT * FROM hadith_bookmark ORDER BY createdAt DESC")
    suspend fun bookmarks(): List<HadithBookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(row: HadithBookmarkEntity)

    @Query("DELETE FROM hadith_bookmark WHERE hadithId = :hadithId")
    suspend fun delete(hadithId: Int)
}
