package com.example.myloveapp.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.navArgument
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myloveapp.ai.CompanionScreen
import com.example.myloveapp.care.CareScreen
import com.example.myloveapp.cycle.CycleScreen
import com.example.myloveapp.sleep.SleepScreen
import com.example.myloveapp.data.preferences.UserPreferences
import com.example.myloveapp.home.HomeScreen
import com.example.myloveapp.islam.IslamScreen
import com.example.myloveapp.memories.MemoriesScreen
import com.example.myloveapp.onboarding.OnboardingScreen
import com.example.myloveapp.settings.SettingsScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Onboarding : Screen("onboarding", "Onboarding", Icons.Default.Home)
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Islam : Screen("islam", "Islam", Icons.Default.Book)
    object Cycle : Screen("cycle", "Cycle", Icons.Default.CalendarMonth)
    object Memories : Screen("memories", "Memories", Icons.Default.PhotoLibrary)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    object Companion : Screen("companion", "Companion", Icons.Default.Home)
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {
    val onboardingCompleted = userPreferences.onboardingCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun completeOnboarding() {
        viewModelScope.launch {
            userPreferences.setOnboardingCompleted(true)
        }
    }
}

@Composable
fun MyLoveNavHost(
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val onboardingCompleted by viewModel.onboardingCompleted.collectAsState()

    val mainScreens = listOf(Screen.Home, Screen.Islam, Screen.Cycle, Screen.Memories, Screen.Settings)
    val showBottomBar = currentRoute in mainScreens.map { it.route } || currentRoute == Screen.Companion.route || currentRoute == "sleep" || currentRoute == "care" || currentRoute?.startsWith("islam") == true || currentRoute?.startsWith("memories") == true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    mainScreens.forEach { screen ->
                        NavigationBarItem(
                            selected = currentRoute == screen.route || (screen == Screen.Memories && currentRoute?.startsWith("memories") == true) || (screen == Screen.Islam && currentRoute?.startsWith("islam") == true),
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        val startDestination = if (onboardingCompleted) Screen.Home.route else Screen.Onboarding.route

        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onComplete = {
                        viewModel.completeOnboarding()
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Home.route) {
                HomeScreen(
                    onOpenCompanion = { navController.navigate(Screen.Companion.route) },
                    onOpenMemories = { navController.navigate(Screen.Memories.route) },
                    onOpenMemory = { id -> navController.navigate("memories/memory/$id") },
                    onOpenDate = { id -> navController.navigate("memories/date/$id") },
                    onOpenCycle = { navController.navigate(Screen.Cycle.route) },
                    onOpenPrayer = { navController.navigate(Screen.Islam.route) },
                    onOpenTasbih = { navController.navigate("islam/tasbih") },
                    onOpenQuran = { navController.navigate("islam/quran") },
                    onOpenSleep = { navController.navigate("sleep") },
                    onOpenCare = { navController.navigate("care") }
                )
            }
            composable(Screen.Companion.route) { CompanionScreen() }
            composable(Screen.Islam.route) { IslamScreen() }
            composable("islam/tasbih") { IslamScreen(startSection = "tasbih") }
            composable("islam/quran") { IslamScreen(startSection = "quran") }
            composable("sleep") { SleepScreen() }
            composable("care") { CareScreen() }
            composable(Screen.Cycle.route) { CycleScreen() }
            composable(Screen.Memories.route) { MemoriesScreen() }
            composable(
                route = "memories/memory/{memoryId}",
                arguments = listOf(navArgument("memoryId") { type = NavType.LongType })
            ) { entry ->
                MemoriesScreen(initialMemoryId = entry.arguments?.getLong("memoryId"))
            }
            composable(
                route = "memories/date/{dateId}",
                arguments = listOf(navArgument("dateId") { type = NavType.LongType })
            ) { entry ->
                MemoriesScreen(initialDateId = entry.arguments?.getLong("dateId"))
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onOpenSleep = { navController.navigate("sleep") },
                    onOpenCare = { navController.navigate("care") }
                )
            }
        }
    }
}
