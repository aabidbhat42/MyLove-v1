package com.example.myloveapp.ai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

private val suggestions = listOf(
    "Help me organise my day.",
    "I want to talk about how I’m feeling.",
    "Help me understand my cycle."
)

@Composable
fun CompanionScreen(viewModel: CompanionViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    var input by remember { mutableStateOf("") }
    var confirmClear by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val lastText = state.messages.lastOrNull()?.text

    LaunchedEffect(state.messages.size, lastText) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear conversation?") },
            text = {
                Text(
                    "This deletes the companion transcript on this device. Periods, moods, symptoms, sleep, memories, and special dates are not changed."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClear = false
                        viewModel.onClearDialogResult(true)
                    }
                ) { Text("Clear conversation") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        bottomBar = {
            Column(modifier = Modifier.navigationBarsPadding().padding(12.dp)) {
                state.pendingConfirmation?.let { pending ->
                    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(pending.prompt, style = MaterialTheme.typography.bodyMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = viewModel::decline) { Text("Not now") }
                                Button(onClick = viewModel::confirm) { Text("Save") }
                            }
                        }
                    }
                }
                if (state.isLoading) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (lastText.isNullOrBlank()) "Thinking" else "Writing",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        TextButton(onClick = viewModel::cancel) { Text("Stop") }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Write in English") },
                        singleLine = true,
                        enabled = !state.isLoading
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilledIconButton(
                        onClick = {
                            viewModel.send(input)
                            input = ""
                        },
                        enabled = input.isNotBlank() && !state.isLoading && state.historyReady
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                    }
                }
            }
        }
    ) { padding ->
        if (state.messages.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text("Companion", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Assalamu alaikum", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "A private place to talk. The default model runs on this phone after you download it in Settings. Hosted Hugging Face is optional and stays off. English only. Quran, Hadith, and dua answers are read from the files on this phone. This is not medical advice, and the companion is software, not a person.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                suggestions.forEach { suggestion ->
                    OutlinedButton(
                        onClick = { viewModel.send(suggestion) },
                        enabled = state.historyReady && !state.isLoading,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(suggestion)
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                Text(
                    "Companion",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
                TextButton(
                    onClick = { confirmClear = true },
                    enabled = state.historyReady,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) { Text("Clear conversation") }
                Text(
                    "Saved on this device. English only. Earlier messages are not sent to the model.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.messages, key = { it.id }) { message ->
                        val latestCompanion = state.messages.lastOrNull { it.author == MessageAuthor.COMPANION }
                        val canRetry = !state.isLoading && message.id == latestCompanion?.id &&
                            (state.error != null || message.interrupted || state.providerUnavailable)
                        MessageBubble(message, canRetry = canRetry, onRetry = viewModel::retry)
                    }
                    if (state.providerUnavailable) {
                        item {
                            Text(
                                "The on-device model is not downloaded. Open Settings to get it. Nothing was sent off this phone.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    state.error?.let { message ->
                        item {
                            Text(
                                message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: ConversationMessage,
    canRetry: Boolean = false,
    onRetry: () -> Unit = {}
) {
    val isUser = message.author == MessageAuthor.USER
    if (message.text.isBlank()) return
    val clipboard = LocalClipboardManager.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (!isUser && isVerifiedSource(message.text)) {
                    Text("Verified text on this phone", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Text(
                    message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (message.interrupted) {
                    Text("Interrupted", style = MaterialTheme.typography.labelSmall)
                }
                if (!isUser) {
                    Row {
                        TextButton(onClick = { clipboard.setText(AnnotatedString(message.text)) }) { Text("Copy") }
                        if (canRetry) {
                            TextButton(onClick = onRetry) { Text("Retry") }
                        }
                    }
                }
            }
        }
    }
}

private fun isVerifiedSource(text: String): Boolean {
    return text.contains("Tanzil Uthmani") || text.contains("HadeethEnc") || text.contains("existing dua collection")
}
