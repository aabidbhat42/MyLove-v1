package com.example.myloveapp.ai.local

import java.io.Closeable
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.security.MessageDigest

object ModelChecksum {
    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}

object DownloadGate {
    fun blockReason(wifiOnly: Boolean, unmetered: Boolean, freeBytes: Long, neededBytes: Long): String? {
        if (wifiOnly && !unmetered) {
            return "Download is set to Wi-Fi. Connect to Wi-Fi, or allow mobile data."
        }
        if (freeBytes < neededBytes + 64L * 1024 * 1024) {
            return "Not enough free storage for this model. Free a little more than ${neededBytes / (1024 * 1024)} MB and try again."
        }
        return null
    }
}

interface HttpFetch {
    fun open(url: String, rangeFrom: Long?): HttpBody
}

class HttpBody(
    val code: Int,
    val stream: InputStream,
    val totalBytes: Long?,
    private val closeable: Closeable
) : Closeable {
    override fun close() {
        runCatching { stream.close() }
        runCatching { closeable.close() }
    }
}

sealed class TransferResult {
    data object Complete : TransferResult()
    data object Cancelled : TransferResult()
    data class Failed(val message: String) : TransferResult()
}

class ModelTransfer(private val fetch: HttpFetch) {
    fun download(
        spec: PinnedModel,
        destination: File,
        partial: File,
        cancelled: () -> Boolean,
        onProgress: (Long, Long) -> Unit,
        onVerify: () -> Unit = {}
    ): TransferResult {
        destination.parentFile?.mkdirs()
        var offset = if (partial.isFile) partial.length().coerceAtLeast(0L) else 0L
        if (offset > spec.sizeBytes) {
            partial.delete()
            offset = 0L
        }
        var restart = offset > 0
        val body = fetch.open(spec.url, if (offset > 0) offset else null)
        body.use { response ->
            if (response.code !in listOf(200, 206)) {
                return TransferResult.Failed("The model host refused the download (${response.code}).")
            }
            var start = offset
            val append = response.code == 206 && start > 0
            if (!append && start > 0) {
                partial.delete()
                start = 0
                restart = false
            }
            FileOutputStream(partial, append).use { output ->
                val buffer = ByteArray(64 * 1024)
                var written = start
                while (true) {
                    if (cancelled()) return TransferResult.Cancelled
                    val read = response.stream.read(buffer)
                    if (read < 0) break
                    output.write(buffer, 0, read)
                    written += read
                    onProgress(written, spec.sizeBytes)
                }
            }
        }
        if (cancelled()) return TransferResult.Cancelled
        if (!partial.isFile || partial.length() != spec.sizeBytes) {
            val got = if (partial.isFile) partial.length() else 0L
            return TransferResult.Failed(
                if (restart) {
                    "The download did not resume cleanly ($got of ${spec.sizeBytes} bytes). Try again."
                } else {
                    "The download stopped at $got of ${spec.sizeBytes} bytes. Try again to continue."
                }
            )
        }
        onVerify()
        if (destination.exists()) destination.delete()
        if (!partial.renameTo(destination)) {
            partial.copyTo(destination, overwrite = true)
            partial.delete()
        }
        val hash = ModelChecksum.sha256(destination)
        if (!hash.equals(spec.sha256, ignoreCase = true)) {
            destination.delete()
            return TransferResult.Failed("The file did not match the pinned checksum, so it was deleted.")
        }
        return TransferResult.Complete
    }
}
