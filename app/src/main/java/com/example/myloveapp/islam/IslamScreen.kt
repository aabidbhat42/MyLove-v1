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

@Composable
fun IslamScreen(
    prayerViewModel: PrayerTimesViewModel = hiltViewModel(),
    tasbihViewModel: TasbihViewModel = hiltViewModel()
) {
    var section by rememberSaveable { mutableStateOf("prayer") }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp)
        ) {
            if (section == "prayer") {
                Button(onClick = { section = "prayer" }, modifier = Modifier.weight(1f)) {
                    Text("Prayer")
                }
            } else {
                OutlinedButton(onClick = { section = "prayer" }, modifier = Modifier.weight(1f)) {
                    Text("Prayer")
                }
            }
            if (section == "tasbih") {
                Button(
                    onClick = { section = "tasbih" },
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                ) { Text("Tasbih") }
            } else {
                OutlinedButton(
                    onClick = { section = "tasbih" },
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                ) { Text("Tasbih") }
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (section == "tasbih") {
                TasbihScreen(tasbihViewModel)
            } else {
                PrayerTimesScreen(prayerViewModel)
            }
        }
    }
}
