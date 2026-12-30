package com.example.myloveapp.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myloveapp.memories.MemoryRules
import com.example.myloveapp.memories.SpecialDateRules
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun HomeScreen(
    onOpenCompanion: () -> Unit = {},
    onOpenMemories: () -> Unit = {},
    onOpenMemory: (Long) -> Unit = {},
    onOpenDate: (Long) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val today = LocalDate.now()
    val library by viewModel.library.collectAsState()
    val recent = MemoryRules.sorted(library.memories).firstOrNull()
    val upcoming = library.dates.mapNotNull { date ->
        val next = SpecialDateRules.nextOccurrence(date.date, SpecialDateRules.isAnnual(date.recurrence), today)
        val days = SpecialDateRules.daysUntil(next, today) ?: return@mapNotNull null
        date to days
    }.minByOrNull { it.second }
    val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Assalamu alaikum",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = today.format(formatter),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Today’s overview", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Prayer times, cycle status, and reminders will appear here once modules are connected.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Companion", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "A private place to talk. Cycle answers use your logged data. Not medical advice.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onOpenCompanion) {
                    Text("Open companion")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Quick actions", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Log period — use the Cycle tab", style = MaterialTheme.typography.bodyMedium)
                Text("Prayer times — open the Islam tab", style = MaterialTheme.typography.bodyMedium)
                recent?.let { memory ->
                    Text(
                        (memory.title.ifBlank { "A saved memory" }) + " · " + memory.memoryDate,
                        modifier = Modifier.clickable { onOpenMemory(memory.id) }.padding(vertical = 4.dp)
                    )
                }
                upcoming?.let { (date, days) ->
                    Text(
                        date.title + " · " + if (days == 0) "today" else "in $days days",
                        modifier = Modifier.clickable { onOpenDate(date.id) }.padding(vertical = 4.dp)
                    )
                }
                if (recent == null && upcoming == null) {
                    Text("Memories — nothing saved yet", style = MaterialTheme.typography.bodyMedium)
                }
                TextButton(onClick = onOpenMemories) { Text("Open memories") }
            }
        }
    }
}
