package com.gavin.dapurwawa.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DapurColorScheme = lightColorScheme(
    primary = DapurColors.Primary,
    onPrimary = DapurColors.TextPrimary,
    primaryContainer = DapurColors.SurfaceLight,
    onPrimaryContainer = DapurColors.TextPrimary,
    secondary = DapurColors.Secondary,
    onSecondary = DapurColors.TextPrimary,
    secondaryContainer = DapurColors.SurfaceLight,
    onSecondaryContainer = DapurColors.TextPrimary,
    background = DapurColors.Background,
    onBackground = DapurColors.TextPrimary,
    surface = DapurColors.Card,
    onSurface = DapurColors.TextPrimary,
    surfaceVariant = DapurColors.SurfaceLight,
    onSurfaceVariant = DapurColors.TextSecondary,
    surfaceContainerLow = DapurColors.Background,
    surfaceContainer = DapurColors.Card,
    surfaceContainerHigh = DapurColors.Card,
    outline = DapurColors.Secondary,
    error = DapurColors.Danger,
)

@Composable
fun DapurWawaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DapurColorScheme,
        typography = Typography,
        content = content,
    )
}
