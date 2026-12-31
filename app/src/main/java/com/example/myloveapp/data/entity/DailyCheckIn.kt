package com.example.myloveapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "daily_checkins")
data class DailyCheckIn(
    @PrimaryKey val date: LocalDate,
    val flow: String? = null,
    val pain: Int? = null,
    val energy: String? = null,
    val discharge: String? = null,
    val sleepQuality: Int? = null,
    val appetite: String? = null,
    val exercise: String? = null,
    val wellbeing: Int? = null,
    val medication: String? = null,
    val supplements: String? = null,
    val activityNote: String? = null,
    val travel: Boolean = false,
    val illness: Boolean = false,
    val stress: Int? = null,
    val sleepMinutes: Int? = null,
    val notes: String? = null,
    val ovulationTest: String? = null,
    val hydration: String? = null,
    val basalTemperatureC: Double? = null,
    val sexualActivity: String? = null,
    val ovulationObservation: String? = null
)
