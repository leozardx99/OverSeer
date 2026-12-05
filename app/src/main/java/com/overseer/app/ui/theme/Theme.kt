package com.overseer.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val YouthBluePrimary = Color(0xFF3B82F6)
val YouthBlueLight = Color(0xFF60A5FA)
val YouthBlueContainer = Color(0xFF172554)
val YouthBlueOnContainer = Color(0xFFDBEAFE)

val DarkCanvas = Color(0xFF0B101B)
val DarkSurface = Color(0xFF121A2B)
val DarkSurfaceVariant = Color(0xFF1B263B)
val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFF94A3B8)

private val OverSeerDarkColorScheme = darkColorScheme(
    primary = YouthBluePrimary,
    onPrimary = Color.White,
    primaryContainer = YouthBlueContainer,
    onPrimaryContainer = YouthBlueOnContainer,
    secondary = YouthBlueLight,
    onSecondary = Color(0xFF061329),
    background = DarkCanvas,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondary
)

@Composable
fun OverSeerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OverSeerDarkColorScheme,
        content = content
    )
}
