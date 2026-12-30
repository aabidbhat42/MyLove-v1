package com.example.myloveapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Sage,
    onPrimary = Cream,
    primaryContainer = SageContainer,
    onPrimaryContainer = Forest,
    secondary = Rose,
    onSecondary = Cream,
    secondaryContainer = RoseContainer,
    onSecondaryContainer = Forest,
    tertiary = Sage,
    background = Ivory,
    onBackground = Ink,
    surface = Cream,
    onSurface = Ink,
    surfaceVariant = SageContainer,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = Cream,
    surfaceContainerLow = Color(0xFFF3EEE6),
    surfaceContainer = Color(0xFFEFE8DE),
    surfaceContainerHigh = Cream,
    surfaceContainerHighest = Cream,
    outline = Color(0xFFC9BDB0),
    outlineVariant = Color(0xFFE4D9CC),
    error = Color(0xFF8C3A3A)
)

private val DarkColorScheme = darkColorScheme(
    primary = NightSage,
    onPrimary = Color(0xFF163024),
    primaryContainer = Color(0xFF2C4034),
    onPrimaryContainer = NightSage,
    secondary = NightRose,
    onSecondary = Color(0xFF3A2220),
    secondaryContainer = Color(0xFF4A3030),
    onSecondaryContainer = NightRose,
    background = Night,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightRaised,
    onSurfaceVariant = NightMuted,
    surfaceContainerLowest = Night,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightRaised,
    surfaceContainerHigh = Color(0xFF2C3A33),
    surfaceContainerHighest = Color(0xFF34443C),
    outline = Color(0xFF5C6B63),
    error = Color(0xFFFFB4AB)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MyLoveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
