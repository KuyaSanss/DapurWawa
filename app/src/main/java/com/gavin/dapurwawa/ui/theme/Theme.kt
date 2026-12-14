package com.gavin.dapurwawa.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DapurColorScheme = lightColorScheme(
    primary = DapurColors.Primary,
    onPrimary = Color.White,
    primaryContainer = DapurColors.PrimarySoft,
    onPrimaryContainer = DapurColors.Primary,
    secondary = DapurColors.TextSecondary,
    onSecondary = Color.White,
    secondaryContainer = DapurColors.PrimarySoft,
    onSecondaryContainer = DapurColors.Primary,
    background = DapurColors.Background,
    onBackground = DapurColors.TextPrimary,
    surface = DapurColors.Card,
    onSurface = DapurColors.TextPrimary,
    surfaceVariant = DapurColors.SurfaceLight,
    onSurfaceVariant = DapurColors.TextSecondary,
    surfaceContainerLow = DapurColors.Background,
    surfaceContainer = DapurColors.Card,
    surfaceContainerHigh = DapurColors.Card,
    surfaceContainerHighest = DapurColors.SurfaceLight,
    outline = DapurColors.Secondary,
    outlineVariant = DapurColors.Secondary,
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
