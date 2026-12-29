package com.example.myloveapp.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myloveapp.home.HomeScreen
import com.example.myloveapp.settings.SettingsScreen

sealed class Screen(val route: String, val title: String) {
    object Home : Screen("home", "Home")
    object Islam : Screen("islam", "Islam")
    object Cycle : Screen("cycle", "Cycle")
    object Memories : Screen("memories", "Memories")
    object Settings : Screen("settings", "Settings")
}

@Composable
fun MyLoveNavHost() {
    val navController = rememberNavController()
    val screens = listOf(Screen.Home, Screen.Islam, Screen.Cycle, Screen.Memories, Screen.Settings)

    Scaffold(
        bottomBar = {
            NavigationBar {
                screens.forEach { screen ->
                    NavigationBarItem(
                        selected = false, // TODO: track current destination
                        onClick = { navController.navigate(screen.route) },
                        icon = { /* icon */ },
                        label = { Text(screen.title) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Home.route) { HomeScreen() }
            composable(Screen.Islam.route) { Text("Islam") }
            composable(Screen.Cycle.route) { Text("Cycle") }
            composable(Screen.Memories.route) { Text("Memories") }
            composable(Screen.Settings.route) { SettingsScreen() }
        }
    }
}
