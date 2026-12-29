package com.example.myloveapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "special_dates")
data class SpecialDate(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val date: LocalDate,
    val type: String, // birthday, anniversary, custom
    val recurrence: String? = null,
    val description: String? = null
)
