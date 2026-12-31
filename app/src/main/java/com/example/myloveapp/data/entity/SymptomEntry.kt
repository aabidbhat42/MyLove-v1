package com.example.myloveapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "symptom_entries")
data class SymptomEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: LocalDate,
    val symptomType: String,
    val severity: Int,
    val notes: String? = null,
    val timeLabel: String? = null,
    val durationMinutes: Int? = null,
    @androidx.room.ColumnInfo(defaultValue = "0")
    val ongoing: Boolean = false
)
