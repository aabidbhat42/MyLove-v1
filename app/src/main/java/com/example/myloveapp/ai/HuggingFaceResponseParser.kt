package com.example.myloveapp.ai

import org.json.JSONObject

object HuggingFaceResponseParser {
    fun parse(body: String): AiResult {
        return try {
            val json = JSONObject(body)
            val choices = json.optJSONArray("choices") ?: return malformed()
            if (choices.length() == 0) return empty()
            val message = choices.optJSONObject(0)?.optJSONObject("message") ?: return malformed()
            val content = message.optString("content", "").trim()
            if (content.isEmpty()) empty() else AiResult.Success(content)
        } catch (_: Exception) {
            malformed()
        }
    }

    fun requestBody(modelId: String, messages: List<ChatMessage>, maxTokens: Int, stream: Boolean = false): String {
        val payload = JSONObject()
        payload.put("model", modelId)
        payload.put("stream", stream)
        payload.put("max_tokens", maxTokens)
        val array = org.json.JSONArray()
        messages.forEach { message ->
            array.put(JSONObject().put("role", message.role).put("content", message.content))
        }
        payload.put("messages", array)
        return payload.toString()
    }

    fun errorForStatus(code: Int): String = when (code) {
        401, 403 -> "The saved token was rejected. Check it in Settings."
        404 -> "The model is unavailable."
        429 -> "The provider is rate limited. Wait before trying again."
        in 500..599 -> "The provider is unavailable."
        else -> "The provider returned an error."
    }

    private fun malformed() = AiResult.Failure(AiError.Provider("Malformed response."))
    private fun empty() = AiResult.Failure(AiError.Provider("Empty response."))
}
