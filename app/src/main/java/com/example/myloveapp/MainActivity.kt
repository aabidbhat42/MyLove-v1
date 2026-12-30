package com.example.myloveapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myloveapp.navigation.MyLoveNavHost
import com.example.myloveapp.ui.theme.AppThemeViewModel
import com.example.myloveapp.ui.theme.MyLoveTheme
import com.example.myloveapp.ui.theme.ThemeMode
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeModel: AppThemeViewModel = hiltViewModel()
            val mode by themeModel.mode.collectAsState()
            val dark = when (mode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            MyLoveTheme(darkTheme = dark) {
                MyLoveNavHost()
            }
        }
    }
}
