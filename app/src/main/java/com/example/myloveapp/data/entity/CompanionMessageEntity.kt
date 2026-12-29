package com.example.myloveapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "companion_messages")
data class CompanionMessageEntity(
    @PrimaryKey val id: Long,
    val author: String,
    val text: String,
    val interrupted: Boolean,
    val createdAt: Long
)
