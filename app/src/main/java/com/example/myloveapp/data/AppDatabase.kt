package com.example.myloveapp.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.myloveapp.data.dao.CareReminderDao
import com.example.myloveapp.data.dao.CycleProfileDao
import com.example.myloveapp.data.dao.DailyCheckInDao
import com.example.myloveapp.data.dao.CompanionMessageDao
import com.example.myloveapp.data.dao.AlbumDao
import com.example.myloveapp.data.dao.MemoryDao
import com.example.myloveapp.data.dao.MoodDao
import com.example.myloveapp.data.dao.PeriodDao
import com.example.myloveapp.data.dao.SleepDao
import com.example.myloveapp.data.dao.SpecialDateDao
import com.example.myloveapp.data.dao.DuaDao
import com.example.myloveapp.data.dao.HadithDao
import com.example.myloveapp.data.dao.QuranDao
import com.example.myloveapp.data.dao.TasbihDao
import com.example.myloveapp.data.dao.CustomSymptomDao
import com.example.myloveapp.data.dao.SymptomDao
import com.example.myloveapp.data.dao.SymptomFavouriteDao
import com.example.myloveapp.data.entity.CareReminder
import com.example.myloveapp.data.entity.CycleProfile
import com.example.myloveapp.data.entity.DailyCheckIn
import com.example.myloveapp.data.entity.CompanionMessageEntity
import com.example.myloveapp.data.entity.Album
import com.example.myloveapp.data.entity.Memory
import com.example.myloveapp.data.entity.MoodEntry
import com.example.myloveapp.data.entity.PeriodEntry
import com.example.myloveapp.data.entity.SleepEntry
import com.example.myloveapp.data.entity.SpecialDate
import com.example.myloveapp.data.entity.CustomSymptom
import com.example.myloveapp.data.entity.SymptomEntry
import com.example.myloveapp.data.entity.SymptomFavourite
import com.example.myloveapp.data.entity.DuaBookmarkEntity
import com.example.myloveapp.data.entity.HadithBookmarkEntity
import com.example.myloveapp.data.entity.QuranBookmarkEntity
import com.example.myloveapp.data.entity.QuranProgressEntity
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
        Album::class,
        SpecialDate::class,
        CompanionMessageEntity::class,
        CareReminder::class,
        TasbihDhikrEntity::class,
        TasbihSessionEntity::class,
        TasbihDailyEntity::class,
        QuranBookmarkEntity::class,
        QuranProgressEntity::class,
        HadithBookmarkEntity::class,
        DuaBookmarkEntity::class,
        CycleProfile::class,
        DailyCheckIn::class,
        CustomSymptom::class,
        SymptomFavourite::class
    ],
    version = 10,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun periodDao(): PeriodDao
    abstract fun symptomDao(): SymptomDao
    abstract fun moodDao(): MoodDao
    abstract fun sleepDao(): SleepDao
    abstract fun memoryDao(): MemoryDao
    abstract fun albumDao(): AlbumDao
    abstract fun specialDateDao(): SpecialDateDao
    abstract fun companionMessageDao(): CompanionMessageDao
    abstract fun tasbihDao(): TasbihDao
    abstract fun quranDao(): QuranDao
    abstract fun hadithDao(): HadithDao
    abstract fun duaDao(): DuaDao
    abstract fun careReminderDao(): CareReminderDao
    abstract fun cycleProfileDao(): CycleProfileDao
    abstract fun dailyCheckInDao(): DailyCheckInDao
    abstract fun customSymptomDao(): CustomSymptomDao
    abstract fun symptomFavouriteDao(): SymptomFavouriteDao
}
