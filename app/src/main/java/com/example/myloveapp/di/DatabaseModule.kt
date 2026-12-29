package com.example.myloveapp.di

import android.content.Context
import androidx.room.Room
import com.example.myloveapp.data.AppDatabase
import com.example.myloveapp.data.dao.MemoryDao
import com.example.myloveapp.data.dao.MoodDao
import com.example.myloveapp.data.dao.PeriodDao
import com.example.myloveapp.data.dao.SleepDao
import com.example.myloveapp.data.dao.SpecialDateDao
import com.example.myloveapp.data.dao.SymptomDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "mylove.db"
        )
            // No fallbackToDestructiveMigration.
            // Future schema changes must ship an explicit Migration and be added here.
            .build()
    }

    @Provides
    fun providePeriodDao(database: AppDatabase): PeriodDao = database.periodDao()

    @Provides
    fun provideSymptomDao(database: AppDatabase): SymptomDao = database.symptomDao()

    @Provides
    fun provideMoodDao(database: AppDatabase): MoodDao = database.moodDao()

    @Provides
    fun provideSleepDao(database: AppDatabase): SleepDao = database.sleepDao()

    @Provides
    fun provideMemoryDao(database: AppDatabase): MemoryDao = database.memoryDao()

    @Provides
    fun provideSpecialDateDao(database: AppDatabase): SpecialDateDao = database.specialDateDao()
}
