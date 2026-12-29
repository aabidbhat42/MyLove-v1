package com.example.myloveapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "memories")
data class Memory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val photoPath: String, // private app storage path
    val memoryDate: LocalDate,
    val caption: String? = null,
    val location: String? = null,
    val occasion: String? = null,
    val albumId: Long? = null
)
