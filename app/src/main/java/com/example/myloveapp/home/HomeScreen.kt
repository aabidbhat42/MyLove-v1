package com.example.myloveapp.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun HomeScreen() {
    val today = LocalDate.now()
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
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = today.format(formatter),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text("Today’s overview", style = MaterialTheme.typography.titleMedium)
        Text("Prayer times, cycle status, mood, and reminders will appear here once modules are connected.", style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(16.dp))

        Text("Quick actions", style = MaterialTheme.typography.titleMedium)
        Text("Log period · Log symptoms · Open Quran · Add memory · AI companion", style = MaterialTheme.typography.bodyMedium)
    }
}
