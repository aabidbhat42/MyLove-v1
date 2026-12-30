package com.example.myloveapp.ai.local

import com.example.myloveapp.ai.AiRequest

object LocalPrompt {
    const val SYSTEM =
        "You are software inside a private phone app, not a person. Do not ask the user to depend on you. " +
            "Reply in English. Be brief and calm. Do not invent Quran verses, hadith, fatwas, or medical claims. " +
            "If asked for religious wording, say the app's own libraries are the source and you must not make text up."

    fun render(request: AiRequest): String {
        val user = request.messages.joinToString("\n") { it.content }.take(6_000)
        return "<|im_start|>system\n$SYSTEM<|im_end|>\n<|im_start|>user\n$user<|im_end|>\n<|im_start|>assistant\n"
    }
}
