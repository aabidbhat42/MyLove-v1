package com.example.myloveapp.ai

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

interface AiTokenStore {
    val hasToken: Flow<Boolean>
    suspend fun currentToken(): String?
    suspend fun setToken(token: String?)
}

class InMemoryAiTokenStore(initial: String? = null) : AiTokenStore {
    private val state = MutableStateFlow(initial?.takeIf { it.isNotBlank() })
    override val hasToken: Flow<Boolean> = state.asStateFlow().map { !it.isNullOrBlank() }
    override suspend fun currentToken(): String? = state.value
    override suspend fun setToken(token: String?) {
        state.value = token?.takeIf { it.isNotBlank() }
    }
}
