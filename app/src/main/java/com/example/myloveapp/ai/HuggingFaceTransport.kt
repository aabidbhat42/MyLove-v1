package com.example.myloveapp.ai

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

sealed class HttpOutcome {
    data class Success(val body: String) : HttpOutcome()
    data class HttpError(val code: Int) : HttpOutcome()
    data class Network(val message: String) : HttpOutcome()
}

interface HuggingFaceTransport {
    suspend fun post(url: String, token: String, body: String): HttpOutcome
    suspend fun stream(
        url: String,
        token: String,
        body: String,
        onChunk: suspend (String) -> Unit
    ): HttpOutcome = post(url, token, body)
}

class HttpUrlConnectionTransport : HuggingFaceTransport {
    override suspend fun post(url: String, token: String, body: String): HttpOutcome = withContext(Dispatchers.IO) {
        exchange(url, token, body) { connection, code ->
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code in 200..299) HttpOutcome.Success(text) else HttpOutcome.HttpError(code)
        }
    }

    override suspend fun stream(
        url: String,
        token: String,
        body: String,
        onChunk: suspend (String) -> Unit
    ): HttpOutcome = withContext(Dispatchers.IO) {
        exchange(url, token, body) { connection, code ->
            if (code !in 200..299) return@exchange HttpOutcome.HttpError(code)
            val reader = connection.inputStream.bufferedReader()
            val buf = CharArray(256)
            while (true) {
                val read = reader.read(buf)
                if (read < 0) break
                onChunk(String(buf, 0, read))
            }
            HttpOutcome.Success("")
        }
    }

    private suspend fun exchange(
        url: String,
        token: String,
        body: String,
        read: suspend (HttpURLConnection, Int) -> HttpOutcome
    ): HttpOutcome {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 60_000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "text/event-stream")
            }
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            read(connection, connection.responseCode)
        } catch (e: CancellationException) {
            throw e
        } catch (failed: Exception) {
            HttpOutcome.Network(connectionFailureMessage(failed))
        } finally {
            connection?.disconnect()
        }
    }
}

internal fun connectionFailureMessage(failed: Exception): String {
    val offline = failed is java.net.UnknownHostException ||
        failed is java.net.ConnectException ||
        failed is java.net.SocketTimeoutException
    return if (offline) "No connection. Check the network and try again." else "The request could not be completed."
}
