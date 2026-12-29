package com.example.myloveapp.ai

import org.json.JSONObject

/**
 * Parses OpenAI-compatible SSE chat chunks.
 * Incomplete lines stay buffered. Partial text is never a completed response.
 */
class SseParser {
    private val buffer = StringBuilder()
    var sawDone: Boolean = false
        private set
    var sawToken: Boolean = false
        private set

    fun feed(chunk: String): List<StreamEvent> {
        buffer.append(chunk)
        val events = mutableListOf<StreamEvent>()
        while (true) {
            val newline = buffer.indexOf("\n")
            if (newline < 0) break
            val line = buffer.substring(0, newline).trimEnd('\r')
            buffer.delete(0, newline + 1)
            parseLine(line)?.let { events += it }
        }
        return events
    }

    fun finish(): List<StreamEvent> {
        if (buffer.isBlank()) return emptyList()
        val leftover = buffer.toString()
        buffer.clear()
        return listOfNotNull(parseLine(leftover.trimEnd('\r')))
    }

    private fun parseLine(line: String): StreamEvent? {
        val trimmed = line.trim()
        if (trimmed.isEmpty() || trimmed.startsWith(":")) return null
        if (!trimmed.startsWith("data:")) return malformed()
        val data = trimmed.removePrefix("data:").trim()
        if (data == "[DONE]") {
            sawDone = true
            return StreamEvent.Done
        }
        return try {
            val json = JSONObject(data)
            val choices = json.optJSONArray("choices") ?: return malformed()
            if (choices.length() == 0) return null
            val delta = choices.optJSONObject(0)?.optJSONObject("delta") ?: return null
            val content = delta.optString("content", "")
            if (content.isEmpty()) null else {
                sawToken = true
                StreamEvent.Token(content)
            }
        } catch (_: Exception) {
            malformed()
        }
    }

    private fun malformed() = StreamEvent.Error(AiError.Provider("Malformed response."))
}
