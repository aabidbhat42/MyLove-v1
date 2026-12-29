package com.example.myloveapp.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.myloveapp.data.dao.CompanionMessageDao
import com.example.myloveapp.data.dao.MemoryDao
import com.example.myloveapp.data.dao.MoodDao
import com.example.myloveapp.data.dao.PeriodDao
import com.example.myloveapp.data.dao.SleepDao
import com.example.myloveapp.data.dao.SpecialDateDao
import com.example.myloveapp.data.dao.TasbihDao
import com.example.myloveapp.data.dao.SymptomDao
import com.example.myloveapp.data.entity.CompanionMessageEntity
import com.example.myloveapp.data.entity.Memory
import com.example.myloveapp.data.entity.MoodEntry
import com.example.myloveapp.data.entity.PeriodEntry
import com.example.myloveapp.data.entity.SleepEntry
import com.example.myloveapp.data.entity.SpecialDate
import com.example.myloveapp.data.entity.SymptomEntry
import com.example.myloveapp.data.entity.TasbihDailyEntity
import com.example.myloveapp.data.entity.TasbihDhikrEntity
import com.example.myloveapp.data.entity.TasbihSessionEntity

@Database(
    entities = [
        PeriodEntry::class,
        SymptomEntry::class,
        MoodEntry::class,
        SleepEntry::class,
        Memory::class,
        SpecialDate::class,
        CompanionMessageEntity::class,
        TasbihDhikrEntity::class,
        TasbihSessionEntity::class,
        TasbihDailyEntity::class
    ],
    version = 3,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun periodDao(): PeriodDao
    abstract fun symptomDao(): SymptomDao
    abstract fun moodDao(): MoodDao
    abstract fun sleepDao(): SleepDao
    abstract fun memoryDao(): MemoryDao
    abstract fun specialDateDao(): SpecialDateDao
    abstract fun companionMessageDao(): CompanionMessageDao
    abstract fun tasbihDao(): TasbihDao
}
