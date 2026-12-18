package com.yocoach.android.ui

import android.graphics.BitmapFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yocoach.android.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SplashArtworkTest {
    @Test
    fun portraitSplashArtworkIsBundledAndDecodableAtItsOriginalDimensions() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.resources.openRawResource(R.drawable.yo_coach_splash).use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        }
        assertEquals(864, options.outWidth)
        assertEquals(1536, options.outHeight)
    }

    @Test
    fun preservedLauncherBitmapIsAvailableAsAdaptiveForeground() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertNotNull(context.getDrawable(R.drawable.yo_coach_launcher))
    }
}
