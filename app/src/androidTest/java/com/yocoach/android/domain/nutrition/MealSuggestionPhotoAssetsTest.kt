package com.yocoach.android.domain.nutrition

import android.content.Context
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MealSuggestionPhotoAssetsTest {
    @Test
    fun everyReferencedMealPhotoIsBundledAndDownscaledForOfflineUse() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val mealsWithPhotos = MealSuggestionCatalog.meals.filter { it.photoAssetName != null }
        assertEquals(30, mealsWithPhotos.size)
        assertEquals(16, mealsWithPhotos.map { it.photoAssetName }.toSet().size)

        mealsWithPhotos.forEach { meal ->
            val bytes = context.assets.open(meal.photoAssetName!!).use { it.readBytes() }
            assertTrue("Photo asset must not be empty for ${meal.name}", bytes.isNotEmpty())
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            assertNotNull("Photo asset must decode for ${meal.name}", bitmap)
            bitmap!!.let {
                assertTrue("Photo must be downscaled for ${meal.name}", maxOf(it.width, it.height) <= 960)
                it.recycle()
            }
        }
    }
}
