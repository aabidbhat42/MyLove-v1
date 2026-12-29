package com.example.myloveapp.ai

/**
 * Hugging Face Inference provider for Qwen2.5-Instruct.
 * Token must come from the user or a backend proxy. Never hard-code credentials.
 * Returns NotConfigured until a real Inference client is implemented.
 */
class HuggingFaceProvider(
    private val modelId: String = "Qwen/Qwen2.5-7B-Instruct",
    private val apiTokenProvider: () -> String? = { null }
) : AiProvider {

    override val name: String = "Hugging Face / $modelId"

    override val isConfigured: Boolean
        get() = !apiTokenProvider().isNullOrBlank()

    override suspend fun generate(request: AiRequest): AiResult {
        if (!isConfigured) {
            return AiResult.Failure(AiError.NotConfigured)
        }
        // Real Inference API call is not implemented in this increment.
        return AiResult.Failure(AiError.Provider("Hugging Face Inference client is not implemented yet."))
    }
}
