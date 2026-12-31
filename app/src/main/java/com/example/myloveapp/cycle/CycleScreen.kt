package com.example.myloveapp.cycle

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myloveapp.data.entity.CycleProfile
import com.example.myloveapp.data.entity.DailyCheckIn
import com.example.myloveapp.data.entity.PeriodEntry
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CycleScreen(viewModel: CycleViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val colors = CyclePalette.of(isSystemInDarkTheme())
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    if (state.showOnboarding) {
        CycleOnboarding(colors, viewModel::skipOnboarding, viewModel::finishOnboarding)
        return
    }
    Column(
        modifier = Modifier.fillMaxSize().background(colors.background).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Cycle", style = MaterialTheme.typography.headlineMedium, color = colors.plum)
        Text("Estimates from your saved dates. Not a diagnosis, and not contraception.", color = colors.muted)
        if (state.entries.isNotEmpty() && state.profile?.onboardingCompleted != true) {
            Card(colors = CardDefaults.cardColors(containerColor = colors.blush)) {
                Column(Modifier.padding(12.dp)) {
                    Text("You can add earlier periods from Profile. Existing records stay as they are.", color = colors.ink)
                }
            }
        }
        state.message?.let { Text(it, color = colors.rose) }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CycleSection.entries.forEach { section ->
                FilterChip(
                    selected = state.section == section,
                    onClick = { viewModel.selectSection(section) },
                    label = { Text(section.name.lowercase().replaceFirstChar { it.titlecase() }) }
                )
            }
        }
        when (state.section) {
            CycleSection.OVERVIEW -> Overview(state, colors, viewModel)
            CycleSection.CALENDAR -> CalendarPane(state, colors, viewModel)
            CycleSection.LOG -> LogPane(state, colors, viewModel)
            CycleSection.HISTORY -> HistoryPane(state, colors, viewModel)
            CycleSection.INSIGHTS -> InsightsPane(state, colors)
            CycleSection.PROFILE -> ProfilePane(state, colors, viewModel)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Overview(state: CycleUiState, colors: CycleColors, viewModel: CycleViewModel) {
    val prediction = state.prediction
    val showPrediction = state.profile?.wantPredictions != false
    val showFertile = state.profile?.wantFertile != false
    Card(colors = CardDefaults.cardColors(containerColor = colors.card), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CycleRing(prediction, colors)
            Text(if (prediction.isOnPeriod) "On a recorded period" else "Not on a recorded period", color = colors.ink)
            if (showPrediction && prediction.nextPeriodStart != null) {
                val range = if (prediction.predictionEarliest != null && prediction.predictionLatest != null) {
                    "${prediction.predictionEarliest} – ${prediction.predictionLatest}"
                } else {
                    prediction.nextPeriodStart.toString()
                }
                Text("Next period estimate: $range", color = colors.plum, style = MaterialTheme.typography.titleMedium)
                Text(prediction.confidenceLabel.ifBlank { "Confidence is not estimated." }, color = colors.muted)
                if (prediction.estimateIsLate) {
                    Text("That median date has passed. This is not a diagnosis.", color = colors.muted)
                } else if (state.assessment.daysUntilNext != null) {
                    Text("${state.assessment.daysUntilNext} days until the median date.", color = colors.ink)
                }
            } else if (!showPrediction) {
                Text("Period predictions are turned off in Profile.", color = colors.muted)
            } else {
                Text("No countdown. ${prediction.historyLabel}", color = colors.muted)
            }
            Text(prediction.basis.ifBlank { state.assessment.historyLabel }, color = colors.muted)
        }
    }
    InfoCard("Phase", state.assessment.phaseExplanation, colors)
    if (showFertile) InfoCard("Fertile window", state.assessment.fertileNote, colors)
    if (state.assessment.positiveOvulationTests.isNotEmpty()) {
        InfoCard(
            "Ovulation test you recorded",
            "You saved a positive ovulation test on ${state.assessment.positiveOvulationTests.joinToString(", ")}. That is your note. It does not move the calendar estimate.",
            colors
        )
    }
    TodayCard(state, colors)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { viewModel.selectSection(CycleSection.LOG) }) { Text("Log today") }
        OutlinedButton(onClick = { viewModel.selectSection(CycleSection.CALENDAR) }) { Text("Calendar") }
        OutlinedButton(onClick = { viewModel.selectSection(CycleSection.HISTORY) }) { Text("History") }
        OutlinedButton(onClick = { viewModel.selectSection(CycleSection.INSIGHTS) }) { Text("Insights") }
    }
    val insight = state.assessment.insights.firstOrNull()
    if (insight == null) {
        InfoCard("Insight", "There is not enough repeated history for a personal insight yet. Keep logging, and only patterns that are actually in the records will appear.", colors)
    } else {
        InfoCard(insight.title, insight.body + " Evidence: " + insight.evidence, colors)
    }
}

@Composable
private fun CycleRing(prediction: CyclePrediction, colors: CycleColors) {
    val description = buildString {
        append(if (prediction.currentCycleDay != null) "Cycle day ${prediction.currentCycleDay}. " else "No cycle day. ")
        append(prediction.phaseLabel ?: "Phase not estimated.")
    }
    Box(Modifier.size(220.dp).semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawArc(colors.blush, 0f, 360f, false, style = Stroke(18.dp.toPx(), cap = StrokeCap.Round))
            val median = prediction.medianCycleLength
            val day = prediction.currentCycleDay
            if (median != null && day != null && median > 0) {
                val sweep = (day.toFloat() / median.toFloat()).coerceIn(0f, 1f) * 360f
                drawArc(colors.rose, -90f, sweep, false, style = Stroke(18.dp.toPx(), cap = StrokeCap.Round))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                prediction.currentCycleDay?.let { "Day $it" } ?: "No day",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.plum
            )
            Text(prediction.phaseLabel ?: "Phase withheld", color = colors.muted)
        }
    }
}

@Composable
private fun TodayCard(state: CycleUiState, colors: CycleColors) {
    val today = LocalDate.now()
    val check = state.checkIns.firstOrNull { it.date == today }
    val symptoms = state.symptoms.filter { it.date == today }
    val mood = state.moods.lastOrNull { it.date == today }
    InfoCard(
        "Today",
        listOf(
            "Bleeding: ${check?.flow ?: "not logged"}",
            "Pain: ${check?.pain?.toString() ?: "not logged"}",
            "Energy: ${check?.energy ?: "not logged"}",
            "Sleep quality: ${check?.sleepQuality?.toString() ?: "not logged"}",
            "Symptoms: ${if (symptoms.isEmpty()) "none logged" else symptoms.joinToString { CycleCatalog.label(it.symptomType) }}",
            "Mood: ${mood?.moods ?: "not logged"}",
            "Notes: ${check?.notes ?: "none"}"
        ).joinToString("\n"),
        colors
    )
}

@Composable
private fun CalendarPane(state: CycleUiState, colors: CycleColors, viewModel: CycleViewModel) {
    var month by remember { mutableStateOf(YearMonth.from(state.selectedDate)) }
    Card(colors = CardDefaults.cardColors(containerColor = colors.card), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { month = month.minusMonths(1) }) { Text("Previous") }
                Text(
                    "${month.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${month.year}",
                    modifier = Modifier.weight(1f),
                    color = colors.plum
                )
                TextButton(onClick = { month = month.plusMonths(1) }) { Text("Next") }
            }
            val days = CycleCalendar.monthDays(month)
            val offset = (month.atDay(1).dayOfWeek.value - 1).coerceAtLeast(0)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { Text(it, color = colors.muted, style = MaterialTheme.typography.labelSmall) }
            }
            val cells = List(offset) { null } + days
            cells.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    week.forEach { day ->
                        if (day == null) {
                            Box(Modifier.size(36.dp))
                        } else {
                            val marker = CycleCalendar.markerFor(day, state.entries, state.prediction)
                            val logged = state.symptoms.any { it.date == day } || state.checkIns.any { it.date == day }
                            val spotting = state.checkIns.any { it.date == day && it.flow == "spotting" } && marker == DayMarker.NONE
                            val ovulation = state.profile?.wantFertile != false && state.prediction.ovulationEstimate == day
                            val color = when {
                                day == state.selectedDate -> colors.rose
                                marker == DayMarker.PERIOD -> colors.coral
                                spotting -> colors.lavender
                                marker == DayMarker.PREDICTED_PERIOD -> colors.blush
                                ovulation -> colors.plum
                                marker == DayMarker.FERTILE && state.profile?.wantFertile != false -> colors.sage
                                else -> colors.ivory
                            }
                            TextButton(
                                onClick = { viewModel.selectDate(day) },
                                modifier = Modifier.size(36.dp).clip(CircleShape).background(color),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    day.dayOfMonth.toString() + if (logged) "·" else "",
                                    color = if (day == state.selectedDate) colors.onRose else colors.ink
                                )
                            }
                        }
                    }
                }
            }
            Text("Selected ${state.selectedDate}. Coral is a recorded period, blush is a predicted period, sage is an estimated fertile day, and a dot means something was logged.", color = colors.muted)
            DayDetail(state, colors, viewModel)
        }
    }
}

@Composable
private fun DayDetail(state: CycleUiState, colors: CycleColors, viewModel: CycleViewModel) {
    val day = state.selectedDate
    val check = state.checkIns.firstOrNull { it.date == day }
    val symptoms = state.symptoms.filter { it.date == day }
    Text(day.toString(), color = colors.plum, style = MaterialTheme.typography.titleMedium)
    Text("Flow ${check?.flow ?: "not logged"}. Pain ${check?.pain ?: "not logged"}.", color = colors.ink)
    symptoms.forEach { symptom ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${CycleCatalog.label(symptom.symptomType)} · ${symptom.severity}", modifier = Modifier.weight(1f), color = colors.ink)
            TextButton(onClick = { viewModel.deleteSymptom(symptom.id) }) { Text("Remove") }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { viewModel.logPeriodStart(day) }) { Text("Log start") }
        Button(onClick = { viewModel.logPeriodEnd(day) }) { Text("Log end") }
        OutlinedButton(onClick = { viewModel.selectSection(CycleSection.LOG) }) { Text("Log this day") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LogPane(state: CycleUiState, colors: CycleColors, viewModel: CycleViewModel) {
    val date = state.selectedDate
    val existing = state.checkIns.firstOrNull { it.date == date }
    var flow by remember(date, existing?.flow) { mutableStateOf(existing?.flow ?: "none") }
    var pain by remember(date, existing?.pain) { mutableStateOf((existing?.pain ?: 0).toFloat()) }
    var energy by remember(date, existing?.energy) { mutableStateOf(existing?.energy ?: "normal") }
    var discharge by remember(date, existing?.discharge) { mutableStateOf(existing?.discharge) }
    var sleepQuality by remember(date, existing?.sleepQuality) { mutableStateOf((existing?.sleepQuality ?: 3).toFloat()) }
    var notes by remember(date, existing?.notes) { mutableStateOf(existing?.notes.orEmpty()) }
    var medication by remember(date, existing?.medication) { mutableStateOf(existing?.medication.orEmpty()) }
    var sleepMinutes by remember(date, existing?.sleepMinutes) { mutableStateOf(existing?.sleepMinutes?.toString().orEmpty()) }
    var test by remember(date, existing?.ovulationTest) { mutableStateOf(existing?.ovulationTest) }
    val initial = state.symptoms.filter { it.date == date }.map { it.symptomType }.toSet()
    var selected by remember(date, initial) { mutableStateOf(initial) }
    val savedMood = state.moods.lastOrNull { it.date == date }?.moods.orEmpty()
    var mood by remember(date, savedMood) { mutableStateOf(savedMood) }
    Text("Log ${date}", style = MaterialTheme.typography.titleLarge, color = colors.plum)
    Text("Flow does not start a period by itself. Use Log start when bleeding is a period.", color = colors.muted)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CycleCatalog.flows.forEach { level ->
            FilterChip(selected = flow == level, onClick = { flow = level }, label = { Text(level) })
        }
    }
    Text("Pain ${pain.toInt()} of 10", color = colors.ink)
    Slider(value = pain, onValueChange = { pain = it }, valueRange = 0f..10f, steps = 9)
    Text("Energy", color = colors.ink)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("low", "normal", "high").forEach { level ->
            FilterChip(selected = energy == level, onClick = { energy = level }, label = { Text(level) })
        }
    }
    Text(CycleCatalog.dischargeNote, color = colors.muted)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("dry", "sticky", "creamy", "watery", "egg-white-like", "unsure").forEach { level ->
            FilterChip(selected = discharge == level, onClick = { discharge = if (discharge == level) null else level }, label = { Text(level) })
        }
    }
    CycleCatalog.symptoms.filter { it.group != SymptomGroup.DISCHARGE }.groupBy { it.group }.forEach { (group, options) ->
        Text(group.title, color = colors.plum, style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                FilterChip(
                    selected = option.key in selected,
                    onClick = { selected = if (option.key in selected) selected - option.key else selected + option.key },
                    label = { Text(option.label) }
                )
            }
        }
    }
    Text("Sleep quality ${sleepQuality.toInt()} of 5", color = colors.ink)
    Slider(value = sleepQuality, onValueChange = { sleepQuality = it }, valueRange = 1f..5f, steps = 3)
    OutlinedTextField(sleepMinutes, { sleepMinutes = it.filter(Char::isDigit).take(4) }, label = { Text("Sleep minutes") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(mood, { mood = it }, label = { Text("Mood") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(medication, { medication = it }, label = { Text("Medication or supplements") }, modifier = Modifier.fillMaxWidth())
    Text("Ovulation test, if you took one. This is your record, not a calculation.", color = colors.muted)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("positive", "negative").forEach { level ->
            FilterChip(selected = test == level, onClick = { test = if (test == level) null else level }, label = { Text(level) })
        }
    }
    OutlinedTextField(notes, { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth())
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = {
            viewModel.saveDay(
                DailyCheckIn(
                    date = date,
                    flow = flow,
                    pain = pain.toInt().takeIf { it > 0 },
                    energy = energy,
                    discharge = discharge,
                    sleepQuality = sleepQuality.toInt(),
                    medication = medication.ifBlank { null },
                    sleepMinutes = sleepMinutes.toIntOrNull(),
                    notes = notes.ifBlank { null },
                    ovulationTest = test
                ),
                selected.map { key ->
                    com.example.myloveapp.data.entity.SymptomEntry(
                        date = date,
                        symptomType = key,
                        severity = if (CycleCatalog.symptoms.firstOrNull { it.key == key }?.severity == false) 1 else pain.toInt().coerceAtLeast(1)
                    )
                },
                mood.ifBlank { null }
            )
        }) { Text("Save day") }
        if (existing != null) TextButton(onClick = { viewModel.deleteCheckIn(date) }) { Text("Delete check-in") }
    }
}

@Composable
private fun HistoryPane(state: CycleUiState, colors: CycleColors, viewModel: CycleViewModel) {
    var pendingDelete by remember { mutableStateOf<Long?>(null) }
    var editing by remember { mutableStateOf<PeriodEntry?>(null) }
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete this period?") },
            text = { Text("Only this period row is removed. The rest of the history stays.") },
            confirmButton = { TextButton(onClick = { viewModel.deletePeriod(pendingDelete!!); pendingDelete = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }
    editing?.let { entry ->
        EditPeriodDialog(entry, { editing = null }) { start, end, flow, notes, exact ->
            viewModel.updatePeriod(entry.id, start, end, flow, notes, exact)
            editing = null
        }
    }
    if (state.assessment.reports.isEmpty()) {
        InfoCard("History", "No periods are saved yet.", colors)
    }
    state.assessment.reports.sortedByDescending { it.start }.forEach { report ->
        Card(colors = CardDefaults.cardColors(containerColor = colors.card), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${report.start} – ${report.end ?: "open"}", color = colors.plum, style = MaterialTheme.typography.titleMedium)
                Text(report.cycleLength?.let { length ->
                    val used = if (report.usedForEstimate == false) "Kept in history, not used for the median." else "Used for the estimate."
                    "Cycle length $length days. $used"
                } ?: "Cycle length needs the next period start.", color = colors.ink)
                Text("Bleeding days: ${report.periodDays?.toString() ?: "end not recorded"}", color = colors.ink)
                Text("Flow: ${report.flow ?: "not set"}", color = colors.ink)
                if (report.topSymptoms.isNotEmpty()) {
                    Text("Symptoms: ${report.topSymptoms.joinToString { "${CycleCatalog.label(it.first)} (${it.second})" }}", color = colors.ink)
                }
                report.predictionErrorDays?.let { Text("Earlier estimate was $it days away from this start.", color = colors.muted) }
                report.notes?.let { Text(it, color = colors.muted) }
                val entry = state.entries.firstOrNull { it.startDate == report.start }
                if (entry != null) {
                    Row {
                        TextButton(onClick = { editing = entry }) { Text("Edit") }
                        TextButton(onClick = { pendingDelete = entry.id }) { Text("Delete") }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditPeriodDialog(
    entry: PeriodEntry,
    onDismiss: () -> Unit,
    onSave: (LocalDate, LocalDate?, String?, String?, Boolean) -> Unit
) {
    var start by remember { mutableStateOf(entry.startDate.toString()) }
    var end by remember { mutableStateOf(entry.endDate?.toString().orEmpty()) }
    var flow by remember { mutableStateOf(entry.flowIntensity.orEmpty()) }
    var notes by remember { mutableStateOf(entry.notes.orEmpty()) }
    var exact by remember { mutableStateOf(entry.datesExact) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit period") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(start, { start = it }, label = { Text("Start YYYY-MM-DD") })
                OutlinedTextField(end, { end = it }, label = { Text("End, or blank if open") })
                OutlinedTextField(flow, { flow = it }, label = { Text("Flow") })
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes") })
                FilterChip(selected = exact, onClick = { exact = !exact }, label = { Text(if (exact) "Dates are exact" else "Dates are approximate") })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parsedStart = runCatching { LocalDate.parse(start.trim()) }.getOrNull() ?: return@TextButton
                val parsedEnd = end.trim().ifBlank { null }?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: if (end.isBlank()) null else return@TextButton
                onSave(parsedStart, parsedEnd, flow.ifBlank { null }, notes.ifBlank { null }, exact)
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun InsightsPane(state: CycleUiState, colors: CycleColors) {
    val lengths = state.assessment.intervals
    if (lengths.isEmpty()) {
        InfoCard("Cycle lengths", "A cycle length appears after two period starts. Nothing is filled in before that.", colors)
    } else {
        InfoCard(
            "Cycle lengths",
            "Median ${state.prediction.medianCycleLength ?: "not calculated"} days. " +
                "Mean of the recent usable cycles ${state.prediction.averageCycleLength ?: "not calculated"}. " +
                "Shortest ${state.prediction.shortestCycle ?: "—"}. Longest ${state.prediction.longestCycle ?: "—"}. " +
                "Variation ${state.prediction.variabilityDays?.let { "$it days" } ?: "not calculated"}.",
            colors
        )
        LengthChart(lengths.map { it.days to it.usedForEstimate }, colors)
    }
    val counts = state.symptoms.groupingBy { it.symptomType }.eachCount().entries.sortedByDescending { it.value }.take(6)
    if (counts.isEmpty()) {
        InfoCard("Symptoms", "No symptoms are saved yet, so there is no chart.", colors)
    } else {
        Text("Symptom counts from saved logs", color = colors.plum)
        counts.forEach { (name, count) -> Text("${CycleCatalog.label(name)}: $count", color = colors.ink) }
    }
    if (state.assessment.insights.isEmpty()) {
        InfoCard("Patterns", "No repeated pattern has enough saved days to describe. Weak guesses are not shown.", colors)
    } else {
        state.assessment.insights.forEach { insight ->
            InfoCard(
                insight.title + if (insight.preliminary) " (preliminary)" else "",
                insight.body + " Evidence: " + insight.evidence,
                colors
            )
        }
    }
    state.assessment.notices.forEach { InfoCard("Worth knowing", it, colors) }
    Text("About these estimates", style = MaterialTheme.typography.titleMedium, color = colors.plum)
    CycleEducation.articles.forEach { article ->
        InfoCard(article.title, article.body + "\n\nSource: " + article.source, colors)
    }
}

@Composable
private fun LengthChart(values: List<Pair<Int, Boolean>>, colors: CycleColors) {
    val max = (values.maxOfOrNull { it.first } ?: 1).coerceAtLeast(1)
    Canvas(Modifier.fillMaxWidth().height(120.dp).semantics { contentDescription = "Bar chart of saved cycle lengths" }) {
        val gap = 8.dp.toPx()
        val bar = ((size.width - gap * (values.size - 1)) / values.size).coerceAtLeast(4f)
        values.forEachIndexed { index, (days, used) ->
            val height = size.height * days / max
            drawRoundRect(
                color = if (used) colors.rose else colors.lavender,
                topLeft = Offset(index * (bar + gap), size.height - height),
                size = Size(bar, height),
                cornerRadius = CornerRadius(8.dp.toPx())
            )
        }
    }
    Text("Rose bars are used for the median. Lavender bars are kept but excluded.", color = colors.muted)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfilePane(state: CycleUiState, colors: CycleColors, viewModel: CycleViewModel) {
    val current = state.profile ?: CycleProfile()
    var profile by remember(current) { mutableStateOf(current) }
    var confirmClear by remember { mutableStateOf(false) }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Delete all cycle records?") },
            text = { Text("This removes periods, check-ins, symptoms, moods saved in Cycle, and the cycle profile from this phone. Sleep, memories, and conversations stay.") },
            confirmButton = { TextButton(onClick = { viewModel.clearCycleData(); confirmClear = false }) { Text("Delete cycle data") } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } }
        )
    }
    Text("These answers are user-reported. The app does not diagnose PCOS, endometriosis, or any other condition.", color = colors.muted)
    OutlinedTextField(profile.typicalCycleLength?.toString().orEmpty(), { profile = profile.copy(typicalCycleLength = it.toIntOrNull()) }, label = { Text("Typical cycle length") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(profile.reminderWording, { profile = profile.copy(reminderWording = it.take(80)) }, label = { Text("Private reminder wording") }, modifier = Modifier.fillMaxWidth())
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = profile.wantPredictions, onClick = { profile = profile.copy(wantPredictions = !profile.wantPredictions) }, label = { Text("Predictions") })
        FilterChip(selected = profile.wantFertile, onClick = { profile = profile.copy(wantFertile = !profile.wantFertile) }, label = { Text("Fertile estimate") })
        FilterChip(selected = profile.wantSymptoms, onClick = { profile = profile.copy(wantSymptoms = !profile.wantSymptoms) }, label = { Text("Symptoms") })
        FilterChip(selected = profile.wantCheckIns, onClick = { profile = profile.copy(wantCheckIns = !profile.wantCheckIns) }, label = { Text("Check-ins") })
        FilterChip(selected = profile.remindersEnabled, onClick = { profile = profile.copy(remindersEnabled = !profile.remindersEnabled) }, label = { Text("Reminders") })
        FilterChip(selected = profile.remindPeriod, onClick = { profile = profile.copy(remindPeriod = !profile.remindPeriod) }, label = { Text("Period reminder") })
        FilterChip(selected = profile.remindDailyLog, onClick = { profile = profile.copy(remindDailyLog = !profile.remindDailyLog) }, label = { Text("Log reminder") })
        FilterChip(selected = profile.remindMedication, onClick = { profile = profile.copy(remindMedication = !profile.remindMedication) }, label = { Text("Medication reminder") })
        FilterChip(selected = profile.remindCheckIn, onClick = { profile = profile.copy(remindCheckIn = !profile.remindCheckIn) }, label = { Text("Check-in reminder") })
    }
    Button(onClick = { viewModel.saveProfile(profile) }) { Text("Save profile") }
    OutlinedButton(onClick = viewModel::shareExport) { Text("Export for a clinician") }
    TextButton(onClick = { confirmClear = true }) { Text("Delete cycle data") }
    if (state.profile?.onboardingCompleted != true) {
        TextButton(onClick = viewModel::skipOnboarding) { Text("Hide the first-run questions") }
    }
}

@Composable
private fun InfoCard(title: String, body: String, colors: CycleColors) {
    Card(colors = CardDefaults.cardColors(containerColor = colors.card), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = colors.plum)
            Text(body, color = colors.ink)
        }
    }
}
