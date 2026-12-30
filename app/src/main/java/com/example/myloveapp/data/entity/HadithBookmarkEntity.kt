package com.example.myloveapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hadith_bookmark")
data class HadithBookmarkEntity(
    @PrimaryKey val hadithId: Int,
    val createdAt: Long
)
