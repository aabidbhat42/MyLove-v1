package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.myloveapp.data.entity.PeriodEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface PeriodDao {
    @Insert
    suspend fun insert(entry: PeriodEntry): Long

    @Query("SELECT * FROM period_entries ORDER BY startDate DESC")
    fun getAll(): Flow<List<PeriodEntry>>

    @Query("SELECT * FROM period_entries WHERE startDate <= :date AND (endDate IS NULL OR endDate >= :date) LIMIT 1")
    suspend fun getEntryForDate(date: java.time.LocalDate): PeriodEntry?
}
