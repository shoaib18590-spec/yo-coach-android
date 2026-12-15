package com.yocoach.android.data.local

import android.content.Context
import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Stores meal photographs in app-private storage. No cloud upload or external
 * photo permission is required; the database stores only the local file path.
 */
object FoodPhotoStorage {
    fun save(context: Context, bitmap: Bitmap): String {
        val directory = File(context.filesDir, "food-photos").apply { mkdirs() }
        val destination = File(directory, "${UUID.randomUUID()}.jpg")
        FileOutputStream(destination).use { output ->
            check(bitmap.compress(Bitmap.CompressFormat.JPEG, 88, output)) {
                "Could not encode food photograph."
            }
        }
        return destination.absolutePath
    }
}
