package com.example.myloveapp.cycle

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CycleScreen(viewModel: CycleViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var visibleMonth by remember { mutableStateOf(YearMonth.now()) }
    var symptomText by remember { mutableStateOf("") }
    var symptomSeverity by remember { mutableStateOf(3) }
    var symptomNotes by remember { mutableStateOf("") }
    var moodText by remember { mutableStateOf("") }
    var moodIntensity by remember { mutableStateOf(3) }
    var moodNotes by remember { mutableStateOf("") }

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
            MonthCalendar(
                yearMonth = visibleMonth,
                selectedDate = selectedDate,
                entries = state.entries,
                prediction = p,
                onPrevious = { visibleMonth = visibleMonth.minusMonths(1) },
                onNext = { visibleMonth = visibleMonth.plusMonths(1) },
                onSelect = { selectedDate = it }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Selected: ${selectedDate.format(formatter)} — ${CycleCalendar.markerFor(selectedDate, state.entries, p).name.lowercase().replace('_', ' ')}",
                style = MaterialTheme.typography.bodyMedium
            )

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

            Spacer(modifier = Modifier.height(16.dp))
            Text("Flow intensity", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("spotting", "light", "medium", "heavy").forEach { level ->
                    FilterChip(
                        selected = false,
                        onClick = { viewModel.setFlowIntensity(level) },
                        label = { Text(level) }
                    )
                }
            }
            val openIntensity = state.entries.firstOrNull { it.endDate == null }?.flowIntensity
            if (openIntensity != null) {
                Text("Current open period flow: $openIntensity", style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Period history", style = MaterialTheme.typography.titleMedium)
            state.entries.forEach { entry ->
                val flow = entry.flowIntensity?.let { " · $it" } ?: ""
                Text(
                    "${entry.startDate.format(formatter)} – ${entry.endDate?.format(formatter) ?: "open"}$flow",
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
            OutlinedTextField(
                value = symptomNotes,
                onValueChange = { symptomNotes = it },
                label = { Text("Notes (optional)") },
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
                        viewModel.logSymptom(symptomText.trim(), symptomSeverity, symptomNotes.trim().ifBlank { null })
                        symptomText = ""
                        symptomNotes = ""
                    }
                },
                modifier = Modifier.padding(top = 8.dp)
            ) { Text("Save symptom") }

            if (state.symptoms.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Recent symptoms", style = MaterialTheme.typography.titleSmall)
                state.symptoms.take(5).forEach { s ->
                    val note = s.notes?.let { " — $it" } ?: ""
                    Text(
                        "${s.date.format(formatter)}: ${s.symptomType} (severity ${s.severity})$note",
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
            OutlinedTextField(
                value = moodNotes,
                onValueChange = { moodNotes = it },
                label = { Text("Notes (optional)") },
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
                        viewModel.logMood(moodText.trim(), moodIntensity, moodNotes.trim().ifBlank { null })
                        moodText = ""
                        moodNotes = ""
                    }
                },
                modifier = Modifier.padding(top = 8.dp)
            ) { Text("Save mood") }

            if (state.moods.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Recent moods", style = MaterialTheme.typography.titleSmall)
                state.moods.take(5).forEach { m ->
                    val note = m.notes?.let { " — $it" } ?: ""
                    Text(
                        "${m.date.format(formatter)}: ${m.moods} (intensity ${m.intensity ?: "—"})$note",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthCalendar(
    yearMonth: YearMonth,
    selectedDate: LocalDate,
    entries: List<com.example.myloveapp.data.entity.PeriodEntry>,
    prediction: CyclePrediction,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSelect: (LocalDate) -> Unit
) {
    val days = CycleCalendar.monthDays(yearMonth)
    val firstDow = yearMonth.atDay(1).dayOfWeek.value % 7 // Sunday = 0

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onPrevious) { Text("<") }
                Text(
                    yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault()) + " " + yearMonth.year,
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(onClick = onNext) { Text(">") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                    Text(it, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            val cells = List(firstDow) { null } + days
            cells.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { day ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .then(if (day != null) Modifier.clickable { onSelect(day) } else Modifier),
                            contentAlignment = Alignment.Center
                        ) {
                            if (day != null) {
                                val marker = CycleCalendar.markerFor(day, entries, prediction)
                                val isSelected = day == selectedDate
                                val label = when {
                                    isSelected -> "[${day.dayOfMonth}]"
                                    marker == DayMarker.PERIOD -> "${day.dayOfMonth}*"
                                    marker == DayMarker.PREDICTED_PERIOD -> "${day.dayOfMonth}~"
                                    marker == DayMarker.FERTILE -> "${day.dayOfMonth}+"
                                    else -> day.dayOfMonth.toString()
                                }
                                Text(label, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    repeat(7 - week.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("* period   ~ predicted   + fertile   [selected]", style = MaterialTheme.typography.labelSmall)
        }
    }
}
