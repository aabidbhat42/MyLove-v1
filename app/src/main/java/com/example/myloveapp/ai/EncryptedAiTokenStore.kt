package com.example.myloveapp.ai

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

interface TokenCiphertextStore {
    fun read(): String?
    fun write(value: String?)
}

class SharedPrefsCiphertextStore(context: Context) : TokenCiphertextStore {
    private val prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    override fun read(): String? = prefs.getString(KEY, null)
    override fun write(value: String?) {
        prefs.edit().apply {
            if (value.isNullOrBlank()) remove(KEY) else putString(KEY, value)
        }.apply()
    }

    companion object {
        private const val FILE = "secure_ai_token"
        private const val KEY = "ciphertext"
    }
}

class EncryptedAiTokenStore(
    private val cipher: TokenCipher,
    private val storage: TokenCiphertextStore
) : AiTokenStore {
    private val state = MutableStateFlow(readable() != null)
    override val hasToken: Flow<Boolean> = state.asStateFlow()

    override suspend fun currentToken(): String? = readable()

    override suspend fun setToken(token: String?) {
        val value = token?.trim().orEmpty()
        if (value.isBlank()) {
            storage.write(null)
            state.value = false
        } else {
            storage.write(cipher.encrypt(value))
            state.value = true
        }
    }

    private fun readable(): String? {
        val stored = storage.read() ?: return null
        val plain = cipher.decrypt(stored)
        if (plain.isNullOrBlank()) {
            storage.write(null)
            return null
        }
        return plain
    }
}
