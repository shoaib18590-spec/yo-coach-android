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

/** Category accents sit alongside the signature gold brand colour. */
object YoCoachCategoryColors {
    val dashboard = Color(0xFFE0B34F) // metallic gold
    val training = Color(0xFF08BFFF) // electric blue
    val coach = Color(0xFFC34BFF) // royal purple
    val nutrition = Color(0xFF24D968) // emerald green
    val recovery = Color(0xFFFF454F) // ruby red
    val profile = Color(0xFF35DCEB) // ice cyan
}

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
