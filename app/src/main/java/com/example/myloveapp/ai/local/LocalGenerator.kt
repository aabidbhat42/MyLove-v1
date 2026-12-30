package com.example.myloveapp.ai.local

interface LocalGenerator {
    val isLoaded: Boolean
    fun load(modelPath: String)
    fun generate(prompt: String, onPartial: (String) -> Unit)
    fun cancel()
    fun close()
}
