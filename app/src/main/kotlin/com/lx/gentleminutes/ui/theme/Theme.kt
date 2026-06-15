package com.lx.gentleminutes.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val GentleColorScheme = lightColorScheme(
    primary = GentleBrown,
    secondary = SoftSage,
    background = WarmBackground,
    surface = WarmSurface,
    onPrimary = WarmSurface,
    onSecondary = DeepInk,
    onBackground = DeepInk,
    onSurface = DeepInk,
)

@Composable
fun GentleMinutesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GentleColorScheme,
        typography = GentleTypography,
        content = content,
    )
}
