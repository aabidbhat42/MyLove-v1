package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myloveapp.data.entity.DuaBookmarkEntity

@Dao
interface DuaDao {
    @Query("SELECT * FROM dua_bookmark ORDER BY createdAt DESC")
    suspend fun bookmarks(): List<DuaBookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(row: DuaBookmarkEntity)

    @Query("DELETE FROM dua_bookmark WHERE duaKey = :duaKey")
    suspend fun delete(duaKey: String)
}
