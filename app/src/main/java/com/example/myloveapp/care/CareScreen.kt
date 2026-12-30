package com.example.myloveapp.care

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.time.DayOfWeek

@Composable
fun CareScreen(viewModel: CareViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.dismissPermission()
    }
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Reminders", style = MaterialTheme.typography.headlineMedium)
        Text("All reminders are off until you turn them on. Android may deliver them later than the time you choose.")
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        TextButton(onClick = {
            context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
        }) { Text("Notification settings") }

        WeeklyCard("Bedtime", state.settings.bedtime, viewModel::setBedtimeEnabled, viewModel::saveBedtime, viewModel::toggleBedtimeDay)
        WeeklyCard("Wake up", state.settings.wake, viewModel::setWakeEnabled, viewModel::saveWake, viewModel::toggleWakeDay)
        HydrationCard(state.settings.hydration, viewModel)
        QuietCard(state.settings.quiet, viewModel)
        PrayerCard(state.settings.prayer, viewModel)
        HomeCard(state.settings.home, viewModel)
        CustomCard(state, viewModel)
    }
    if (state.askPermission) {
        AlertDialog(
            onDismissRequest = viewModel::dismissPermission,
            title = { Text("Allow notifications?") },
            text = { Text("A reminder shows a short title only. It does not show sleep notes, cycle details, or a private description. Delivery is not exact.") },
            confirmButton = { TextButton(onClick = { permission.launch(Manifest.permission.POST_NOTIFICATIONS) }) { Text("Continue") } },
            dismissButton = { TextButton(onClick = viewModel::dismissPermission) { Text("Not now") } }
        )
    }
    state.pendingDelete?.let { id ->
        AlertDialog(
            onDismissRequest = { viewModel.askDelete(null) },
            title = { Text("Delete this reminder?") },
            text = { Text("It will stop appearing.") },
            confirmButton = { TextButton(onClick = { viewModel.deleteReminder(id) }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { viewModel.askDelete(null) }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun WeeklyCard(
    title: String,
    value: WeeklyReminder,
    onEnabled: (Boolean) -> Unit,
    onSave: (String) -> Unit,
    onDay: (DayOfWeek) -> Unit
) {
    var time by rememberSaveable(title, value.minutes) { mutableStateOf(ScheduleRules.formatMinutes(value.minutes)) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Switch(checked = value.enabled, onCheckedChange = onEnabled)
            }
            OutlinedTextField(time, { time = it }, label = { Text("Time") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = { onSave(time) }) { Text("Save time") }
            DayRow(value.daysMask, onDay)
        }
    }
}

@Composable
private fun HydrationCard(value: HydrationPlan, viewModel: CareViewModel) {
    var start by rememberSaveable("water", value.startMinute) { mutableStateOf(ScheduleRules.formatMinutes(value.startMinute)) }
    var end by rememberSaveable("water", value.endMinute) { mutableStateOf(ScheduleRules.formatMinutes(value.endMinute)) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Hydration", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Switch(checked = value.enabled, onCheckedChange = viewModel::setHydrationEnabled)
            }
            Text("This does not set a water target. Choose how often you want a reminder.")
            OutlinedTextField(start, { start = it }, label = { Text("From") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(end, { end = it }, label = { Text("Until") }, modifier = Modifier.fillMaxWidth())
            Row {
                listOf(1, 2, 3, 4).forEach { hours ->
                    TextButton(onClick = { viewModel.saveHydrationWindow(start, end, hours) }) {
                        Text(if (value.intervalHours == hours) "[${hours}h]" else "${hours}h")
                    }
                }
            }
            DayRow(value.daysMask, viewModel::toggleHydrationDay)
        }
    }
}

@Composable
private fun QuietCard(value: QuietWindow, viewModel: CareViewModel) {
    var start by rememberSaveable("quiet", value.startMinute) { mutableStateOf(ScheduleRules.formatMinutes(value.startMinute)) }
    var end by rememberSaveable("quiet", value.endMinute) { mutableStateOf(ScheduleRules.formatMinutes(value.endMinute)) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Quiet hours", style = MaterialTheme.typography.titleMedium)
            Text("Bedtime, wake-up, hydration, and personal reminders are skipped during quiet hours. An overnight range such as 22:00 to 07:00 is allowed.")
            OutlinedTextField(start, { start = it }, label = { Text("Start") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(end, { end = it }, label = { Text("End") }, modifier = Modifier.fillMaxWidth())
            Row {
                Button(onClick = { viewModel.saveQuiet(start, end, true) }) { Text(if (value.enabled) "Quiet hours on" else "Turn on") }
                TextButton(onClick = { viewModel.saveQuiet(start, end, false) }) { Text("Turn off") }
            }
        }
    }
}

@Composable
private fun PrayerCard(value: PrayerNotify, viewModel: CareViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Prayer reminders", style = MaterialTheme.typography.titleMedium)
            Text("Uses the calculation method, Asr setting, and location already saved in Islam. These are estimates, not a mosque timetable. No adhan audio is played.")
            listOf("Fajr" to value.fajr, "Dhuhr" to value.dhuhr, "Asr" to value.asr, "Maghrib" to value.maghrib, "Isha" to value.isha).forEach { (name, enabled) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(name, modifier = Modifier.weight(1f))
                    Switch(checked = enabled, onCheckedChange = { viewModel.setPrayer(name, it) })
                }
            }
            Text("Minutes before")
            Row {
                listOf(0, 5, 10, 15).forEach { minutes ->
                    TextButton(onClick = { viewModel.setMinutesBefore(minutes) }) {
                        Text(if (value.minutesBefore == minutes) "[$minutes]" else "$minutes")
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Also skip prayers during quiet hours", modifier = Modifier.weight(1f))
                Switch(checked = value.respectQuietHours, onCheckedChange = viewModel::setPrayerQuiet)
            }
            Text("Leave this off if you still want a prayer reminder during quiet hours.")
        }
    }
}

@Composable
private fun HomeCard(value: HomeVisibility, viewModel: CareViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Home cards", style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Cycle", modifier = Modifier.weight(1f))
                Switch(checked = value.showCycle, onCheckedChange = { viewModel.setHome(cycle = it) })
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Sleep", modifier = Modifier.weight(1f))
                Switch(checked = value.showSleep, onCheckedChange = { viewModel.setHome(sleep = it) })
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Reminders", modifier = Modifier.weight(1f))
                Switch(checked = value.showReminders, onCheckedChange = { viewModel.setHome(reminders = it) })
            }
        }
    }
}

@Composable
private fun CustomCard(state: CareUiState, viewModel: CareViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Personal reminders", style = MaterialTheme.typography.titleMedium)
            Text("For your own routines. This is not a medication schedule.")
            state.reminders.forEach { reminder ->
                Text(reminder.title + " · " + ScheduleRules.formatMinutes(reminder.minutes) + if (reminder.enabled) "" else " · off")
                Row {
                    TextButton(onClick = { viewModel.beginReminder(reminder) }) { Text("Edit") }
                    TextButton(onClick = { viewModel.askDelete(reminder.id) }) { Text("Delete") }
                }
            }
            TextButton(onClick = { viewModel.beginReminder(null) }) { Text("Add a reminder") }
            state.draft?.let { draft ->
                OutlinedTextField(draft.title, { viewModel.updateDraft(draft.copy(title = it)) }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(draft.description, { viewModel.updateDraft(draft.copy(description = it)) }, label = { Text("Description, kept private") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(draft.time, { viewModel.updateDraft(draft.copy(time = it)) }, label = { Text("Time") }, modifier = Modifier.fillMaxWidth())
                DayRow(draft.daysMask) { day ->
                    viewModel.updateDraft(draft.copy(daysMask = draft.daysMask xor ScheduleRules.dayBit(day)))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Enabled", modifier = Modifier.weight(1f))
                    Switch(checked = draft.enabled, onCheckedChange = { viewModel.updateDraft(draft.copy(enabled = it)) })
                }
                Button(onClick = viewModel::saveReminder) { Text("Save reminder") }
            }
        }
    }
}

@Composable
private fun DayRow(mask: Int, onDay: (DayOfWeek) -> Unit) {
    Row {
        DayOfWeek.entries.forEach { day ->
            val on = ScheduleRules.hasDay(mask, day)
            TextButton(onClick = { onDay(day) }) { Text(if (on) day.name.take(2) else day.name.take(1)) }
        }
    }
}
