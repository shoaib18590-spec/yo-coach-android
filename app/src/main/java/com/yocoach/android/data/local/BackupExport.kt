package com.yocoach.android.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import android.provider.DocumentsContract
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import com.yocoach.android.domain.eligibility.AgeEligibility
import com.yocoach.android.data.settings.ProfilePreferences
import kotlinx.coroutines.CancellationException

/**
 * Creates a user-directed, local archive of the app's non-secret data.
 *
 * Credentials and AI provider secrets are deliberately excluded. Archives are validated
 * before restore and local photo paths are remapped to the receiving installation.
 */
object BackupExport {
    private const val DATABASE_ENTRY = "database/yo-coach.db"
    private const val PROFILE_ENTRY = "settings/profile.json"
    private const val COACH_SHARING_ENTRY = "settings/coach-sharing.json"
    private const val PHOTO_DIRECTORY = "food_photos"
    private val PROFILE_KEYS = setOf(
        "height", "age", "sex", "units", "goal", "body_goal", "target_weight",
        "target_sessions_per_week", "target_calories_kcal", "target_protein_grams",
        "target_carbs_grams", "target_fat_grams", "work_situation", "shift",
        "next_shift", "shift_start", "shift_end", "availability", "workout_time",
        "nutrition_time", "recovery_time", "preferred_training_location", "training_experience", "workout_days", "onboarding_completed", "workout_notifications",
        "nutrition_notifications", "recovery_notifications"
    )
    private val COACH_SHARING_KEYS = setOf(
        "GOAL", "PROGRESS", "TRAINING", "NUTRITION", "HYDRATION",
        "RECOVERY", "WORK_SCHEDULE", "ROUTINES", "COACH_MESSAGES"
    )

    data class Result(
        val databaseBytes: Long,
        val photoCount: Int,
        val photoBytes: Long
    )

    fun export(context: Context, destination: Uri): Result {
        val appContext = context.applicationContext
        requireAdultExportAllowed(appContext)
        DatabaseProvider.get(appContext)
        val databaseFile = File.createTempFile("yo-coach-backup-", ".db", appContext.cacheDir)
        var archiveFile: File? = null
        try {
            // Create the second temporary file inside the protected region. If storage is
            // exhausted here, the first file is still removed by the finally block.
            val completeArchiveFile = File.createTempFile("yo-coach-backup-", ".zip", appContext.cacheDir)
            completeArchiveFile = completeArchiveFile
            databaseFile.delete()
            createConsistentSnapshot(appContext, databaseFile)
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

            check(databaseFile.length() <= BackupArchivePolicy.MAX_DATABASE_BYTES) {
                "The database snapshot exceeds the supported backup size."
            }
            check(photos.size <= BackupArchivePolicy.MAX_PHOTOS) {
                "The backup contains more photographs than restore supports."
            }
            photos.forEach { photo ->
                check(photo.length() in 1..BackupArchivePolicy.MAX_PHOTO_BYTES &&
                    BackupArchivePolicy.isSafeEntryName("$PHOTO_DIRECTORY/${photo.name}", false)) {
                    "A food photograph is empty, too large or has an unsafe archive name."
                }
            }
            val databaseBytes = databaseFile.length()
            val photoBytes = photos.sumOf { it.length() }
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
                .put("restoreSupported", BackupRestorePolicy.ENABLED)
            val manifestBytes = manifest.toString(2).toByteArray(Charsets.UTF_8)
            val profileBytes = profileJson.toByteArray(Charsets.UTF_8)
            val sharingBytes = coachSharingJson.toByteArray(Charsets.UTF_8)
            check(manifestBytes.size.toLong() <= BackupArchivePolicy.MAX_MANIFEST_BYTES &&
                profileBytes.size.toLong() <= BackupArchivePolicy.MAX_METADATA_BYTES &&
                sharingBytes.size.toLong() <= BackupArchivePolicy.MAX_METADATA_BYTES) {
                "Backup settings or manifest exceed the supported size."
            }
            val expandedBytes = databaseBytes + photoBytes +
                manifestBytes.size + profileBytes.size + sharingBytes.size
            check(expandedBytes <= BackupArchivePolicy.MAX_TOTAL_BYTES) {
                "The backup is larger than the supported 500 MB expanded-size limit."
            }

            // Finish and close the complete ZIP in private cache before opening the
            // user-selected destination. Snapshot/encoding failures therefore cannot
            // leave a half-written file that looks like a completed backup.
            FileOutputStream(completeArchiveFile).use { raw ->
                ZipOutputStream(BufferedOutputStream(raw)).use { zip ->
                    zip.putNextEntry(ZipEntry("manifest.json"))
                    zip.write(manifestBytes)
                    zip.closeEntry()

                    zip.putNextEntry(ZipEntry(DATABASE_ENTRY))
                    BufferedInputStream(databaseFile.inputStream()).use { it.copyTo(zip) }
                    zip.closeEntry()

                    zip.putNextEntry(ZipEntry(PROFILE_ENTRY))
                    zip.write(profileBytes)
                    zip.closeEntry()

                    zip.putNextEntry(ZipEntry(COACH_SHARING_ENTRY))
                    zip.write(sharingBytes)
                    zip.closeEntry()

                    photos.forEach { photo ->
                        zip.putNextEntry(ZipEntry("$PHOTO_DIRECTORY/${photo.name}"))
                        BufferedInputStream(photo.inputStream()).use { it.copyTo(zip) }
                        zip.closeEntry()
                    }
                    zip.finish()
                }
            }
            check(completeArchiveFile.isFile && completeArchiveFile.length() > 0L) {
                "The backup archive could not be completed."
            }
            check(completeArchiveFile.length() <= BackupArchivePolicy.MAX_TOTAL_BYTES) {
                "The completed backup archive is larger than the supported 500 MB limit."
            }
            // Re-check immediately before writing to the user-selected destination. The
            // Profile UI restriction is not a security boundary: callers can invoke this
            // repository directly, and the age may have changed during snapshot creation.
            requireAdultExportAllowed(appContext)
            try {
                val output = appContext.contentResolver.openOutputStream(destination, "wt")
                    ?: throw IllegalStateException("The selected backup destination couldn't be opened.")
                output.use { raw ->
                    completeArchiveFile.inputStream().buffered().use { input -> input.copyTo(raw) }
                    raw.flush()
                }
            } catch (failure: Exception) {
                if (DocumentsContract.isDocumentUri(appContext, destination)) {
                    runCatching { DocumentsContract.deleteDocument(appContext.contentResolver, destination) }
                }
                if (failure is CancellationException) throw failure
                throw IllegalStateException(
                    "Backup export did not finish. Any incomplete destination was removed where the document provider supports deletion.",
                    failure
                )
            }

            return Result(databaseBytes, photos.size, photoBytes)

        } finally {
            databaseFile.delete()
            archiveFile?.delete()
        }
    }



    private fun requireAdultExportAllowed(context: Context) {
        val age = ProfilePreferences.read(context, "age")
        check(AgeEligibility.isEligible(age) && !AgeEligibility.isUnder18(age)) {
            "Data archive export is unavailable until an eligible adult profile is set."
        }
    }

    /**
     * Android 9 devices may ship SQLite versions without VACUUM INTO. Close Room,
     * checkpoint the WAL, copy the closed database file, validate the copy, then
     * reopen Room even if snapshot creation fails.
     */
    private fun createConsistentSnapshot(context: Context, snapshotFile: File) {
        DatabaseProvider.withDatabaseClosed(context) {
            val source = context.getDatabasePath("yo-coach.db")
            check(source.isFile) { "The local database file is unavailable." }
            val sqlite = SQLiteDatabase.openDatabase(source.path, null, SQLiteDatabase.OPEN_READWRITE)
            try {
                sqlite.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null).use { cursor ->
                    check(cursor.moveToFirst() && cursor.getInt(0) == 0) {
                        "The database is busy and cannot be safely backed up yet."
                    }
                }
                sqlite.rawQuery("PRAGMA integrity_check", null).use { cursor ->
                    check(cursor.moveToFirst() && cursor.getString(0) == "ok") {
                        "The local database failed its integrity check. No backup was created."
                    }
                }
            } finally {
                sqlite.close()
            }

            val walFile = File(source.path + "-wal")
            check(!walFile.exists() || walFile.length() == 0L) {
                "The database write-ahead log could not be fully checkpointed. No backup was created."
            }
            walFile.delete()
            File(source.path + "-shm").delete()
            source.copyTo(snapshotFile, overwrite = true)

            val snapshot = SQLiteDatabase.openDatabase(snapshotFile.path, null, SQLiteDatabase.OPEN_READONLY)
            try {
                snapshot.rawQuery("PRAGMA integrity_check", null).use { cursor ->
                    check(cursor.moveToFirst() && cursor.getString(0) == "ok") {
                        "The copied database snapshot failed its integrity check."
                    }
                }
            } finally {
                snapshot.close()
            }
        }
    }

    private fun profilePreferencesJson(context: Context): String {
        val values = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE).all
        val json = JSONObject()
        values.toSortedMap().filterKeys { it in PROFILE_KEYS || it.startsWith("routine_feedback_") }.forEach { (key, value) ->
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
        values.toSortedMap().filterKeys { it in COACH_SHARING_KEYS }.forEach { (key, value) ->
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
