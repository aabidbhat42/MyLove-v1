package com.example.myloveapp.cycle

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun CycleScreen(viewModel: CycleViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

    var symptomText by remember { mutableStateOf("") }
    var symptomSeverity by remember { mutableStateOf(3) }
    var moodText by remember { mutableStateOf("") }
    var moodIntensity by remember { mutableStateOf(3) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Cycle", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        if (state.entries.isEmpty()) {
            Text("No period data yet. Log your first period to start predictions.")
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { viewModel.logPeriodStart() }) {
                Text("Log period start")
            }
        } else {
            val p = state.prediction
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Current cycle day: ${p.currentCycleDay ?: "—"}")
                    Text("On period: ${if (p.isOnPeriod) "Yes" else "No"}")
                    Text("Average cycle length: ${p.averageCycleLength ?: "—"} days")
                    Text("Average period length: ${p.averagePeriodLength ?: "—"} days")
                    Text("Next period: ${p.nextPeriodStart?.format(formatter) ?: "—"}")
                    Text("Fertile window: ${p.fertileWindowStart?.format(formatter) ?: "—"} – ${p.fertileWindowEnd?.format(formatter) ?: "—"}")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row {
                Button(onClick = { viewModel.logPeriodStart() }) {
                    Text("Log start")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = { viewModel.logPeriodEnd() }, enabled = p.isOnPeriod) {
                    Text("Log end")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Period history", style = MaterialTheme.typography.titleMedium)
            state.entries.forEach { entry ->
                Text(
                    "${entry.startDate.format(formatter)} – ${entry.endDate?.format(formatter) ?: "open"}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Log symptom", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = symptomText,
                onValueChange = { symptomText = it },
                label = { Text("Symptom") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Severity: $symptomSeverity", style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = symptomSeverity.toFloat(),
                onValueChange = { symptomSeverity = it.toInt().coerceIn(1, 5) },
                valueRange = 1f..5f,
                steps = 3
            )
            Button(
                onClick = {
                    if (symptomText.isNotBlank()) {
                        viewModel.logSymptom(symptomText.trim(), symptomSeverity)
                        symptomText = ""
                    }
                },
                modifier = Modifier.padding(top = 8.dp)
            ) { Text("Save symptom") }

            if (state.symptoms.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Recent symptoms", style = MaterialTheme.typography.titleSmall)
                state.symptoms.take(5).forEach { s ->
                    Text(
                        "${s.date.format(formatter)}: ${s.symptomType} (severity ${s.severity})",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Log mood", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = moodText,
                onValueChange = { moodText = it },
                label = { Text("Mood") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Intensity: $moodIntensity", style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = moodIntensity.toFloat(),
                onValueChange = { moodIntensity = it.toInt().coerceIn(1, 5) },
                valueRange = 1f..5f,
                steps = 3
            )
            Button(
                onClick = {
                    if (moodText.isNotBlank()) {
                        viewModel.logMood(moodText.trim(), moodIntensity)
                        moodText = ""
                    }
                },
                modifier = Modifier.padding(top = 8.dp)
            ) { Text("Save mood") }

            if (state.moods.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Recent moods", style = MaterialTheme.typography.titleSmall)
                state.moods.take(5).forEach { m ->
                    Text(
                        "${m.date.format(formatter)}: ${m.moods} (intensity ${m.intensity ?: "—"})",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
