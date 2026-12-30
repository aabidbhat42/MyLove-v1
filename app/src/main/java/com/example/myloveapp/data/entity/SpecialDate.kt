package com.example.myloveapp.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "special_dates")
data class SpecialDate(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val date: LocalDate,
    val type: String,
    val recurrence: String? = null,
    val description: String? = null,
    @ColumnInfo(defaultValue = "0") val reminderEnabled: Boolean = false,
    @ColumnInfo(defaultValue = "0") val reminderDaysBefore: Int = 0,
    val linkedMemoryId: Long? = null,
    val linkedAlbumId: Long? = null,
    val coverPath: String? = null
)
