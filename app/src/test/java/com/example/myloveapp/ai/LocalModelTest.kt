package com.example.myloveapp.ai

import com.example.myloveapp.ai.local.DownloadGate
import com.example.myloveapp.ai.local.HttpBody
import com.example.myloveapp.ai.local.HttpFetch
import com.example.myloveapp.ai.local.LocalAiProvider
import com.example.myloveapp.ai.local.LocalGenerator
import com.example.myloveapp.ai.local.LocalModelStore
import com.example.myloveapp.ai.local.LocalPrompt
import com.example.myloveapp.ai.local.ModelActivity
import com.example.myloveapp.ai.local.ModelChecksum
import com.example.myloveapp.ai.local.ModelTransfer
import com.example.myloveapp.ai.local.PinnedModel
import com.example.myloveapp.ai.local.TransferResult
import com.example.myloveapp.ai.local.CompanionProvider
import java.io.ByteArrayInputStream
import java.io.Closeable
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalModelTest {
    @Test
    fun wifiOnlyBlocksMobileAndStorageIsChecked() {
        assertTrue(DownloadGate.blockReason(true, false, 5_000_000_000L, 100L)!!.contains("Wi-Fi"))
        assertTrue(DownloadGate.blockReason(true, true, 1_000L, 5_000_000L)!!.contains("storage"))
        assertEquals(null, DownloadGate.blockReason(false, false, 5_000_000_000L, 100L))
    }

    @Test
    fun checksumMismatchDeletesTheFileAndResumeRequestsARange() {
        val bytes = "model-bytes-for-test".toByteArray()
        val spec = pinned(bytes, "not-the-real-hash")
        val dir = tempDir()
        val partial = File(dir, "model.partial")
        partial.writeBytes(bytes.copyOfRange(0, 4))
        val fetch = RangeFetch(bytes)
        val result = ModelTransfer(fetch).download(spec, File(dir, spec.fileName), partial, { false }, { _, _ -> })
        assertTrue(result is TransferResult.Failed)
        assertFalse(File(dir, spec.fileName).exists())
        assertEquals(4L, fetch.range)
    }

    @Test
    fun matchingFileIsStoredAndMarkedReady() {
        val bytes = "small-local-model".toByteArray()
        val hash = sha(bytes)
        val spec = pinned(bytes, hash)
        val dir = tempDir()
        val destination = File(dir, spec.fileName)
        val result = ModelTransfer(RangeFetch(bytes)).download(spec, destination, File(dir, "p.partial"), { false }, { _, _ -> })
        assertEquals(TransferResult.Complete, result)
        val store = LocalModelStore(dir, spec)
        store.markVerified()
        assertTrue(store.isReady())
    }

    @Test
    fun cancelLeavesAPartialFile() {
        val bytes = ByteArray(200) { it.toByte() }
        val spec = pinned(bytes, "ignored")
        val dir = tempDir()
        val partial = File(dir, "p.partial")
        var reads = 0
        val result = ModelTransfer(RangeFetch(bytes)).download(
            spec,
            File(dir, spec.fileName),
            partial,
            cancelled = { reads++ > 0 },
            onProgress = { _, _ -> }
        )
        assertEquals(TransferResult.Cancelled, result)
        assertTrue(partial.length() > 0)
    }

    @Test
    fun localModeDoesNotCallTheHostedTransport() = runBlocking {
        val bytes = "abc".toByteArray()
        val spec = pinned(bytes, sha(bytes))
        val store = LocalModelStore(tempDir(), spec)
        store.modelFile.writeBytes(bytes)
        store.markVerified()
        var remoteCalls = 0
        val transport = object : HuggingFaceTransport {
            override suspend fun post(url: String, token: String, body: String): HttpOutcome {
                remoteCalls += 1
                return HttpOutcome.Network("should not be called")
            }
        }
        val generator = object : LocalGenerator {
            override var isLoaded: Boolean = false
            override fun load(modelPath: String) { isLoaded = true }
            override fun generate(prompt: String, onPartial: (String) -> Unit) { onPartial("On device") }
            override fun cancel() = Unit
            override fun close() { isLoaded = false }
        }
        val local = LocalAiProvider(store, generator, object : ModelActivity {
            override fun onLoading() = Unit
            override fun onReady() = Unit
            override fun onLoadFailed(message: String) = Unit
        })
        val remote = HuggingFaceProvider(tokenProvider = { "token" }, transport = transport)
        val provider = CompanionProvider(local, remote, InMemoryAiConsentStore())
        val result = provider.generate(AiRequest(listOf(ChatMessage("user", "hello"))))
        assertTrue(result is AiResult.Success)
        assertEquals("On device", (result as AiResult.Success).content)
        assertEquals(0, remoteCalls)
        assertTrue(provider.runsOnDevice)
    }

    @Test
    fun promptStatesTheModelIsNotAPersonAndDoesNotInventScripture() {
        val prompt = LocalPrompt.render(AiRequest(listOf(ChatMessage("user", "hello"))))
        assertTrue(prompt.contains("not a person"))
        assertTrue(prompt.contains("must not make text up"))
        assertTrue(prompt.contains("hello"))
    }

    @Test
    fun onDeviceConsentUsesTheCategoryFlagWithoutRemoteAccess() {
        val request = AiRequest(
            messages = emptyList(),
            personalContext = PersonalContext(PersonalDataKind.CYCLE, "cycle")
        )
        val localOnly = AiConsent(remoteCallsAllowed = false, cycleDataAllowed = true)
        assertEquals(null, ConsentPolicy.check(request, localOnly, onDevice = true))
        assertTrue(ConsentPolicy.check(request, localOnly, onDevice = false) is AiResult.Failure)
        val off = AiConsent(remoteCallsAllowed = false, cycleDataAllowed = false)
        assertTrue(ConsentPolicy.check(request, off, onDevice = true) is AiResult.Failure)
    }

    private fun pinned(bytes: ByteArray, hash: String) = PinnedModel(
        repository = "example/model",
        revision = "abc",
        fileName = "model.task",
        sha256 = hash,
        sizeBytes = bytes.size.toLong(),
        license = "Apache-2.0",
        parameterCount = "test",
        approximateRam = "test"
    )

    private fun sha(bytes: ByteArray): String {
        val file = File.createTempFile("hash", ".bin")
        file.writeBytes(bytes)
        return ModelChecksum.sha256(file)
    }

    private fun tempDir(): File = File.createTempFile("models", ".dir").apply {
        delete()
        mkdirs()
    }

    private class RangeFetch(private val bytes: ByteArray) : HttpFetch {
        var range: Long? = null
        override fun open(url: String, rangeFrom: Long?): HttpBody {
            range = rangeFrom
            val start = (rangeFrom ?: 0L).toInt().coerceIn(0, bytes.size)
            val slice = bytes.copyOfRange(start, bytes.size)
            val code = if (rangeFrom != null && rangeFrom > 0L) 206 else 200
            return HttpBody(code, ByteArrayInputStream(slice), bytes.size.toLong(), Closeable { })
        }
    }
}
