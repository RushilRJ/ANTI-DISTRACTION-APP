package com.antiphone.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColors = darkColorScheme(
    primary = Gold,
    onPrimary = Night,
    primaryContainer = GoldDim,
    onPrimaryContainer = Cream,
    secondary = ArmedSage,
    onSecondary = Night,
    background = Night,
    onBackground = Cream,
    surface = NightRaised,
    onSurface = Cream,
    surfaceVariant = NightInset,
    onSurfaceVariant = Stone,
    outline = Line,
    error = LockedCoral,
    onError = Cream,
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
)

@Composable
fun AntiPhoneTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = Typography,
        shapes = AppShapes,
        content = content,
    )
}
