package com.example.myloveapp.ai

/**
 * Placeholder for Hugging Face Inference API or local model runtime.
 * In production this will use a user-supplied token or a secure backend proxy.
 * Never hard-code credentials.
 */
class HuggingFaceProvider(
    private val modelId: String = "Qwen/Qwen2.5-7B-Instruct",
    private val apiTokenProvider: () -> String? = { null }
) : AiProvider {

    override suspend fun generate(
        messages: List<ChatMessage>,
        tools: List<AiTool>,
        maxTokens: Int
    ): AiResponse {
        // TODO: Implement actual call to Hugging Face Inference API or local runtime
        return AiResponse(
            content = "AI provider not yet fully implemented. Model: $modelId",
            sources = emptyList()
        )
    }
}
