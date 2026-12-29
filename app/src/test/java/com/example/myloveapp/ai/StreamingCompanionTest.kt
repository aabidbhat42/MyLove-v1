package com.example.myloveapp.ai

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamingCompanionTest {

    private class ChunkTransport(private val chunks: List<String>, private val outcome: HttpOutcome = HttpOutcome.Success("")) : HuggingFaceTransport {
        var calls = 0
        override suspend fun post(url: String, token: String, body: String) = outcome
        override suspend fun stream(url: String, token: String, body: String, onChunk: suspend (String) -> Unit): HttpOutcome {
            calls += 1
            chunks.forEach { onChunk(it) }
            return outcome
        }
    }

    private fun interactor(transport: HuggingFaceTransport, consent: AiConsent = AiConsent(remoteCallsAllowed = true)) =
        CompanionInteractor(
            AiCoordinator(HuggingFaceProvider(tokenProvider = { "hf_test" }, transport = transport), InMemoryAiConsentStore(consent)),
            { "unused" },
            { },
            LanguagePolicy(object : LanguageIdentifier {
                override fun identify(text: String) = Identification("ENGLISH", 0.95, 0.05)
            })
        )

    @Test
    fun incrementalTokens_areDelivered() = runBlocking {
        val transport = ChunkTransport(listOf(
            "data: {\"choices\":[{\"delta\":{\"content\":\"Hello\"}}]}\n",
            "data: {\"choices\":[{\"delta\":{\"content\":\" there\"}}]}\n",
            "data: [DONE]\n"
        ))
        val updates = mutableListOf<String>()
        val result = interactor(transport).send(CompanionState(), "Help me organise my day.") { updates += it.messages.last().text }
        assertEquals("Hello there", result.messages.last().text)
        assertTrue(updates.contains("Hello"))
        assertFalse(result.messages.last().interrupted)
        assertFalse(result.isLoading)
        assertFalse(result.providerUnavailable)
    }

    @Test
    fun emptyStream_isNotSuccess() = runBlocking {
        val transport = ChunkTransport(listOf("data: [DONE]\n"))
        val result = interactor(transport).send(CompanionState(), "Help me organise my day.")
        assertEquals("Empty response.", result.messages.last().text)
    }

    @Test
    fun networkFailureAfterPartial_keepsTextAndIsNotComplete() = runBlocking {
        val transport = ChunkTransport(
            listOf("data: {\"choices\":[{\"delta\":{\"content\":\"Hello\"}}]}\n"),
            HttpOutcome.Network("The request could not be completed.")
        )
        val result = interactor(transport).send(CompanionState(), "Help me organise my day.")
        assertEquals("Hello", result.messages.last().text)
        assertTrue(result.messages.last().interrupted)
        assertEquals("The request could not be completed.", result.error)
    }

    @Test
    fun cancellation_preservesReceivedText() {
        val loading = CompanionState(
            isLoading = true,
            messages = listOf(
                ConversationMessage(1, MessageAuthor.USER, "hi"),
                ConversationMessage(2, MessageAuthor.COMPANION, "Hel")
            )
        )
        val result = interactor(ChunkTransport(emptyList())).cancel(loading)
        assertEquals("Hel", result.messages.last().text)
        assertTrue(result.messages.last().interrupted)
        assertFalse(result.isLoading)
    }

    @Test
    fun consentDenial_doesNotStream() = runBlocking {
        val transport = ChunkTransport(listOf("data: [DONE]\n"))
        val result = interactor(transport, AiConsent()).send(CompanionState(), "what is my next period")
        assertEquals(0, transport.calls)
        assertTrue(result.messages.last().text.contains("permission"))
    }

    @Test
    fun englishRejection_doesNotStream() = runBlocking {
        val transport = ChunkTransport(listOf("data: [DONE]\n"))
        val result = interactor(transport).send(CompanionState(), "kya haal hai")
        assertEquals(0, transport.calls)
        assertEquals(LanguagePolicy.ENGLISH_ONLY_MESSAGE, result.messages.last().text)
    }

    @Test
    fun duplicateSubmission_isIgnored() = runBlocking {
        val loading = CompanionState(isLoading = true, messages = listOf(ConversationMessage(1, MessageAuthor.USER, "first")))
        val result = interactor(ChunkTransport(emptyList())).send(loading, "second")
        assertEquals(loading, result)
    }
}
