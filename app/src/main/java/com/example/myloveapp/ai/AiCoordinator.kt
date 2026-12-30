package com.example.myloveapp.ai

/**
 * Coordinates consent, routing, and the provider. UI and domain logic stay outside this class.
 * Consent is read from the store on each prepare call so settings changes apply immediately.
 */
class AiCoordinator(
    private val provider: AiProvider,
    private val consentStore: AiConsentStore
) {
    suspend fun prepare(userText: String): PreparedRequest {
        val decision = IntentRouter.route(userText)
        if (decision.blockReason != null) {
            return PreparedRequest.Blocked(decision)
        }

        val request = AiRequest(
            messages = listOf(ChatMessage(role = "user", content = userText)),
            tools = listOfNotNull(decision.tool),
            personalContext = personalContextFor(decision.intent, userText)
        )

        val consent = consentStore.current()
        provider.noteConsent(consent)
        val consentFailure = ConsentPolicy.check(request, consent, onDevice = onDevice(consent))
        if (consentFailure != null) {
            return PreparedRequest.ConsentDenied(decision, consentFailure)
        }

        return PreparedRequest.Ready(decision, request)
    }

    suspend fun execute(prepared: PreparedRequest.Ready): AiResult {
        val consent = consentStore.current()
        provider.noteConsent(consent)
        if (ConsentPolicy.check(prepared.request, consent, onDevice(consent)) != null) {
            return AiResult.Failure(AiError.ConsentRequired)
        }
        if (!provider.isConfigured) {
            return AiResult.Failure(AiError.NotConfigured)
        }
        return provider.generate(prepared.request)
    }

    suspend fun stream(prepared: PreparedRequest.Ready, onEvent: suspend (StreamEvent) -> Unit) {
        val consent = consentStore.current()
        provider.noteConsent(consent)
        if (ConsentPolicy.check(prepared.request, consent, onDevice(consent)) != null) {
            onEvent(StreamEvent.Error(AiError.ConsentRequired))
            return
        }
        if (!provider.isConfigured) {
            onEvent(StreamEvent.Error(AiError.NotConfigured))
            return
        }
        provider.stream(prepared.request, onEvent)
    }

    suspend fun stillAllowed(request: AiRequest): Boolean {
        val consent = consentStore.current()
        provider.noteConsent(consent)
        return ConsentPolicy.check(request, consent, onDevice(consent)) == null
    }

    private fun onDevice(consent: AiConsent): Boolean {
        return !consent.remoteCallsAllowed && provider.runsOnDevice
    }

    fun withFacts(prepared: PreparedRequest.Ready, facts: String): PreparedRequest.Ready {
        val question = prepared.request.messages.lastOrNull()?.content.orEmpty()
        val content = if (facts.isBlank()) {
            question
        } else {
            "Use only these recorded facts. Do not invent missing values. Call estimates estimates. Do not diagnose.\n" +
                facts.trim() + "\n\nUser question: " + question
        }
        return prepared.copy(
            request = prepared.request.copy(messages = listOf(ChatMessage(role = "user", content = content)))
        )
    }

    private fun personalContextFor(intent: Intent, text: String): PersonalContext? {
        if (intent == Intent.QURAN_LOOKUP || intent == Intent.HADITH_LOOKUP || intent == Intent.DUA_LOOKUP) {
            return null
        }
        val kinds = ContextPlan.categories(text).toMutableSet()
        when (intent) {
            Intent.CYCLE_STATUS, Intent.LOG_SYMPTOM -> kinds += PersonalDataKind.CYCLE
            else -> Unit
        }
        if (kinds.isEmpty()) return null
        val first = kinds.first()
        return PersonalContext(first, "", kinds)
    }
}

sealed class PreparedRequest {
    data class Ready(val decision: RouteDecision, val request: AiRequest) : PreparedRequest()
    data class Blocked(val decision: RouteDecision) : PreparedRequest()
    data class ConsentDenied(val decision: RouteDecision, val result: AiResult) : PreparedRequest()
}
