package com.example.myloveapp.ai

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.crypto.KeyGenerator

class EncryptedTokenStoreTest {

    private class MemoryCiphertextStore : TokenCiphertextStore {
        var value: String? = null
        override fun read(): String? = value
        override fun write(value: String?) { this.value = value }
    }

    private fun cipher(): TokenCipher {
        val generator = KeyGenerator.getInstance("AES")
        generator.init(256)
        return AesGcmTokenCipher(generator.generateKey())
    }

    @Test
    fun encryptDecrypt_roundTrip() {
        val cipher = cipher()
        val stored = cipher.encrypt("local-test-secret")
        assertNotEquals("local-test-secret", stored)
        assertEquals("local-test-secret", cipher.decrypt(stored))
    }

    @Test
    fun corruptedCiphertext_returnsNull() {
        val cipher = cipher()
        assertNull(cipher.decrypt("not-valid-ciphertext"))
    }

    @Test
    fun missingToken_returnsNull() = runBlocking {
        val store = EncryptedAiTokenStore(cipher(), MemoryCiphertextStore())
        assertNull(store.currentToken())
        assertFalse(store.hasToken.let { true } && store.currentToken() != null)
    }

    @Test
    fun invalidStoredToken_isCleared() = runBlocking {
        val storage = MemoryCiphertextStore().apply { value = "corrupted" }
        val store = EncryptedAiTokenStore(cipher(), storage)
        assertNull(store.currentToken())
        assertNull(storage.read())
    }

    @Test
    fun savedToken_isStoredEncrypted() = runBlocking {
        val storage = MemoryCiphertextStore()
        val store = EncryptedAiTokenStore(cipher(), storage)
        store.setToken("local-test-secret")
        assertNotEquals("local-test-secret", storage.read())
        assertEquals("local-test-secret", store.currentToken())
        assertTrue(store.currentToken() != null)
    }
}
