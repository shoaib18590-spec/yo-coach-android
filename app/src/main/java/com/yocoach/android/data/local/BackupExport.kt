package com.yocoach.android.data.local

import android.content.Context
import android.net.Uri
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Creates a user-directed, local archive of the app's non-secret data.
 * Authentication tokens, AI provider credentials and signing material are excluded.
 */
object BackupExport {
    data class Result(
        val databaseBytes: Long,
        val photoCount: Int,
        val photoBytes: Long
    )

    internal data class ArchiveFile(val file: File, val result: Result)

    fun export(context: Context, destination: Uri): Result {
        val appContext = context.applicationContext
        val archive = createArchive(appContext)
        try {
            val output = appContext.contentResolver.openOutputStream(destination, "wt")
                ?: throw IllegalStateException("The selected backup destination couldn't be opened.")
            output.use { raw ->
                archive.file.inputStream().buffered().use { input -> input.copyTo(raw) }
                raw.flush()
            }
            return archive.result
        } finally {
            archive.file.delete()
        }
    }

    /**
     * Builds a complete archive in private cache. Exposed internally so restore integration
     * tests can round-trip a real Room database without relying on a document-picker provider.
     * The caller owns and must delete the returned archive file.
     */
    internal fun createArchive(context: Context): ArchiveFile {
        val appContext = context.applicationContext
        val database = DatabaseProvider.get(appContext)
        val databaseFile = File.createTempFile("yo-coach-backup-", ".db", appContext.cacheDir)
        val archiveFile = File.createTempFile("yo-coach-backup-", ".zip", appContext.cacheDir)
        databaseFile.delete()
        var archiveReady = false
        try {
            val sqlite = database.openHelper.writableDatabase
            val sqliteVersion = sqlite.query("SELECT sqlite_version()").use { cursor ->
                check(cursor.moveToFirst()) { "The SQLite version could not be read." }
                cursor.getString(0)
            }
            val schemaVersion = sqlite.query("PRAGMA user_version").use { cursor ->
                check(cursor.moveToFirst()) { "The database schema version could not be read." }
                cursor.getInt(0)
            }
            val versionParts = sqliteVersion.split(".").mapNotNull { it.toIntOrNull() }
            val supportsVacuumInto = versionParts.size >= 2 &&
                (versionParts[0] > 3 || (versionParts[0] == 3 && versionParts[1] >= 27))
            check(supportsVacuumInto) {
                "This device's SQLite version ($sqliteVersion) cannot create a safe live database snapshot. Export is unavailable; existing app data has not been changed."
            }
            try {
                sqlite.execSQL("VACUUM INTO ?", arrayOf(databaseFile.absolutePath))
            } catch (failure: Exception) {
                throw IllegalStateException(
                    "A consistent backup snapshot could not be created. No backup archive was written.",
                    failure
                )
            }
            check(databaseFile.isFile && databaseFile.length() > 0L) {
                "A consistent database snapshot could not be created."
            }

            val photoDirectory = File(appContext.filesDir, BackupArchiveContract.PHOTO_DIRECTORY).canonicalFile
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
            check(databaseBytes + photoBytes <= BackupArchiveContract.MAX_ARCHIVE_BYTES) {
                "The backup is larger than the supported 500 MB limit."
            }

            val databaseHash = sha256(databaseFile)
            val photoHashes = photos.associate { it.name to sha256(it) }
            val profileJson = profilePreferencesJson(appContext)
            val coachSharingJson = coachSharingPreferencesJson(appContext)
            val manifest = JSONObject()
                .put("format", BackupArchiveContract.FORMAT)
                .put("version", BackupArchiveContract.VERSION)
                .put("createdAtUtc", java.time.Instant.now().toString())
                .put("databaseEntry", BackupArchiveContract.DATABASE_ENTRY)
                .put("databaseSha256", databaseHash)
                .put("databaseBytes", databaseBytes)
                .put("databaseSchemaVersion", schemaVersion)
                .put("photoDirectory", BackupArchiveContract.PHOTO_DIRECTORY)
                .put("photoCount", photos.size)
                .put("photoBytes", photoBytes)
                .put("photoSha256", JSONObject(photoHashes))
                .put("profileSettingsEntry", BackupArchiveContract.PROFILE_ENTRY)
                .put("coachSharingSettingsEntry", BackupArchiveContract.COACH_SHARING_ENTRY)
                .put("restoreSupported", true)

            FileOutputStream(archiveFile).use { raw ->
                ZipOutputStream(BufferedOutputStream(raw)).use { zip ->
                    zip.putNextEntry(ZipEntry("manifest.json"))
                    zip.write(manifest.toString(2).toByteArray(Charsets.UTF_8))
                    zip.closeEntry()

                    zip.putNextEntry(ZipEntry(BackupArchiveContract.DATABASE_ENTRY))
                    BufferedInputStream(databaseFile.inputStream()).use { it.copyTo(zip) }
                    zip.closeEntry()

                    zip.putNextEntry(ZipEntry(BackupArchiveContract.PROFILE_ENTRY))
                    zip.write(profileJson.toByteArray(Charsets.UTF_8))
                    zip.closeEntry()

                    zip.putNextEntry(ZipEntry(BackupArchiveContract.COACH_SHARING_ENTRY))
                    zip.write(coachSharingJson.toByteArray(Charsets.UTF_8))
                    zip.closeEntry()

                    photos.forEach { photo ->
                        zip.putNextEntry(ZipEntry("${BackupArchiveContract.PHOTO_DIRECTORY}/${photo.name}"))
                        BufferedInputStream(photo.inputStream()).use { it.copyTo(zip) }
                        zip.closeEntry()
                    }
                    zip.finish()
                }
            }
            check(archiveFile.isFile && archiveFile.length() > 0L) {
                "The backup archive could not be completed."
            }
            check(archiveFile.length() <= BackupArchiveContract.MAX_ARCHIVE_BYTES) {
                "The completed backup archive is larger than the supported 500 MB limit."
            }

            archiveReady = true
            return ArchiveFile(
                archiveFile,
                Result(databaseBytes = databaseBytes, photoCount = photos.size, photoBytes = photoBytes)
            )
        } finally {
            databaseFile.delete()
            if (!archiveReady) archiveFile.delete()
        }
    }

    private fun profilePreferencesJson(context: Context): String {
        val values = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE).all
        val json = JSONObject()
        values.toSortedMap()
            .filterKeys { it in BackupArchiveContract.PROFILE_KEYS || it.startsWith("routine_feedback_") }
            .forEach { (key, value) ->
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
        values.toSortedMap().filterKeys { it in BackupArchiveContract.COACH_SHARING_KEYS }.forEach { (key, value) ->
            if (value is Boolean) json.put(key, value)
        }
        return json.toString(2)
    }

    internal fun sha256(file: File): String {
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
