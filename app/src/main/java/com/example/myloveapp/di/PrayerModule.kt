package com.example.myloveapp.di

import android.content.Context
import com.example.myloveapp.islam.AndroidDeviceLocationReader
import com.example.myloveapp.islam.DeviceLocationReader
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
}
