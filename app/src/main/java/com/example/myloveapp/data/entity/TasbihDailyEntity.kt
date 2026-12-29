package com.example.myloveapp.data.entity

import androidx.room.Entity

@Entity(tableName = "tasbih_daily", primaryKeys = ["day", "dhikrId"])
data class TasbihDailyEntity(
    val day: String,
    val dhikrId: Long,
    val total: Int
)
