package com.example.myloveapp.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myloveapp.home.HomeScreen
import com.example.myloveapp.onboarding.OnboardingScreen
import com.example.myloveapp.settings.SettingsScreen

sealed class Screen(val route: String, val title: String) {
    object Onboarding : Screen("onboarding", "Onboarding")
    object Home : Screen("home", "Home")
    object Islam : Screen("islam", "Islam")
    object Cycle : Screen("cycle", "Cycle")
    object Memories : Screen("memories", "Memories")
    object Settings : Screen("settings", "Settings")
}

@Composable
fun MyLoveNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val mainScreens = listOf(Screen.Home, Screen.Islam, Screen.Cycle, Screen.Memories, Screen.Settings)
    val showBottomBar = currentRoute in mainScreens.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    mainScreens.forEach { screen ->
                        NavigationBarItem(
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { /* icon */ },
                            label = { Text(screen.title) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Onboarding.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onComplete = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Home.route) { HomeScreen() }
            composable(Screen.Islam.route) { Text("Islam") }
            composable(Screen.Cycle.route) { Text("Cycle") }
            composable(Screen.Memories.route) { Text("Memories") }
            composable(Screen.Settings.route) { SettingsScreen() }
        }
    }
}
