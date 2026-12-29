package com.example.myloveapp.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.myloveapp.data.entity.PeriodEntry
import com.example.myloveapp.data.entity.SymptomEntry
import com.example.myloveapp.data.entity.MoodEntry
import com.example.myloveapp.data.entity.SleepEntry
import com.example.myloveapp.data.entity.Memory
import com.example.myloveapp.data.entity.SpecialDate

@Database(
    entities = [
        PeriodEntry::class,
        SymptomEntry::class,
        MoodEntry::class,
        SleepEntry::class,
        Memory::class,
        SpecialDate::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    // DAOs will be added as features are implemented
}
