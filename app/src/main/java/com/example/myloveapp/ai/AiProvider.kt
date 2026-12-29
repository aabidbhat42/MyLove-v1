package com.example.myloveapp.ai

/**
 * Abstraction over any language model provider (Hugging Face Inference, local GGUF, etc.).
 * Concrete implementations must never receive unrestricted database access.
 */
interface AiProvider {
    suspend fun generate(
        messages: List<ChatMessage>,
        tools: List<AiTool> = emptyList(),
        maxTokens: Int = 1024
    ): AiResponse
}

data class ChatMessage(
    val role: String, // "system", "user", "assistant"
    val content: String
)

data class AiTool(
    val name: String,
    val description: String,
    val parametersSchema: String // JSON schema string
)

data class AiResponse(
    val content: String,
    val toolCalls: List<ToolCall> = emptyList(),
    val sources: List<String> = emptyList()
)

data class ToolCall(
    val name: String,
    val arguments: Map<String, Any>
)
