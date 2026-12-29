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

    suspend fun generate(request: AiRequest): AiResult
}

data class AiRequest(
    val messages: List<ChatMessage>,
    val tools: List<AiTool> = emptyList(),
    val maxTokens: Int = 1024,
    val personalContext: PersonalContext? = null
)

data class ChatMessage(
    val role: String, // "system", "user", "assistant"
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
    val summary: String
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
}
