package com.example.myloveapp.cycle

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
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
    val colors = cycleColors()
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val requestNotifications = {
        if (Build.VERSION.SDK_INT >= 33) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    if (state.showOnboarding) {
        CycleOnboarding(colors, viewModel::skipOnboarding, viewModel::finishOnboarding)
        return
    }
    Column(Modifier.fillMaxSize().background(colors.background)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Cycle", style = MaterialTheme.typography.headlineMedium, color = colors.plum)
            Text("From your saved dates. Not a diagnosis, and not contraception.", color = colors.muted, style = MaterialTheme.typography.bodyMedium)
            state.message?.let { Text(it, color = colors.rose) }
            CycleNav(state.section, colors, viewModel::selectSection)
        }
        when (state.section) {
            CycleSection.LOG -> LogPane(state, colors, viewModel, Modifier.weight(1f).padding(horizontal = 16.dp))
            else -> Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (state.section) {
                    CycleSection.OVERVIEW -> Overview(state, colors, viewModel)
                    CycleSection.CALENDAR -> CalendarPane(state, colors, viewModel)
                    CycleSection.HISTORY -> HistoryPane(state, colors, viewModel)
                    CycleSection.INSIGHTS -> InsightsPane(state, colors)
                    CycleSection.PROFILE -> ProfilePane(state, colors, viewModel, requestNotifications)
                    CycleSection.LOG -> Unit
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Overview(state: CycleUiState, colors: CycleColors, viewModel: CycleViewModel) {
    val prediction = state.prediction
    val showPrediction = state.profile?.wantPredictions != false
    val showFertile = state.profile?.wantFertile != false
    SoftCard(colors) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CycleRing(prediction, colors)
        }
        Text(
            if (prediction.isOnPeriod) "On a recorded period" else "Not inside a recorded period",
            color = colors.ink
        )
        Text("The ring fills only when a cycle day and a median both exist.", color = colors.muted, style = MaterialTheme.typography.bodySmall)
    }
    SoftCard(colors) {
        Text("Next period", style = MaterialTheme.typography.titleMedium, color = colors.plum)
        if (!showPrediction) {
            Text("Period predictions are turned off in Profile.", color = colors.muted)
        } else if (prediction.nextPeriodStart == null) {
            Text("No estimate yet. ${prediction.historyLabel}", color = colors.muted)
        } else {
            val range = if (prediction.predictionEarliest != null && prediction.predictionLatest != null) {
                "${prediction.predictionEarliest} to ${prediction.predictionLatest}"
            } else {
                prediction.nextPeriodStart.toString()
            }
            Text("Median date ${prediction.nextPeriodStart}", color = colors.ink, style = MaterialTheme.typography.titleMedium)
            Text("Range $range", color = colors.ink)
            Text(prediction.confidenceLabel.ifBlank { "Confidence is not estimated." }, color = colors.muted)
            Text(prediction.basis.ifBlank { state.assessment.historyLabel }, color = colors.muted)
            if (prediction.estimateIsLate) {
                Text("That median date has passed. This is not a diagnosis.", color = colors.muted)
            } else if (state.assessment.daysUntilNext != null) {
                Text("${state.assessment.daysUntilNext} days until the median date.", color = colors.ink)
            }
            prediction.variabilityDays?.let { Text("Recent usable cycles differ by $it days.", color = colors.ink) }
        }
    }
    val stats = listOfNotNull(
        prediction.medianCycleLength?.let { "Median cycle" to "$it days" },
        prediction.averageCycleLength?.let { "Average cycle" to "$it days" },
        prediction.averagePeriodLength?.let { "Bleeding" to "$it days" },
        prediction.variabilityDays?.let { "Variation" to "$it days" }
    )
    if (stats.isNotEmpty()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            stats.forEach { (label, value) -> StatTile(label, value, colors) }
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
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ActionTile("Log period", colors, Modifier.weight(1f)) { viewModel.selectSection(CycleSection.LOG) }
        ActionTile("Symptoms", colors, Modifier.weight(1f)) { viewModel.selectSection(CycleSection.LOG) }
        ActionTile("Check-in", colors, Modifier.weight(1f)) { viewModel.selectSection(CycleSection.LOG) }
    }
    state.assessment.insights.take(2).forEach { insight ->
        InfoCard(insight.title, insight.body + " Evidence: " + insight.evidence, colors)
    }
    if (state.entries.isNotEmpty() && state.profile?.onboardingCompleted != true) {
        InfoCard("Earlier periods", "You can add earlier periods from Profile. Existing records stay as they are.", colors)
    }
}

@Composable
private fun ActionTile(label: String, colors: CycleColors, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.rose)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = colors.onRose, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

fun CycleSection.navLabel(): String = when (this) {
    CycleSection.OVERVIEW -> "Today"
    CycleSection.CALENDAR -> "Calendar"
    CycleSection.LOG -> "Log"
    CycleSection.HISTORY -> "History"
    CycleSection.INSIGHTS -> "Insights"
    CycleSection.PROFILE -> "Profile"
}

@Composable
private fun TodayCard(state: CycleUiState, colors: CycleColors) {
    val today = LocalDate.now()
    val check = state.checkIns.firstOrNull { it.date == today }
    val symptoms = state.symptoms.filter { it.date == today }
    val mood = state.moods.lastOrNull { it.date == today }
    val lines = buildList {
        check?.flow?.let { add("Flow" to it) }
        check?.pain?.let { add("Pain" to "$it of 10") }
        check?.energy?.let { add("Energy" to it) }
        mood?.moods?.takeIf { it.isNotBlank() }?.let { add("Mood" to it) }
        check?.sleepQuality?.let { quality ->
            val minutes = check.sleepMinutes?.let { " · $it min" }.orEmpty()
            add("Sleep" to "$quality of 5$minutes")
        }
        if (symptoms.isNotEmpty()) {
            add("Symptoms" to symptoms.joinToString { symptom ->
                CycleCatalog.label(symptom.symptomType, state.customSymptoms) + if (symptom.ongoing) " (ongoing)" else ""
            })
        }
        check?.notes?.takeIf { it.isNotBlank() }?.let { add("Notes" to it) }
    }
    SoftCard(colors) {
        Text("Today", style = MaterialTheme.typography.titleMedium, color = colors.plum)
        LoggedLines(lines, colors, "Nothing is logged for today.")
    }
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
                            val estimated = marker == DayMarker.PREDICTED_PERIOD ||
                                (marker == DayMarker.FERTILE && state.profile?.wantFertile != false) ||
                                ovulation
                            TextButton(
                                onClick = { viewModel.selectDate(day) },
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .then(if (estimated && day != state.selectedDate) Modifier.border(1.5.dp, colors.plum, CircleShape) else Modifier),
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
            Text("Recorded days are filled. Estimates use a lighter fill or a ring. A dot means something was logged.", color = colors.muted, style = MaterialTheme.typography.bodySmall)
            CycleLegend(colors)
            DayDetail(state, colors, viewModel)
        }
    }
}

@Composable
private fun DayDetail(state: CycleUiState, colors: CycleColors, viewModel: CycleViewModel) {
    val day = state.selectedDate
    val check = state.checkIns.firstOrNull { it.date == day }
    val symptoms = state.symptoms.filter { it.date == day }
    var confirmStart by remember(day) { mutableStateOf(false) }
    var confirmEnd by remember(day) { mutableStateOf(false) }
    if (confirmStart) {
        AlertDialog(
            onDismissRequest = { confirmStart = false },
            title = { Text("Log a period start?") },
            text = { Text("This saves $day as a period start. A second open period is refused.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.logPeriodStart(day)
                    confirmStart = false
                }) { Text("Save start") }
            },
            dismissButton = { TextButton(onClick = { confirmStart = false }) { Text("Cancel") } }
        )
    }
    if (confirmEnd) {
        AlertDialog(
            onDismissRequest = { confirmEnd = false },
            title = { Text("Log a period end?") },
            text = { Text("This uses $day as the end of the open period. An end before the start is refused.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.logPeriodEnd(day)
                    confirmEnd = false
                }) { Text("Save end") }
            },
            dismissButton = { TextButton(onClick = { confirmEnd = false }) { Text("Cancel") } }
        )
    }
    Text(day.toString(), color = colors.plum, style = MaterialTheme.typography.titleMedium)
    Text("Flow ${check?.flow ?: "not logged"}. Pain ${check?.pain ?: "not logged"}. Mood ${state.moods.lastOrNull { it.date == day }?.moods ?: "not logged"}.", color = colors.ink)
    check?.basalTemperatureC?.let { Text("Basal temperature you recorded: $it °C. This does not confirm ovulation.", color = colors.ink) }
    check?.ovulationObservation?.let { Text("Your ovulation note: $it. Not a confirmed ovulation.", color = colors.ink) }
    check?.sexualActivity?.let { Text("Sexual activity you chose to record: $it.", color = colors.ink) }
    symptoms.forEach { symptom ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${CycleCatalog.label(symptom.symptomType, state.customSymptoms)} · ${symptom.severity}" +
                    (if (symptom.ongoing) " · ongoing" else "") +
                    (symptom.timeLabel?.let { " · $it" } ?: "") +
                    (symptom.durationMinutes?.let { " · $it min" } ?: ""),
                modifier = Modifier.weight(1f),
                color = colors.ink
            )
            TextButton(onClick = { viewModel.deleteSymptom(symptom.id) }) { Text("Remove") }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { confirmStart = true }) { Text("Log start") }
        Button(onClick = { confirmEnd = true }) { Text("Log end") }
        OutlinedButton(onClick = { viewModel.selectSection(CycleSection.LOG) }) { Text("Log this day") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LogPane(state: CycleUiState, colors: CycleColors, viewModel: CycleViewModel, modifier: Modifier = Modifier) {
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
    val initial = state.symptoms.filter { it.date == date }.associate { symptom ->
        symptom.symptomType to SymptomDraft(
            severity = symptom.severity,
            time = symptom.timeLabel.orEmpty(),
            duration = symptom.durationMinutes?.toString().orEmpty(),
            notes = symptom.notes.orEmpty(),
            ongoing = symptom.ongoing
        )
    }
    var selected by remember(date, initial) { mutableStateOf(initial.keys) }
    var drafts by remember(date, initial) { mutableStateOf(initial) }
    var query by remember { mutableStateOf("") }
    var appetite by remember(date, existing?.appetite) { mutableStateOf(existing?.appetite) }
    var exercise by remember(date, existing?.exercise) { mutableStateOf(existing?.exercise.orEmpty()) }
    var wellbeing by remember(date, existing?.wellbeing) { mutableStateOf((existing?.wellbeing ?: 0).toFloat()) }
    var travel by remember(date, existing?.travel) { mutableStateOf(existing?.travel == true) }
    var illness by remember(date, existing?.illness) { mutableStateOf(existing?.illness == true) }
    var stress by remember(date, existing?.stress) { mutableStateOf((existing?.stress ?: 0).toFloat()) }
    var hydration by remember(date, existing?.hydration) { mutableStateOf(existing?.hydration) }
    var temperatureText by remember(date, existing?.basalTemperatureC) {
        mutableStateOf(existing?.basalTemperatureC?.toString().orEmpty())
    }
    var sexual by remember(date, existing?.sexualActivity) { mutableStateOf(existing?.sexualActivity) }
    var ovulationNote by remember(date, existing?.ovulationObservation) { mutableStateOf(existing?.ovulationObservation.orEmpty()) }
    var customName by remember { mutableStateOf("") }
    var customGroup by remember { mutableStateOf(SymptomGroup.GENERAL) }
    var formNote by remember { mutableStateOf<String?>(null) }
    val savedMood = state.moods.lastOrNull { it.date == date }?.moods.orEmpty()
    var mood by remember(date, savedMood) { mutableStateOf(savedMood) }
    var symptomGroup by remember { mutableStateOf(SymptomGroup.PELVIC) }
    val recent = state.symptoms.sortedByDescending { it.date }.map { it.symptomType }.distinct().take(6)
    Column(modifier.fillMaxSize()) {
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text("Log ${date}", style = MaterialTheme.typography.titleLarge, color = colors.plum)
    Text("Period", color = colors.plum, style = MaterialTheme.typography.titleMedium)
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
    Text("Symptoms", color = colors.plum, style = MaterialTheme.typography.titleMedium)
    OutlinedTextField(query, { query = it }, label = { Text("Search symptoms") }, modifier = Modifier.fillMaxWidth())
    if (recent.isNotEmpty()) {
        Text("Recently used", color = colors.plum, style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            recent.forEach { key ->
                val option = CycleCatalog.option(key, state.customSymptoms) ?: return@forEach
                FilterChip(
                    selected = key in selected,
                    onClick = {
                        selected = if (key in selected) selected - key else selected + key
                        if (key !in drafts) drafts = drafts + (key to SymptomDraft())
                    },
                    label = { Text(option.label) }
                )
            }
        }
    }
    if (state.favourites.isNotEmpty()) {
        Text("Favourites", color = colors.plum, style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            state.favourites.forEach { key ->
                val option = CycleCatalog.option(key, state.customSymptoms) ?: return@forEach
                FilterChip(
                    selected = key in selected,
                    onClick = {
                        selected = if (key in selected) selected - key else selected + key
                        if (key !in drafts) drafts = drafts + (key to SymptomDraft())
                    },
                    label = { Text(option.label) }
                )
            }
        }
    }
    val picker = CycleCatalog.picker() + state.customSymptoms.mapNotNull { custom ->
        CycleCatalog.option(custom.key, state.customSymptoms)?.takeIf { catalog ->
            CycleCatalog.symptoms.none { it.key == catalog.key }
        }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CycleCatalog.picker().map { it.group }.distinct().forEach { group ->
            FilterChip(selected = symptomGroup == group && query.isBlank(), onClick = { symptomGroup = group; query = "" }, label = { Text(group.title.substringBefore(" ")) })
        }
    }
    picker.filter { option ->
        val matchesQuery = query.isNotBlank() && (option.label.contains(query, ignoreCase = true) || option.key.contains(query, ignoreCase = true))
        val matchesGroup = query.isBlank() && option.group == symptomGroup
        matchesQuery || matchesGroup
    }.let { shown ->
        if (shown.isEmpty()) {
            Text("No symptoms in this view.", color = colors.muted)
        } else {
            Text(if (query.isBlank()) symptomGroup.title else "Search results", color = colors.plum, style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                shown.forEach { option ->
                    FilterChip(
                        selected = option.key in selected,
                        onClick = {
                            selected = if (option.key in selected) selected - option.key else selected + option.key
                            if (option.key !in drafts) drafts = drafts + (option.key to SymptomDraft())
                        },
                        label = { Text(option.label) }
                    )
                }
            }
        }
    }
    Text("Your own symptom name. It stays on this phone and is not treated as a diagnosis.", color = colors.muted)
    OutlinedTextField(customName, { customName = it.take(40) }, label = { Text("Custom symptom") }, modifier = Modifier.fillMaxWidth())
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(SymptomGroup.GENERAL, SymptomGroup.PELVIC, SymptomGroup.MOOD, SymptomGroup.DIGESTIVE, SymptomGroup.SLEEP).forEach { group ->
            FilterChip(selected = customGroup == group, onClick = { customGroup = group }, label = { Text(group.title.substringBefore(" ")) })
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = {
            viewModel.addCustomSymptom(customName, customGroup)
            customName = ""
        }) { Text("Add custom symptom") }
    }
    selected.sorted().forEach { key ->
        val option = CycleCatalog.option(key, state.customSymptoms) ?: return@forEach
        val draft = drafts[key] ?: SymptomDraft()
        Text(option.label, color = colors.ink)
        if (option.severity) {
            Text("Severity ${draft.severity} of 10", color = colors.muted)
            Slider(
                value = draft.severity.toFloat(),
                onValueChange = { drafts = drafts + (key to draft.copy(severity = it.toInt().coerceIn(1, 10))) },
                valueRange = 1f..10f,
                steps = 8
            )
        }
        FilterChip(
            selected = draft.ongoing,
            onClick = { drafts = drafts + (key to draft.copy(ongoing = !draft.ongoing)) },
            label = { Text(if (draft.ongoing) "Still going" else "Mark as ongoing") }
        )
        TextButton(onClick = { viewModel.setFavourite(key, key !in state.favourites) }) {
            Text(if (key in state.favourites) "Remove favourite" else "Save as favourite")
        }
        if (key.startsWith("custom_")) {
            TextButton(onClick = { viewModel.deleteCustomSymptom(key) }) { Text("Remove custom name") }
        }
        OutlinedTextField(
            draft.time,
            { drafts = drafts + (key to draft.copy(time = it.take(40))) },
            label = { Text("Time, optional") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            draft.duration,
            { drafts = drafts + (key to draft.copy(duration = it.filter(Char::isDigit).take(4))) },
            label = { Text("Duration in minutes, optional") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            draft.notes,
            { drafts = drafts + (key to draft.copy(notes = it.take(240))) },
            label = { Text("Note for ${option.label}") },
            modifier = Modifier.fillMaxWidth()
        )
    }
    Text("Appetite", color = colors.ink)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("low", "usual", "high").forEach { level ->
            FilterChip(selected = appetite == level, onClick = { appetite = if (appetite == level) null else level }, label = { Text(level) })
        }
    }
    OutlinedTextField(exercise, { exercise = it }, label = { Text("Exercise, optional") }, modifier = Modifier.fillMaxWidth())
    Text("Wellbeing ${if (wellbeing.toInt() == 0) "not set" else wellbeing.toInt().toString() + " of 10"}", color = colors.ink)
    Slider(value = wellbeing, onValueChange = { wellbeing = it }, valueRange = 0f..10f, steps = 9)
    Text("Stress ${if (stress.toInt() == 0) "not set" else stress.toInt().toString() + " of 10"}", color = colors.ink)
    Slider(value = stress, onValueChange = { stress = it }, valueRange = 0f..10f, steps = 9)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Travel", modifier = Modifier.weight(1f), color = colors.ink)
        Switch(checked = travel, onCheckedChange = { travel = it })
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Illness", modifier = Modifier.weight(1f), color = colors.ink)
        Switch(checked = illness, onCheckedChange = { illness = it })
    }
    Text("Sleep quality ${sleepQuality.toInt()} of 5", color = colors.ink)
    Slider(value = sleepQuality, onValueChange = { sleepQuality = it }, valueRange = 1f..5f, steps = 3)
    OutlinedTextField(sleepMinutes, { sleepMinutes = it.filter(Char::isDigit).take(4) }, label = { Text("Sleep minutes") }, modifier = Modifier.fillMaxWidth())
    Text("Mood and wellbeing", color = colors.plum, style = MaterialTheme.typography.titleMedium)
    OutlinedTextField(mood, { mood = it }, label = { Text("Mood") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(medication, { medication = it }, label = { Text("Medication or supplements") }, modifier = Modifier.fillMaxWidth())
    Text("Hydration, optional", color = colors.ink)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("low", "usual", "high").forEach { level ->
            FilterChip(selected = hydration == level, onClick = { hydration = if (hydration == level) null else level }, label = { Text(level) })
        }
    }
    OutlinedTextField(
        temperatureText,
        { temperatureText = it.take(5) },
        label = { Text("Basal temperature °C, optional") },
        modifier = Modifier.fillMaxWidth()
    )
    Text("Sexual activity is optional and stays off until you choose. It is not used to estimate fertility.", color = colors.muted)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("none", "protected", "unprotected").forEach { level ->
            FilterChip(selected = sexual == level, onClick = { sexual = if (sexual == level) null else level }, label = { Text(level) })
        }
    }
    OutlinedTextField(
        ovulationNote,
        { ovulationNote = it.take(160) },
        label = { Text("Ovulation observation, optional") },
        modifier = Modifier.fillMaxWidth()
    )
    Text("A note here is your observation. It does not confirm ovulation and does not move the estimate.", color = colors.muted)
    formNote?.let { Text(it, color = colors.rose) }
    Text("Fertility observations", color = colors.plum, style = MaterialTheme.typography.titleMedium)
    Text("Ovulation test, if you took one. A positive result is your record. It does not move the calendar estimate.", color = colors.muted)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("positive", "negative").forEach { level ->
            FilterChip(selected = test == level, onClick = { test = if (test == level) null else level }, label = { Text(level) })
        }
    }
    OutlinedTextField(notes, { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth())
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = {
            val temperature = temperatureText.trim().replace(',', '.').ifBlank { null }?.toDoubleOrNull()
            if (temperatureText.isNotBlank() && temperature == null) {
                formNote = "Temperature must be a number such as 36.4, or left blank."
                return@Button
            }
            formNote = null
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
                    ovulationTest = test,
                    appetite = appetite,
                    exercise = exercise.ifBlank { null },
                    wellbeing = wellbeing.toInt().takeIf { it > 0 },
                    travel = travel,
                    illness = illness,
                    stress = stress.toInt().takeIf { it > 0 },
                    hydration = hydration,
                    basalTemperatureC = temperature,
                    sexualActivity = sexual,
                    ovulationObservation = ovulationNote.ifBlank { null }
                ),
                selected.map { key ->
                    val draft = drafts[key] ?: SymptomDraft()
                    val option = CycleCatalog.option(key, state.customSymptoms)
                    com.example.myloveapp.data.entity.SymptomEntry(
                        date = date,
                        symptomType = key,
                        severity = if (option?.severity == false) 1 else draft.severity.coerceIn(1, 10),
                        notes = draft.notes.ifBlank { null },
                        timeLabel = draft.time.ifBlank { null },
                        durationMinutes = draft.duration.toIntOrNull(),
                        ongoing = draft.ongoing
                    )
                },
                mood.ifBlank { null }
            )
        }) { Text("Save day") }
        if (existing != null) TextButton(onClick = { viewModel.deleteCheckIn(date) }) { Text("Delete check-in") }
    }
    }
}

private data class SymptomDraft(
    val severity: Int = 3,
    val time: String = "",
    val duration: String = "",
    val notes: String = "",
    val ongoing: Boolean = false
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HistoryPane(state: CycleUiState, colors: CycleColors, viewModel: CycleViewModel) {
    var pendingDelete by remember { mutableStateOf<Long?>(null) }
    var editing by remember { mutableStateOf<PeriodEntry?>(null) }
    var year by remember { mutableStateOf<Int?>(null) }
    var openOnly by remember { mutableStateOf(false) }
    var symptomQuery by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf<LocalDate?>(null) }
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
        return
    }
    val reports = state.assessment.reports.sortedByDescending { it.start }
    val years = reports.map { it.start.year }.distinct()
    val shown = CycleAnalytics.reports(reports, year, symptomQuery, openOnly)
    Text("Each card is one saved period. A cycle length appears only when the next start exists. Estimates are compared with the actual start when an earlier estimate can be rebuilt from the periods before it.", color = colors.muted)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = year == null, onClick = { year = null }, label = { Text("All years") })
        years.forEach { value ->
            FilterChip(selected = year == value, onClick = { year = value }, label = { Text(value.toString()) })
        }
        FilterChip(selected = openOnly, onClick = { openOnly = !openOnly }, label = { Text("Open only") })
    }
    OutlinedTextField(symptomQuery, { symptomQuery = it }, label = { Text("Filter by symptom") }, modifier = Modifier.fillMaxWidth())
    if (shown.isEmpty()) {
        InfoCard("History", "No saved period matches that filter. The records themselves were not deleted.", colors)
    }
    shown.forEachIndexed { index, report ->
        val open = expanded == report.start
        val previous = shown.getOrNull(index + 1)
        Card(
            onClick = { expanded = if (open) null else report.start },
            colors = CardDefaults.cardColors(containerColor = colors.card),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${report.start} – ${report.end ?: "open"}", color = colors.plum, style = MaterialTheme.typography.titleMedium)
                Text(report.cycleLength?.let { length ->
                    val used = if (report.usedForEstimate == false) "Kept in history, not used for the median." else "Used for the estimate."
                    "Cycle length $length days. $used"
                } ?: "Cycle length needs the next period start.", color = colors.ink)
                Text("Bleeding ${report.periodDays?.toString() ?: "end not recorded"} days · Flow ${report.flow ?: "not set"}", color = colors.ink)
                if (open) {
                    if (report.topSymptoms.isNotEmpty()) {
                        Text("Symptoms: ${report.topSymptoms.joinToString { "${CycleCatalog.label(it.first, state.customSymptoms)} (${it.second})" }}", color = colors.ink)
                    } else {
                        Text("No symptoms were saved in this period.", color = colors.muted)
                    }
                    if (report.cycleLength != null && previous?.cycleLength != null) {
                        val delta = report.cycleLength - previous.cycleLength
                        Text("Compared with the previous saved cycle: ${if (delta == 0) "the same length" else "$delta days"}.", color = colors.muted)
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
                } else {
                    Text("Open for symptoms and the comparison with the previous cycle.", color = colors.muted, style = MaterialTheme.typography.bodySmall)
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
                "Shortest ${state.prediction.shortestCycle ?: "not calculated"}. Longest ${state.prediction.longestCycle ?: "not calculated"}. " +
                "Variation ${state.prediction.variabilityDays?.let { "$it days" } ?: "not calculated"}.",
            colors
        )
        CycleBarChart(CycleAnalytics.lengthBars(lengths), colors, "Saved cycle lengths", "days")
        Text("Rose bars are used for the median. Lavender bars are kept but excluded.", color = colors.muted)
        val variation = CycleAnalytics.variabilityBars(lengths)
        if (variation.isEmpty()) {
            InfoCard("Variation", "Variation needs at least two usable cycles. Nothing is drawn before that.", colors)
        } else {
            Text("Days away from the median of the usable cycles", color = colors.plum)
            CycleBarChart(variation, colors, "Distance of each usable cycle from the median", "days")
        }
    }
    val durations = CycleAnalytics.durationBars(state.assessment.reports)
    if (durations.isEmpty()) {
        InfoCard("Period length", "Bleeding length is shown after a period has both a start and an end. Nothing is filled in before that.", colors)
    } else {
        Text("Saved bleeding lengths", color = colors.plum)
        CycleBarChart(durations, colors, "Saved bleeding lengths", "days")
        Text("Lavender bars are spotting or an unknown end that was stored only to keep a start date.", color = colors.muted)
    }
    val pain = CycleAnalytics.painBars(state.checkIns)
    if (pain.isEmpty()) {
        InfoCard("Pain", "No pain score has been saved, so there is no pain chart.", colors)
    } else {
        Text("Saved pain scores", color = colors.plum)
        CycleBarChart(pain, colors, "Saved pain scores", "out of 10")
    }
    val counts = CycleAnalytics.symptomBars(state.symptoms)
    if (counts.isEmpty()) {
        InfoCard("Symptoms", "No symptoms are saved yet, so there is no chart.", colors)
    } else {
        Text("Symptom counts from saved logs", color = colors.plum)
        CycleBarChart(counts, colors, "Saved symptom counts", "logs")
    }
    val phases = CycleAnalytics.symptomPhaseBars(state.symptoms, state.entries)
    if (phases.isEmpty()) {
        InfoCard("Symptoms by timing", "Symptoms are grouped only after they are saved. Nothing is filled in before that.", colors)
    } else {
        Text("Where saved symptoms fell, relative to recorded period starts", color = colors.plum)
        CycleBarChart(phases, colors, "Symptom counts by recorded timing", "logs")
        Text("This is a count of saved logs. It is not a cause and not a hormone phase.", color = colors.muted)
    }
    val energy = CycleAnalytics.energyBars(state.checkIns)
    if (energy.isEmpty()) {
        InfoCard("Energy", "No energy word has been saved, so there is no energy chart. The scale is 1 low, 2 usual, 3 high.", colors)
    } else {
        Text("Saved energy, 1 low, 2 usual, 3 high", color = colors.plum)
        CycleBarChart(energy, colors, "Saved energy scores", "on a 1 to 3 scale")
    }
    val moods = CycleAnalytics.moodBars(state.moods)
    if (moods.isEmpty()) {
        InfoCard("Mood", "No mood intensity has been saved, so there is no mood chart.", colors)
    } else {
        Text("Saved mood intensity", color = colors.plum)
        CycleBarChart(moods, colors, "Saved mood intensity", "out of 10")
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfilePane(
    state: CycleUiState,
    colors: CycleColors,
    viewModel: CycleViewModel,
    onEnableReminders: () -> Unit
) {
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
    OutlinedTextField(profile.typicalPeriodLength?.toString().orEmpty(), { profile = profile.copy(typicalPeriodLength = it.filter(Char::isDigit).take(2).toIntOrNull()) }, label = { Text("Typical period length") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(profile.birthYear?.toString().orEmpty(), { profile = profile.copy(birthYear = it.filter(Char::isDigit).take(4).toIntOrNull()) }, label = { Text("Birth year") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(profile.ageAtMenarche?.toString().orEmpty(), { profile = profile.copy(ageAtMenarche = it.filter(Char::isDigit).take(2).toIntOrNull()) }, label = { Text("Age at first period") }, modifier = Modifier.fillMaxWidth())
    Text("Regularity", color = colors.ink)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("regular", "somewhat variable", "irregular").forEach { choice ->
            FilterChip(selected = profile.regularity == choice, onClick = { profile = profile.copy(regularity = choice) }, label = { Text(choice) })
        }
    }
    Text("Usual flow", color = colors.ink)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("light", "moderate", "heavy").forEach { choice ->
            FilterChip(selected = profile.usualFlow == choice, onClick = { profile = profile.copy(usualFlow = choice) }, label = { Text(choice) })
        }
    }
    ChoiceRow("Periods changed recently", profile.periodsRecentlyChanged, { profile = profile.copy(periodsRecentlyChanged = it) })
    ChoiceRow("Spotting between periods", profile.spottingBetween, { profile = profile.copy(spottingBetween = it) })
    ChoiceRow("Periods are painful", profile.periodsPainful, { profile = profile.copy(periodsPainful = it) })
    ChoiceRow("Significant premenstrual symptoms", profile.significantPms, { profile = profile.copy(significantPms = it) })
    Text("Health answers stay user-reported. Saving them does not create a diagnosis.", color = colors.muted)
    ChoiceRow("PCOS, as you report it", profile.pcosReported, { profile = profile.copy(pcosReported = it) })
    ChoiceRow("Endometriosis, as you report it", profile.endometriosisReported, { profile = profile.copy(endometriosisReported = it) })
    ChoiceRow("Thyroid condition, as you report it", profile.thyroidReported, { profile = profile.copy(thyroidReported = it) })
    ChoiceRow("Pregnancy or a recent pregnancy", profile.recentPregnancy, { profile = profile.copy(recentPregnancy = it) })
    ChoiceRow("Postpartum or breastfeeding", profile.postpartumOrBreastfeeding, { profile = profile.copy(postpartumOrBreastfeeding = it) })
    OutlinedTextField(profile.otherCondition.orEmpty(), { profile = profile.copy(otherCondition = it.ifBlank { null }) }, label = { Text("Other diagnosed condition") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(profile.hormonalContraception.orEmpty(), { profile = profile.copy(hormonalContraception = it.ifBlank { null }) }, label = { Text("Hormonal contraception or medication") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(profile.otherMedication.orEmpty(), { profile = profile.copy(otherMedication = it.ifBlank { null }) }, label = { Text("Other medication") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(profile.reminderWording, { profile = profile.copy(reminderWording = it.take(80)) }, label = { Text("Private reminder wording") }, modifier = Modifier.fillMaxWidth())
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = profile.wantPredictions, onClick = { profile = profile.copy(wantPredictions = !profile.wantPredictions) }, label = { Text("Predictions") })
        FilterChip(selected = profile.wantFertile, onClick = { profile = profile.copy(wantFertile = !profile.wantFertile) }, label = { Text("Fertile estimate") })
        FilterChip(selected = profile.wantSymptoms, onClick = { profile = profile.copy(wantSymptoms = !profile.wantSymptoms) }, label = { Text("Symptoms") })
        FilterChip(selected = profile.wantCheckIns, onClick = { profile = profile.copy(wantCheckIns = !profile.wantCheckIns) }, label = { Text("Check-ins") })
        FilterChip(selected = profile.remindersEnabled, onClick = {
            val turningOn = !profile.remindersEnabled
            profile = profile.copy(remindersEnabled = turningOn)
            if (turningOn) onEnableReminders()
        }, label = { Text("Reminders") })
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoiceRow(label: String, value: Boolean?, onChange: (Boolean?) -> Unit) {
    Column {
        Text(label)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = value == true, onClick = { onChange(if (value == true) null else true) }, label = { Text("Yes") })
            FilterChip(selected = value == false, onClick = { onChange(if (value == false) null else false) }, label = { Text("No") })
            FilterChip(selected = value == null, onClick = { onChange(null) }, label = { Text("Not answered") })
        }
    }
}
