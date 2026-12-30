package com.example.myloveapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dua_bookmark")
data class DuaBookmarkEntity(
    @PrimaryKey val duaKey: String,
    val createdAt: Long
)
