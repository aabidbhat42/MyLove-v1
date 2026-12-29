package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.myloveapp.data.entity.SleepEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepDao {
    @Insert
    suspend fun insert(entry: SleepEntry): Long

    @Query("SELECT * FROM sleep_entries ORDER BY bedtime DESC")
    fun getAll(): Flow<List<SleepEntry>>
}
