package com.yocoach.android.data.local

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProgressPhotoStorageTest {
    @Test
    fun storesLoadsAndDeletesOnlyAppPrivateProgressPhotos() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val source = Bitmap.createBitmap(120, 90, Bitmap.Config.ARGB_8888)
        val path = try {
            ProgressPhotoStorage.save(context, source)
        } finally {
            source.recycle()
        }

        val privateDirectory = File(context.filesDir, "progress_photos").canonicalFile
        val stored = File(path).canonicalFile
        assertEquals(privateDirectory, stored.parentFile)
        assertTrue(stored.isFile)

        val preview = ProgressPhotoStorage.loadPreview(context, path)
        assertNotNull(preview)
        assertEquals(120, preview!!.width)
        assertEquals(90, preview.height)
        preview.recycle()

        val outside = File(context.cacheDir, "not-a-progress-photo.jpg")
        outside.writeBytes(byteArrayOf(1, 2, 3))
        assertFalse(ProgressPhotoStorage.delete(context, outside.absolutePath))
        assertEquals(null, ProgressPhotoStorage.loadPreview(context, outside.absolutePath))
        assertTrue(outside.delete())

        assertTrue(ProgressPhotoStorage.delete(context, path))
        assertFalse(stored.exists())
    }
}
