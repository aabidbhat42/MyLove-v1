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
        assertTrue(result.messages.any { it.text.contains("not downloaded") })
        assertTrue(result.messages.any { it.text.contains("Nothing was sent") })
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
    fun quranLookup_usesTheLocalReaderNotTheModel() = runBlocking {
        var seen: Intent? = null
        val session = CompanionInteractor(
            coordinator = AiCoordinator(UnavailableProvider(), InMemoryAiConsentStore()),
            cycleStatus = { "unused" },
            logSymptom = { },
            languagePolicy = english,
            lookup = { intent, _ ->
                seen = intent
                "LOCAL TEXT"
            }
        )
        val result = session.send(CompanionState(), "quote a Quran verse about patience")
        assertEquals(Intent.QURAN_LOOKUP, seen)
        assertEquals("LOCAL TEXT", result.messages.last().text)
        assertFalse(result.providerUnavailable)
    }

    @Test
    fun quranLookup_isNotBlockedByAnUnrelatedPersonalWord() = runBlocking {
        var seen: Intent? = null
        val session = CompanionInteractor(
            coordinator = AiCoordinator(UnavailableProvider(), InMemoryAiConsentStore()),
            cycleStatus = { "unused" },
            logSymptom = { },
            languagePolicy = english,
            lookup = { intent, _ ->
                seen = intent
                "LOCAL TEXT"
            }
        )
        val result = session.send(CompanionState(), "show quran verse about my sleep")
        assertEquals(Intent.QURAN_LOOKUP, seen)
        assertEquals("LOCAL TEXT", result.messages.last().text)
        assertFalse(result.messages.last().text.contains("permission"))
    }

    @Test
    fun fatwaQuestion_isBlocked() = runBlocking {
        val result = interactor().send(CompanionState(), "is coffee haram")
        assertTrue(result.messages.last().text.contains("qualified scholar"))
        assertFalse(result.providerUnavailable)
    }

    @Test
    fun arabicLookup_staysLocalAndOtherArabicStaysBlocked() = runBlocking {
        var lookups = 0
        val session = CompanionInteractor(
            coordinator = AiCoordinator(UnavailableProvider(), InMemoryAiConsentStore(AiConsent(remoteCallsAllowed = true))),
            cycleStatus = { "unused" },
            logSymptom = { },
            languagePolicy = english,
            lookup = { _, _ ->
                lookups += 1
                "LOCAL ARABIC"
            }
        )
        val found = session.send(CompanionState(), "quran بِسْمِ")
        assertEquals(1, lookups)
        assertEquals("LOCAL ARABIC", found.messages.last().text)
        val blocked = session.send(CompanionState(), "مرحبا")
        assertEquals(LanguagePolicy.ENGLISH_ONLY_MESSAGE, blocked.messages.last().text)
        assertEquals(1, lookups)
    }

    @Test
    fun retry_doesNotDuplicateTheUserMessage() = runBlocking {
        val session = interactor()
        val first = session.send(CompanionState(), "hello")
        val retried = session.send(first, "hello", reuseUser = true)
        assertEquals(1, retried.messages.count { it.author == MessageAuthor.USER && it.text == "hello" })
        assertEquals(1, retried.messages.count { it.author == MessageAuthor.COMPANION })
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
