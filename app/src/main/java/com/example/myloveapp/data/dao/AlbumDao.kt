package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.myloveapp.data.entity.Album
import kotlinx.coroutines.flow.Flow

@Dao
interface AlbumDao {
    @Insert
    suspend fun insert(album: Album): Long

    @Update
    suspend fun update(album: Album)

    @Query("SELECT * FROM albums ORDER BY name COLLATE NOCASE ASC")
    fun observe(): Flow<List<Album>>

    @Query("SELECT * FROM albums")
    suspend fun all(): List<Album>

    @Query("SELECT * FROM albums WHERE id = :id")
    suspend fun get(id: Long): Album?

    @Query("DELETE FROM albums WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("UPDATE albums SET coverMemoryId = NULL WHERE coverMemoryId = :memoryId")
    suspend fun clearCover(memoryId: Long)
}
