package com.example.myloveapp.ai

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiConsentStoreTest {

    private fun cycleRequest() = AiRequest(
        messages = listOf(ChatMessage("user", "cycle")),
        personalContext = PersonalContext(PersonalDataKind.CYCLE, "cycle")
    )

    @Test
    fun defaults_areAllOff() = runBlocking {
        val store = InMemoryAiConsentStore()
        val consent = store.current()
        assertFalse(consent.remoteCallsAllowed)
        assertFalse(consent.cycleDataAllowed)
        assertFalse(consent.moodDataAllowed)
        assertFalse(consent.sleepDataAllowed)
        assertFalse(consent.memoryDataAllowed)
    }

    @Test
    fun mapper_treatsMissingKeysAsOff() {
        val consent = AiConsentMapper.from(null, null, null, null, null)
        assertEquals(AiConsent(), consent)
    }

    @Test
    fun categoryPermission_isIndependent() = runBlocking {
        val store = InMemoryAiConsentStore()
        store.setRemoteCallsAllowed(true)
        store.setMoodDataAllowed(true)

        val moodRequest = AiRequest(
            messages = emptyList(),
            personalContext = PersonalContext(PersonalDataKind.MOOD, "mood")
        )
        assertEquals(null, ConsentPolicy.check(moodRequest, store.current()))
        assertEquals(AiError.ConsentRequired, (ConsentPolicy.check(cycleRequest(), store.current()) as AiResult.Failure).error)
    }

    @Test
    fun remoteDisabled_blocksEvenIfCategoryOn() = runBlocking {
        val store = InMemoryAiConsentStore()
        store.setCycleDataAllowed(true)
        store.setRemoteCallsAllowed(false)
        assertEquals(AiError.ConsentRequired, (ConsentPolicy.check(cycleRequest(), store.current()) as AiResult.Failure).error)
    }

    @Test
    fun permissionChange_takesEffectImmediately() = runBlocking {
        val store = InMemoryAiConsentStore()
        val coordinator = AiCoordinator(UnavailableProvider(), store)

        assertTrue(coordinator.prepare("what is my next period") is PreparedRequest.ConsentDenied)

        store.setRemoteCallsAllowed(true)
        store.setCycleDataAllowed(true)
        assertTrue(coordinator.prepare("what is my next period") is PreparedRequest.Ready)

        store.setCycleDataAllowed(false)
        assertTrue(coordinator.prepare("what is my next period") is PreparedRequest.ConsentDenied)
    }
}
