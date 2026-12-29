package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.myloveapp.data.entity.PeriodEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface PeriodDao {
    @Insert
    suspend fun insert(entry: PeriodEntry): Long

    @Update
    suspend fun update(entry: PeriodEntry)

    @Query("SELECT * FROM period_entries ORDER BY startDate DESC")
    fun getAll(): Flow<List<PeriodEntry>>

    @Query("SELECT * FROM period_entries WHERE endDate IS NULL ORDER BY startDate DESC LIMIT 1")
    suspend fun getOpenPeriod(): PeriodEntry?

    @Query("SELECT * FROM period_entries WHERE startDate <= :date AND (endDate IS NULL OR endDate >= :date) LIMIT 1")
    suspend fun getEntryForDate(date: LocalDate): PeriodEntry?
}
