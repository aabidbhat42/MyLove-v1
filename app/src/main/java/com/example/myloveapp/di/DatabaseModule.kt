package com.example.myloveapp.di

import android.content.Context
import androidx.room.Room
import com.example.myloveapp.ai.ConversationStore
import com.example.myloveapp.ai.RoomConversationStore
import com.example.myloveapp.islam.RoomTasbihStore
import com.example.myloveapp.islam.TasbihStore
import com.example.myloveapp.quran.QuranUserStore
import com.example.myloveapp.quran.RoomQuranUserStore
import com.example.myloveapp.data.AppDatabase
import com.example.myloveapp.data.MIGRATION_1_2
import com.example.myloveapp.data.MIGRATION_2_3
import com.example.myloveapp.data.MIGRATION_3_4
import com.example.myloveapp.data.MIGRATION_4_5
import com.example.myloveapp.data.MIGRATION_5_6
import com.example.myloveapp.data.MIGRATION_6_7
import com.example.myloveapp.data.MIGRATION_7_8
import com.example.myloveapp.data.MIGRATION_8_9
import com.example.myloveapp.data.MIGRATION_9_10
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
import com.example.myloveapp.data.dao.CustomSymptomDao
import com.example.myloveapp.data.dao.SymptomDao
import com.example.myloveapp.data.dao.SymptomFavouriteDao
import com.example.myloveapp.data.dao.DuaDao
import com.example.myloveapp.data.dao.HadithDao
import com.example.myloveapp.data.dao.QuranDao
import com.example.myloveapp.data.dao.TasbihDao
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
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10)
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
    fun provideAlbumDao(database: AppDatabase): AlbumDao = database.albumDao()

    @Provides
    fun provideSpecialDateDao(database: AppDatabase): SpecialDateDao = database.specialDateDao()

    @Provides
    fun provideCompanionMessageDao(database: AppDatabase): CompanionMessageDao = database.companionMessageDao()

    @Provides
    fun provideTasbihDao(database: AppDatabase): TasbihDao = database.tasbihDao()

    @Provides
    @Singleton
    fun provideTasbihStore(dao: TasbihDao): TasbihStore = RoomTasbihStore(dao)

    @Provides
    fun provideQuranDao(database: AppDatabase): QuranDao = database.quranDao()

    @Provides
    fun provideHadithDao(database: AppDatabase): HadithDao = database.hadithDao()

    @Provides
    fun provideDuaDao(database: AppDatabase): DuaDao = database.duaDao()

    @Provides
    fun provideCareReminderDao(database: AppDatabase): CareReminderDao = database.careReminderDao()

    @Provides
    fun provideCycleProfileDao(database: AppDatabase): CycleProfileDao = database.cycleProfileDao()

    @Provides
    fun provideDailyCheckInDao(database: AppDatabase): DailyCheckInDao = database.dailyCheckInDao()

    @Provides
    fun provideCustomSymptomDao(database: AppDatabase): CustomSymptomDao = database.customSymptomDao()

    @Provides
    fun provideSymptomFavouriteDao(database: AppDatabase): SymptomFavouriteDao = database.symptomFavouriteDao()

    @Provides
    @Singleton
    fun provideQuranUserStore(dao: QuranDao): QuranUserStore = RoomQuranUserStore(dao)

    @Provides
    @Singleton
    fun provideConversationStore(dao: CompanionMessageDao): ConversationStore = RoomConversationStore(dao)
}

