package com.example.myloveapp.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    onOpenCompanion: () -> Unit = {},
    onOpenMemories: () -> Unit = {},
    onOpenMemory: (Long) -> Unit = {},
    onOpenDate: (Long) -> Unit = {},
    onOpenCycle: () -> Unit = {},
    onOpenPrayer: () -> Unit = {},
    onOpenTasbih: () -> Unit = {},
    onOpenQuran: () -> Unit = {},
    onOpenSleep: () -> Unit = {},
    onOpenCare: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Assalamu alaikum", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
        Text(state.dateLabel, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

        SummaryCard(state.prayerTitle, state.prayerDetail, onOpenPrayer)
        state.cycle?.let { SummaryCard("Cycle", it, onOpenCycle, rose = true) }
        state.sleep?.let { SummaryCard("Sleep", it, onOpenSleep) }
        state.memoryTitle?.let { title ->
            SummaryCard("Latest memory", title, onClick = { state.memoryId?.let(onOpenMemory) })
        }
        state.specialTitle?.let { title ->
            SummaryCard("Special date", title, onClick = { state.specialId?.let(onOpenDate) })
        }
        state.reminder?.let { SummaryCard("Next reminder", it, onOpenCare) }

        Text("Quick actions", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActionChip("Log period", Icons.Outlined.CalendarMonth, onOpenCycle)
            ActionChip("Prayer", Icons.Outlined.Schedule, onOpenPrayer)
            ActionChip("Tasbih", Icons.Outlined.Spa, onOpenTasbih)
            ActionChip("Quran", Icons.Outlined.MenuBook, onOpenQuran)
            ActionChip("Memories", Icons.Outlined.PhotoLibrary, onOpenMemories)
            ActionChip("Sleep", Icons.Outlined.Bedtime, onOpenSleep)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Companion", style = MaterialTheme.typography.titleMedium)
                Text(
                    "A private place to talk. Religious answers stay in the libraries on this phone. Not medical advice.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(onClick = onOpenCompanion, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                    Text("Open companion")
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun SummaryCard(
    title: String,
    body: String,
    onClick: (() -> Unit)? = null,
    rose: Boolean = false
) {
    val container = if (rose) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        colors = CardDefaults.cardColors(containerColor = container)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, modifier = Modifier.padding(top = 4.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ActionChip(label: String, icon: ImageVector, onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(label)
        }
    }
}
