package com.kole.fonql.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = FONQLCyan,
    onPrimary = Color(0xFF00111D),
    primaryContainer = FONQLElectricBlue,
    onPrimaryContainer = FONQLOnDark,
    secondary = FONQLElectricBlue,
    onSecondary = Color.White,
    tertiary = FONQLCyan,
    background = FONQLDarkBackground,
    onBackground = FONQLOnDark,
    surface = FONQLDarkSurface,
    onSurface = FONQLOnDark,
    surfaceVariant = FONQLDarkSurfaceVariant,
    onSurfaceVariant = FONQLMuted,
    outline = Color(0xFF25506B),
    outlineVariant = Color(0xFF17334D),
    error = FONQLError,
    onError = Color(0xFF2B0008),
    errorContainer = Color(0xFF3A111B),
    onErrorContainer = Color(0xFFFFD8DE)
)

private val LightColorScheme = lightColorScheme(
    primary = FONQLLightPrimary,
    onPrimary = Color.White,
    secondary = FONQLLightSecondary,
    tertiary = FONQLElectricBlue,
    background = FONQLLightBackground,
    onBackground = Color(0xFF06111F),
    surface = Color.White,
    onSurface = Color(0xFF06111F),
    surfaceVariant = Color(0xFFE4F1F8),
    onSurfaceVariant = Color(0xFF315060),
    outline = Color(0xFF86A7B8),
    error = Color(0xFFB3263A)
)

@Composable
fun FONQLTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme || isSystemInDarkTheme()) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
