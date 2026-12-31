package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myloveapp.data.entity.DailyCheckIn
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyCheckInDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: DailyCheckIn)

    @Query("SELECT * FROM daily_checkins ORDER BY date DESC")
    fun observe(): Flow<List<DailyCheckIn>>

    @Query("SELECT * FROM daily_checkins WHERE date = :date")
    suspend fun forDate(date: LocalDate): DailyCheckIn?

    @Query("DELETE FROM daily_checkins WHERE date = :date")
    suspend fun delete(date: LocalDate)

    @Query("DELETE FROM daily_checkins")
    suspend fun deleteAll()
}
