package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.myloveapp.data.entity.SpecialDate
import kotlinx.coroutines.flow.Flow

@Dao
interface SpecialDateDao {
    @Insert
    suspend fun insert(date: SpecialDate): Long

    @Query("SELECT * FROM special_dates ORDER BY date ASC")
    fun getAll(): Flow<List<SpecialDate>>
}
