package com.example.myloveapp.ai

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversationPersistenceTest {

    @Test
    fun storeKeepsTextAuthorAndInterruptedFlag() = runBlocking {
        val store = InMemoryConversationStore()
        store.replace(
            listOf(
                ConversationMessage(2, MessageAuthor.USER, "hello"),
                ConversationMessage(3, MessageAuthor.COMPANION, "partial", interrupted = true),
                ConversationMessage(4, MessageAuthor.COMPANION, "")
            )
        )
        val loaded = store.load()
        assertEquals(2, loaded.size)
        assertEquals(MessageAuthor.USER, loaded[0].author)
        assertEquals("hello", loaded[0].text)
        assertEquals(3L, loaded[1].id)
        assertTrue(loaded[1].interrupted)
        assertFalse(loaded.any { it.text.isBlank() })
    }

    @Test
    fun replaceUpdatesExistingTextWithoutDuplicatingTheId() = runBlocking {
        val store = InMemoryConversationStore()
        store.replace(listOf(ConversationMessage(7, MessageAuthor.COMPANION, "Hel")))
        store.replace(listOf(ConversationMessage(7, MessageAuthor.COMPANION, "Hello")))
        val loaded = store.load()
        assertEquals(1, loaded.size)
        assertEquals("Hello", loaded.single().text)
    }

    @Test
    fun restoredIdsAreNotReused() = runBlocking {
        val session = CompanionInteractor(
            coordinator = AiCoordinator(UnavailableProvider(), InMemoryAiConsentStore(AiConsent())),
            cycleStatus = { "unused" },
            logSymptom = {},
            languagePolicy = LanguagePolicy(object : LanguageIdentifier {
                override fun identify(text: String) = Identification("ENGLISH", 1.0, 0.0)
            })
        )
        val restored = listOf(ConversationMessage(4, MessageAuthor.USER, "saved"))
        session.adoptExistingIds(restored)
        val result = session.send(CompanionState(messages = restored, historyReady = true), "hello")
        assertEquals(listOf(4L, 5L), result.messages.take(2).map { it.id })
        assertTrue(result.historyReady)
    }
}
