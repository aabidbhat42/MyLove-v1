package com.example.myloveapp.ai

sealed class StreamEvent {
    data class Token(val text: String) : StreamEvent()
    data object Done : StreamEvent()
    data class Error(val message: String) : StreamEvent()
}
