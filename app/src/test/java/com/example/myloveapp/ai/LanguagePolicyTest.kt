package com.example.myloveapp.ai

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguagePolicyTest {

    @Test
    fun englishInput_isAllowed() {
        assertTrue(LanguagePolicy.isAllowedEnglish("Help me organise my day."))
    }

    @Test
    fun arabicInput_isRejected() {
        assertFalse(LanguagePolicy.isAllowedEnglish("مرحبا"))
    }

    @Test
    fun hindiInput_isRejected() {
        assertFalse(LanguagePolicy.isAllowedEnglish("नमस्ते"))
    }

    @Test
    fun urduInput_isRejected() {
        assertFalse(LanguagePolicy.isAllowedEnglish("السلام علیکم"))
    }

    @Test
    fun nonEnglish_doesNotCallProvider() = runBlocking {
        val transport = CountingTransport()
        val coordinator = AiCoordinator(
            HuggingFaceProvider(tokenProvider = { "not-a-real-token" }, transport = transport),
            InMemoryAiConsentStore(AiConsent(remoteCallsAllowed = true))
        )
        val interactor = CompanionInteractor(coordinator, { "unused" }, { })
        val result = interactor.send(CompanionState(), "مرحبا")
        assertEquals(LanguagePolicy.ENGLISH_ONLY_MESSAGE, result.messages.last().text)
        assertEquals(0, transport.calls)
    }

    @Test
    fun englishInput_reachesProviderWhenAllowed() = runBlocking {
        val transport = CountingTransport()
        val coordinator = AiCoordinator(
            HuggingFaceProvider(tokenProvider = { "not-a-real-token" }, transport = transport),
            InMemoryAiConsentStore(AiConsent(remoteCallsAllowed = true))
        )
        val interactor = CompanionInteractor(coordinator, { "unused" }, { })
        interactor.send(CompanionState(), "Help me organise my day.")
        assertEquals(1, transport.calls)
    }

    private class CountingTransport : HuggingFaceTransport {
        var calls = 0
        override suspend fun post(url: String, token: String, body: String): HttpOutcome {
            calls += 1
            return HttpOutcome.Success("""{"choices":[{"message":{"content":"Hello"}}]}""")
        }
    }
}
