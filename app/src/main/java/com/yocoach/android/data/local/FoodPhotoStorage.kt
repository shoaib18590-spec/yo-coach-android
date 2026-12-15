package com.yocoach.android.data.local

import android.content.Context
import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Stores food photographs inside the app's private files directory.
 * Photos are not written to shared storage and need no storage permission.
 */
object FoodPhotoStorage {
    fun save(context: Context, bitmap: Bitmap): String {
        val directory = File(context.filesDir, "food_photos")
        check(directory.exists() || directory.mkdirs()) {
            "Couldn't create the private food photo directory."
        }

        val destination = File(directory, "${UUID.randomUUID()}.jpg")
        try {
            FileOutputStream(destination).use { output ->
                check(bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)) {
                    "Couldn't encode the food photo."
                }
                output.flush()
            }
            return destination.absolutePath
        } catch (failure: Exception) {
            destination.delete()
            throw failure
        }
    }

    /** Deletes only files created in this app's private food-photo directory. */
    fun delete(context: Context, path: String): Boolean = runCatching {
        val directory = File(context.filesDir, "food_photos").canonicalFile
        val photo = File(path).canonicalFile
        if (photo.parentFile != directory || !photo.isFile) return@runCatching false
        photo.delete()
    }.getOrDefault(false)
}
