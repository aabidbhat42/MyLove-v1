package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.myloveapp.data.entity.Memory
import kotlinx.coroutines.flow.Flow

@Dao
interface MemoryDao {
    @Insert
    suspend fun insert(memory: Memory): Long

    @Query("SELECT * FROM memories ORDER BY memoryDate DESC")
    fun getAll(): Flow<List<Memory>>
}
