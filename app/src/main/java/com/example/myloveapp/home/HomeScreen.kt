package com.example.myloveapp.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun HomeScreen(
    onOpenCompanion: () -> Unit = {},
    onOpenMemories: () -> Unit = {},
    onOpenMemory: (Long) -> Unit = {},
    onOpenDate: (Long) -> Unit = {},
    onOpenCycle: () -> Unit = {},
    onOpenPrayer: () -> Unit = {},
    onOpenTasbih: () -> Unit = {},
    onOpenSleep: () -> Unit = {},
    onOpenCare: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Assalamu alaikum", style = MaterialTheme.typography.headlineMedium)
        Text(state.dateLabel, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        DashCard("Prayer", state.prayer.ifBlank { "Prayer times are not available yet." })
        state.cycle?.let { DashCard("Cycle", it) }
        state.sleep?.let { DashCard("Sleep", it) }
        state.memoryTitle?.let { title ->
            DashCard("Latest memory", title, onClick = { state.memoryId?.let(onOpenMemory) })
        }
        state.specialTitle?.let { title ->
            DashCard("Special date", title, onClick = { state.specialId?.let(onOpenDate) })
        }
        state.reminder?.let { DashCard("Next reminder", it) }
        if (state.memoryTitle == null && state.specialTitle == null && state.reminder == null) {
            DashCard("Coming up", "Nothing else is scheduled.")
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Quick actions", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onOpenCycle) { Text("Log period") }
                TextButton(onClick = onOpenPrayer) { Text("Prayer times") }
                TextButton(onClick = onOpenTasbih) { Text("Tasbih") }
                TextButton(onClick = onOpenSleep) { Text("Sleep") }
                TextButton(onClick = onOpenMemories) { Text("Memories") }
                TextButton(onClick = onOpenCare) { Text("Add a reminder") }
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Companion", style = MaterialTheme.typography.titleMedium)
                Text("A private place to talk. Cycle answers use your logged data. Not medical advice.")
                Button(onClick = onOpenCompanion, modifier = Modifier.padding(top = 8.dp)) { Text("Open companion") }
            }
        }
    }
}

@Composable
private fun DashCard(title: String, body: String, onClick: (() -> Unit)? = null) {
    Card(modifier = Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, modifier = Modifier.padding(top = 4.dp))
        }
    }
}
