package com.example.myloveapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "care_reminders")
data class CareReminder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val minutes: Int,
    val daysMask: Int,
    val enabled: Boolean
)
