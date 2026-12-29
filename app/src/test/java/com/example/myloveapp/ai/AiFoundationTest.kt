package com.example.myloveapp.ai

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiFoundationTest {

    @Test
    fun consent_blocksCycleDataWithoutPermission() {
        val request = AiRequest(
            messages = listOf(ChatMessage("user", "when is my next period")),
            personalContext = PersonalContext(PersonalDataKind.CYCLE, "cycle")
        )
        val result = ConsentPolicy.check(request, AiConsent())
        assertTrue(result is AiResult.Failure)
        assertEquals(AiError.ConsentRequired, (result as AiResult.Failure).error)
    }

    @Test
    fun consent_allowsCycleDataWhenGranted() {
        val request = AiRequest(
            messages = listOf(ChatMessage("user", "status")),
            personalContext = PersonalContext(PersonalDataKind.CYCLE, "cycle")
        )
        val consent = AiConsent(remoteCallsAllowed = true, cycleDataAllowed = true)
        assertEquals(null, ConsentPolicy.check(request, consent))
    }

    @Test
    fun consent_requiresRemoteFlagEvenIfCategoryAllowed() {
        val request = AiRequest(
            messages = emptyList(),
            personalContext = PersonalContext(PersonalDataKind.MOOD, "mood")
        )
        val consent = AiConsent(remoteCallsAllowed = false, moodDataAllowed = true)
        assertEquals(AiError.ConsentRequired, (ConsentPolicy.check(request, consent) as AiResult.Failure).error)
    }

    @Test
    fun router_blocksReligiousGeneration() {
        val decision = IntentRouter.route("quote a Quran verse about patience")
        assertEquals(Intent.RELIGIOUS_CONTENT, decision.intent)
        assertTrue(decision.blockReason != null)
    }

    @Test
    fun router_cycleStatusDoesNotCalculate() {
        val decision = IntentRouter.route("what is my cycle status")
        assertEquals(Intent.CYCLE_STATUS, decision.intent)
        assertEquals("cycle_status", decision.tool?.name)
        assertFalse(decision.requiresConfirmation)
    }

    @Test
    fun router_symptomLogRequiresConfirmation() {
        val decision = IntentRouter.route("log symptom headache")
        assertEquals(Intent.LOG_SYMPTOM, decision.intent)
        assertTrue(decision.requiresConfirmation)
    }

    @Test
    fun unavailableProvider_returnsNotConfigured() = runBlocking {
        val provider = UnavailableProvider()
        assertFalse(provider.isConfigured)
        val result = provider.generate(AiRequest(listOf(ChatMessage("user", "hello"))))
        assertEquals(AiError.NotConfigured, (result as AiResult.Failure).error)
    }

    @Test
    fun coordinator_deniesPersonalRequestWithoutConsent() = runBlocking {
        val coordinator = AiCoordinator(UnavailableProvider(), InMemoryAiConsentStore())
        val prepared = coordinator.prepare("what is my next period")
        assertTrue(prepared is PreparedRequest.ConsentDenied)
    }

    @Test
    fun coordinator_blocksReligiousRequest() = runBlocking {
        val store = InMemoryAiConsentStore(AiConsent(remoteCallsAllowed = true))
        val coordinator = AiCoordinator(UnavailableProvider(), store)
        val prepared = coordinator.prepare("explain this hadith")
        assertTrue(prepared is PreparedRequest.Blocked)
    }
}
