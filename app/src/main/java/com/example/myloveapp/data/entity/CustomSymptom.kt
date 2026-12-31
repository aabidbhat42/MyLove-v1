package com.example.myloveapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_symptoms")
data class CustomSymptom(
    @PrimaryKey val key: String,
    val label: String,
    val category: String
)
