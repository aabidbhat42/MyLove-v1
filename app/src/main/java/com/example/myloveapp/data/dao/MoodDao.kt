package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.myloveapp.data.entity.MoodEntry
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodDao {
    @Insert
    suspend fun insert(entry: MoodEntry): Long

    @Query("SELECT * FROM mood_entries WHERE date = :date LIMIT 1")
    fun getForDate(date: LocalDate): Flow<MoodEntry?>

    @Query("SELECT * FROM mood_entries ORDER BY date DESC")
    fun getAll(): Flow<List<MoodEntry>>

    @Query("DELETE FROM mood_entries WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM mood_entries WHERE date = :date")
    suspend fun deleteOnDate(date: LocalDate)

    @Query("DELETE FROM mood_entries")
    suspend fun deleteAll()
}
