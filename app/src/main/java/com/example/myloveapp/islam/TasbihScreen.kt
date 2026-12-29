package com.example.myloveapp.islam

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.collectAsState

private val presetTargets = listOf(33, 99, 100)

@Composable
fun TasbihScreen(viewModel: TasbihViewModel) {
    val state by viewModel.state.collectAsState()
    var showDhikr by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var showTarget by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    val session = state.session
    val selected = state.dhikr.firstOrNull { it.id == state.selectedId }

    if (showDhikr) {
        DhikrDialog(
            dhikr = state.dhikr,
            selectedId = state.selectedId,
            onSelect = {
                viewModel.select(it)
                showDhikr = false
            },
            onAdd = {
                showDhikr = false
                showAdd = true
            },
            onDismiss = { showDhikr = false }
        )
    }
    if (showAdd) {
        AddDhikrDialog(
            onSave = { label, arabic, transliteration, meaning, target ->
                viewModel.addCustom(label, arabic, transliteration, meaning, target)
                showAdd = false
            },
            onDismiss = { showAdd = false }
        )
    }
    if (showTarget && session != null) {
        TargetDialog(
            current = session.targetCount,
            onSave = {
                viewModel.setTarget(it)
                showTarget = false
            },
            onDismiss = { showTarget = false }
        )
    }
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset count?") },
            text = { Text("This round is saved. The counter goes back to zero. Completed rounds stay in the history.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    viewModel.reset()
                }) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(selected?.label ?: "Tasbih", style = MaterialTheme.typography.headlineSmall)
                selected?.transliteration?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            TextButton(onClick = { showDhikr = true }) { Text("Change") }
        }
        selected?.arabic?.let {
            Text(
                it,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        selected?.meaning?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        state.message?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
        if (session != null) {
            val reached = session.count >= session.targetCount
            Text("${session.count} / ${session.targetCount}", style = MaterialTheme.typography.titleMedium)
            LinearProgressIndicator(
                progress = { (session.count.toFloat() / session.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )
            if (reached) {
                Text(
                    "Target reached. The count stays until you reset.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                "Today ${state.todayForDhikr} · All dhikr ${state.todayOverall} · Saved rounds ${state.savedSessions}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val description = "Count ${session.count} of ${session.targetCount}. Tap to add one."
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .heightIn(min = 160.dp)
                    .semantics { contentDescription = description }
                    .clickable(role = Role.Button, onClick = viewModel::increment),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        session.count.toString(),
                        style = MaterialTheme.typography.displayLarge,
                        textAlign = TextAlign.Center
                    )
                    Text("Tap to count", style = MaterialTheme.typography.titleMedium)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = viewModel::undo,
                    enabled = session.lastIncrementAt != null,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Undo") }
                OutlinedButton(
                    onClick = { confirmReset = true },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Reset") }
            }
            TextButton(onClick = { showTarget = true }) { Text("Target ${session.targetCount}") }
        } else {
            Spacer(modifier = Modifier.weight(1f))
            Text("Add a dhikr to start.", style = MaterialTheme.typography.bodyLarge)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Vibration", modifier = Modifier.weight(1f))
            Switch(
                checked = state.vibration,
                onCheckedChange = viewModel::setVibration
            )
        }
    }
}

@Composable
private fun DhikrDialog(
    dhikr: List<TasbihDhikr>,
    selectedId: Long?,
    onSelect: (Long) -> Unit,
    onAdd: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Dhikr") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "Common phrases only. No Quran or Hadith reference is attached.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                dhikr.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(
                                selected = item.id == selectedId,
                                onClick = { onSelect(item.id) },
                                role = Role.RadioButton
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = item.id == selectedId, onClick = null)
                        Text(item.label, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onAdd) { Text("Add custom") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
private fun AddDhikrDialog(
    onSave: (String, String, String, String, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var label by remember { mutableStateOf("") }
    var arabic by remember { mutableStateOf("") }
    var transliteration by remember { mutableStateOf("") }
    var meaning by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("33") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom dhikr") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(label, { label = it }, label = { Text("Label") }, singleLine = true)
                OutlinedTextField(arabic, { arabic = it }, label = { Text("Arabic, optional") }, singleLine = true)
                OutlinedTextField(transliteration, { transliteration = it }, label = { Text("Transliteration, optional") }, singleLine = true)
                OutlinedTextField(meaning, { meaning = it }, label = { Text("English meaning, optional") }, singleLine = true)
                OutlinedTextField(
                    target,
                    { target = it },
                    label = { Text("Target") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(label, arabic, transliteration, meaning, target.toIntOrNull() ?: 0)
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun TargetDialog(current: Int, onSave: (Int) -> Unit, onDismiss: () -> Unit) {
    var custom by remember(current) { mutableStateOf(if (current in presetTargets) "" else current.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Target") },
        text = {
            Column {
                presetTargets.forEach { target ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(selected = current == target && custom.isEmpty(), onClick = { onSave(target) }, role = Role.RadioButton),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = current == target && custom.isEmpty(), onClick = null)
                        Text(target.toString(), modifier = Modifier.padding(start = 8.dp))
                    }
                }
                OutlinedTextField(
                    value = custom,
                    onValueChange = { custom = it },
                    label = { Text("Custom") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(custom.toIntOrNull() ?: current) }) { Text("Save custom") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
