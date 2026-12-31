package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.myloveapp.data.entity.PeriodEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface PeriodDao {
    @Insert
    suspend fun insert(entry: PeriodEntry): Long

    @Update
    suspend fun update(entry: PeriodEntry)

    @Query("SELECT * FROM period_entries ORDER BY startDate DESC")
    suspend fun getAllOnce(): List<PeriodEntry>

    @Query("SELECT * FROM period_entries ORDER BY startDate DESC")
    fun getAll(): Flow<List<PeriodEntry>>

    @Query("SELECT * FROM period_entries WHERE endDate IS NULL ORDER BY startDate DESC LIMIT 1")
    suspend fun getOpenPeriod(): PeriodEntry?

    @Query("DELETE FROM period_entries WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM period_entries")
    suspend fun deleteAll()
}
