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

@Composable
fun SettingsScreen(
    onOpenSleep: () -> Unit = {},
    onOpenCare: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val consent by viewModel.consent.collectAsState()
    val hasToken by viewModel.hasToken.collectAsState()
    var tokenInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))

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
                    "Remote AI is off by default. Prompts go to Hugging Face Inference Providers only after you allow remote AI and save a token on this device. Cycle, mood, sleep, and memory data are not sent unless you also enable that category.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                ConsentToggle(
                    title = "Allow remote AI requests",
                    body = "Enables sending prompts to Hugging Face. No personal data is included unless a category below is also enabled.",
                    checked = consent.remoteCallsAllowed,
                    onCheckedChange = viewModel::setRemoteCallsAllowed
                )
                ConsentToggle(
                    title = "Share cycle data",
                    body = viewModel.disclosure(PersonalDataKind.CYCLE),
                    checked = consent.cycleDataAllowed,
                    onCheckedChange = viewModel::setCycleDataAllowed,
                    enabled = consent.remoteCallsAllowed
                )
                ConsentToggle(
                    title = "Share mood data",
                    body = viewModel.disclosure(PersonalDataKind.MOOD),
                    checked = consent.moodDataAllowed,
                    onCheckedChange = viewModel::setMoodDataAllowed,
                    enabled = consent.remoteCallsAllowed
                )
                ConsentToggle(
                    title = "Share sleep data",
                    body = viewModel.disclosure(PersonalDataKind.SLEEP),
                    checked = consent.sleepDataAllowed,
                    onCheckedChange = viewModel::setSleepDataAllowed,
                    enabled = consent.remoteCallsAllowed
                )
                ConsentToggle(
                    title = "Share memories",
                    body = viewModel.disclosure(PersonalDataKind.MEMORY),
                    checked = consent.memoryDataAllowed,
                    onCheckedChange = viewModel::setMemoryDataAllowed,
                    enabled = consent.remoteCallsAllowed
                )
                TextButton(onClick = viewModel::disablePersonalSharing) {
                    Text("Turn off cycle, mood, sleep, and memory sharing")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    if (hasToken) "A token is saved on this device." else "No token saved.",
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

        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Everyday care", style = MaterialTheme.typography.titleMedium)
                Text("Sleep is a journal. Reminders stay on this phone and are off until you enable them.")
                TextButton(onClick = onOpenSleep) { Text("Sleep journal") }
                TextButton(onClick = onOpenCare) { Text("Reminders and quiet hours") }
            }
        }
        SettingsSection(
            title = "Theme",
            body = "Light / Dark / System — follows system for now"
        )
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
