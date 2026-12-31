package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.myloveapp.data.entity.SymptomEntry
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface SymptomDao {
    @Insert
    suspend fun insert(entry: SymptomEntry): Long

    @Query("SELECT * FROM symptom_entries WHERE date = :date")
    fun getForDate(date: LocalDate): Flow<List<SymptomEntry>>

    @Query("SELECT * FROM symptom_entries ORDER BY date DESC")
    fun getAll(): Flow<List<SymptomEntry>>

    @Query("DELETE FROM symptom_entries WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM symptom_entries WHERE date = :date AND symptomType = :type")
    suspend fun deleteTypeOnDate(date: LocalDate, type: String)

    @Query("SELECT COUNT(*) FROM symptom_entries WHERE symptomType = :type")
    suspend fun countType(type: String): Int

    @Query("DELETE FROM symptom_entries")
    suspend fun deleteAll()
}
