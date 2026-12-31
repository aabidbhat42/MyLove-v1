package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myloveapp.data.entity.SymptomFavourite
import kotlinx.coroutines.flow.Flow

@Dao
interface SymptomFavouriteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(favourite: SymptomFavourite)

    @Query("SELECT * FROM symptom_favourites")
    fun observe(): Flow<List<SymptomFavourite>>

    @Query("DELETE FROM symptom_favourites WHERE key = :key")
    suspend fun delete(key: String)

    @Query("DELETE FROM symptom_favourites")
    suspend fun deleteAll()
}
