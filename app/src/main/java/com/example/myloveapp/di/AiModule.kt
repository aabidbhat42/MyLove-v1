package com.example.myloveapp.di

import com.example.myloveapp.ai.AiConsentStore
import com.example.myloveapp.ai.AiCoordinator
import com.example.myloveapp.ai.AiProvider
import com.example.myloveapp.ai.AiTokenStore
import com.example.myloveapp.ai.HttpUrlConnectionTransport
import com.example.myloveapp.ai.HuggingFaceProvider
import com.example.myloveapp.data.preferences.UserPreferences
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
    fun provideAiTokenStore(preferences: UserPreferences): AiTokenStore = preferences

    @Provides
    @Singleton
    fun provideAiProvider(tokenStore: AiTokenStore): AiProvider {
        return HuggingFaceProvider(
            tokenProvider = { tokenStore.currentToken() },
            transport = HttpUrlConnectionTransport()
        )
    }

    @Provides
    @Singleton
    fun provideAiCoordinator(provider: AiProvider, consentStore: AiConsentStore): AiCoordinator {
        return AiCoordinator(provider, consentStore)
    }
}
