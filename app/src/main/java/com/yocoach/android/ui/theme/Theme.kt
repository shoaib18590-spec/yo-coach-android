package com.yocoach.android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CoachGold = Color(0xFFD8AD45)
private val CoachBackground = Color(0xFF080808)
private val CoachSurface = Color(0xFF121212)
private val CoachSurfaceVariant = Color(0xFF1B1B1B)
private val CoachText = Color(0xFFF5F2EA)
private val CoachMuted = Color(0xFFB7B2A7)

/** Semantic status tokens shared by the dashboard and feature screens. */
object YoCoachStatusColors {
    val success = Color(0xFF36C779)
    val warning = Color(0xFFE5A93D)
    val danger = Color(0xFFE05252)
    val info = Color(0xFF69A9D8)
    val onStatus = Color(0xFF101010)
}

/**
 * Restrained section accents: the brand stays black and gold; muted colours
 * identify destinations without turning every control into a different colour.
 */
object YoCoachCategoryColors {
    val dashboard = Color(0xFFE0B34F)
    val training = Color(0xFF6299BD)
    val coach = Color(0xFF9B82B8)
    val nutrition = Color(0xFF6DAA87)
    val recovery = Color(0xFFC77B78)
    val profile = Color(0xFF6FA8AC)
}

private val YoCoachColors = darkColorScheme(
    primary = CoachGold,
    onPrimary = Color(0xFF201800),
    primaryContainer = Color(0xFF493915),
    onPrimaryContainer = Color(0xFFF5D98C),
    secondary = Color(0xFFC9B77E),
    onSecondary = Color(0xFF241F12),
    secondaryContainer = Color(0xFF39311F),
    onSecondaryContainer = Color(0xFFE9D9A8),
    tertiary = Color(0xFFB7A06B),
    onTertiary = Color(0xFF211B0D),
    background = CoachBackground,
    onBackground = CoachText,
    surface = CoachSurface,
    onSurface = CoachText,
    surfaceVariant = CoachSurfaceVariant,
    onSurfaceVariant = CoachMuted,
    surfaceTint = CoachGold,
    outline = Color(0xFF62583F),
    outlineVariant = Color(0xFF34302A),
    error = YoCoachStatusColors.danger,
    onError = YoCoachStatusColors.onStatus,
    errorContainer = Color(0xFF5B211C),
    onErrorContainer = Color(0xFFFFDAD4),
    surfaceDim = CoachBackground,
    surfaceBright = Color(0xFF303136),
    surfaceContainerLowest = CoachBackground,
    surfaceContainerLow = CoachSurface,
    surfaceContainer = CoachSurfaceVariant,
    surfaceContainerHigh = Color(0xFF242424),
    surfaceContainerHighest = Color(0xFF2B2B2B)
)

private val YoCoachShapes = Shapes(
    extraSmall = RoundedCornerShape(9.dp),
    small = RoundedCornerShape(13.dp),
    medium = RoundedCornerShape(17.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val BaseTypography = Typography()
private val YoCoachTypography = BaseTypography.copy(
    displayLarge = BaseTypography.displayLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp),
    displayMedium = BaseTypography.displayMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineLarge = BaseTypography.headlineLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.35).sp),
    headlineMedium = BaseTypography.headlineMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
    headlineSmall = BaseTypography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = BaseTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = BaseTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
)

@Composable
fun YoCoachTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = YoCoachColors,
        typography = YoCoachTypography,
        shapes = YoCoachShapes,
        content = content
    )
}
