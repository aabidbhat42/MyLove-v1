package com.example.myloveapp.memories

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun MemoriesScreen(
    initialMemoryId: Long? = null,
    initialDateId: Long? = null,
    viewModel: MemoriesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(initialMemoryId) { if (initialMemoryId != null && initialMemoryId > 0) viewModel.showMemory(initialMemoryId) }
    LaunchedEffect(initialDateId) { if (initialDateId != null && initialDateId > 0) viewModel.showDate(initialDateId) }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
            if (state.page != MemoriesPage.Home) TextButton(onClick = viewModel::back) { Text("Back") }
            Text("Memories", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 10.dp))
        }
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 16.dp)) }
        when (val page = state.page) {
            MemoriesPage.Home -> Home(state, viewModel)
            MemoriesPage.Timeline -> Timeline(state, viewModel)
            MemoriesPage.Albums -> Albums(state, viewModel)
            is MemoriesPage.AlbumDetail -> AlbumDetail(page.id, state, viewModel)
            is MemoriesPage.MemoryDetail -> MemoryDetail(page.id, state, viewModel)
            MemoriesPage.Editor -> Editor(state, viewModel)
            MemoriesPage.Dates -> Dates(state, viewModel)
            is MemoriesPage.DateDetail -> DateDetail(page.id, state, viewModel)
            MemoriesPage.DateEditor -> DateEditor(state, viewModel)
        }
    }
}

@Composable
private fun Home(state: MemoriesUiState, viewModel: MemoriesViewModel) {
    val recent = MemoryRules.sorted(state.memories).take(3)
    val today = LocalDate.now()
    val upcoming = state.dates.mapNotNull { date ->
        val next = SpecialDateRules.nextOccurrence(date.date, SpecialDateRules.isAnnual(date.recurrence), today)
        val days = SpecialDateRules.daysUntil(next, today)
        if (next == null || days == null) null else date to days
    }.minByOrNull { it.second }
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Text("Private photo journal. Photos stay on this phone.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = viewModel::startNewMemory, modifier = Modifier.padding(top = 12.dp)) { Text("Add a memory") }
            Row(modifier = Modifier.padding(top = 8.dp)) {
                TextButton(onClick = { viewModel.open(MemoriesPage.Timeline) }) { Text("Timeline") }
                TextButton(onClick = { viewModel.open(MemoriesPage.Albums) }) { Text("Albums") }
                TextButton(onClick = { viewModel.setFilter(state.filter.copy(favourites = true)); viewModel.open(MemoriesPage.Timeline) }) { Text("Favourites") }
                TextButton(onClick = { viewModel.open(MemoriesPage.Dates) }) { Text("Dates") }
            }
            Text("Recent", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            if (recent.isEmpty()) Text("No memories yet.", modifier = Modifier.padding(vertical = 8.dp))
            upcoming?.let { (date, days) ->
                Text(
                    "Upcoming: ${date.title}. ${if (days == 0) "Today" else "In $days days"}.",
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { viewModel.open(MemoriesPage.DateDetail(date.id)) }.padding(vertical = 8.dp)
                )
            }
        }
        items(recent, key = { it.id }) { memory ->
            MemoryRow(memory, state, viewModel)
        }
    }
}

@Composable
private fun Timeline(state: MemoriesUiState, viewModel: MemoriesViewModel) {
    var text by rememberSaveable { mutableStateOf(state.filter.text) }
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it
                    viewModel.setFilter(state.filter.copy(text = it))
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search title, caption, album, or tag") },
                singleLine = true
            )
            Row {
                TextButton(onClick = { viewModel.setFilter(state.filter.copy(favourites = !state.filter.favourites)) }) {
                    Text(if (state.filter.favourites) "Favourites on" else "Favourites")
                }
                TextButton(onClick = { viewModel.setFilter(state.filter.copy(uncategorised = !state.filter.uncategorised, albumId = null)) }) {
                    Text(if (state.filter.uncategorised) "Uncategorised" else "Any album")
                }
            }
            OutlinedTextField(
                value = state.filter.from?.toString().orEmpty(),
                onValueChange = { viewModel.setFilter(state.filter.copy(from = it.toDateOrNull())) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("From date") },
                singleLine = true
            )
            OutlinedTextField(
                value = state.filter.to?.toString().orEmpty(),
                onValueChange = { viewModel.setFilter(state.filter.copy(to = it.toDateOrNull())) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("To date") },
                singleLine = true
            )
            if (state.visible.isEmpty()) Text("No memories match.", modifier = Modifier.padding(vertical = 12.dp))
        }
        for (month in MemoryRules.months(state.visible)) {
            item(key = "m${month.year}-${month.month}") {
                val name = java.time.Month.of(month.month).getDisplayName(TextStyle.FULL, Locale.getDefault())
                Text("$name ${month.year}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
            }
            items(month.memories, key = { it.id }) { memory -> MemoryRow(memory, state, viewModel) }
        }
    }
}

@Composable
private fun MemoryRow(memory: com.example.myloveapp.data.entity.Memory, state: MemoriesUiState, viewModel: MemoriesViewModel) {
    val album = state.albums.firstOrNull { it.id == memory.albumId }?.name ?: "Uncategorised"
    Column(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { viewModel.open(MemoriesPage.MemoryDetail(memory.id)) }.padding(vertical = 8.dp)
    ) {
        MemoryPhoto(viewModel.file(memory.photoPath), memory.title.ifBlank { "Memory photo" }, 360)
        Text(memory.title.ifBlank { "Untitled memory" }, style = MaterialTheme.typography.titleMedium)
        Text("${memory.memoryDate} · $album${if (memory.favourite) " · Favourite" else ""}", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MemoryDetail(id: Long, state: MemoriesUiState, viewModel: MemoriesViewModel) {
    val memory = state.memories.firstOrNull { it.id == id }
    if (memory == null) {
        Text("This memory is no longer available.", modifier = Modifier.padding(16.dp))
        return
    }
    val album = state.albums.firstOrNull { it.id == memory.albumId }?.name ?: "Uncategorised"
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            MemoryPhoto(viewModel.file(memory.photoPath), memory.title.ifBlank { "Memory photo" }, 1440)
            Text(memory.title.ifBlank { "Untitled memory" }, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 8.dp))
            Text(memory.memoryDate.toString())
            Text(album)
            if (!memory.caption.isNullOrBlank()) Text(memory.caption, modifier = Modifier.padding(top = 8.dp))
            if (memory.tags.isNotBlank()) Text("Tags: ${memory.tags}", modifier = Modifier.padding(top = 8.dp))
            Row {
                TextButton(onClick = { viewModel.editMemory(id) }) { Text("Edit") }
                TextButton(onClick = { viewModel.toggleFavourite(id) }) { Text(if (memory.favourite) "Unfavourite" else "Favourite") }
                TextButton(onClick = { viewModel.askDeleteMemory(true) }) { Text("Delete") }
            }
        }
    }
    if (state.askDeleteMemory) {
        AlertDialog(
            onDismissRequest = { viewModel.askDeleteMemory(false) },
            title = { Text("Delete this memory?") },
            text = { Text("The photo and its details will be removed from this phone.") },
            confirmButton = { TextButton(onClick = { viewModel.deleteMemory(id) }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { viewModel.askDeleteMemory(false) }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun Editor(state: MemoriesUiState, viewModel: MemoriesViewModel) {
    val draft = state.draft ?: return
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.stage(uri)
    }
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            if (draft.existingId == null) {
                Button(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) { Text("Choose a photo") }
                draft.stagedPath?.let { MemoryPhoto(viewModel.file(it), "Selected photo", 720, Modifier.padding(top = 8.dp)) }
            } else {
                MemoryPhoto(viewModel.file(draft.photoPath), "Saved photo", 720)
            }
            Field(draft.title, "Title") { viewModel.updateDraft(draft.copy(title = it)) }
            Field(draft.caption, "Caption") { viewModel.updateDraft(draft.copy(caption = it)) }
            Field(draft.date, "Date") { viewModel.updateDraft(draft.copy(date = it)) }
            Field(draft.tags, "Tags, separated by commas") { viewModel.updateDraft(draft.copy(tags = it)) }
            Field(draft.newAlbum, "New album name") { viewModel.updateDraft(draft.copy(newAlbum = it)) }
            Text("Album", modifier = Modifier.padding(top = 8.dp))
            TextButton(onClick = { viewModel.updateDraft(draft.copy(albumId = null)) }) { Text(if (draft.albumId == null) "Uncategorised ·" else "Uncategorised") }
            state.albums.forEach { album ->
                TextButton(onClick = { viewModel.updateDraft(draft.copy(albumId = album.id)) }) {
                    Text(if (draft.albumId == album.id) album.name + " ·" else album.name)
                }
            }
            Button(onClick = viewModel::saveMemory, modifier = Modifier.padding(vertical = 12.dp)) { Text("Save") }
        }
    }
}

@Composable
private fun Albums(state: MemoriesUiState, viewModel: MemoriesViewModel) {
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Field(name, "Album name") { name = it }
            Field(description, "Description") { description = it }
            Button(onClick = { viewModel.createAlbum(name, description); name = ""; description = "" }) { Text("Create album") }
            if (state.albums.isEmpty()) Text("No albums yet. Memories can stay uncategorised.", modifier = Modifier.padding(vertical = 8.dp))
        }
        items(state.albums, key = { it.id }) { album ->
            val count = state.memories.count { it.albumId == album.id }
            Text(
                "${album.name} · $count",
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { viewModel.open(MemoriesPage.AlbumDetail(album.id)) }.padding(vertical = 12.dp)
            )
            HorizontalDivider()
        }
    }
}

@Composable
private fun AlbumDetail(id: Long, state: MemoriesUiState, viewModel: MemoriesViewModel) {
    val album = state.albums.firstOrNull { it.id == id }
    if (album == null) {
        Text("This album is no longer available.", modifier = Modifier.padding(16.dp))
        return
    }
    var name by rememberSaveable(id) { mutableStateOf(album.name) }
    var description by rememberSaveable(id) { mutableStateOf(album.description) }
    val rows = state.memories.filter { it.albumId == id }
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Field(name, "Album name") { name = it }
            Field(description, "Description") { description = it }
            Button(onClick = { viewModel.renameAlbum(id, name, description, album.coverMemoryId) }) { Text("Save album") }
            TextButton(onClick = { viewModel.askDeleteAlbum(true) }) { Text("Delete album") }
        }
        items(rows, key = { it.id }) { memory ->
            MemoryRow(memory, state, viewModel)
            TextButton(onClick = { viewModel.renameAlbum(id, name, description, memory.id) }) { Text("Use as cover") }
        }
    }
    if (state.askDeleteAlbum) {
        AlertDialog(
            onDismissRequest = { viewModel.askDeleteAlbum(false) },
            title = { Text("Delete this album?") },
            text = { Text("Keeping the photos removes only the album. They stay uncategorised.") },
            confirmButton = { TextButton(onClick = { viewModel.deleteAlbum(id, false) }) { Text("Keep photos") } },
            dismissButton = {
                Row {
                    TextButton(onClick = { viewModel.askDeleteAlbum(false) }) { Text("Cancel") }
                    TextButton(onClick = { viewModel.askDeleteAlbumPhotos(true) }) { Text("Delete photos too") }
                }
            }
        )
    }
    if (state.askDeleteAlbumPhotos) {
        AlertDialog(
            onDismissRequest = { viewModel.askDeleteAlbumPhotos(false) },
            title = { Text("Delete the photos as well?") },
            text = { Text("This removes the album and every photo saved in it. This cannot be undone.") },
            confirmButton = { TextButton(onClick = { viewModel.deleteAlbum(id, true) }) { Text("Delete photos") } },
            dismissButton = { TextButton(onClick = { viewModel.askDeleteAlbumPhotos(false) }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun Dates(state: MemoriesUiState, viewModel: MemoriesViewModel) {
    val today = LocalDate.now()
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item { Button(onClick = { viewModel.startDate() }) { Text("Add a date") } }
        items(state.dates, key = { it.id }) { date ->
            val next = SpecialDateRules.nextOccurrence(date.date, SpecialDateRules.isAnnual(date.recurrence), today)
            val days = SpecialDateRules.daysUntil(next, today)
            val whenText = when {
                days == null -> "Passed"
                days == 0 -> "Today"
                else -> "In $days days"
            }
            Column(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { viewModel.open(MemoriesPage.DateDetail(date.id)) }.padding(vertical = 8.dp)) {
                Text(date.title, style = MaterialTheme.typography.titleMedium)
                Text("$whenText · ${next ?: date.date}${if (SpecialDateRules.isAnnual(date.recurrence)) " · Every year" else ""}")
            }
            HorizontalDivider()
        }
    }
}

@Composable
private fun DateDetail(id: Long, state: MemoriesUiState, viewModel: MemoriesViewModel) {
    val date = state.dates.firstOrNull { it.id == id }
    if (date == null) {
        Text("This date is no longer available.", modifier = Modifier.padding(16.dp))
        return
    }
    val today = LocalDate.now()
    val next = SpecialDateRules.nextOccurrence(date.date, SpecialDateRules.isAnnual(date.recurrence), today)
    val days = SpecialDateRules.daysUntil(next, today)
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(date.title, style = MaterialTheme.typography.headlineSmall)
        Text(if (days == null) "This date has passed." else if (days == 0) "Today" else "In $days days")
        Text(date.date.toString())
        if (!date.description.isNullOrBlank()) Text(date.description, modifier = Modifier.padding(top = 8.dp))
        Text(if (date.reminderEnabled) "Reminder: ${date.reminderDaysBefore} days before, at 9:00." else "Reminder off.")
        date.linkedMemoryId?.let { memoryId ->
            TextButton(onClick = { viewModel.open(MemoriesPage.MemoryDetail(memoryId)) }) { Text("Open linked memory") }
        }
        Row {
            TextButton(onClick = { viewModel.startDate(date) }) { Text("Edit") }
            TextButton(onClick = { viewModel.askDeleteDate(true) }) { Text("Delete") }
        }
    }
    if (state.askDeleteDate) {
        AlertDialog(
            onDismissRequest = { viewModel.askDeleteDate(false) },
            title = { Text("Delete this date?") },
            text = { Text("Its reminder will be cancelled. Photos are not deleted.") },
            confirmButton = { TextButton(onClick = { viewModel.deleteDate(id) }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { viewModel.askDeleteDate(false) }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun DateEditor(state: MemoriesUiState, viewModel: MemoriesViewModel) {
    val draft = state.dateDraft ?: return
    val context = LocalContext.current
    var explain by rememberSaveable { mutableStateOf(false) }
    var pendingDays by rememberSaveable { mutableStateOf(-1) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val days = pendingDays
        pendingDays = -1
        if (granted && days >= 0) viewModel.updateDate(draft.copy(reminderDays = days))
        else viewModel.updateDate(draft.copy(reminderDays = null))
    }
    fun chooseReminder(days: Int?) {
        if (days == null) {
            viewModel.updateDate(draft.copy(reminderDays = null))
            return
        }
        val needsPermission = Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            pendingDays = days
            explain = true
        } else {
            viewModel.updateDate(draft.copy(reminderDays = days))
        }
    }
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Field(draft.title, "Title") { viewModel.updateDate(draft.copy(title = it)) }
            Field(draft.date, "Date") { viewModel.updateDate(draft.copy(date = it)) }
            Field(draft.description, "Description, kept on this phone") { viewModel.updateDate(draft.copy(description = it)) }
            Row {
                Choice("Once", !draft.annual) { viewModel.updateDate(draft.copy(annual = false)) }
                Choice("Every year", draft.annual) { viewModel.updateDate(draft.copy(annual = true)) }
            }
            Text("Reminder", modifier = Modifier.padding(top = 8.dp))
            Row {
                Choice("Off", draft.reminderDays == null) { chooseReminder(null) }
                Choice("Same day", draft.reminderDays == 0) { chooseReminder(0) }
                Choice("Day before", draft.reminderDays == 1) { chooseReminder(1) }
                Choice("Week before", draft.reminderDays == 7) { chooseReminder(7) }
            }
            Text("Reminders stay on this phone and show only the title and date.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = viewModel::saveDate, modifier = Modifier.padding(vertical = 12.dp)) { Text("Save date") }
        }
    }
    if (explain) {
        AlertDialog(
            onDismissRequest = { explain = false },
            title = { Text("Allow notifications?") },
            text = { Text("A reminder needs notification permission. It shows the title and date, not the description or a photo.") },
            confirmButton = {
                TextButton(onClick = {
                    explain = false
                    permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }) { Text("Continue") }
            },
            dismissButton = { TextButton(onClick = { explain = false; pendingDays = -1 }) { Text("Not now") } }
        )
    }
}

@Composable
private fun Field(value: String, label: String, onChange: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = onChange, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), label = { Text(label) })
}

@Composable
private fun Choice(label: String, selected: Boolean, onClick: () -> Unit) {
    if (selected) Button(onClick = onClick, modifier = Modifier.padding(end = 4.dp, top = 4.dp)) { Text(label) }
    else OutlinedButton(onClick = onClick, modifier = Modifier.padding(end = 4.dp, top = 4.dp)) { Text(label) }
}

private fun String.toDateOrNull(): LocalDate? = trim().takeIf { it.isNotEmpty() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
