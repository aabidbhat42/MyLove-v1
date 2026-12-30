package com.example.myloveapp.hadith

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myloveapp.R

private val ArabicTypeface = FontFamily(Font(R.font.scheherazade_new))

@Composable
fun HadithScreen(viewModel: HadithViewModel) {
    val state by viewModel.state.collectAsState()
    if (!state.ready) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Text("Opening the Hadith library…")
        }
        return
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            if (state.page != HadithPage.CATEGORIES) {
                TextButton(onClick = viewModel::showCategories) { Text("Categories") }
            }
            Text(state.heading, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = viewModel::showBookmarks) { Text("Saved") }
            TextButton(onClick = viewModel::showAbout) { Text("Source") }
        }
        when (state.page) {
            HadithPage.DETAIL -> Detail(state, viewModel)
            HadithPage.ABOUT -> About(state)
            else -> Browser(state, viewModel)
        }
    }
}

@Composable
private fun Browser(state: HadithUiState, viewModel: HadithViewModel) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Text(
                "${state.englishCount} entries include HadeethEnc English. ${state.arabicOnlyCount} are Arabic only. Grades are quoted from HadeethEnc and are not treated as unanimous.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::setQuery,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                label = { Text("Search text, number, or source") },
                singleLine = true
            )
        }
        items(state.categories, key = { "c${it.id}" }) { category ->
            Text(
                category.title,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { viewModel.openCategory(category.id) }.padding(vertical = 12.dp),
                style = MaterialTheme.typography.titleMedium
            )
            HorizontalDivider()
        }
        items(state.results, key = { "h${it.id}" }) { record ->
            Column(
                modifier = Modifier.fillMaxWidth().clickable { viewModel.openHadith(record.id) }.padding(vertical = 10.dp)
            ) {
                Text("${record.id} · ${record.attribution}", style = MaterialTheme.typography.labelLarge)
                Text(record.title, style = MaterialTheme.typography.bodyLarge)
                Text(record.grade, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider()
        }
    }
}

@Composable
private fun Detail(state: HadithUiState, viewModel: HadithViewModel) {
    val record = state.open ?: return
    val links = LocalUriHandler.current
    val page = if (record.englishEdition) "en" else "ar"
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            TextButton(onClick = viewModel::toggleBookmark) { Text(if (state.bookmarked) "Saved" else "Save") }
            SectionLabel("Grade, as worded by HadeethEnc")
            Text(record.grade, style = MaterialTheme.typography.bodyLarge)
            SectionLabel("Source, as worded by HadeethEnc")
            Text(record.attribution, style = MaterialTheme.typography.bodyLarge)
            SectionLabel("Arabic")
            Text(
                record.arabic,
                fontFamily = ArabicTypeface,
                fontSize = 26.sp,
                lineHeight = 46.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
            if (record.arabicEditionDiffers) {
                Text(
                    "The separate Arabic edition uses different wording here. The Arabic above is the one packaged with this English translation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            SectionLabel("English translation")
            Text(record.english ?: "No English translation is included for this entry.", style = MaterialTheme.typography.bodyLarge)
            if (record.explanation.isNotBlank()) {
                SectionLabel("Explanation from HadeethEnc. This is not the Hadith text.")
                Text(record.explanation, style = MaterialTheme.typography.bodyMedium)
            }
            if (record.hints.isNotBlank()) {
                SectionLabel("Notes from HadeethEnc. This is not the Hadith text.")
                Text(record.hints, style = MaterialTheme.typography.bodyMedium)
            }
            if (record.reference.isNotBlank()) {
                SectionLabel("Reference notes from HadeethEnc")
                Text(record.reference, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                "Text version ${record.version}. Book and Hadith numbers are not shown separately when the source does not provide them.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 12.dp)
            )
            TextButton(onClick = { links.openUri("https://hadeethenc.com/$page/browse/hadith/${record.id}") }) {
                Text("Open this Hadith on HadeethEnc.com")
            }
        }
    }
}

@Composable
private fun About(state: HadithUiState) {
    val links = LocalUriHandler.current
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            "The Hadith text is the HadeethEnc English and Arabic SQLite editions, downloaded unchanged on 30 December 2026. HadeethEnc allows the content to be stored offline in an app if the wording is preserved, HadeethEnc.com is credited, and the translations are not put behind a paywall.",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            "${state.englishCount} English entries and ${state.arabicOnlyCount} Arabic-only entries are included. Grades and source lines are copied as published. They are not treated as the only scholarly judgement.",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.bodyMedium
        )
        TextButton(onClick = { links.openUri("https://hadeethenc.com/en/api-docs") }) { Text("HadeethEnc terms") }
        TextButton(onClick = { links.openUri("https://hadeethenc.com/en/home") }) { Text("HadeethEnc.com") }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
    )
}
