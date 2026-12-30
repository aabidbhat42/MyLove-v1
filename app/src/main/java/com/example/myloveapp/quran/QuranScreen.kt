package com.example.myloveapp.quran

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.collectAsState
import com.example.myloveapp.R

private val QuranTypeface = FontFamily(Font(R.font.scheherazade_new))

@Composable
fun QuranScreen(
    viewModel: QuranViewModel,
    audioViewModel: QuranAudioViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    if (!state.ready) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    when (state.page) {
        QuranPage.LIST -> SurahList(state, viewModel)
        QuranPage.READER -> Reader(state, viewModel, audioViewModel)
        QuranPage.BOOKMARKS -> Bookmarks(state, viewModel)
        QuranPage.ABOUT -> About(state.notice, state.translationNotice, viewModel::showList)
    }
}

@Composable
private fun SurahList(state: QuranUiState, viewModel: QuranViewModel) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Quran", style = MaterialTheme.typography.headlineMedium)
                Row {
                    TextButton(onClick = viewModel::showBookmarks) { Text("Saved") }
                    TextButton(onClick = viewModel::showAbout) { Text("Source") }
                }
            }
            Text(
                "Arabic text from Tanzil. English is a separate translation and stays off until you turn it on.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Show English", modifier = Modifier.weight(1f))
                Switch(checked = state.showEnglish, onCheckedChange = viewModel::setShowEnglish)
            }
            state.progress?.let { place ->
                val name = state.surahs.firstOrNull { it.number == place.surah }?.transliteration ?: "Surah ${place.surah}"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clickable { viewModel.open(place.surah, place.ayah) }
                ) {
                    Text(
                        "Continue $name, ayah ${place.ayah}",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::setQuery,
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                label = { Text("Search name, number, Arabic, or English") },
                singleLine = true
            )
        }
        items(state.surahs, key = { it.number }) { surah ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .clickable { viewModel.open(surah.number, 1) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    surah.number.toString(),
                    modifier = Modifier.padding(end = 12.dp),
                    style = MaterialTheme.typography.titleMedium
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(surah.transliteration, style = MaterialTheme.typography.titleMedium)
                    Text(
                        surah.englishName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    surah.arabicName,
                    fontFamily = QuranTypeface,
                    fontSize = 22.sp,
                    textAlign = TextAlign.End
                )
            }
            HorizontalDivider()
        }
        if (state.ayahHits.isNotEmpty()) {
            item { Text("Ayahs", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp)) }
        }
        if (state.englishHits.isNotEmpty()) {
            item { Text("English", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp)) }
        }
        items(state.englishHits, key = { "en:${it.surah}:${it.ayah}" }) { hit ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.open(hit.surah, hit.ayah) }
                    .padding(vertical = 8.dp)
            ) {
                Text("${hit.surah}:${hit.ayah}", style = MaterialTheme.typography.labelLarge)
                Text(hit.text, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Start)
            }
        }
        items(state.ayahHits, key = { "${it.surah}:${it.number}" }) { ayah ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.open(ayah.surah, ayah.number) }
                    .padding(vertical = 8.dp)
            ) {
                Text("${ayah.surah}:${ayah.number}", style = MaterialTheme.typography.labelLarge)
                Text(
                    ayah.text,
                    fontFamily = QuranTypeface,
                    fontSize = 22.sp,
                    lineHeight = 40.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun Reader(state: QuranUiState, viewModel: QuranViewModel, audioViewModel: QuranAudioViewModel) {
    val surah = state.openSurah ?: return
    val listState = rememberLazyListState()
    var jump by remember(surah.number) { mutableStateOf("") }
    LaunchedEffect(surah.number, state.openAyah) {
        val index = (state.openAyah - 1).coerceIn(0, (state.ayahs.size - 1).coerceAtLeast(0))
        if (state.ayahs.isNotEmpty()) listState.scrollToItem(index)
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            TextButton(onClick = {
                val visible = listState.firstVisibleItemIndex + 1
                viewModel.closeReader(visible)
            }) { Text("Surahs") }
            Column(modifier = Modifier.weight(1f)) {
                Text(surah.transliteration, style = MaterialTheme.typography.titleMedium)
                Text(surah.arabicName, fontFamily = QuranTypeface, fontSize = 20.sp)
            }
            TextButton(onClick = viewModel::previousSurah, enabled = surah.number > 1) { Text("Prev") }
            TextButton(onClick = viewModel::nextSurah, enabled = surah.number < 114) { Text("Next") }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(if (state.showEnglish) "Arabic and English" else "Arabic only", modifier = Modifier.weight(1f))
            Switch(checked = state.showEnglish, onCheckedChange = viewModel::setShowEnglish)
        }
        AudioBar(surah.number, state.openAyah, audioViewModel)
        Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = jump,
                onValueChange = { jump = it.filter { ch -> ch.isDigit() }.take(3) },
                modifier = Modifier.weight(1f),
                label = { Text("Go to ayah") },
                singleLine = true
            )
            TextButton(onClick = { viewModel.jump(jump) }) { Text("Go") }
        }
        if (state.showEnglish) {
            val links = LocalUriHandler.current
            TextButton(onClick = { links.openUri("https://clearquran.com") }) {
                Text("Translation by Talal Itani, ClearQuran.com")
            }
        }
        state.message?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 16.dp))
        }
        LazyColumn(state = listState, modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            items(state.ayahs, key = { it.number }) { ayah ->
                val saved = state.bookmarks.any { it.surah == ayah.surah && it.ayah == ayah.number }
                val previous = state.ayahs.getOrNull(ayah.number - 2)
                if (previous == null || previous.juz != ayah.juz || previous.hizb != ayah.hizb) {
                    Text(
                        "Juz ${ayah.juz} · Hizb ${ayah.hizb}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
                Text(
                    ayah.text,
                    fontFamily = QuranTypeface,
                    fontSize = 28.sp,
                    lineHeight = 52.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
                if (state.showEnglish) {
                    val english = state.openEnglish[ayah.number]
                    Text(
                        english ?: "This ayah has no bundled translation.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Start,
                        color = if (english == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(arabicNumber(ayah.number), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    TextButton(onClick = { audioViewModel.toggle(ayah.surah, ayah.number) }) { Text("Listen") }
                    IconButton(onClick = { viewModel.toggleBookmark(ayah.surah, ayah.number) }) {
                        Icon(
                            imageVector = if (saved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = if (saved) "Remove bookmark for ayah ${ayah.number}" else "Bookmark ayah ${ayah.number}"
                        )
                    }
                }
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun Bookmarks(state: QuranUiState, viewModel: QuranViewModel) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            TextButton(onClick = viewModel::showList) { Text("Back") }
            Text("Bookmarks", style = MaterialTheme.typography.headlineMedium)
        }
        if (state.bookmarks.isEmpty()) {
            item { Text("No bookmarks yet.", modifier = Modifier.padding(top = 12.dp)) }
        }
        items(state.bookmarks, key = { "${it.surah}:${it.ayah}" }) { row ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.open(row.surah, row.ayah) }
                    .padding(vertical = 8.dp)
            ) {
                Text(row.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    row.text,
                    fontFamily = QuranTypeface,
                    fontSize = 22.sp,
                    lineHeight = 40.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = { viewModel.removeBookmark(row.surah, row.ayah) }) { Text("Remove") }
            }
            HorizontalDivider()
        }
    }
}

@Composable
private fun About(notice: String, translationNotice: String, onBack: () -> Unit) {
    val links = LocalUriHandler.current
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        TextButton(onClick = onBack) { Text("Back") }
        Text("Source", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Tanzil Quran text, version 1.1 (February 2021). This copy was downloaded on 30 December 2026. The Arabic text is the Uthmani file from Tanzil and has not been edited. Surah names and juz markings come from Tanzil metadata version 1.0.",
            modifier = Modifier.padding(vertical = 12.dp),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(notice, style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = { links.openUri("https://tanzil.net/") }) { Text("Open tanzil.net") }
        Text(
            "English: ClearQuran, Allah Edition, by Talal Itani. Downloaded 30 December 2026. Last update in the file: 9 October 2026. The wording is unchanged. It is a translation of the meanings, not the Quran. Licence: CC BY-ND 4.0. Commercial use is allowed. The words may not be changed.",
            modifier = Modifier.padding(vertical = 12.dp),
            style = MaterialTheme.typography.bodyMedium
        )
        if (translationNotice.isNotEmpty()) {
            Text(translationNotice, style = MaterialTheme.typography.bodySmall)
        }
        TextButton(onClick = { links.openUri("https://clearquran.com") }) { Text("Open ClearQuran.com") }
        TextButton(onClick = { links.openUri("https://creativecommons.org/licenses/by-nd/4.0/") }) { Text("CC BY-ND 4.0") }
        Text(
            "Arabic typeface: Scheherazade New, SIL Open Font License.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AudioBar(surah: Int, ayah: Int, audioViewModel: QuranAudioViewModel) {
    val status by audioViewModel.status.collectAsState()
    val context = LocalContext.current
    val askNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        audioViewModel.toggle(surah, ayah)
    }
    fun listen() {
        val needsPermission = Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS) else audioViewModel.toggle(surah, ayah)
    }
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
        Text(
            "English audio by Talal Itani. This is not an Arabic recitation.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = audioViewModel::previous) { Text("Previous") }
            TextButton(onClick = { if (status.playing && status.surah == surah) audioViewModel.toggle(surah, ayah) else listen() }) {
                Text(if (status.playing && status.surah == surah) "Pause" else "Play")
            }
            TextButton(onClick = audioViewModel::next) { Text("Next") }
            TextButton(onClick = { audioViewModel.setRepeat(!status.repeatAyah) }) {
                Text(if (status.repeatAyah) "Repeat on" else "Repeat")
            }
        }
        if (status.durationMs > 0 && status.surah == surah) {
            Slider(
                value = status.positionMs.toFloat().coerceIn(0f, status.durationMs.toFloat()),
                onValueChange = { audioViewModel.seekTo(it.toInt()) },
                valueRange = 0f..status.durationMs.toFloat()
            )
        }
        val place = if (status.surah != null && status.ayah != null) "${status.surah}:${status.ayah}" else "Not playing"
        Text(status.message ?: place, style = MaterialTheme.typography.bodySmall)
    }
}

private fun arabicNumber(value: Int): String {

    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return value.toString().map { digits[it.digitToInt()] }.joinToString("")
}
