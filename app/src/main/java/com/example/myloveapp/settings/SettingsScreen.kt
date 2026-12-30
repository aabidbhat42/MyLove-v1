package com.example.myloveapp.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myloveapp.ai.PersonalDataKind
import com.example.myloveapp.ai.local.ModelPhase
import com.example.myloveapp.ui.theme.ThemeMode

@Composable
fun SettingsScreen(
    onOpenSleep: () -> Unit = {},
    onOpenCare: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val consent by viewModel.consent.collectAsState()
    val hasToken by viewModel.hasToken.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val model by viewModel.modelState.collectAsState()
    var tokenInput by remember { mutableStateOf("") }
    var confirmDeleteModel by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        ModelCard(
            phase = model.phase,
            downloaded = model.downloadedBytes,
            total = model.totalBytes,
            message = model.message,
            wifiOnly = model.wifiOnly,
            onDownload = viewModel.models::download,
            onPause = viewModel.models::cancel,
            onDelete = { confirmDeleteModel = true },
            onWifiOnly = viewModel.models::setWifiOnly
        )
        if (confirmDeleteModel) {
            AlertDialog(
                onDismissRequest = { confirmDeleteModel = false },
                title = { Text("Delete the on-device model?") },
                text = { Text("This removes the downloaded file from private app storage. Conversations, cycle records, and memories stay.") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.models.delete()
                        confirmDeleteModel = false
                    }) { Text("Delete model") }
                },
                dismissButton = { TextButton(onClick = { confirmDeleteModel = false }) { Text("Cancel") } }
            )
        }

        SettingsSection(
            title = "Profile",
            body = "Display name, language, timezone — coming soon"
        )
        SettingsSection(
            title = "Privacy & Data",
            body = "App lock, encrypted backup, export, delete — coming soon"
        )

        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("AI consent", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "The companion answers on this phone by default. Remote AI stays off. Cycle, mood, sleep, and memory details are added to an on-device prompt only when that category is on. They are sent to Hugging Face only if remote AI is also on.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                ConsentToggle(
                    title = "Allow remote AI requests",
                    body = "Optional. Sends prompts to a hosted Hugging Face model. This is never used automatically, and the on-device model is not a fallback for it.",
                    checked = consent.remoteCallsAllowed,
                    onCheckedChange = viewModel::setRemoteCallsAllowed
                )
                ConsentToggle(
                    title = "Share cycle data",
                    body = if (consent.remoteCallsAllowed) {
                        viewModel.disclosure(PersonalDataKind.CYCLE)
                    } else {
                        "Included only in the on-device prompt. It stays on this phone."
                    },
                    checked = consent.cycleDataAllowed,
                    onCheckedChange = viewModel::setCycleDataAllowed
                )
                ConsentToggle(
                    title = "Share mood data",
                    body = if (consent.remoteCallsAllowed) {
                        viewModel.disclosure(PersonalDataKind.MOOD)
                    } else {
                        "Included only in the on-device prompt. It stays on this phone."
                    },
                    checked = consent.moodDataAllowed,
                    onCheckedChange = viewModel::setMoodDataAllowed
                )
                ConsentToggle(
                    title = "Share sleep data",
                    body = if (consent.remoteCallsAllowed) {
                        viewModel.disclosure(PersonalDataKind.SLEEP)
                    } else {
                        "Included only in the on-device prompt. It stays on this phone."
                    },
                    checked = consent.sleepDataAllowed,
                    onCheckedChange = viewModel::setSleepDataAllowed
                )
                ConsentToggle(
                    title = "Share memories",
                    body = if (consent.remoteCallsAllowed) {
                        viewModel.disclosure(PersonalDataKind.MEMORY)
                    } else {
                        "Included only in the on-device prompt. Photos are never included."
                    },
                    checked = consent.memoryDataAllowed,
                    onCheckedChange = viewModel::setMemoryDataAllowed
                )
                TextButton(onClick = viewModel::disablePersonalSharing) {
                    Text("Turn off cycle, mood, sleep, and memory sharing")
                }
                if (consent.remoteCallsAllowed) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        if (hasToken) "A token is saved on this device." else "No token saved. Remote chat needs one. The on-device model does not.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = tokenInput,
                        onValueChange = { tokenInput = it },
                        label = { Text("Hugging Face token") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            viewModel.saveToken(tokenInput)
                            tokenInput = ""
                        }, enabled = tokenInput.isNotBlank()) { Text("Save token") }
                        TextButton(onClick = viewModel::clearToken, enabled = hasToken) { Text("Clear") }
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Everyday care", style = MaterialTheme.typography.titleMedium)
                Text("Sleep is a journal. Reminders stay on this phone and are off until you enable them.")
                TextButton(onClick = onOpenSleep) { Text("Sleep journal") }
                TextButton(onClick = onOpenCare) { Text("Reminders and quiet hours") }
            }
        }
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Theme", style = MaterialTheme.typography.titleMedium)
                Text("Light, dark, or follow the system.", style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = themeMode == mode,
                            onClick = { viewModel.setTheme(mode) },
                            label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModelCard(
    phase: ModelPhase,
    downloaded: Long,
    total: Long,
    message: String?,
    wifiOnly: Boolean,
    onDownload: () -> Unit,
    onPause: () -> Unit,
    onDelete: () -> Unit,
    onWifiOnly: (Boolean) -> Unit
) {
    val fraction = if (total > 0L) (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    val percent = (fraction * 100).toInt()
    val status = when (phase) {
        ModelPhase.NOT_DOWNLOADED -> "Not downloaded"
        ModelPhase.DOWNLOADING -> "Downloading"
        ModelPhase.PAUSED -> "Paused"
        ModelPhase.FAILED -> "Download failed"
        ModelPhase.VERIFYING -> "Verifying the file"
        ModelPhase.LOADING -> "Loading the model"
        ModelPhase.READY -> "Ready on this phone"
        ModelPhase.UNAVAILABLE -> "Unavailable on this phone"
    }
    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("On-device model", style = MaterialTheme.typography.titleMedium)
            Text("Qwen2.5 0.5B Instruct · Apache-2.0 · about 522 MB", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Downloaded from Hugging Face into private app storage. Personal records are not sent with the download. No token is required.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(status, style = MaterialTheme.typography.titleSmall)
            if (phase == ModelPhase.DOWNLOADING || phase == ModelPhase.VERIFYING || phase == ModelPhase.PAUSED) {
                LinearProgressIndicator(progress = fraction, modifier = Modifier.fillMaxWidth())
                Text("$percent% · ${downloaded / (1024 * 1024)} MB of ${total / (1024 * 1024)} MB")
            }
            message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Wi-Fi only", modifier = Modifier.weight(1f))
                Switch(checked = wifiOnly, onCheckedChange = onWifiOnly)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when (phase) {
                    ModelPhase.DOWNLOADING, ModelPhase.VERIFYING -> TextButton(onClick = onPause) { Text("Pause") }
                    ModelPhase.READY, ModelPhase.LOADING -> TextButton(onClick = onDelete) { Text("Delete model") }
                    else -> Button(onClick = onDownload) { Text(if (phase == ModelPhase.PAUSED) "Resume" else "Download model") }
                }
                if (phase == ModelPhase.FAILED || phase == ModelPhase.UNAVAILABLE) {
                    TextButton(onClick = onDownload) { Text("Try again") }
                }
                if (phase == ModelPhase.READY) {
                    Text("Offline ready", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun ConsentToggle(
    title: String,
    body: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(body, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
private fun SettingsSection(title: String, body: String) {
    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
