package com.yocoach.android.domain.nutrition

import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AiyFoodClassifierInstrumentationTest {
    @Test
    fun landscapePhotoIsCenterCroppedWithoutStretching() {
        val bitmap = Bitmap.createBitmap(320, 160, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.BLACK)
            // Use a visible centre patch so bilinear upscaling does not dilute a
            // single white source pixel below the assertion threshold.
            for (y in 72..88) {
                for (x in 152..168) setPixel(x, y, Color.WHITE)
            }
        }
        val prepared = FoodPhotoImagePreprocessor.centerCropAndResize(bitmap, 224)
        try {
            assertTrue(prepared.width == 224 && prepared.height == 224)
            assertTrue(Color.red(prepared.getPixel(112, 112)) > 200)
        } finally {
            prepared.recycle()
            bitmap.recycle()
        }
    }

    @Test
    fun bundledModelRunsOnDeviceAndReturnsDishSuggestions() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bitmap = Bitmap.createBitmap(224, 224, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(180, 90, 45))
        }
        val photo = File(context.cacheDir, "food-classifier-smoke-test.png")
        try {
            photo.outputStream().use { output ->
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
            }
            val predictions = AiyFoodClassifier.classify(context, photo.absolutePath)
            assertFalse(predictions.isEmpty())
            assertTrue(predictions.size <= 5)
            assertTrue(predictions.all { it.label.isNotBlank() })
        } finally {
            bitmap.recycle()
            photo.delete()
        }
    }
}
