package com.example.myloveapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "sleep_entries")
data class SleepEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bedtime: LocalDateTime,
    val wakeTime: LocalDateTime,
    val quality: Int? = null, // 1-5
    val notes: String? = null
)
