package com.example.myloveapp.ai

import com.example.myloveapp.data.dao.CompanionMessageDao
import com.example.myloveapp.data.entity.CompanionMessageEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClearConversationTest {

    private val english = LanguagePolicy(object : LanguageIdentifier {
        override fun identify(text: String) = Identification("ENGLISH", 1.0, 0.0)
    })

    @Test
    fun clearingRemovesEveryCompanionMessage() = runBlocking {
        val store = InMemoryConversationStore()
        store.replace(
            listOf(
                ConversationMessage(1, MessageAuthor.USER, "hello"),
                ConversationMessage(2, MessageAuthor.COMPANION, "hi")
            )
        )
        val cleared = onClearDialogResult(
            confirmed = true,
            store = store,
            state = CompanionState(messages = store.load(), historyReady = true),
            resetIds = {}
        )
        assertTrue(store.load().isEmpty())
        assertTrue(cleared.messages.isEmpty())
        assertTrue(cleared.historyReady)
        assertEquals(null, cleared.error)
    }

    @Test
    fun clearingTouchesCompanionRowsOnly() = runBlocking {
        val dao = CompanionOnlyDao()
        dao.companionRows += CompanionMessageEntity(3, "USER", "hello", false, 1L)
        val store = RoomConversationStore(dao)
        store.clear()
        assertTrue(dao.companionRows.isEmpty())
        assertEquals(listOf("period"), dao.periods)
        assertEquals(listOf("mood"), dao.moods)
        assertEquals(listOf("symptom"), dao.symptoms)
        assertEquals(listOf("sleep"), dao.sleep)
        assertEquals(listOf("memory"), dao.memories)
        assertEquals(listOf("special-date"), dao.specialDates)
        assertEquals(0, dao.otherWrites)
    }

    @Test
    fun cancellingTheDialogDeletesNothing() = runBlocking {
        val store = InMemoryConversationStore()
        val existing = listOf(ConversationMessage(4, MessageAuthor.USER, "keep"))
        store.replace(existing)
        val state = CompanionState(messages = existing, historyReady = true)
        val result = onClearDialogResult(
            confirmed = false,
            store = store,
            state = state,
            resetIds = { throw AssertionError("ids must not reset when clear is cancelled") }
        )
        assertEquals(state, result)
        assertEquals("keep", store.load().single().text)
    }

    @Test
    fun aNewMessageCanBeSavedAfterClearing() = runBlocking {
        val store = InMemoryConversationStore()
        store.replace(listOf(ConversationMessage(8, MessageAuthor.USER, "old")))
        val session = CompanionInteractor(
            coordinator = AiCoordinator(UnavailableProvider(), InMemoryAiConsentStore(AiConsent())),
            cycleStatus = { "unused" },
            logSymptom = {},
            languagePolicy = english
        )
        session.adoptExistingIds(store.load())
        val cleared = onClearDialogResult(
            confirmed = true,
            store = store,
            state = CompanionState(messages = store.load(), historyReady = true),
            resetIds = session::resetIds
        )
        val sent = session.send(cleared, "after clear")
        store.replace(sent.messages)
        val loaded = store.load()
        assertEquals(1L, loaded.first().id)
        assertEquals("after clear", loaded.first().text)
        assertFalse(loaded.any { it.text == "old" })
    }

    @Test
    fun aFailedDeleteLeavesTheTranscriptVisible() = runBlocking {
        val dao = FailingCompanionDao()
        val store = RoomConversationStore(dao)
        var reset = false
        val state = CompanionState(
            messages = listOf(ConversationMessage(2, MessageAuthor.USER, "keep")),
            historyReady = true
        )
        val result = onClearDialogResult(
            confirmed = true,
            store = store,
            state = state,
            resetIds = { reset = true }
        )
        assertFalse(reset)
        assertEquals(state.messages, result.messages)
        assertEquals("The conversation could not be cleared.", result.error)
        assertEquals(1, dao.deleteAttempts)
    }
}

private class CompanionOnlyDao : CompanionMessageDao() {
    val companionRows = mutableListOf<CompanionMessageEntity>()
    val periods = mutableListOf("period")
    val moods = mutableListOf("mood")
    val symptoms = mutableListOf("symptom")
    val sleep = mutableListOf("sleep")
    val memories = mutableListOf("memory")
    val specialDates = mutableListOf("special-date")
    var otherWrites = 0

    override suspend fun all(): List<CompanionMessageEntity> = companionRows.toList()

    override suspend fun deleteAll() {
        companionRows.clear()
    }

    override suspend fun deleteNotIn(ids: List<Long>) {
        otherWrites += 1
    }

    override suspend fun upsert(id: Long, author: String, text: String, interrupted: Boolean, createdAt: Long) {
        otherWrites += 1
    }
}

private class FailingCompanionDao : CompanionMessageDao() {
    var deleteAttempts = 0

    override suspend fun all(): List<CompanionMessageEntity> = emptyList()

    override suspend fun deleteAll() {
        deleteAttempts += 1
        throw IllegalStateException("disk")
    }

    override suspend fun deleteNotIn(ids: List<Long>) = Unit

    override suspend fun upsert(id: Long, author: String, text: String, interrupted: Boolean, createdAt: Long) = Unit
}
