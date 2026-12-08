package com.gavin.dapurwawa.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DapurWawaColorScheme = lightColorScheme(
    primary = PrimaryAccent,
    onPrimary = TextPrimary,
    primaryContainer = SurfaceLavenderLight,
    onPrimaryContainer = TextPrimary,
    secondary = SecondaryAccent,
    onSecondary = TextPrimary,
    secondaryContainer = SurfaceLavenderLight,
    onSecondaryContainer = TextPrimary,
    background = BackgroundLavender,
    onBackground = TextPrimary,
    surface = CardWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceLavenderLight,
    onSurfaceVariant = TextSecondary,
    outline = SecondaryAccent,
    error = ErrorCoral,
    onError = CardWhite
)

@Composable
fun DapurWawaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DapurWawaColorScheme,
        typography = Typography,
        content = content
    )
}
