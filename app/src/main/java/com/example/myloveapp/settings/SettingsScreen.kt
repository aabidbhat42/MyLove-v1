package com.example.myloveapp.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myloveapp.ai.PersonalDataKind

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val consent by viewModel.consent.collectAsState()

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
                    "Remote AI is off by default. Personal cycle, mood, sleep, and memory data are never sent unless you enable both remote AI and that category.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                ConsentToggle(
                    title = "Allow remote AI requests",
                    body = "Enables sending prompts to a remote provider. No personal data is included unless a category below is also enabled.",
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
