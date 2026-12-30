package com.example.myloveapp.islam

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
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
import com.example.myloveapp.dua.DuaScreen
import com.example.myloveapp.dua.DuaViewModel
import com.example.myloveapp.hadith.HadithScreen
import com.example.myloveapp.hadith.HadithViewModel
import com.example.myloveapp.quran.QuranScreen
import com.example.myloveapp.quran.QuranViewModel

@Composable
fun IslamScreen(
    startSection: String? = null,
    prayerViewModel: PrayerTimesViewModel = hiltViewModel(),
    tasbihViewModel: TasbihViewModel = hiltViewModel(),
    quranViewModel: QuranViewModel = hiltViewModel(),
    hadithViewModel: HadithViewModel = hiltViewModel(),
    duaViewModel: DuaViewModel = hiltViewModel()
) {
    var section by rememberSaveable { mutableStateOf(startSection ?: "prayer") }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 12.dp)
        ) {
            SectionButton("Prayer", section == "prayer", Modifier.padding(end = 8.dp)) { section = "prayer" }
            SectionButton("Quran", section == "quran", Modifier.padding(end = 8.dp)) { section = "quran" }
            SectionButton("Tasbih", section == "tasbih", Modifier.padding(end = 8.dp)) { section = "tasbih" }
            SectionButton("Hadith", section == "hadith", Modifier.padding(end = 8.dp)) { section = "hadith" }
            SectionButton("Duas", section == "duas", Modifier) { section = "duas" }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (section) {
                "quran" -> QuranScreen(quranViewModel)
                "tasbih" -> TasbihScreen(tasbihViewModel)
                "hadith" -> HadithScreen(hadithViewModel)
                "duas" -> DuaScreen(duaViewModel)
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
