package com.lilqupa2.duxtih.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PegResonanceColors = darkColorScheme(
    primary = AccentViolet,
    onPrimary = TextPrimary,
    primaryContainer = SurfaceHigh,
    onPrimaryContainer = TextPrimary,
    secondary = AccentCyan,
    onSecondary = BackgroundBase,
    secondaryContainer = SurfaceCool,
    onSecondaryContainer = TextPrimary,
    tertiary = AccentSuccess,
    onTertiary = BackgroundBase,
    background = BackgroundBase,
    onBackground = TextPrimary,
    surface = SurfaceLow,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceHigh,
    onSurfaceVariant = TextSecondary,
    outline = HairLine,
    outlineVariant = HairLine,
    error = AccentDanger,
    onError = TextPrimary,
    scrim = BackgroundBase
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PegResonanceColors,
        typography = AppTypography,
        content = content
    )
}
