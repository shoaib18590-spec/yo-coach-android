package com.yocoach.android.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Stores food photographs inside app-private storage.
 * Imported images are sampled before decoding to avoid loading full-resolution camera files.
 */
object FoodPhotoStorage {
    private const val MAX_STORED_DIMENSION = 1920
    private const val MAX_PREVIEW_DIMENSION = 900

    fun save(context: Context, bitmap: Bitmap): String {
        val directory = File(context.filesDir, "food_photos")
        check(directory.exists() || directory.mkdirs()) {
            "Couldn't create the private food photo directory."
        }

        val destination = File(directory, "${UUID.randomUUID()}.jpg")
        val scaled = scaleDown(bitmap, MAX_STORED_DIMENSION)
        try {
            FileOutputStream(destination).use { output ->
                check(scaled.compress(Bitmap.CompressFormat.JPEG, 88, output)) {
                    "Couldn't encode the food photo."
                }
                output.flush()
                output.fd.sync()
            }
            return destination.absolutePath
        } catch (failure: Exception) {
            destination.delete()
            throw failure
        } finally {
            if (scaled !== bitmap) scaled.recycle()
        }
    }

    /** Imports a content URI using a bounds pass and sampled decode. */
    fun importFromUri(context: Context, uri: Uri): Pair<String, Bitmap> {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        } ?: throw IllegalArgumentException("The selected image couldn't be opened.")

        require(bounds.outWidth > 0 && bounds.outHeight > 0) {
            "The selected image isn't a readable photograph."
        }
        val sampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight, MAX_STORED_DIMENSION)
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bitmap = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: throw IllegalArgumentException("The selected image couldn't be decoded.")

        return try {
            save(context, bitmap) to bitmap
        } catch (failure: Exception) {
            bitmap.recycle()
            throw failure
        }
    }

    /** Loads a small preview rather than decoding the full stored image in the UI. */
    fun loadPreview(path: String, maxDimension: Int = MAX_PREVIEW_DIMENSION): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight, maxDimension)
        }
        return BitmapFactory.decodeFile(path, options)
    }

    private fun scaleDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val largest = maxOf(bitmap.width, bitmap.height)
        if (largest <= maxDimension) return bitmap
        val ratio = maxDimension.toFloat() / largest.toFloat()
        return Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * ratio).toInt().coerceAtLeast(1),
            (bitmap.height * ratio).toInt().coerceAtLeast(1),
            true
        )
    }

    private fun sampleSizeFor(width: Int, height: Int, maxDimension: Int): Int {
        var sample = 1
        while (maxOf(width / sample, height / sample) > maxDimension) {
            sample *= 2
        }
        return sample
    }

    /** Removes abandoned private photos while preserving every path still referenced by Room. */
    fun cleanupOrphans(context: Context, referencedPaths: Set<String>): Int = runCatching {
        val directory = File(context.filesDir, "food_photos").canonicalFile
        val referenced = referencedPaths.mapNotNull { path ->
            runCatching { File(path).canonicalPath }.getOrNull()
        }.toSet()
        directory.listFiles()
            ?.filter { file ->
                file.isFile && file.extension.equals("jpg", ignoreCase = true) &&
                    file.canonicalPath !in referenced
            }
            ?.count { it.delete() } ?: 0
    }.getOrDefault(0)

    /** Deletes only files created in this app's private food-photo directory. */
    fun delete(context: Context, path: String): Boolean = runCatching {
        val directory = File(context.filesDir, "food_photos").canonicalFile
        val photo = File(path).canonicalFile
        if (photo.parentFile != directory || !photo.isFile) return@runCatching false
        photo.delete()
    }.getOrDefault(false)
}
