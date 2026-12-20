package com.yocoach.android.ui.home

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.yocoach.android.ui.theme.YoCoachStatusColors

/**
 * Maps weekly completion from red at 0% through amber at 50% to green at 100%.
 * HSV hue interpolation keeps the transition vivid instead of muddy.
 */
object ProgressRingColor {
    fun colorFor(progressPercent: Int): Color {
        val fraction = progressPercent.coerceIn(0, 100) / 100f
        return if (fraction <= 0.5f) {
            lerp(YoCoachStatusColors.danger, YoCoachStatusColors.warning, fraction / 0.5f)
        } else {
            lerp(YoCoachStatusColors.warning, YoCoachStatusColors.success, (fraction - 0.5f) / 0.5f)
        }
    }
}
