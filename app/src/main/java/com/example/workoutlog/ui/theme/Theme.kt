package com.example.workoutlog.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WorkoutDarkColors = darkColorScheme(
    primary = Violet,
    onPrimary = Color.White,
    primaryContainer = VioletContainer,
    onPrimaryContainer = Color(0xFFE4D7FF),
    secondary = AcidGreen,
    onSecondary = Color(0xFF1A2000),
    secondaryContainer = OliveContainer,
    onSecondaryContainer = Color(0xFFE3FF7A),
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = Color(0xFF1B1826),          // donja navigacija
    surfaceContainerHighest = CardColor,           // podrazumevana boja Card-a
    outline = Outline
)

@Composable
fun WorkoutLogTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WorkoutDarkColors,
        typography = Typography,
        content = content
    )
}