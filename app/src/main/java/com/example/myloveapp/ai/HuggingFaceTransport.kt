package com.example.myloveapp.ai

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
}

class HttpUrlConnectionTransport : HuggingFaceTransport {
    override suspend fun post(url: String, token: String, body: String): HttpOutcome = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 60_000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Content-Type", "application/json")
            }
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code in 200..299) HttpOutcome.Success(text) else HttpOutcome.HttpError(code)
        } catch (e: Exception) {
            HttpOutcome.Network("The request could not be completed.")
        } finally {
            connection?.disconnect()
        }
    }
}
