package com.example.myloveapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "mood_entries")
data class MoodEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: LocalDate,
    val moods: String, // comma-separated or JSON
    val intensity: Int? = null,
    val notes: String? = null
)
