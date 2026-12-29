package com.example.myloveapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasbih_dhikr")
data class TasbihDhikrEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val arabic: String?,
    val transliteration: String?,
    val meaning: String?,
    val targetCount: Int,
    val presetKey: String?,
    val createdAt: Long,
    val sortOrder: Int
)
