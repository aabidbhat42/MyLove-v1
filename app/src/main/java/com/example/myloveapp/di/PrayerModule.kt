package com.example.myloveapp.di

import android.content.Context
import com.example.myloveapp.islam.AndroidDeviceLocationReader
import com.example.myloveapp.islam.AndroidTasbihFeedback
import com.example.myloveapp.islam.DeviceLocationReader
import com.example.myloveapp.islam.SystemTasbihClock
import com.example.myloveapp.islam.TasbihClock
import com.example.myloveapp.islam.TasbihFeedback
import com.example.myloveapp.quran.AssetQuranSource
import com.example.myloveapp.quran.QuranClock
import com.example.myloveapp.quran.QuranSource
import com.example.myloveapp.quran.SystemQuranClock
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PrayerModule {
    @Provides
    @Singleton
    fun provideDeviceLocationReader(@ApplicationContext context: Context): DeviceLocationReader {
        return AndroidDeviceLocationReader(context)
    }

    @Provides
    @Singleton
    fun provideTasbihFeedback(@ApplicationContext context: Context): TasbihFeedback {
        return AndroidTasbihFeedback(context)
    }

    @Provides
    @Singleton
    fun provideTasbihClock(): TasbihClock = SystemTasbihClock()

    @Provides
    @Singleton
    fun provideQuranSource(@ApplicationContext context: Context): QuranSource = AssetQuranSource(context)

    @Provides
    @Singleton
    fun provideQuranClock(): QuranClock = SystemQuranClock()
}

