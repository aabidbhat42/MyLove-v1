package com.example.myloveapp.islam

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myloveapp.quran.QuranScreen
import com.example.myloveapp.quran.QuranViewModel

@Composable
fun IslamScreen(
    prayerViewModel: PrayerTimesViewModel = hiltViewModel(),
    tasbihViewModel: TasbihViewModel = hiltViewModel(),
    quranViewModel: QuranViewModel = hiltViewModel()
) {
    var section by rememberSaveable { mutableStateOf("prayer") }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp)
        ) {
            SectionButton("Prayer", section == "prayer", Modifier.weight(1f)) { section = "prayer" }
            SectionButton("Quran", section == "quran", Modifier.weight(1f).padding(horizontal = 8.dp)) { section = "quran" }
            SectionButton("Tasbih", section == "tasbih", Modifier.weight(1f)) { section = "tasbih" }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (section) {
                "quran" -> QuranScreen(quranViewModel)
                "tasbih" -> TasbihScreen(tasbihViewModel)
                else -> PrayerTimesScreen(prayerViewModel)
            }
        }
    }
}

@Composable
private fun SectionButton(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    if (selected) {
        Button(onClick = onClick, modifier = modifier) { Text(label) }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier) { Text(label) }
    }
}
