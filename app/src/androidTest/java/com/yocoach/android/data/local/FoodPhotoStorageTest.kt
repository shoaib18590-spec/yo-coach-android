package com.yocoach.android.data.local

import android.content.Context
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import org.junit.Assert.assertFalse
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
