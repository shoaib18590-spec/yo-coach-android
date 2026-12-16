package com.yocoach.android.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.exifinterface.media.ExifInterface
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import java.io.FileOutputStream
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FoodPhotoStorageTest {

    @Test
    fun savedPhotoIsReadableFromPrivateStorageAndCanBeDeleted() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bitmap = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        val path = try {
            FoodPhotoStorage.save(context, bitmap)
        } finally {
            bitmap.recycle()
        }

        val photo = File(path)
        assertTrue(photo.isFile)
        assertTrue(photo.canonicalPath.startsWith(File(context.filesDir, "food_photos").canonicalPath + File.separator))
        assertTrue(photo.length() > 0)

        assertTrue(FoodPhotoStorage.delete(context, path))
        assertFalse(photo.exists())
    }

    @Test
    fun exifRotationNormalizesPortraitPhotoOrientation() {
        val bitmap = Bitmap.createBitmap(4, 2, Bitmap.Config.ARGB_8888)
        val rotated = FoodPhotoStorage.applyExifOrientation(bitmap, ExifInterface.ORIENTATION_ROTATE_90)
        try {
            assertEquals(2, rotated.width)
            assertEquals(4, rotated.height)
        } finally {
            if (rotated !== bitmap) rotated.recycle()
            bitmap.recycle()
        }
    }

    @Test
    fun largeImagesAreDownscaledAndPreviewDecodeIsBounded() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bitmap = Bitmap.createBitmap(2400, 1200, Bitmap.Config.ARGB_8888)
        val path = try {
            FoodPhotoStorage.save(context, bitmap)
        } finally {
            bitmap.recycle()
        }

        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            assertTrue(maxOf(bounds.outWidth, bounds.outHeight) <= 1920)

            val preview = FoodPhotoStorage.loadPreview(context, path, 720)
            assertTrue(preview != null)
            assertTrue(maxOf(preview!!.width, preview.height) <= 960)
            preview.recycle()
        } finally {
            FoodPhotoStorage.delete(context, path)
        }
    }

    @Test
    fun orphanCleanupPreservesReferencedPhotosAndRemovesAbandonedOnes() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        fun savePhoto(): String {
            val bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
            return try { FoodPhotoStorage.save(context, bitmap) } finally { bitmap.recycle() }
        }
        val referenced = savePhoto()
        val abandoned = savePhoto()

        assertEquals(1, FoodPhotoStorage.cleanupOrphans(context, setOf(referenced), olderThanEpochMillis = Long.MAX_VALUE))
        assertTrue(File(referenced).exists())
        assertFalse(File(abandoned).exists())
        FoodPhotoStorage.delete(context, referenced)
    }

    @Test
    fun freshUnreferencedPhotosAreProtectedByCleanupGracePeriod() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
        val freshPath = try { FoodPhotoStorage.save(context, bitmap) } finally { bitmap.recycle() }
        try {
            assertEquals(0, FoodPhotoStorage.cleanupOrphans(context, emptySet()))
            assertTrue(File(freshPath).exists())
        } finally {
            FoodPhotoStorage.delete(context, freshPath)
        }
    }

    @Test
    fun refusesToPreviewFilesOutsideFoodPhotoDirectory() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val unrelated = File(context.filesDir, "keep-me.jpg")
        val bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
        try {
            FileOutputStream(unrelated).use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)
            }
        } finally {
            bitmap.recycle()
        }

        try {
            assertEquals(null, FoodPhotoStorage.loadPreview(context, unrelated.absolutePath))
            assertTrue(unrelated.exists())
        } finally {
            unrelated.delete()
        }
    }

    @Test
    fun refusesToDeleteFilesOutsideFoodPhotoDirectory() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val unrelated = File(context.filesDir, "keep-me.txt")
        unrelated.writeText("preserve")

        try {
            assertFalse(FoodPhotoStorage.delete(context, unrelated.absolutePath))
            assertTrue(unrelated.exists())
        } finally {
            unrelated.delete()
        }
    }
}
