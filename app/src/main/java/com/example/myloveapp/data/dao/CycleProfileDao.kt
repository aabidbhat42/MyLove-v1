package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myloveapp.data.entity.CycleProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleProfileDao {
    @Query("SELECT * FROM cycle_profile WHERE id = 1")
    fun observe(): Flow<CycleProfile?>

    @Query("SELECT * FROM cycle_profile WHERE id = 1")
    suspend fun get(): CycleProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: CycleProfile)

    @Query("DELETE FROM cycle_profile")
    suspend fun deleteAll()
}
