package com.yocoach.android.ui.home

import androidx.compose.ui.graphics.Color

/**
 * Maps weekly completion from red at 0% through amber at 50% to green at 100%.
 * HSV hue interpolation keeps the transition vivid instead of muddy.
 */
object ProgressRingColor {
    fun colorFor(progressPercent: Int): Color {
        val fraction = progressPercent.coerceIn(0, 100) / 100f
        return Color.hsv(
            hue = 120f * fraction,
            saturation = 0.88f,
            value = 0.96f
        )
    }
}
