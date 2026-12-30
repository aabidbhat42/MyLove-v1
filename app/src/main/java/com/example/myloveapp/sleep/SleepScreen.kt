package com.example.myloveapp.sleep

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun SleepScreen(viewModel: SleepViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val clock = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Text("Sleep", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 16.dp))
            Text("A journal you fill in yourself. It is not a sleep monitor and it does not say whether a night was enough.", style = MaterialTheme.typography.bodyMedium)
            state.message?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val active = state.active
                    if (active == null) {
                        Text("No sleep session is open.")
                        Button(onClick = viewModel::start, modifier = Modifier.padding(top = 8.dp)) { Text("Start sleep") }
                    } else {
                        Text("Open since ${active.bedtime.format(clock)}")
                        Button(onClick = viewModel::wake, modifier = Modifier.padding(top = 8.dp)) { Text("Wake up") }
                    }
                    Text(state.averageLabel, modifier = Modifier.padding(top = 8.dp))
                    Text(state.qualityLabel)
                }
            }
        }
        item { TextButton(onClick = { viewModel.beginEdit(null) }) { Text("Add a past night") } }
        if (state.editing) {
            item { SleepEditor(state.draft, viewModel) }
        }
        items(state.entries, key = { it.id }) { entry ->
            val duration = SleepRules.durationMinutes(entry.bedtime, entry.wakeTime)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(entry.bedtime.format(clock), style = MaterialTheme.typography.titleSmall)
                    Text(if (entry.wakeTime == null) "Still open" else "Woke ${entry.wakeTime.format(clock)}")
                    Text(if (duration == null) "Duration is not calculated yet." else SleepRules.formatDuration(duration))
                    entry.quality?.let { Text("Quality $it of 5") }
                    entry.notes?.let { Text(it) }
                    Row {
                        TextButton(onClick = { viewModel.beginEdit(entry) }) { Text("Edit") }
                        TextButton(onClick = { viewModel.askDelete(entry.id) }) { Text("Delete") }
                    }
                }
            }
        }
    }
    state.pendingDelete?.let { id ->
        AlertDialog(
            onDismissRequest = { viewModel.askDelete(null) },
            title = { Text("Delete this sleep entry?") },
            text = { Text("This removes the times and notes from this phone.") },
            confirmButton = { TextButton(onClick = { viewModel.delete(id) }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { viewModel.askDelete(null) }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SleepEditor(draft: SleepDraft, viewModel: SleepViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Times use this phone's local clock, like 2026-04-02 23:10.")
            OutlinedTextField(draft.bedtime, { viewModel.updateDraft(draft.copy(bedtime = it)) }, label = { Text("Bedtime") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(draft.wake, { viewModel.updateDraft(draft.copy(wake = it)) }, label = { Text("Wake time") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(draft.notes, { viewModel.updateDraft(draft.copy(notes = it)) }, label = { Text("Notes, optional") }, modifier = Modifier.fillMaxWidth())
            Row {
                (1..5).forEach { score ->
                    TextButton(onClick = { viewModel.updateDraft(draft.copy(quality = if (draft.quality == score) null else score)) }) {
                        Text(if (draft.quality == score) "[$score]" else "$score")
                    }
                }
            }
            Row {
                Button(onClick = viewModel::saveDraft) { Text("Save") }
                TextButton(onClick = viewModel::cancelEdit) { Text("Cancel") }
            }
        }
    }
}
