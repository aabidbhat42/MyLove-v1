package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.myloveapp.data.entity.Memory
import kotlinx.coroutines.flow.Flow

@Dao
interface MemoryDao {
    @Insert
    suspend fun insert(memory: Memory): Long

    @Update
    suspend fun update(memory: Memory)

    @Query("SELECT * FROM memories ORDER BY memoryDate DESC, id DESC")
    fun observe(): Flow<List<Memory>>

    @Query("SELECT * FROM memories ORDER BY memoryDate DESC, id DESC")
    suspend fun all(): List<Memory>

    @Query("SELECT * FROM memories WHERE id = :id")
    suspend fun get(id: Long): Memory?

    @Query("SELECT id FROM memories WHERE contentHash = :hash AND contentHash != '' LIMIT 1")
    suspend fun idForHash(hash: String): Long?

    @Query("UPDATE memories SET albumId = NULL WHERE albumId = :albumId")
    suspend fun clearAlbum(albumId: Long)

    @Query("SELECT * FROM memories WHERE albumId = :albumId")
    suspend fun inAlbum(albumId: Long): List<Memory>

    @Query("DELETE FROM memories WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM memories WHERE albumId = :albumId")
    suspend fun deleteInAlbum(albumId: Long)
}
