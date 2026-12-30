package com.example.myloveapp.ai.local

import com.example.myloveapp.ai.AiConsent
import com.example.myloveapp.ai.AiConsentStore
import com.example.myloveapp.ai.AiProvider
import com.example.myloveapp.ai.AiRequest
import com.example.myloveapp.ai.AiResult
import com.example.myloveapp.ai.HuggingFaceProvider
import com.example.myloveapp.ai.StreamEvent

/**
 * Local inference is the default. The hosted Hugging Face provider is used only when
 * remote consent is on. A local failure never falls through to the network.
 */
class CompanionProvider(
    private val local: LocalAiProvider,
    private val remote: HuggingFaceProvider,
    private val consent: AiConsentStore
) : AiProvider {
    @Volatile
    private var remoteAllowed: Boolean = false

    override val runsOnDevice: Boolean
        get() = !remoteAllowed

    override val name: String
        get() = if (remoteAllowed) remote.name else local.name

    override val isConfigured: Boolean
        get() = if (remoteAllowed) remote.isConfigured else local.isConfigured

    override fun noteConsent(consent: AiConsent) {
        remoteAllowed = consent.remoteCallsAllowed
    }

    override suspend fun generate(request: AiRequest): AiResult {
        noteConsent(consent.current())
        return if (remoteAllowed) remote.generate(request) else local.generate(request)
    }

    override suspend fun stream(request: AiRequest, onEvent: suspend (StreamEvent) -> Unit) {
        noteConsent(consent.current())
        if (remoteAllowed) remote.stream(request, onEvent) else local.stream(request, onEvent)
    }
}
