package com.yocoach.android.data.local

import android.content.Context
import android.net.Uri
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Creates a user-directed, local archive of the app's non-secret data.
 *
 * Credentials and AI provider secrets are deliberately excluded. This is export-only:
 * restore must be implemented separately with database validation and path remapping.
 */
object BackupExport {
    private const val DATABASE_ENTRY = "database/yo-coach.db"
    private const val PROFILE_ENTRY = "settings/profile.json"
    private const val COACH_SHARING_ENTRY = "settings/coach-sharing.json"
    private const val PHOTO_DIRECTORY = "food_photos"
    private const val MAX_ARCHIVE_BYTES = 500L * 1024L * 1024L

    data class Result(
        val databaseBytes: Long,
        val photoCount: Int,
        val photoBytes: Long
    )

    fun export(context: Context, destination: Uri): Result {
        val appContext = context.applicationContext
        val database = DatabaseProvider.get(appContext)
        // VACUUM INTO creates a transactionally consistent standalone snapshot without
        // copying a live database/WAL pair while the app remains open.
        val databaseFile = File.createTempFile("yo-coach-backup-", ".db", appContext.cacheDir)
        databaseFile.delete()
        try {
            try {
                database.openHelper.writableDatabase.execSQL(
                    "VACUUM INTO ?",
                    arrayOf(databaseFile.absolutePath)
                )
            } catch (failure: Exception) {
                throw IllegalStateException(
                    "A consistent backup snapshot could not be created on this device. No backup was written. Android 9's built-in SQLite may not support this snapshot method.",
                    failure
                )
            }
            check(databaseFile.isFile && databaseFile.length() > 0L) {
                "A consistent database snapshot could not be created."
            }

            val photoDirectory = File(appContext.filesDir, PHOTO_DIRECTORY).canonicalFile
            val photos = photoDirectory.listFiles()
                ?.filter { file ->
                    file.isFile &&
                        file.extension.equals("jpg", ignoreCase = true) &&
                        file.canonicalFile.parentFile == photoDirectory
                }
                ?.sortedBy { it.name }
                .orEmpty()

            val databaseBytes = databaseFile.length()
            val photoBytes = photos.sumOf { it.length() }
            check(databaseBytes + photoBytes <= MAX_ARCHIVE_BYTES) {
                "The backup is larger than the supported 500 MB limit."
            }

            val databaseHash = sha256(databaseFile)
            val photoHashes = photos.associate { it.name to sha256(it) }
            val profileJson = profilePreferencesJson(appContext)
            val coachSharingJson = coachSharingPreferencesJson(appContext)
            val manifest = JSONObject()
                .put("format", "yo-coach-backup")
                .put("version", 1)
                .put("createdAtUtc", java.time.Instant.now().toString())
                .put("databaseEntry", DATABASE_ENTRY)
                .put("databaseSha256", databaseHash)
                .put("databaseBytes", databaseBytes)
                .put("photoDirectory", PHOTO_DIRECTORY)
                .put("photoCount", photos.size)
                .put("photoBytes", photoBytes)
                .put("photoSha256", JSONObject(photoHashes))
                .put("profileSettingsEntry", PROFILE_ENTRY)
                .put("coachSharingSettingsEntry", COACH_SHARING_ENTRY)
                .put("restoreSupported", false)

            val output = appContext.contentResolver.openOutputStream(destination, "wt")
                ?: throw IllegalStateException("The selected backup destination couldn't be opened.")

            output.use { raw ->
                ZipOutputStream(BufferedOutputStream(raw)).use { zip ->
                    zip.putNextEntry(ZipEntry("manifest.json"))
                    zip.write(manifest.toString(2).toByteArray(Charsets.UTF_8))
                    zip.closeEntry()

                    zip.putNextEntry(ZipEntry(DATABASE_ENTRY))
                    BufferedInputStream(databaseFile.inputStream()).use { it.copyTo(zip) }
                    zip.closeEntry()

                    zip.putNextEntry(ZipEntry(PROFILE_ENTRY))
                    zip.write(profileJson.toByteArray(Charsets.UTF_8))
                    zip.closeEntry()

                    zip.putNextEntry(ZipEntry(COACH_SHARING_ENTRY))
                    zip.write(coachSharingJson.toByteArray(Charsets.UTF_8))
                    zip.closeEntry()

                    photos.forEach { photo ->
                        zip.putNextEntry(ZipEntry("$PHOTO_DIRECTORY/${photo.name}"))
                        BufferedInputStream(photo.inputStream()).use { it.copyTo(zip) }
                        zip.closeEntry()
                    }
                    zip.finish()
                }
            }

            return Result(databaseBytes, photos.size, photoBytes)

        } finally {
            databaseFile.delete()
        }
    }

    private fun profilePreferencesJson(context: Context): String {
        val values = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE).all
        val json = JSONObject()
        values.toSortedMap().forEach { (key, value) ->
            when (value) {
                is String, is Boolean, is Int, is Long, is Float -> json.put(key, value)
            }
        }
        return json.toString(2)
    }

    /**
     * Exports only the user's explicit category-sharing choices. No provider credentials,
     * tokens, or message content are stored in this preferences file.
     */
    private fun coachSharingPreferencesJson(context: Context): String {
        val values = context.getSharedPreferences("yo_coach_ai_sharing", Context.MODE_PRIVATE).all
        val json = JSONObject()
        values.toSortedMap().forEach { (key, value) ->
            if (value is Boolean) json.put(key, value)
        }
        return json.toString(2)
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
