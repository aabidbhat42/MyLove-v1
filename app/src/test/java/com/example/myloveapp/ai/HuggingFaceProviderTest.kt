package com.example.myloveapp.ai

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HuggingFaceProviderTest {

    private class FakeTransport(private val outcome: HttpOutcome) : HuggingFaceTransport {
        var calls = 0
        var lastBody: String? = null
        var lastToken: String? = null
        override suspend fun post(url: String, token: String, body: String): HttpOutcome {
            calls += 1
            lastBody = body
            lastToken = token
            return outcome
        }
    }

    private fun provider(transport: HuggingFaceTransport, token: String? = "hf_test") =
        HuggingFaceProvider(
            tokenProvider = { token },
            transport = transport
        )

    @Test
    fun parsesSuccessfulChatResponse() = runBlocking {
        val transport = FakeTransport(
            HttpOutcome.Success("""{"choices":[{"message":{"role":"assistant","content":"Hello there"}}]}""")
        )
        val result = provider(transport).generate(AiRequest(listOf(ChatMessage("user", "hi"))))
        assertTrue(result is AiResult.Success)
        assertEquals("Hello there", (result as AiResult.Success).content)
    }

    @Test
    fun authenticationFailure_isNotSuccess() = runBlocking {
        val result = provider(FakeTransport(HttpOutcome.HttpError(401)))
            .generate(AiRequest(listOf(ChatMessage("user", "hi"))))
        assertEquals("Authentication failed.", (result as AiResult.Failure).error.let { (it as AiError.Provider).message })
    }

    @Test
    fun rateLimit_isNotSuccess() = runBlocking {
        val result = provider(FakeTransport(HttpOutcome.HttpError(429)))
            .generate(AiRequest(listOf(ChatMessage("user", "hi"))))
        assertEquals("The provider is rate limited. Try again later.", (result as AiResult.Failure).error.let { (it as AiError.Provider).message })
    }

    @Test
    fun timeout_isNotSuccess() = runBlocking {
        val result = provider(FakeTransport(HttpOutcome.Network("The request could not be completed.")))
            .generate(AiRequest(listOf(ChatMessage("user", "hi"))))
        assertEquals("The request could not be completed.", (result as AiResult.Failure).error.let { (it as AiError.Provider).message })
    }

    @Test
    fun malformedResponse_isNotSuccess() = runBlocking {
        val result = provider(FakeTransport(HttpOutcome.Success("not-json")))
            .generate(AiRequest(listOf(ChatMessage("user", "hi"))))
        assertEquals("Malformed response.", (result as AiResult.Failure).error.let { (it as AiError.Provider).message })
    }

    @Test
    fun emptyContent_isNotSuccess() = runBlocking {
        val result = provider(FakeTransport(HttpOutcome.Success("""{"choices":[{"message":{"content":""}}]}""")))
            .generate(AiRequest(listOf(ChatMessage("user", "hi"))))
        assertEquals("Empty response.", (result as AiResult.Failure).error.let { (it as AiError.Provider).message })
    }

    @Test
    fun missingToken_doesNotCallNetwork() = runBlocking {
        val transport = FakeTransport(HttpOutcome.Success("{}"))
        val result = provider(transport, token = null).generate(AiRequest(listOf(ChatMessage("user", "hi"))))
        assertEquals(AiError.NotConfigured, (result as AiResult.Failure).error)
        assertEquals(0, transport.calls)
    }

    @Test
    fun requestContainsUserTextAndNotCycleData() = runBlocking {
        val transport = FakeTransport(HttpOutcome.Success("""{"choices":[{"message":{"content":"ok"}}]}"""))
        provider(transport).generate(AiRequest(listOf(ChatMessage("user", "Help me organise my day."))))
        val body = transport.lastBody.orEmpty()
        assertTrue(body.contains("Help me organise my day."))
        assertFalse(body.contains("period start"))
        assertFalse(body.contains("hf_test"))
        assertEquals("hf_test", transport.lastToken)
    }

    @Test
    fun consentDenial_doesNotCallTransport() = runBlocking {
        val transport = FakeTransport(HttpOutcome.Success("{}"))
        val coordinator = AiCoordinator(
            HuggingFaceProvider(tokenProvider = { "hf_test" }, transport = transport),
            InMemoryAiConsentStore()
        )
        val prepared = coordinator.prepare("what is my next period")
        assertTrue(prepared is PreparedRequest.ConsentDenied)
        assertEquals(0, transport.calls)
    }
}
