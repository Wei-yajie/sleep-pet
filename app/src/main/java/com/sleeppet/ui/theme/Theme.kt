package com.sleeppet.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SleepPetColorScheme: ColorScheme = darkColorScheme(
    primary = SleepAccent,
    onPrimary = NightBackground,
    secondary = MossAccent,
    onSecondary = NightBackground,
    tertiary = WarmAccent,
    onTertiary = NightBackground,
    background = NightBackground,
    onBackground = MoonText,
    surface = NightSurface,
    onSurface = MoonText,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = SoftText,
    outline = CalmOutline,
)

@Composable
fun SleepPetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SleepPetColorScheme,
        typography = SleepPetTypography,
        content = content,
    )
}
