package com.example.myloveapp.di

import android.content.Context
import com.example.myloveapp.ai.AiConsentStore
import com.example.myloveapp.ai.AiCoordinator
import com.example.myloveapp.ai.AiProvider
import com.example.myloveapp.ai.AiTokenStore
import com.example.myloveapp.ai.AndroidKeystoreTokenCipher
import com.example.myloveapp.ai.EncryptedAiTokenStore
import com.example.myloveapp.ai.HttpUrlConnectionTransport
import com.example.myloveapp.ai.HuggingFaceProvider
import com.example.myloveapp.ai.LanguageIdentifier
import com.example.myloveapp.ai.LanguagePolicy
import com.example.myloveapp.ai.LinguaLanguageIdentifier
import com.example.myloveapp.ai.SharedPrefsCiphertextStore
import com.example.myloveapp.ai.TokenCipher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AiModule {
    @Provides
    @Singleton
    fun provideTokenCipher(): TokenCipher = AndroidKeystoreTokenCipher()

    @Provides
    @Singleton
    fun provideAiTokenStore(
        cipher: TokenCipher,
        @ApplicationContext context: Context
    ): AiTokenStore = EncryptedAiTokenStore(cipher, SharedPrefsCiphertextStore(context))

    @Provides
    @Singleton
    fun provideLanguageIdentifier(): LanguageIdentifier = LinguaLanguageIdentifier()

    @Provides
    @Singleton
    fun provideLanguagePolicy(identifier: LanguageIdentifier): LanguagePolicy = LanguagePolicy(identifier)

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
