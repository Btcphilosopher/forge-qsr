package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = NeonHighVisLime,
    onPrimary = DarkOnNeonPrimary,
    primaryContainer = CyberSteelDark,
    onPrimaryContainer = NeonHighVisLime,
    secondary = NeonCyanSplash,
    onSecondary = DarkOnNeonPrimary,
    background = CyberMatteBlack,
    onBackground = TextWhiteHighContrast,
    surface = CyberSteelDark,
    onSurface = TextWhiteHighContrast,
    surfaceVariant = CyberSteelMedium,
    onSurfaceVariant = TextMutedGrey,
    outline = CyberSteelMedium,
    error = NeonCoralAlert,
    onError = Color.White
)

// We reuse the dark theme to preserve the high-performance dark tactical design across both configurations, as typical of industrial QSR kiosks
private val LightColorScheme = DarkColorScheme

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force the industrial terminal aesthetic as default
    dynamicColor: Boolean = false, // Disable dynamic colors to keep QSR brand theme unified
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
