package com.example.myloveapp.islam

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.runtime.collectAsState

@Composable
fun PrayerTimesScreen(viewModel: PrayerTimesViewModel) {
    val state by viewModel.state.collectAsState()
    val settings = state.settings
    var showMethods by remember { mutableStateOf(false) }
    var latitude by remember(settings.manualLatitude) { mutableStateOf(settings.manualLatitude) }
    var longitude by remember(settings.manualLongitude) { mutableStateOf(settings.manualLongitude) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val allowed = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (allowed) viewModel.setUseDeviceLocation(true) else viewModel.onLocationPermissionDenied()
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (showMethods) {
        MethodDialog(
            selected = settings.method,
            onSelect = {
                viewModel.setMethod(it)
                showMethods = false
            },
            onDismiss = { showMethods = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Prayer times", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Calculated estimates for the method you select. A local mosque may use a different timetable. No method is universally correct.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        state.notice?.let { notice ->
            Text(notice, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        }

        when (val result = state.result) {
            is PrayerDayResult.Ready -> ReadyCard(result)
            is PrayerDayResult.Unavailable -> {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (state.searching) "Looking for a location fix." else result.message,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (settings.useDeviceLocation && !state.searching) {
                            TextButton(onClick = viewModel::refresh) { Text("Try location again") }
                        }
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Calculation", style = MaterialTheme.typography.titleMedium)
                Text("Method", style = MaterialTheme.typography.labelLarge)
                Text(settings.method.label, style = MaterialTheme.typography.bodyLarge)
                TextButton(onClick = { showMethods = true }) { Text("Change method") }
                Text("Asr", style = MaterialTheme.typography.labelLarge)
                Text(
                    "Shafi'i is the earlier Asr. Hanafi is the later Asr. This stays as you set it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AsrJuristicMethod.entries.forEach { method ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = settings.asr == method,
                                onClick = { viewModel.setAsr(method) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = settings.asr == method, onClick = null)
                        Text(method.label, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Location", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Use this device's location", modifier = Modifier.weight(1f))
                    Switch(
                        checked = settings.useDeviceLocation,
                        onCheckedChange = { enabled ->
                            if (!enabled) {
                                viewModel.setUseDeviceLocation(false)
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    )
                                )
                            }
                        }
                    )
                }
                Text(
                    "Location stays on this device and is not sent to the companion. Permission is asked only when you turn this on.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!settings.useDeviceLocation) {
                    Text("Device location is off. These saved coordinates are used instead.")
                } else {
                    Text("If this phone cannot provide a fix, these saved coordinates are used.")
                }
                    OutlinedTextField(
                        value = latitude,
                        onValueChange = { latitude = it },
                        label = { Text("Latitude") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = longitude,
                        onValueChange = { longitude = it },
                        label = { Text("Longitude") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Button(onClick = { viewModel.setManualCoordinates(latitude, longitude) }) {
                        Text("Save coordinates")
                    }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ReadyCard(result: PrayerDayResult.Ready) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(result.dateLabel, style = MaterialTheme.typography.titleMedium)
            Text(
                "${result.methodLabel} · Asr ${result.asrLabel}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(result.sourceLabel, style = MaterialTheme.typography.bodyMedium)
            Text(
                "Times shown in ${result.zoneLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            result.times.forEach { time ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(time.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    Text(time.label, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun MethodDialog(
    selected: PrayerCalculationMethod,
    onSelect: (PrayerCalculationMethod) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Calculation method") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                PrayerCalculationMethod.entries.forEach { method ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = method == selected,
                                onClick = { onSelect(method) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = method == selected, onClick = null)
                        Text(method.label, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
