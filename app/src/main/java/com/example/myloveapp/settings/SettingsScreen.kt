package com.example.myloveapp.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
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
        SettingsSection(
            title = "AI",
            body = "Model provider, consent, conversation history — coming soon"
        )
        SettingsSection(
            title = "Theme",
            body = "Light / Dark / System — follows system for now"
        )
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
