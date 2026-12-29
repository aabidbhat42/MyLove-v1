package com.example.myloveapp.ai

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CompanionInteractorTest {

    private val english = LanguagePolicy(object : LanguageIdentifier {
        override fun identify(text: String) = Identification("ENGLISH", 1.0, 0.0)
    })

    private fun interactor(
        consent: AiConsent = AiConsent(),
        logged: MutableList<String> = mutableListOf()
    ): CompanionInteractor {
        return CompanionInteractor(
            coordinator = AiCoordinator(UnavailableProvider(), InMemoryAiConsentStore(consent)),
            cycleStatus = { "Cycle day 12. From the cycle engine." },
            logSymptom = { logged += it },
            languagePolicy = english
        )
    }

    @Test
    fun initialState_isEmpty() {
        val state = CompanionState()
        assertTrue(state.messages.isEmpty())
        assertFalse(state.isLoading)
        assertFalse(state.providerUnavailable)
    }

    @Test
    fun send_addsUserMessage() = runBlocking {
        val result = interactor().send(CompanionState(), "hello")
        assertEquals(MessageAuthor.USER, result.messages.first().author)
        assertEquals("hello", result.messages.first().text)
    }

    @Test
    fun generalMessage_showsProviderUnavailable() = runBlocking {
        val result = interactor().send(CompanionState(), "Help me organise my day.")
        assertTrue(result.providerUnavailable)
        assertFalse(result.isLoading)
        assertTrue(result.messages.any { it.text.contains("not connected") })
    }

    @Test
    fun cycleQuestion_usesEngineNotProvider() = runBlocking {
        val consent = AiConsent(remoteCallsAllowed = true, cycleDataAllowed = true)
        val result = interactor(consent).send(CompanionState(), "Help me understand my cycle.")
        assertFalse(result.providerUnavailable)
        assertTrue(result.messages.last().text.contains("cycle engine"))
    }

    @Test
    fun cycleQuestion_deniedWithoutConsent() = runBlocking {
        val result = interactor().send(CompanionState(), "what is my next period")
        assertTrue(result.messages.last().text.contains("permission"))
        assertFalse(result.messages.last().text.contains("cycle engine"))
    }

    @Test
    fun religiousQuestion_isBlocked() = runBlocking {
        val result = interactor().send(CompanionState(), "quote a Quran verse")
        assertTrue(result.messages.last().text.contains("verified sources"))
    }

    @Test
    fun symptomLog_requiresConfirmationBeforeWrite() = runBlocking {
        val logged = mutableListOf<String>()
        val consent = AiConsent(remoteCallsAllowed = true, cycleDataAllowed = true)
        val session = interactor(consent, logged)
        val pending = session.send(CompanionState(), "log symptom headache")
        assertTrue(pending.pendingConfirmation != null)
        assertTrue(logged.isEmpty())

        val saved = session.confirm(pending)
        assertEquals(listOf("log symptom headache"), logged)
        assertEquals(null, saved.pendingConfirmation)
    }

    @Test
    fun duplicateSend_isIgnoredWhileLoading() = runBlocking {
        val loading = CompanionState(isLoading = true, messages = listOf(ConversationMessage(1, MessageAuthor.USER, "first")))
        val result = interactor().send(loading, "second")
        assertEquals(loading, result)
    }

    @Test
    fun cancel_clearsLoading() {
        val loading = CompanionState(isLoading = true)
        val result = interactor().cancel(loading)
        assertFalse(result.isLoading)
        assertEquals("Stopped.", result.messages.last().text)
    }

    @Test
    fun decline_doesNotLog() = runBlocking {
        val logged = mutableListOf<String>()
        val consent = AiConsent(remoteCallsAllowed = true, cycleDataAllowed = true)
        val session = interactor(consent, logged)
        val pending = session.send(CompanionState(), "add symptom cramps")
        val declined = session.decline(pending)
        assertTrue(logged.isEmpty())
        assertTrue(declined.messages.last().text.contains("Nothing was saved"))
    }
}
