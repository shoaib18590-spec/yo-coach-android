package com.yocoach.android.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import com.yocoach.android.domain.eligibility.AgeEligibility
import com.yocoach.android.data.settings.Under18PrivacyGuard
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.zip.ZipInputStream

/**
 * Validates a user-selected archive completely before replacing local app data.
 * Restore is intentionally destructive and is only called after an explicit UI confirmation.
 */
object BackupRestore {
    private const val DATABASE_ENTRY = "database/yo-coach.db"
    private const val PROFILE_ENTRY = "settings/profile.json"
    private const val SHARING_ENTRY = "settings/coach-sharing.json"
    private const val PHOTO_PREFIX = "food_photos/"
    private const val MAX_ARCHIVE_BYTES = BackupArchivePolicy.MAX_TOTAL_BYTES
    private const val DATABASE_VERSION = YO_COACH_DATABASE_VERSION
    private val profileKeys = setOf(
        "height", "age", "sex", "units", "goal", "body_goal", "target_weight",
        "target_sessions_per_week", "target_calories_kcal", "target_protein_grams",
        "target_carbs_grams", "target_fat_grams", "work_situation", "shift",
        "next_shift", "shift_start", "shift_end", "availability", "workout_time",
        "nutrition_time", "recovery_time", "preferred_training_location", "training_experience", "workout_days", "onboarding_completed", "workout_notifications",
        "nutrition_notifications", "recovery_notifications"
    )
    private val sharingKeys = setOf(
        "GOAL", "PROGRESS", "TRAINING", "NUTRITION", "HYDRATION",
        "RECOVERY", "WORK_SCHEDULE", "ROUTINES", "COACH_MESSAGES"
    )

    data class Result(val photoCount: Int, val databaseBytes: Long)

    fun restore(context: Context, source: Uri): Result {
        check(BackupRestorePolicy.ENABLED) {
            "Backup restore is disabled until rollback and device-migration verification is complete."
        }
        val app = context.applicationContext
        val stage = File.createTempFile("yo-coach-restore-", ".dir", app.noBackupFilesDir).apply {
            delete()
            check(mkdirs()) { "Couldn't create a private restore staging folder." }
        }
        val stagedDb = File(stage, "yo-coach.db")
        val stagedPhotos = File(stage, "food_photos")
        val extracted = mutableMapOf<String, File>()
        var totalBytes = 0L
        var entryCount = 0
        var preserveStageForRecovery = false
        try {
            app.contentResolver.openInputStream(source)?.use { raw ->
                ZipInputStream(raw.buffered()).use { zip ->
                    while (true) {
                        val entry = zip.nextEntry ?: break
                        entryCount += 1
                        require(entryCount <= BackupArchivePolicy.MAX_ENTRIES) { "The backup contains too many files." }
                        val name = entry.name
                        require(BackupArchivePolicy.isSafeEntryName(name, entry.isDirectory)) {
                            "The backup contains an unsafe file path."
                        }
                        val allowed = name == "manifest.json" || name == DATABASE_ENTRY ||
                            name == PROFILE_ENTRY || name == SHARING_ENTRY ||
                            (name.startsWith(PHOTO_PREFIX) &&
                                name.removePrefix(PHOTO_PREFIX).matches(Regex("[A-Za-z0-9._-]+\\.jpg", RegexOption.IGNORE_CASE)))
                        require(allowed && name !in extracted) {
                            "The backup contains an unexpected or duplicate file."
                        }
                        val output = when (name) {
                            "manifest.json" -> File(stage, "manifest.json")
                            DATABASE_ENTRY -> stagedDb
                            PROFILE_ENTRY -> File(stage, "profile.json")
                            SHARING_ENTRY -> File(stage, "sharing.json")
                            else -> File(stage, name.removePrefix(PHOTO_PREFIX).also {
                                check(stagedPhotos.exists() || stagedPhotos.mkdirs())
                            }).also { check(it.canonicalFile.parentFile == stagedPhotos.canonicalFile) }
                        }
                        val entryLimit = BackupArchivePolicy.maxBytesFor(name)
                        var entryBytes = 0L
                        FileOutputStream(output).use { sink ->
                            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                            while (true) {
                                val count = zip.read(buffer)
                                if (count < 0) break
                                entryBytes += count
                                totalBytes += count
                                require(entryBytes <= entryLimit) {
                                    "A file inside the backup exceeds its individual size limit."
                                }
                                require(totalBytes <= MAX_ARCHIVE_BYTES) {
                                    "The expanded backup exceeds the 500 MB safety limit."
                                }
                                sink.write(buffer, 0, count)
                            }
                        }
                        if (name.startsWith(PHOTO_PREFIX)) {
                            require(entryBytes > 0L) { "The backup contains an empty food photograph." }
                        }
                        extracted[name] = output
                        zip.closeEntry()
                    }
                }
            } ?: throw IllegalArgumentException("The selected backup file couldn't be opened.")

            val manifestFile = extracted["manifest.json"] ?: error("This isn't a Yo! Coach backup.")
            require(extracted.keys.containsAll(setOf(DATABASE_ENTRY, PROFILE_ENTRY, SHARING_ENTRY))) {
                "The backup is missing required data."
            }
            val manifest = JSONObject(manifestFile.readText(Charsets.UTF_8))
            require(manifest.optString("format") == "yo-coach-backup" &&
                manifest.optInt("version") == 1 &&
                manifest.optString("databaseEntry") == DATABASE_ENTRY &&
                manifest.optString("profileSettingsEntry") == PROFILE_ENTRY &&
                manifest.optString("coachSharingSettingsEntry") == SHARING_ENTRY) {
                "This backup format isn't supported."
            }
            require(manifest.optBoolean("restoreSupported", false)) {
                "This backup was created by an export format that does not support restore. Create a new backup with the current app version."
            }
            val db = extracted.getValue(DATABASE_ENTRY)
            require(db.length() > 0L && db.length() == manifest.optLong("databaseBytes") &&
                sha256(db) == manifest.optString("databaseSha256")) {
                "The database backup failed its size or integrity check."
            }
            val photoHashes = manifest.optJSONObject("photoSha256") ?: JSONObject()
            val declaredNames = photoHashes.keys().asSequence().toSet()
            val archiveNames = extracted.keys.filter { it.startsWith(PHOTO_PREFIX) }
                .map { it.removePrefix(PHOTO_PREFIX) }.toSet()
            require(declaredNames.size <= BackupArchivePolicy.MAX_PHOTOS &&
                declaredNames == archiveNames &&
                declaredNames.size == manifest.optInt("photoCount")) {
                "The food-photo list doesn't match the backup manifest."
            }
            var photoBytes = 0L
            declaredNames.forEach { name ->
                val photo = extracted.getValue(PHOTO_PREFIX + name)
                require(photo.isFile && sha256(photo) == photoHashes.getString(name)) {
                    "A food photograph failed its integrity check."
                }
                photoBytes += photo.length()
            }
            require(photoBytes == manifest.optLong("photoBytes")) { "The food-photo size doesn't match the backup manifest." }

            val profile = JSONObject(extracted.getValue(PROFILE_ENTRY).readText(Charsets.UTF_8))
            val sharing = JSONObject(extracted.getValue(SHARING_ENTRY).readText(Charsets.UTF_8))
            validatePreferences(profile, profileKeys, allowRoutineFeedback = true, booleanOnly = false)
            validatePreferences(sharing, sharingKeys, allowRoutineFeedback = false, booleanOnly = true)
            val restoredAge = if (profile.has("age")) profile.optString("age") else null
            require(restoredAge.isNullOrBlank() || AgeEligibility.isEligible(restoredAge)) {
                "The backup contains an invalid age setting. Your existing data has not been changed."
            }
            val under18 = AgeEligibility.isUnder18(restoredAge)
            if (under18) {
                listOf("body_goal", "target_weight", "target_calories_kcal", "target_protein_grams",
                    "target_carbs_grams", "target_fat_grams").forEach { profile.put(it, "") }
                sharing.keys().asSequence().toList().forEach { sharing.remove(it) }
            }

            validateDatabase(db, File(app.filesDir, "food_photos").canonicalFile, declaredNames)

            // Keep rollback copies until the new database, photos and preferences are all installed.
            val database = app.getDatabasePath("yo-coach.db")
            val photoDirectory = File(app.filesDir, "food_photos")
            val dbBackup = File(stage, "previous.db")
            val photosBackup = File(stage, "previous-photos")
            val hadDb = database.exists()
            val hadPhotos = photoDirectory.exists()
            val oldProfile = app.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE).all
            val oldSharing = app.getSharedPreferences("yo_coach_ai_sharing", Context.MODE_PRIVATE).all
            var dbInstalled = false
            var photosInstalled = false
            DatabaseProvider.withDatabaseClosed(app, reopenOnFailure = false) {
                try {
                if (hadDb) checkpointExistingDatabase(database)
                deleteFileIfPresent(File(database.path + "-wal"))
                deleteFileIfPresent(File(database.path + "-shm"))
                if (hadDb) check(database.renameTo(dbBackup)) { "Couldn't safely stage the existing database." }
                if (hadPhotos) check(photoDirectory.renameTo(photosBackup)) { "Couldn't safely stage existing food photos." }
                check(database.parentFile?.exists() == true || database.parentFile?.mkdirs() == true)
                dbInstalled = true
                check(stagedDb.copyTo(database, overwrite = true).length() == stagedDb.length()) {
                    "Couldn't install the restored database."
                }
                if (stagedPhotos.exists()) {
                    check(stagedPhotos.renameTo(photoDirectory)) { "Couldn't install restored food photographs." }
                } else {
                    check(photoDirectory.mkdirs()) { "Couldn't create the restored food-photo folder." }
                }
                photosInstalled = true
                writePreferences(app, "yo_coach_profile", profile)
                writePreferences(app, "yo_coach_ai_sharing", sharing)
                // Open through Room once to ensure the installed database is accepted by the app.
                DatabaseProvider.get(app).openHelper.writableDatabase
                if (under18) Under18PrivacyGuard.enforce(app)
                dbBackup.delete()
                photosBackup.deleteRecursively()
            } catch (failure: Exception) {
                DatabaseProvider.closeForRestore()
                var rollbackFailure: Throwable? = null
                fun attemptRollback(action: () -> Unit) {
                    try {
                        action()
                    } catch (rollbackError: Throwable) {
                        if (rollbackFailure == null) rollbackFailure = rollbackError
                        else rollbackFailure?.addSuppressed(rollbackError)
                    }
                }

                if (dbInstalled && database.exists()) attemptRollback {
                    check(database.delete()) { "Could not remove the incomplete restored database." }
                }
                // Do not pair SQLite sidecars from the failed replacement with the old database.
                attemptRollback { deleteFileIfPresent(File(database.path + "-wal")) }
                attemptRollback { deleteFileIfPresent(File(database.path + "-shm")) }
                if (photosBackup.exists()) attemptRollback {
                    if (photoDirectory.exists()) {
                        check(photoDirectory.deleteRecursively()) { "Could not remove the incomplete restored photo folder." }
                    }
                    check(photosBackup.renameTo(photoDirectory)) { "Could not put the previous food photos back." }
                } else if (!hadPhotos && photoDirectory.exists()) attemptRollback {
                    check(photoDirectory.deleteRecursively()) { "Could not remove the incomplete restored photo folder." }
                }
                if (hadDb && dbBackup.exists()) attemptRollback {
                    check(dbBackup.renameTo(database)) { "Could not put the previous database back." }
                }
                attemptRollback { writePreferences(app, "yo_coach_profile", oldProfile) }
                attemptRollback { writePreferences(app, "yo_coach_ai_sharing", oldSharing) }

                if (rollbackFailure != null) {
                    preserveStageForRecovery = true
                    failure.addSuppressed(rollbackFailure!!)
                    throw IllegalStateException(
                        "Restore failed and automatic rollback was incomplete. Recovery copies have been preserved in the app's private recovery area. Do not clear app data; contact support before trying again.",
                        failure
                    )
                }
                throw IllegalStateException(
                    "Restore failed. The previous local data was restored. Reopen the app and check your records.",
                    failure
                )
            }
            }
            return Result(declaredNames.size, db.length())
        } finally {
            if (!preserveStageForRecovery) stage.deleteRecursively()
        }
    }

    private fun deleteFileIfPresent(file: File) {
        check(!file.exists() || file.delete()) {
            "Could not safely remove a SQLite database sidecar file."
        }
    }

    private fun checkpointExistingDatabase(file: File) {
        val sqlite = SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE)
        try {
            sqlite.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null).use { cursor ->
                require(cursor.moveToFirst() && cursor.getInt(0) == 0) {
                    "The current database is busy. Close other app screens and try restoring again."
                }
            }
            sqlite.rawQuery("PRAGMA integrity_check", null).use { cursor ->
                require(cursor.moveToFirst() && cursor.getString(0) == "ok") {
                    "The current database failed its integrity check. Restore was stopped before replacing it."
                }
            }
        } finally {
            sqlite.close()
        }
        val walFile = File(file.path + "-wal")
        require(!walFile.exists() || walFile.length() == 0L) {
            "The current database write-ahead log could not be safely checkpointed."
        }
    }

    private fun validateDatabase(file: File, photos: File, declaredPhotos: Set<String>) {
        val sqlite = SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE)
        try {
            require(sqlite.version == DATABASE_VERSION) {
                "This backup uses database version ${sqlite.version}; this app supports version $DATABASE_VERSION."
            }
            sqlite.rawQuery("PRAGMA integrity_check", null).use { cursor ->
                require(cursor.moveToFirst() && cursor.getString(0) == "ok") {
                    "The backup database failed its integrity check."
                }
            }
            sqlite.beginTransaction()
            try {
                val updates = ContentValues()
                val photoRows = mutableListOf<Pair<String, String>>()
                sqlite.rawQuery("SELECT id, photoPath FROM food_logs WHERE photoPath IS NOT NULL", null).use { cursor ->
                    while (cursor.moveToNext()) photoRows += cursor.getString(0) to cursor.getString(1)
                }
                photoRows.forEach { (id, oldPath) ->
                    val name = File(oldPath).name
                    val replacement = if (name in declaredPhotos) File(photos, name).absolutePath else null
                    updates.clear()
                    updates.put("photoPath", replacement)
                    sqlite.update("food_logs", updates, "id = ?", arrayOf(id))
                }
                sqlite.setTransactionSuccessful()
            } finally {
                sqlite.endTransaction()
            }
            sqlite.rawQuery("PRAGMA integrity_check", null).use { cursor ->
                require(cursor.moveToFirst() && cursor.getString(0) == "ok") {
                    "The restored database failed validation after photo path repair."
                }
            }
        } finally {
            sqlite.close()
        }
    }

    private fun validatePreferences(
        json: JSONObject,
        allowed: Set<String>,
        allowRoutineFeedback: Boolean,
        booleanOnly: Boolean
    ) {
        val booleanProfileKeys = setOf(
            "workout_notifications", "nutrition_notifications", "recovery_notifications"
        )
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val routineFeedbackKey = allowRoutineFeedback &&
                key.startsWith("routine_feedback_") && key.length <= 100
            require(key in allowed || routineFeedbackKey) {
                "The backup contains an unsupported preference."
            }
            val value = json.get(key)
            val expectsBoolean = booleanOnly || key in booleanProfileKeys
            require(
                if (expectsBoolean) value is Boolean
                else value is String || (routineFeedbackKey && value is Boolean)
            ) { "The backup contains an invalid preference value for $key." }
            if (value is String) require(value.length <= 1000) { "A profile value is too long." }
        }
    }

    private fun writePreferences(context: Context, name: String, values: Map<String, *>) {
        val editor = context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear()
        values.forEach { (key, value) ->
            when (value) {
                is String -> editor.putString(key, value)
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                is Double -> editor.putFloat(key, value.toFloat())
            }
        }
        check(editor.commit()) { "Couldn't save restored preferences." }
    }

    private fun writePreferences(context: Context, name: String, json: JSONObject) {
        val values = mutableMapOf<String, Any>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val value = json.get(key)
            values[key] = when (value) {
                is Boolean -> value
                is Int -> value
                is Long -> value
                is Number -> value.toFloat()
                else -> value.toString()
            }
        }
        writePreferences(context, name, values)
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
