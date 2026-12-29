package com.example.myloveapp.cycle

import androidx.compose.foundation.layout.*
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
    var moodText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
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
            Text("Current cycle day: ${p.currentCycleDay ?: "—"}")
            Text("On period: ${if (p.isOnPeriod) "Yes" else "No"}")
            Text("Average cycle length: ${p.averageCycleLength ?: "—"} days")
            Text("Average period length: ${p.averagePeriodLength ?: "—"} days")
            Text("Next period: ${p.nextPeriodStart?.format(formatter) ?: "—"}")
            Text("Fertile window: ${p.fertileWindowStart?.format(formatter) ?: "—"} – ${p.fertileWindowEnd?.format(formatter) ?: "—"}")

            Spacer(modifier = Modifier.height(24.dp))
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
            Text("Log symptom", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = symptomText,
                onValueChange = { symptomText = it },
                label = { Text("Symptom") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    if (symptomText.isNotBlank()) {
                        viewModel.logSymptom(symptomText.trim())
                        symptomText = ""
                    }
                },
                modifier = Modifier.padding(top = 8.dp)
            ) { Text("Save symptom") }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Log mood", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = moodText,
                onValueChange = { moodText = it },
                label = { Text("Mood") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    if (moodText.isNotBlank()) {
                        viewModel.logMood(moodText.trim())
                        moodText = ""
                    }
                },
                modifier = Modifier.padding(top = 8.dp)
            ) { Text("Save mood") }
        }
    }
}
