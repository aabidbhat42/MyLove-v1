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
import com.example.myloveapp.ai.local.AndroidHttpFetch
import com.example.myloveapp.ai.local.CompanionProvider
import com.example.myloveapp.ai.local.HttpFetch
import com.example.myloveapp.ai.local.LocalAiProvider
import com.example.myloveapp.ai.local.LocalGenerator
import com.example.myloveapp.ai.local.LocalModelStore
import com.example.myloveapp.ai.local.MediaPipeGenerator
import com.example.myloveapp.ai.local.ModelActivity
import com.example.myloveapp.ai.local.ModelController
import com.example.myloveapp.ai.local.ModelTransfer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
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
    fun provideLocalModelStore(@ApplicationContext context: Context): LocalModelStore {
        return LocalModelStore(File(context.filesDir, "models"))
    }

    @Provides
    @Singleton
    fun provideHttpFetch(): HttpFetch = AndroidHttpFetch()

    @Provides
    @Singleton
    fun provideModelTransfer(fetch: HttpFetch): ModelTransfer = ModelTransfer(fetch)

    @Provides
    @Singleton
    fun provideLocalGenerator(@ApplicationContext context: Context): LocalGenerator = MediaPipeGenerator(context)

    @Provides
    @Singleton
    fun provideModelActivity(controller: ModelController): ModelActivity = controller

    @Provides
    @Singleton
    fun provideLocalAiProvider(
        store: LocalModelStore,
        generator: LocalGenerator,
        activity: ModelActivity
    ): LocalAiProvider = LocalAiProvider(store, generator, activity)

    @Provides
    @Singleton
    fun provideHuggingFaceProvider(tokenStore: AiTokenStore): HuggingFaceProvider {
        return HuggingFaceProvider(
            tokenProvider = { tokenStore.currentToken() },
            transport = HttpUrlConnectionTransport()
        )
    }

    @Provides
    @Singleton
    fun provideAiProvider(
        local: LocalAiProvider,
        remote: HuggingFaceProvider,
        consentStore: AiConsentStore
    ): AiProvider = CompanionProvider(local, remote, consentStore)

    @Provides
    @Singleton
    fun provideAiCoordinator(provider: AiProvider, consentStore: AiConsentStore): AiCoordinator {
        return AiCoordinator(provider, consentStore)
    }
}
