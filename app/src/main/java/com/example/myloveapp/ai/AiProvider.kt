package com.example.myloveapp.ai

import kotlinx.coroutines.CancellationException

/**
 * Abstraction over any language model provider (Hugging Face Inference, local runtime, etc.).
 * Concrete implementations must never receive unrestricted database access.
 * Cancellation is cooperative via the calling coroutine.
 */
interface AiProvider {
    val name: String
    val isConfigured: Boolean
    val runsOnDevice: Boolean
        get() = false

    fun noteConsent(consent: AiConsent) {}

    suspend fun generate(request: AiRequest): AiResult

    suspend fun stream(request: AiRequest, onEvent: suspend (StreamEvent) -> Unit) {
        when (val result = generate(request)) {
            is AiResult.Success -> {
                onEvent(StreamEvent.Token(result.content))
                onEvent(StreamEvent.Done)
            }
            is AiResult.Failure -> onEvent(StreamEvent.Error(result.error))
        }
    }
}

data class AiRequest(
    val messages: List<ChatMessage>,
    val tools: List<AiTool> = emptyList(),
    val maxTokens: Int = 1024,
    val personalContext: PersonalContext? = null
)

data class ChatMessage(
    val role: String,
    val content: String
)

data class AiTool(
    val name: String,
    val description: String,
    val parametersSchema: String,
    val requiresConfirmation: Boolean = false,
    val transmitsPersonalData: Boolean = false
)

data class PersonalContext(
    val kind: PersonalDataKind,
    val summary: String,
    val kinds: Set<PersonalDataKind> = setOf(kind)
)

enum class PersonalDataKind {
    CYCLE,
    MOOD,
    SLEEP,
    MEMORY
}

sealed class AiResult {
    data class Success(
        val content: String,
        val toolCalls: List<ToolCall> = emptyList(),
        val sources: List<String> = emptyList()
    ) : AiResult()

    data class Failure(val error: AiError) : AiResult()
}

data class ToolCall(
    val name: String,
    val arguments: Map<String, String>
)

sealed class AiError {
    data object NotConfigured : AiError()
    data object ConsentRequired : AiError()
    data class Provider(val message: String) : AiError()
    data class Cancelled(val cause: CancellationException) : AiError()

    fun message(): String = when (this) {
        NotConfigured -> "Download the on-device model in Settings. A hosted model is used only if you turn that on separately."
        ConsentRequired -> "Consent is required before any personal data can be sent."
        is Provider -> message
        is Cancelled -> "Stopped."
    }
}
