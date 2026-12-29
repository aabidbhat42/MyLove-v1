package com.example.myloveapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasbih_session")
data class TasbihSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dhikrId: Long,
    val count: Int,
    val targetCount: Int,
    val startedAt: Long,
    val targetReachedAt: Long?,
    val endedAt: Long?,
    val updatedAt: Long,
    val lastIncrementAt: Long?
)
