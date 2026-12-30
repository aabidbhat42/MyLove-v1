package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.myloveapp.data.entity.SpecialDate
import kotlinx.coroutines.flow.Flow

@Dao
interface SpecialDateDao {
    @Insert
    suspend fun insert(date: SpecialDate): Long

    @Update
    suspend fun update(date: SpecialDate)

    @Query("SELECT * FROM special_dates ORDER BY date ASC")
    fun observe(): Flow<List<SpecialDate>>

    @Query("SELECT * FROM special_dates")
    suspend fun all(): List<SpecialDate>

    @Query("SELECT * FROM special_dates WHERE id = :id")
    suspend fun get(id: Long): SpecialDate?

    @Query("DELETE FROM special_dates WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("UPDATE special_dates SET linkedMemoryId = NULL, coverPath = NULL WHERE linkedMemoryId = :memoryId")
    suspend fun unlinkMemory(memoryId: Long)

    @Query("UPDATE special_dates SET linkedAlbumId = NULL WHERE linkedAlbumId = :albumId")
    suspend fun unlinkAlbum(albumId: Long)
}
