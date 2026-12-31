package com.example.myloveapp.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "period_entries")
data class PeriodEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val flowIntensity: String? = null,
    val notes: String? = null,
    @ColumnInfo(defaultValue = "1")
    val datesExact: Boolean = true
)
