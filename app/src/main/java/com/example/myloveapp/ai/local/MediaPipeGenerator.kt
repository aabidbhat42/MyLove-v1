package com.example.myloveapp.ai.local

import android.content.Context
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInferenceSession
import java.util.concurrent.atomic.AtomicReference

class MediaPipeGenerator(
    private val context: Context
) : LocalGenerator {
    private val engine = AtomicReference<LlmInference?>(null)
    private val session = AtomicReference<LlmInferenceSession?>(null)

    override val isLoaded: Boolean
        get() = engine.get() != null

    override fun load(modelPath: String) {
        close()
        val options = LlmInference.LlmInferenceOptions.builder()
            .setModelPath(modelPath)
            .setMaxTokens(1280)
            .setPreferredBackend(LlmInference.Backend.CPU)
            .build()
        engine.set(LlmInference.createFromOptions(context, options))
    }

    override fun generate(prompt: String, onPartial: (String) -> Unit) {
        val llm = engine.get() ?: error("The on-device model is not loaded.")
        val created = LlmInferenceSession.createFromOptions(
            llm,
            LlmInferenceSession.LlmInferenceSessionOptions.builder()
                .setTemperature(0.7f)
                .setTopK(40)
                .build()
        )
        session.set(created)
        try {
            created.addQueryChunk(prompt)
            created.generateResponseAsync { partial, _ ->
                if (!partial.isNullOrEmpty()) onPartial(partial)
            }.get()
        } finally {
            session.compareAndSet(created, null)
            created.close()
        }
    }

    override fun cancel() {
        session.get()?.cancelGenerateResponseAsync()
    }

    override fun close() {
        session.getAndSet(null)?.close()
        engine.getAndSet(null)?.close()
    }
}
