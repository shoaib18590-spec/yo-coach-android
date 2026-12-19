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
import com.yocoach.android.domain.eligibility.AgeEligibility
import com.yocoach.android.data.settings.ProfilePreferences

/**
 * Creates a user-directed, local archive of the app's non-secret data.
 *
 * Credentials and AI provider secrets are deliberately excluded. Versioned restore validates
 * the database, photo hashes and private file paths before replacing local app data.
 */
object BackupExport {
    private const val DATABASE_ENTRY = "database/yo-coach.db"
    private const val PROFILE_ENTRY = "settings/profile.json"
    private const val COACH_SHARING_ENTRY = "settings/coach-sharing.json"
    private const val PHOTO_DIRECTORY = "food_photos"
    private const val PROGRESS_PHOTO_DIRECTORY = "progress_photos"
    private const val MAX_ARCHIVE_BYTES = 500L * 1024L * 1024L
    private const val MAX_PHOTO_COUNT = 5_000
    private const val MAX_SINGLE_PHOTO_BYTES = 25L * 1024L * 1024L
    private val PROFILE_KEYS = setOf(
        "height", "age", "sex", "units", "goal", "body_goal", "target_weight",
        "target_sessions_per_week", "planned_workout_dates", "target_calories_kcal", "target_protein_grams",
        "target_carbs_grams", "target_fat_grams", "work_situation", "shift",
        "next_shift", "shift_start", "shift_end", "availability", "workout_time",
        "nutrition_time", "recovery_time", "workout_notifications",
        "nutrition_notifications", "recovery_notifications", "training_location",
        "home_equipment", "health_screening", "nutrition_enabled", "onboarding_completed",
        "body_fat_percent", "muscle_mass_kg", "body_composition_measured_date",
        "recovery_readiness_prompt", "recovery_pain_caution", "recovery_suggestions"
    )
    private val COACH_SHARING_KEYS = setOf(
        "GOAL", "PROGRESS", "TRAINING", "NUTRITION", "HYDRATION",
        "RECOVERY", "WORK_SCHEDULE", "ROUTINES", "COACH_MESSAGES"
    )

    data class Result(
        val databaseBytes: Long,
        val photoCount: Int,
        val photoBytes: Long,
        val progressPhotoCount: Int,
        val progressPhotoBytes: Long
    )

    fun export(context: Context, destination: Uri): Result {
        val appContext = context.applicationContext
        requireAdultExportAllowed(appContext)
        val database = DatabaseProvider.get(appContext)
        // VACUUM INTO creates a transactionally consistent standalone snapshot without
        // copying a live database/WAL pair while the app remains open.
        val databaseFile = File.createTempFile("yo-coach-backup-", ".db", appContext.cacheDir)
        val archiveFile = File.createTempFile("yo-coach-backup-", ".zip", appContext.cacheDir)
        databaseFile.delete()
        try {
            val sqliteVersion = database.openHelper.writableDatabase
                .query("SELECT sqlite_version()")
                .use { cursor ->
                    check(cursor.moveToFirst()) { "The SQLite version could not be read." }
                    cursor.getString(0)
                }
            val versionParts = sqliteVersion.split(".").mapNotNull { it.toIntOrNull() }
            val supportsVacuumInto = versionParts.size >= 2 &&
                (versionParts[0] > 3 || (versionParts[0] == 3 && versionParts[1] >= 27))
            check(supportsVacuumInto) {
                "This device's SQLite version ($sqliteVersion) cannot create a safe live database snapshot. Export is unavailable on this Android version; your existing app data has not been changed."
            }
            try {
                database.openHelper.writableDatabase.execSQL(
                    "VACUUM INTO ?",
                    arrayOf(databaseFile.absolutePath)
                )
            } catch (failure: Exception) {
                throw IllegalStateException(
                    "A consistent backup snapshot could not be created. No backup archive was written.",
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
            val progressPhotoDirectory = File(appContext.filesDir, PROGRESS_PHOTO_DIRECTORY).canonicalFile
            val progressPhotos = progressPhotoDirectory.listFiles()
                ?.filter { file ->
                    file.isFile &&
                        file.extension.equals("jpg", ignoreCase = true) &&
                        file.canonicalFile.parentFile == progressPhotoDirectory
                }
                ?.sortedBy { it.name }
                .orEmpty()

            check(photos.size <= MAX_PHOTO_COUNT && progressPhotos.size <= MAX_PHOTO_COUNT) {
                "The backup contains more photos than the supported limit."
            }
            check((photos + progressPhotos).all { it.length() <= MAX_SINGLE_PHOTO_BYTES }) {
                "A photo is larger than the supported 25 MB limit. Remove or resize it before exporting."
            }

            val databaseBytes = databaseFile.length()
            val photoBytes = photos.sumOf { it.length() }
            val progressPhotoBytes = progressPhotos.sumOf { it.length() }
            check(databaseBytes + photoBytes + progressPhotoBytes <= MAX_ARCHIVE_BYTES) {
                "The backup is larger than the supported 500 MB limit."
            }

            val databaseHash = sha256(databaseFile)
            val photoHashes = photos.associate { it.name to sha256(it) }
            val progressPhotoHashes = progressPhotos.associate { it.name to sha256(it) }
            val profileJson = profilePreferencesJson(appContext)
            val coachSharingJson = coachSharingPreferencesJson(appContext)
            val manifest = JSONObject()
                .put("format", "yo-coach-backup")
                .put("version", 2)
                .put("createdAtUtc", java.time.Instant.now().toString())
                .put("databaseEntry", DATABASE_ENTRY)
                .put("databaseSha256", databaseHash)
                .put("databaseBytes", databaseBytes)
                .put("photoDirectory", PHOTO_DIRECTORY)
                .put("photoCount", photos.size)
                .put("photoBytes", photoBytes)
                .put("photoSha256", JSONObject(photoHashes))
                .put("progressPhotoDirectory", PROGRESS_PHOTO_DIRECTORY)
                .put("progressPhotoCount", progressPhotos.size)
                .put("progressPhotoBytes", progressPhotoBytes)
                .put("progressPhotoSha256", JSONObject(progressPhotoHashes))
                .put("profileSettingsEntry", PROFILE_ENTRY)
                .put("coachSharingSettingsEntry", COACH_SHARING_ENTRY)
                .put("restoreSupported", true)

            // Finish and close the complete ZIP in private cache before opening the
            // user-selected destination. Snapshot/encoding failures therefore cannot
            // leave a half-written file that looks like a completed backup.
            FileOutputStream(archiveFile).use { raw ->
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
                    progressPhotos.forEach { photo ->
                        zip.putNextEntry(ZipEntry("$PROGRESS_PHOTO_DIRECTORY/${photo.name}"))
                        BufferedInputStream(photo.inputStream()).use { it.copyTo(zip) }
                        zip.closeEntry()
                    }
                    zip.finish()
                }
            }
            check(archiveFile.isFile && archiveFile.length() > 0L) {
                "The backup archive could not be completed."
            }
            check(archiveFile.length() <= MAX_ARCHIVE_BYTES) {
                "The completed backup archive is larger than the supported 500 MB limit."
            }
            val output = appContext.contentResolver.openOutputStream(destination, "wt")
                ?: throw IllegalStateException("The selected backup destination couldn't be opened.")
            output.use { raw ->
                archiveFile.inputStream().buffered().use { input -> input.copyTo(raw) }
                raw.flush()
            }

            return Result(databaseBytes, photos.size, photoBytes, progressPhotos.size, progressPhotoBytes)

        } finally {
            databaseFile.delete()
            archiveFile.delete()
        }
    }

    private fun requireAdultExportAllowed(context: Context) {
        val age = ProfilePreferences.read(context, "age")
        check(AgeEligibility.isAdult(age) && ProfilePreferences.readFlag(context, "onboarding_completed")) {
            "Data archive export is unavailable until an eligible adult profile is set."
        }
    }

    private fun profilePreferencesJson(context: Context): String {
        val values = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE).all
        val json = JSONObject()
        values.toSortedMap().filterKeys { it in PROFILE_KEYS || it.startsWith("routine_feedback_") || it.startsWith("weekly_workout_status_") || it.startsWith("weekly_plan_") }.forEach { (key, value) ->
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
