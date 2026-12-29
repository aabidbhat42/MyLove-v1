package com.example.myloveapp.ai

/**
 * Honest provider used until a configured Hugging Face token or backend proxy is available.
 * Does not invent model responses.
 */
class UnavailableProvider(
    override val name: String = "Hugging Face / Qwen2.5-Instruct"
) : AiProvider {
    override val isConfigured: Boolean = false

    override suspend fun generate(request: AiRequest): AiResult {
        return AiResult.Failure(AiError.NotConfigured)
    }
}
