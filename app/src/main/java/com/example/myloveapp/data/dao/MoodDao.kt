package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.myloveapp.data.entity.MoodEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodDao {
    @Insert
    suspend fun insert(entry: MoodEntry): Long

    @Query("SELECT * FROM mood_entries WHERE date = :date LIMIT 1")
    fun getForDate(date: java.time.LocalDate): Flow<MoodEntry?>

    @Query("SELECT * FROM mood_entries ORDER BY date DESC")
    fun getAll(): Flow<List<MoodEntry>>
}
