package com.example.myloveapp.dua

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myloveapp.R

private val ArabicTypeface = FontFamily(Font(R.font.scheherazade_new))

@Composable
fun DuaScreen(viewModel: DuaViewModel) {
    val state by viewModel.state.collectAsState()
    if (!state.ready) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) { Text("Opening duas…") }
        return
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            if (state.page != DuaPage.LIST) {
                TextButton(onClick = viewModel::showList) { Text("List") }
            }
            Text("Duas", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = viewModel::showSaved) { Text("Saved") }
            TextButton(onClick = viewModel::showAbout) { Text("Source") }
        }
        when (state.page) {
            DuaPage.DETAIL -> Detail(state, viewModel)
            DuaPage.ABOUT -> About()
            else -> ListPage(state, viewModel)
        }
    }
}

@Composable
private fun ListPage(state: DuaUiState, viewModel: DuaViewModel) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            if (state.message != null) {
                Text(state.message, color = MaterialTheme.colorScheme.error)
            }
            if (state.page == DuaPage.LIST) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(bottom = 8.dp)) {
                    DuaCategory.entries.forEach { category ->
                        TextButton(onClick = { viewModel.select(category) }) {
                            Text(if (category == state.category) category.label + " ·" else category.label)
                        }
                    }
                }
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::setQuery,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Search this category") },
                    singleLine = true
                )
            }
        }
        if (state.visible.isEmpty() && state.message == null) {
            item { Text("Nothing is saved in this list.", modifier = Modifier.padding(vertical = 12.dp)) }
        }
        items(state.visible, key = { it.key }) { entry ->
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { viewModel.open(entry.key) }.padding(vertical = 10.dp)
            ) {
                Text(entry.reference, style = MaterialTheme.typography.labelLarge)
                Text(entry.title, style = MaterialTheme.typography.bodyLarge)
            }
            HorizontalDivider()
        }
    }
}

@Composable
private fun Detail(state: DuaUiState, viewModel: DuaViewModel) {
    val entry = state.open ?: return
    val clipboard = LocalClipboardManager.current
    val links = LocalUriHandler.current
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Row {
                TextButton(onClick = viewModel::toggleSaved) { Text(if (state.saved) "Saved" else "Save") }
                TextButton(onClick = {
                    clipboard.setText(AnnotatedString(entry.arabic + "\n\n" + entry.english + "\n\n" + entry.reference))
                }) { Text("Copy") }
            }
            Text(entry.reference, style = MaterialTheme.typography.titleMedium)
            Text(
                entry.arabic,
                fontFamily = ArabicTypeface,
                fontSize = 26.sp,
                lineHeight = 46.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
            Text("English", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 16.dp))
            Text(entry.english, style = MaterialTheme.typography.bodyLarge)
            Text("Source", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 16.dp))
            Text(entry.attribution, style = MaterialTheme.typography.bodyMedium)
            Text(
                entry.grade ?: "No Hadith grade applies. This wording is from the Quran.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                "No transliteration is included. A licensed transliteration was not established.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
            TextButton(onClick = { links.openUri(entry.sourceUrl) }) { Text("Open the source") }
        }
    }
}

@Composable
private fun About() {
    val links = LocalUriHandler.current
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            "Quranic duas use the bundled Tanzil Arabic text and Talal Itani’s ClearQuran English translation. The wording is not rewritten.",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            "Hadith duas are entries already bundled from HadeethEnc. The grade and source line are copied as HadeethEnc published them. They are not treated as the only scholarly view.",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            "Hisn al-Muslim and other adhkar books were not copied. Transliteration and Arabic recitation audio are not included.",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.bodyMedium
        )
        TextButton(onClick = { links.openUri("https://hadeethenc.com/en/api-docs") }) { Text("HadeethEnc terms") }
        TextButton(onClick = { links.openUri("https://clearquran.com/download/") }) { Text("ClearQuran licence") }
    }
}
