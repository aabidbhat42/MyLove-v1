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
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(24.dp))

        Text("Profile", style = MaterialTheme.typography.titleMedium)
        Text("Display name, language, timezone — coming soon", style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(16.dp))

        Text("Privacy & Data", style = MaterialTheme.typography.titleMedium)
        Text("App lock, encrypted backup, export, delete — coming soon", style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(16.dp))

        Text("AI", style = MaterialTheme.typography.titleMedium)
        Text("Model provider, consent, conversation history — coming soon", style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(16.dp))

        Text("Theme", style = MaterialTheme.typography.titleMedium)
        Text("Light / Dark / System — coming soon", style = MaterialTheme.typography.bodyMedium)
    }
}
