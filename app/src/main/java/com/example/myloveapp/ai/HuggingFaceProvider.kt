package com.example.myloveapp.ai

/**
 * Hugging Face Inference Providers chat client.
 * Token is supplied at runtime. Never hard-coded. Never logged.
 */
class HuggingFaceProvider(
    private val modelId: String = HuggingFaceModels.SELECTED,
    private val tokenProvider: suspend () -> String?,
    private val transport: HuggingFaceTransport,
    private val endpoint: String = HuggingFaceModels.CHAT_ENDPOINT
) : AiProvider {

    override val name: String = "Hugging Face / $modelId"

    override val isConfigured: Boolean = true

    override suspend fun generate(request: AiRequest): AiResult {
        val token = tokenProvider()?.takeIf { it.isNotBlank() }
            ?: return AiResult.Failure(AiError.NotConfigured)

        val messages = listOf(
            ChatMessage(
                role = "system",
                content = "You are a private companion. Do not invent Quranic verses, Hadith, or religious rulings. Do not give medical diagnoses. Use only the conversation provided."
            )
        ) + request.messages

        val body = HuggingFaceResponseParser.requestBody(modelId, messages, request.maxTokens)
        return when (val outcome = transport.post(endpoint, token, body)) {
            is HttpOutcome.Success -> HuggingFaceResponseParser.parse(outcome.body)
            is HttpOutcome.HttpError -> AiResult.Failure(AiError.Provider(HuggingFaceResponseParser.errorForStatus(outcome.code)))
            is HttpOutcome.Network -> AiResult.Failure(AiError.Provider(outcome.message))
        }
    }
}
