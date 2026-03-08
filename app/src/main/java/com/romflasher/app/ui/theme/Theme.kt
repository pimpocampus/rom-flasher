package com.romflasher.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Deep Space color palette
val DeepPurple = Color(0xFF6C63FF)
val DeepPurpleVariant = Color(0xFF4A43D0)
val CoralRed = Color(0xFFFF6B6B)
val NavyBlue = Color(0xFF1A1A2E)
val SurfaceBlue = Color(0xFF16213E)
val DarkBackground = Color(0xFF0F3460)
val OnDarkSurface = Color(0xFFE2E8F0)
val SuccessGreen = Color(0xFF4CAF50)
val WarningAmber = Color(0xFFFFC107)
val ErrorRed = Color(0xFFFF5252)

private val DarkColorScheme = darkColorScheme(
    primary = DeepPurple,
    onPrimary = Color.White,
    primaryContainer = DeepPurpleVariant,
    onPrimaryContainer = Color.White,
    secondary = CoralRed,
    onSecondary = Color.White,
    background = NavyBlue,
    onBackground = OnDarkSurface,
    surface = SurfaceBlue,
    onSurface = OnDarkSurface,
    surfaceVariant = Color(0xFF1E2D4A),
    onSurfaceVariant = Color(0xFFB0C4DE),
    error = ErrorRed,
    onError = Color.White,
    outline = Color(0xFF3D5A80)
)

private val LightColorScheme = lightColorScheme(
    primary = DeepPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8E6FF),
    onPrimaryContainer = Color(0xFF1E0060),
    secondary = CoralRed,
    onSecondary = Color.White,
    background = Color(0xFFF8F9FA),
    onBackground = Color(0xFF1A1A2E),
    surface = Color.White,
    onSurface = Color(0xFF1A1A2E),
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun RomFlasherTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = RomFlasherTypography,
        content = content
    )
}
