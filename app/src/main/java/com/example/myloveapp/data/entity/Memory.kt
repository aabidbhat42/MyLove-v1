package com.example.myloveapp.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "memories",
    indices = [Index("albumId"), Index("memoryDate")]
)
data class Memory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val photoPath: String,
    val memoryDate: LocalDate,
    val caption: String? = null,
    val location: String? = null,
    val occasion: String? = null,
    val albumId: Long? = null,
    @ColumnInfo(defaultValue = "") val title: String = "",
    @ColumnInfo(defaultValue = "") val tags: String = "",
    @ColumnInfo(defaultValue = "0") val favourite: Boolean = false,
    @ColumnInfo(defaultValue = "") val contentHash: String = ""
)
