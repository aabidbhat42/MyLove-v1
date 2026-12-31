package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myloveapp.data.entity.CustomSymptom
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomSymptomDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(symptom: CustomSymptom)

    @Query("SELECT * FROM custom_symptoms ORDER BY label")
    fun observe(): Flow<List<CustomSymptom>>

    @Query("SELECT * FROM custom_symptoms WHERE key = :key")
    suspend fun find(key: String): CustomSymptom?

    @Query("DELETE FROM custom_symptoms WHERE key = :key")
    suspend fun delete(key: String)

    @Query("DELETE FROM custom_symptoms")
    suspend fun deleteAll()
}
