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
            personalContext = personalContextFor(decision.intent)
        )

        val consentFailure = ConsentPolicy.check(request, consentStore.current())
        if (consentFailure != null) {
            return PreparedRequest.ConsentDenied(decision, consentFailure)
        }

        return PreparedRequest.Ready(decision, request)
    }

    suspend fun execute(prepared: PreparedRequest.Ready): AiResult {
        if (!provider.isConfigured) {
            return AiResult.Failure(AiError.NotConfigured)
        }
        return provider.generate(prepared.request)
    }

    suspend fun stream(prepared: PreparedRequest.Ready, onEvent: suspend (StreamEvent) -> Unit) {
        if (!provider.isConfigured) {
            onEvent(StreamEvent.Error("The companion model is not connected yet."))
            return
        }
        provider.stream(prepared.request, onEvent)
    }

    private fun personalContextFor(intent: Intent): PersonalContext? = when (intent) {
        Intent.CYCLE_STATUS -> PersonalContext(PersonalDataKind.CYCLE, "cycle status")
        Intent.LOG_SYMPTOM -> PersonalContext(PersonalDataKind.CYCLE, "symptom log")
        Intent.RELIGIOUS_CONTENT, Intent.GENERAL -> null
    }
}

sealed class PreparedRequest {
    data class Ready(val decision: RouteDecision, val request: AiRequest) : PreparedRequest()
    data class Blocked(val decision: RouteDecision) : PreparedRequest()
    data class ConsentDenied(val decision: RouteDecision, val result: AiResult) : PreparedRequest()
}
