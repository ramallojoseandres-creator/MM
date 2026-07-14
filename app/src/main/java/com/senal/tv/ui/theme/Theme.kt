package com.senal.tv.ui.theme

import androidx.compose.runtime.Composable
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

private val SenalColorScheme = darkColorScheme(
    primary = SenalPurple,
    onPrimary = SenalWhite,
    secondary = SenalTurquoise,
    onSecondary = SenalWhite,
    background = GraphiteBlack,
    onBackground = SenalWhite,
    surface = SurfaceCard,
    onSurface = SenalWhite,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = SenalTextSecondary,
    error = SenalError,
)

@Composable
fun SenalTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SenalColorScheme,
        typography = SenalTypography,
        content = content,
    )
}
