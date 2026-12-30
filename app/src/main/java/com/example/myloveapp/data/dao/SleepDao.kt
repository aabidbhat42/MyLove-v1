package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.myloveapp.data.entity.SleepEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepDao {
    @Insert
    suspend fun insert(entry: SleepEntry): Long

    @Update
    suspend fun update(entry: SleepEntry)

    @Query("DELETE FROM sleep_entries WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM sleep_entries ORDER BY bedtime DESC")
    fun observe(): Flow<List<SleepEntry>>

    @Query("SELECT * FROM sleep_entries WHERE wakeTime IS NULL ORDER BY bedtime DESC LIMIT 1")
    suspend fun active(): SleepEntry?

    @Query("SELECT * FROM sleep_entries")
    suspend fun all(): List<SleepEntry>
}
