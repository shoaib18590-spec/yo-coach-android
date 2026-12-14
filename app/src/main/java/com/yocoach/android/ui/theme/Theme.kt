package com.yocoach.android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CoachGold = Color(0xFFD8B45A)
private val CoachBackground = Color(0xFF101010)
private val CoachSurface = Color(0xFF1B1B1B)
private val CoachSurfaceVariant = Color(0xFF252525)
private val CoachText = Color(0xFFF4F1E8)
private val CoachMuted = Color(0xFFB9B5AA)

private val YoCoachColors = darkColorScheme(
    primary = CoachGold,
    onPrimary = Color(0xFF201800),
    secondary = Color(0xFFC9B77E),
    background = CoachBackground,
    onBackground = CoachText,
    surface = CoachSurface,
    onSurface = CoachText,
    surfaceVariant = CoachSurfaceVariant,
    onSurfaceVariant = CoachMuted
)

@Composable
fun YoCoachTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = YoCoachColors,
        typography = MaterialTheme.typography,
        content = content
    )
}
