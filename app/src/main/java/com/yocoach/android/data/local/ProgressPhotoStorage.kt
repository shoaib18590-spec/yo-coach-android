package com.yocoach.android.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/** Private app-storage lifecycle for optional body-progress photos. */
object ProgressPhotoStorage {
    private const val DIRECTORY = "progress_photos"
    private const val MAX_STORED_DIMENSION = 1920
    private const val MAX_PREVIEW_DIMENSION = 900
    private const val ORPHAN_GRACE_MILLIS = 24L * 60L * 60L * 1000L

    fun save(context: Context, bitmap: Bitmap): String {
        val directory = directory(context)
        check(directory.exists() || directory.mkdirs()) { "Couldn't create the private progress photo directory." }
        val destination = File(directory, "${UUID.randomUUID()}.jpg")
        val scaled = scaleDown(bitmap, MAX_STORED_DIMENSION)
        try {
            FileOutputStream(destination).use { output ->
                check(scaled.compress(Bitmap.CompressFormat.JPEG, 90, output)) { "Couldn't encode the progress photo." }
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

    fun importFromUri(context: Context, uri: Uri): String {
        val (temporaryFoodPath, bitmap) = FoodPhotoStorage.importFromUri(context, uri)
        return try {
            save(context, bitmap)
        } finally {
            FoodPhotoStorage.delete(context, temporaryFoodPath)
            if (!bitmap.isRecycled) bitmap.recycle()
        }
    }

    fun loadPreview(context: Context, path: String, maxDimension: Int = MAX_PREVIEW_DIMENSION): Bitmap? =
        runCatching {
            val privateDirectory = directory(context).canonicalFile
            val photo = File(path).canonicalFile
            if (photo.parentFile != privateDirectory || !photo.isFile ||
                !photo.extension.equals("jpg", ignoreCase = true) || maxDimension <= 0
            ) return@runCatching null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(photo.path, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
            val options = BitmapFactory.Options().apply {
                inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight, maxDimension)
            }
            BitmapFactory.decodeFile(photo.path, options)
        }.getOrNull()

    fun delete(context: Context, path: String): Boolean = runCatching {
        val privateDirectory = directory(context).canonicalFile
        val photo = File(path).canonicalFile
        if (photo.parentFile != privateDirectory || !photo.isFile) return@runCatching false
        photo.delete()
    }.getOrDefault(false)

    fun cleanupOrphans(
        context: Context,
        referencedPaths: Set<String>,
        olderThanEpochMillis: Long = System.currentTimeMillis() - ORPHAN_GRACE_MILLIS
    ): Int = runCatching {
        val privateDirectory = directory(context).canonicalFile
        val referenced = referencedPaths.mapNotNull { path ->
            runCatching { File(path).canonicalPath }.getOrNull()
        }.toSet()
        privateDirectory.listFiles()
            ?.filter { file ->
                file.isFile && file.extension.equals("jpg", ignoreCase = true) &&
                    file.lastModified() <= olderThanEpochMillis && file.canonicalPath !in referenced
            }
            ?.count { it.delete() } ?: 0
    }.getOrDefault(0)

    /** Deletes only files owned by the app's private progress-photo directory. */
    fun deleteAllPrivatePhotos(context: Context): Boolean = runCatching {
        val directory = directory(context).canonicalFile
        if (!directory.exists()) return@runCatching true
        if (!directory.isDirectory || directory.parentFile != context.applicationContext.filesDir.canonicalFile) {
            return@runCatching false
        }
        val files = directory.listFiles() ?: return@runCatching false
        files.all { file ->
            file.canonicalFile.parentFile == directory && file.isFile && file.delete()
        } && (directory.listFiles()?.isEmpty() == true || directory.delete())
    }.getOrDefault(false)

    private fun directory(context: Context) =
        File(context.applicationContext.filesDir, DIRECTORY)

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
        while (maxOf(width / sample, height / sample) > maxDimension) sample *= 2
        return sample
    }
}
