package com.example.myloveapp.di

import com.example.myloveapp.ai.AiConsentStore
import com.example.myloveapp.ai.AiCoordinator
import com.example.myloveapp.ai.AiProvider
import com.example.myloveapp.ai.UnavailableProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AiModule {
    @Provides
    @Singleton
    fun provideAiProvider(): AiProvider = UnavailableProvider()

    @Provides
    @Singleton
    fun provideAiCoordinator(provider: AiProvider, consentStore: AiConsentStore): AiCoordinator {
        return AiCoordinator(provider, consentStore)
    }
}
