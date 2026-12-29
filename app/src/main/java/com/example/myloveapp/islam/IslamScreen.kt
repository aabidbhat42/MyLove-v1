package com.example.myloveapp.islam

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun IslamScreen(viewModel: PrayerTimesViewModel = hiltViewModel()) {
    PrayerTimesScreen(viewModel)
}
