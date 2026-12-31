package com.example.myloveapp.cycle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.example.myloveapp.data.entity.CycleProfile
import java.time.LocalDate

private const val STEPS = 7

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CycleOnboarding(
    colors: CycleColors,
    onSkip: () -> Unit,
    onFinish: (CycleProfile, List<HistoryDraft>) -> Unit
) {
    var step by remember { mutableStateOf(0) }
    var lastStart by remember { mutableStateOf<LocalDate?>(null) }
    var lastEnd by remember { mutableStateOf<LocalDate?>(null) }
    var previous by remember { mutableStateOf(listOf<LocalDate>()) }
    var draftDate by remember { mutableStateOf(LocalDate.now().minusMonths(2)) }
    var typicalCycle by remember { mutableStateOf("") }
    var typicalPeriod by remember { mutableStateOf("") }
    var regularity by remember { mutableStateOf<String?>(null) }
    var approximate by remember { mutableStateOf(false) }
    var birthYear by remember { mutableStateOf("") }
    var menarche by remember { mutableStateOf("") }
    var changed by remember { mutableStateOf<Boolean?>(null) }
    var usualFlow by remember { mutableStateOf<String?>(null) }
    var spotting by remember { mutableStateOf<Boolean?>(null) }
    var painful by remember { mutableStateOf<Boolean?>(null) }
    var pms by remember { mutableStateOf<Boolean?>(null) }
    var pcos by remember { mutableStateOf<Boolean?>(null) }
    var endo by remember { mutableStateOf<Boolean?>(null) }
    var thyroid by remember { mutableStateOf<Boolean?>(null) }
    var other by remember { mutableStateOf("") }
    var hormones by remember { mutableStateOf("") }
    var medication by remember { mutableStateOf("") }
    var pregnancy by remember { mutableStateOf<Boolean?>(null) }
    var postpartum by remember { mutableStateOf<Boolean?>(null) }
    var predictions by remember { mutableStateOf(true) }
    var fertile by remember { mutableStateOf(true) }
    var symptomsOn by remember { mutableStateOf(true) }
    var checkIns by remember { mutableStateOf(true) }
    var reminders by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Cycle history", style = MaterialTheme.typography.headlineMedium, color = colors.plum)
        Text("Step ${step + 1} of $STEPS. Skip any answer you do not know.", color = colors.muted)
        LinearProgressIndicator(progress = (step + 1f) / STEPS, modifier = Modifier.fillMaxWidth(), color = colors.rose, trackColor = colors.blush)
        when (step) {
            0 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("A short history makes the estimates personal. Nothing is sent off this phone, and skipped questions stay blank.", color = colors.ink)
                Text("Do not invent dates. An approximate date can be marked as approximate.", color = colors.muted)
            }
            1 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Most recent period", style = MaterialTheme.typography.titleMedium, color = colors.ink)
                Text("Leave this blank if you would rather start from today.", color = colors.muted)
                DateStepper("Start", lastStart, { lastStart = it }, colors)
                DateStepper("End, if it has ended", lastEnd, { lastEnd = it }, colors)
                TextButton(onClick = { lastStart = null; lastEnd = null }) { Text("Clear these dates") }
            }
            2 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Earlier period starts", style = MaterialTheme.typography.titleMedium, color = colors.ink)
                Text("Add up to 12 start dates you actually remember. These are optional.", color = colors.muted)
                DateStepper("Date to add", draftDate, { draftDate = it }, colors)
                Button(onClick = {
                    if (previous.size < 12 && draftDate !in previous && draftDate != lastStart) previous = (previous + draftDate).sorted()
                }) { Text("Add this start") }
                previous.forEach { date ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(date.toString(), modifier = Modifier.weight(1f), color = colors.ink)
                        TextButton(onClick = { previous = previous - date }) { Text("Remove") }
                    }
                }
            }
            3 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("What you already know", style = MaterialTheme.typography.titleMedium, color = colors.ink)
                OutlinedTextField(typicalCycle, { typicalCycle = it.filter(Char::isDigit).take(2) }, label = { Text("Typical cycle length, days") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(typicalPeriod, { typicalPeriod = it.filter(Char::isDigit).take(2) }, label = { Text("Typical period length, days") }, modifier = Modifier.fillMaxWidth())
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("regular", "somewhat variable", "irregular").forEach { choice ->
                        FilterChip(selected = regularity == choice, onClick = { regularity = choice }, label = { Text(choice) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("These dates are approximate", modifier = Modifier.weight(1f), color = colors.ink)
                    Switch(checked = approximate, onCheckedChange = { approximate = it })
                }
            }
            4 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Menstrual background", style = MaterialTheme.typography.titleMedium, color = colors.ink)
                Text("Optional. It helps explain the records later. It is not used to diagnose anything.", color = colors.muted)
                OutlinedTextField(birthYear, { birthYear = it.filter(Char::isDigit).take(4) }, label = { Text("Birth year") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(menarche, { menarche = it.filter(Char::isDigit).take(2) }, label = { Text("Age at first period") }, modifier = Modifier.fillMaxWidth())
                YesNo("Periods have changed recently", changed, { changed = it }, colors)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("light", "moderate", "heavy").forEach { choice ->
                        FilterChip(selected = usualFlow == choice, onClick = { usualFlow = choice }, label = { Text(choice) })
                    }
                }
                YesNo("Spotting between periods", spotting, { spotting = it }, colors)
                YesNo("Periods are painful", painful, { painful = it }, colors)
                YesNo("Significant premenstrual symptoms", pms, { pms = it }, colors)
            }
            5 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Health background you choose to record", style = MaterialTheme.typography.titleMedium, color = colors.ink)
                Text("Record only what a clinician has already told you, or what you want remembered. MyLove will not turn these answers into a diagnosis.", color = colors.muted)
                YesNo("Clinician-diagnosed PCOS, as reported by you", pcos, { pcos = it }, colors)
                YesNo("Clinician-diagnosed endometriosis, as reported by you", endo, { endo = it }, colors)
                YesNo("A thyroid condition, as reported by you", thyroid, { thyroid = it }, colors)
                OutlinedTextField(other, { other = it }, label = { Text("Other diagnosed condition") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(hormones, { hormones = it }, label = { Text("Hormonal contraception or hormonal medication") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(medication, { medication = it }, label = { Text("Other relevant medication") }, modifier = Modifier.fillMaxWidth())
                YesNo("Pregnancy or a recent pregnancy", pregnancy, { pregnancy = it }, colors)
                YesNo("Postpartum or breastfeeding", postpartum, { postpartum = it }, colors)
            }
            else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("What should MyLove show?", style = MaterialTheme.typography.titleMedium, color = colors.ink)
                ToggleRow("Period predictions", predictions, { predictions = it }, colors)
                ToggleRow("Fertile-window estimates", fertile, { fertile = it }, colors)
                ToggleRow("Symptom tracking", symptomsOn, { symptomsOn = it }, colors)
                ToggleRow("Daily check-ins", checkIns, { checkIns = it }, colors)
                ToggleRow("Private reminders", reminders, { reminders = it }, colors)
                Text("Reminders use a generic lock-screen line. You can change the wording in Profile.", color = colors.muted)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (step > 0) OutlinedButton(onClick = { step -= 1 }) { Text("Back") }
            TextButton(onClick = onSkip) { Text("Skip") }
            Button(onClick = {
                if (step < STEPS - 1) {
                    step += 1
                } else {
                    val drafts = buildList {
                        previous.forEach { add(HistoryDraft(it, null, !approximate)) }
                        if (lastStart != null) add(HistoryDraft(lastStart!!, lastEnd, !approximate))
                    }
                    onFinish(
                        CycleProfile(
                            typicalCycleLength = typicalCycle.toIntOrNull(),
                            typicalPeriodLength = typicalPeriod.toIntOrNull(),
                            regularity = regularity,
                            datesAreApproximate = approximate,
                            birthYear = birthYear.toIntOrNull(),
                            ageAtMenarche = menarche.toIntOrNull(),
                            periodsRecentlyChanged = changed,
                            usualFlow = usualFlow,
                            spottingBetween = spotting,
                            periodsPainful = painful,
                            significantPms = pms,
                            pcosReported = pcos,
                            endometriosisReported = endo,
                            thyroidReported = thyroid,
                            otherCondition = other.ifBlank { null },
                            hormonalContraception = hormones.ifBlank { null },
                            otherMedication = medication.ifBlank { null },
                            recentPregnancy = pregnancy,
                            postpartumOrBreastfeeding = postpartum,
                            wantPredictions = predictions,
                            wantFertile = fertile,
                            wantSymptoms = symptomsOn,
                            wantCheckIns = checkIns,
                            remindersEnabled = reminders
                        ),
                        drafts
                    )
                }
            }) { Text(if (step == STEPS - 1) "Save profile" else "Continue") }
        }
    }
}

@Composable
private fun DateStepper(label: String, date: LocalDate?, onChange: (LocalDate) -> Unit, colors: CycleColors) {
    val shown = date ?: LocalDate.now()
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, color = colors.muted)
            Text(if (date == null) "Not set" else shown.toString(), color = colors.ink, style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onChange(shown.minusMonths(1)) }) { Text("Previous month") }
                OutlinedButton(onClick = { onChange(shown.minusDays(1)) }) { Text("Previous day") }
                OutlinedButton(onClick = { onChange(shown.plusDays(1)) }) { Text("Next day") }
                OutlinedButton(onClick = { onChange(shown.plusMonths(1)) }) { Text("Next month") }
            }
        }
    }
}

@Composable
private fun YesNo(label: String, value: Boolean?, onChange: (Boolean?) -> Unit, colors: CycleColors) {
    Column {
        Text(label, color = colors.ink)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = value == true, onClick = { onChange(if (value == true) null else true) }, label = { Text("Yes") })
            FilterChip(selected = value == false, onClick = { onChange(if (value == false) null else false) }, label = { Text("No") })
        }
    }
}

@Composable
private fun ToggleRow(label: String, value: Boolean, onChange: (Boolean) -> Unit, colors: CycleColors) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f), color = colors.ink)
        Switch(checked = value, onCheckedChange = onChange)
    }
}
