package com.yocoach.android

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.local.DatabaseProvider
import com.yocoach.android.data.local.ExerciseCatalogSeeder
import com.yocoach.android.data.local.ExerciseMediaCatalogSeeder
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExerciseMediaAssetIntegrityTest {

    @Test
    fun lyingCurlAndNeutralPulldownIllustrationsAreBundledAndLinked() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = DatabaseProvider.get(context)
        ExerciseCatalogSeeder.seedCatalog(database.exerciseCatalogDao())
        ExerciseMediaCatalogSeeder.seed(database.exerciseMediaAssetDao())

        val expected = listOf(
            "legs_lying_curl" to "media_legs_lying_curl",
            "back_neutral_pulldown" to "media_back_neutral_pulldown"
        )

        expected.forEach { (exerciseId, assetId) ->
            val exercise = database.exerciseCatalogDao().getPublishedById(exerciseId)
            assertNotNull("Missing exercise $exerciseId", exercise)
            assertEquals(assetId, exercise?.demonstrationMediaAssetId)

            val asset = database.exerciseMediaAssetDao().getById(assetId)
            assertNotNull("Missing media record $assetId", asset)
            val approvedAsset = checkNotNull(asset)
            assertTrue(approvedAsset.isApproved)
            assertTrue(approvedAsset.isActive)
            assertEquals("image/webp", approvedAsset.mimeType)

            context.assets.open(approvedAsset.startAssetPath).use { stream ->
                assertTrue("Empty start frame for $assetId", stream.read() >= 0)
            }
            val endPath = checkNotNull(approvedAsset.endAssetPath)
            context.assets.open(endPath).use { stream ->
                assertTrue("Empty end frame for $assetId", stream.read() >= 0)
            }
        }
    }
}
