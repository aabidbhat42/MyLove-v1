package com.example.myloveapp.ai

/**
 * Hugging Face Inference Providers chat client.
 * Token is supplied at runtime. Never hard-coded. Never logged.
 * Streaming uses the OpenAI-compatible SSE contract. Partial text is not a success.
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
        val body = HuggingFaceResponseParser.requestBody(modelId, withSystem(request), request.maxTokens, stream = false)
        return when (val outcome = transport.post(endpoint, token, body)) {
            is HttpOutcome.Success -> HuggingFaceResponseParser.parse(outcome.body)
            is HttpOutcome.HttpError -> AiResult.Failure(AiError.Provider(HuggingFaceResponseParser.errorForStatus(outcome.code)))
            is HttpOutcome.Network -> AiResult.Failure(AiError.Provider(outcome.message))
        }
    }

    override suspend fun stream(request: AiRequest, onEvent: suspend (StreamEvent) -> Unit) {
        val token = tokenProvider()?.takeIf { it.isNotBlank() }
            ?: return onEvent(StreamEvent.Error(AiError.NotConfigured))
        val body = HuggingFaceResponseParser.requestBody(modelId, withSystem(request), request.maxTokens, stream = true)
        val parser = SseParser()
        when (val outcome = transport.stream(endpoint, token, body) { chunk ->
            parser.feed(chunk).forEach { onEvent(it) }
        }) {
            is HttpOutcome.HttpError -> onEvent(StreamEvent.Error(AiError.Provider(HuggingFaceResponseParser.errorForStatus(outcome.code))))
            is HttpOutcome.Network -> onEvent(StreamEvent.Error(AiError.Provider(outcome.message)))
            is HttpOutcome.Success -> {
                parser.finish().forEach { onEvent(it) }
                if (!parser.sawDone) onEvent(StreamEvent.Error(AiError.Provider("The stream ended before completion.")))
                else if (!parser.sawToken) onEvent(StreamEvent.Error(AiError.Provider("Empty response.")))
            }
        }
    }

    private fun withSystem(request: AiRequest) =
        listOf(ChatMessage(role = "system", content = LanguagePolicy.SYSTEM_INSTRUCTION)) + request.messages
}
