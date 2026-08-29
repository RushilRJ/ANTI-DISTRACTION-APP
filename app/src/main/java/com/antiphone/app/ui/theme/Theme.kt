package com.antiphone.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = Gold,
    onPrimary = Navy,
    primaryContainer = GoldDim,
    onPrimaryContainer = Ink,
    secondary = ArmedGreen,
    onSecondary = Navy,
    background = Navy,
    onBackground = Ink,
    surface = NavyRaised,
    onSurface = Ink,
    onSurfaceVariant = Muted,
    error = LockedRed,
    onError = Ink,
)

@Composable
fun AntiPhoneTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = Typography,
        content = content,
    )
}
