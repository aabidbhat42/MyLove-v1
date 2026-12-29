package com.example.myloveapp.ai

import com.example.myloveapp.data.dao.CompanionMessageDao
import com.example.myloveapp.data.entity.CompanionMessageEntity

/**
 * Local companion transcript. This store is not sent to the model.
 * [AiCoordinator] still submits only the current user message.
 */
interface ConversationStore {
    suspend fun load(): List<ConversationMessage>
    suspend fun replace(messages: List<ConversationMessage>)
    suspend fun clear()
}

class InMemoryConversationStore : ConversationStore {
    private val saved = mutableListOf<ConversationMessage>()

    override suspend fun load(): List<ConversationMessage> = saved.toList()

    override suspend fun replace(messages: List<ConversationMessage>) {
        saved.clear()
        saved.addAll(messages.filter { it.text.isNotBlank() || it.interrupted })
    }

    override suspend fun clear() {
        saved.clear()
    }
}

class RoomConversationStore(
    private val dao: CompanionMessageDao,
    private val clock: () -> Long = System::currentTimeMillis
) : ConversationStore {
    override suspend fun load(): List<ConversationMessage> {
        return dao.all().mapNotNull { row ->
            val author = runCatching { MessageAuthor.valueOf(row.author) }.getOrNull() ?: return@mapNotNull null
            ConversationMessage(
                id = row.id,
                author = author,
                text = row.text,
                interrupted = row.interrupted
            )
        }
    }

    override suspend fun replace(messages: List<ConversationMessage>) {
        val now = clock()
        val rows = messages
            .filter { it.text.isNotBlank() || it.interrupted }
            .map { message ->
                CompanionMessageEntity(
                    id = message.id,
                    author = message.author.name,
                    text = message.text,
                    interrupted = message.interrupted,
                    createdAt = now
                )
            }
        dao.replaceAll(rows)
    }

    override suspend fun clear() {
        dao.deleteAll()
    }
}
