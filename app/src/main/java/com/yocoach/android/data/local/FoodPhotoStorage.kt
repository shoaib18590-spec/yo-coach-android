package com.yocoach.android.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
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
    private const val ORPHAN_CLEANUP_GRACE_MILLIS = 24L * 60L * 60L * 1000L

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
        val decoded = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: throw IllegalArgumentException("The selected image couldn't be decoded.")
        val orientation = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        val bitmap = try {
            applyExifOrientation(decoded, orientation)
        } catch (failure: Exception) {
            decoded.recycle()
            throw failure
        }
        if (bitmap !== decoded) decoded.recycle()

        return try {
            save(context, bitmap) to bitmap
        } catch (failure: Exception) {
            bitmap.recycle()
            throw failure
        }
    }

    /** Applies the source image's EXIF rotation/reflection before it is stored or classified. */
    internal fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(-90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(270f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    /**
     * Loads a small preview only from this app's private food-photo directory.
     * Database paths are persisted data, so never trust them as arbitrary filesystem paths.
     */
    fun loadPreview(
        context: Context,
        path: String,
        maxDimension: Int = MAX_PREVIEW_DIMENSION
    ): Bitmap? = runCatching {
        val directory = File(context.applicationContext.filesDir, "food_photos").canonicalFile
        val photo = File(path).canonicalFile
        if (photo.parentFile != directory || !photo.isFile ||
            !photo.extension.equals("jpg", ignoreCase = true) ||
            maxDimension <= 0
        ) return@runCatching null

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(photo.path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight, maxDimension)
        }
        BitmapFactory.decodeFile(photo.path, options)
    }.getOrNull()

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
    fun cleanupOrphans(
        context: Context,
        referencedPaths: Set<String>,
        olderThanEpochMillis: Long = System.currentTimeMillis() - ORPHAN_CLEANUP_GRACE_MILLIS
    ): Int = runCatching {
        val directory = File(context.filesDir, "food_photos").canonicalFile
        val referenced = referencedPaths.mapNotNull { path ->
            runCatching { File(path).canonicalPath }.getOrNull()
        }.toSet()
        directory.listFiles()
            ?.filter { file ->
                file.isFile && file.extension.equals("jpg", ignoreCase = true) &&
                    file.lastModified() <= olderThanEpochMillis &&
                    file.canonicalPath !in referenced
            }
            ?.count { it.delete() } ?: 0
    }.getOrDefault(0)

    /** Deletes the app-owned photo directory contents after their Room references are removed. */
    fun deleteAllPrivatePhotos(context: Context): Boolean = runCatching {
        val directory = File(context.applicationContext.filesDir, "food_photos").canonicalFile
        if (!directory.exists()) return@runCatching true
        if (!directory.isDirectory || directory.parentFile != context.applicationContext.filesDir.canonicalFile) {
            return@runCatching false
        }
        val files = directory.listFiles() ?: return@runCatching false
        files.all { file ->
            file.canonicalFile.parentFile == directory && file.isFile && file.delete()
        } && (directory.listFiles()?.isEmpty() == true || directory.delete())
    }.getOrDefault(false)

    /** Deletes only files created in this app's private food-photo directory. */
    fun delete(context: Context, path: String): Boolean = runCatching {
        val directory = File(context.filesDir, "food_photos").canonicalFile
        val photo = File(path).canonicalFile
        if (photo.parentFile != directory || !photo.isFile) return@runCatching false
        photo.delete()
    }.getOrDefault(false)
}
