package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = Color.Black,
    secondary = NeonBlue,
    onSecondary = Color.Black,
    tertiary = NeonRed,
    onTertiary = Color.White,
    background = GamingBackground,
    onBackground = GamingTextLight,
    surface = GamingSurface,
    onSurface = GamingTextLight,
    surfaceVariant = GamingSurfaceElevated,
    onSurfaceVariant = GamingTextLight,
    error = NeonRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme for cohesive gaming aesthetic
    dynamicColor: Boolean = false, // Disable dynamic colors to enforce the Cyberpunk theme
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
