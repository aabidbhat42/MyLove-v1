package com.example.myloveapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.myloveapp.data.entity.CareReminder
import kotlinx.coroutines.flow.Flow

@Dao
interface CareReminderDao {
    @Insert
    suspend fun insert(reminder: CareReminder): Long

    @Update
    suspend fun update(reminder: CareReminder)

    @Query("DELETE FROM care_reminders WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM care_reminders ORDER BY minutes ASC, id ASC")
    fun observe(): Flow<List<CareReminder>>

    @Query("SELECT * FROM care_reminders")
    suspend fun all(): List<CareReminder>
}
