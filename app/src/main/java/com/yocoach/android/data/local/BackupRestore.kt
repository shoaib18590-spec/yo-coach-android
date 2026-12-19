package com.yocoach.android.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import androidx.room.Room
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.UUID
import java.util.zip.ZipFile
import com.yocoach.android.data.notifications.CoachReminderScheduler
import com.yocoach.android.domain.eligibility.AgeEligibility

/**
 * Restores a versioned Yo! Coach archive only after validating every entry, hash and
 * Room migration on a staging database. Existing data is retained for rollback until
 * the restored database has opened successfully.
 */
object BackupRestore {
    private const val DATABASE_NAME = "yo-coach.db"
    private const val DATABASE_ENTRY = "database/yo-coach.db"
    private const val PROFILE_ENTRY = "settings/profile.json"
    private const val COACH_SHARING_ENTRY = "settings/coach-sharing.json"
    private const val FOOD_DIRECTORY = "food_photos"
    private const val PROGRESS_DIRECTORY = "progress_photos"
    private const val MAX_ARCHIVE_BYTES = 500L * 1024L * 1024L
    private const val MAX_SETTINGS_BYTES = 1024L * 1024L
    private const val MAX_MANIFEST_BYTES = 1024L * 1024L
    private const val MAX_PHOTO_COUNT = 5_000
    internal const val MAX_ARCHIVE_ENTRIES = 10_004
    private const val MAX_SINGLE_PHOTO_BYTES = 25L * 1024L * 1024L

    private val profileKeys = setOf(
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
    private val coachSharingKeys = setOf(
        "GOAL", "PROGRESS", "TRAINING", "NUTRITION", "HYDRATION",
        "RECOVERY", "WORK_SCHEDULE", "ROUTINES", "COACH_MESSAGES"
    )

    data class Result(
        val databaseBytes: Long,
        val foodPhotoCount: Int,
        val progressPhotoCount: Int
    )

    /** Restore remains deliberately unavailable until separate release approval and recovery verification. */
    internal fun isRestoreEnabled(): Boolean = false

    internal const val RESTORE_DISABLED_MESSAGE =
        "Data archive restore is temporarily disabled for all profiles."

    fun restore(context: Context, source: Uri): Result {
        check(isRestoreEnabled()) { RESTORE_DISABLED_MESSAGE }
        val appContext = context.applicationContext
        val stageRoot = File(appContext.cacheDir, "yo-coach-restore-${UUID.randomUUID()}")
        check(stageRoot.mkdirs()) { "Couldn't create a private restore staging directory." }
        val archiveFile = File(stageRoot, "backup.zip")
        val sourceDatabase = File(stageRoot, "source.db")
        val foodStage = File(stageRoot, FOOD_DIRECTORY)
        val progressStage = File(stageRoot, PROGRESS_DIRECTORY)
        var validationName: String? = null

        try {
            val input = appContext.contentResolver.openInputStream(source)
                ?: throw IllegalArgumentException("The selected backup file couldn't be opened.")
            input.use { stream ->
                FileOutputStream(archiveFile).use { output ->
                    val copied = copyLimited(stream, output, MAX_ARCHIVE_BYTES)
                    check(copied > 0L) { "The selected backup file is empty." }
                    output.fd.sync()
                }
            }
            check(archiveFile.length() <= MAX_ARCHIVE_BYTES) {
                "The backup is larger than the supported 500 MB limit."
            }

            val validated = ZipFile(archiveFile).use { zip ->
                val archiveEntries = zip.entries()
                val allEntries = ArrayList<java.util.zip.ZipEntry>()
                while (archiveEntries.hasMoreElements()) {
                    require(isWithinArchiveEntryLimit(allEntries.size + 1)) {
                        "The backup contains too many entries."
                    }
                    allEntries.add(archiveEntries.nextElement())
                }
                val names = allEntries.map { it.name }
                require(names.size == names.toSet().size) { "The backup contains duplicate ZIP entries." }
                require(allEntries.none { it.isDirectory }) { "The backup contains an unexpected directory entry." }

                val manifestEntry = zip.getEntry("manifest.json")
                    ?: throw IllegalArgumentException("This file isn't a Yo! Coach backup.")
                val manifest = JSONObject(readText(zip, manifestEntry, MAX_MANIFEST_BYTES))
                require(manifest.optString("format") == "yo-coach-backup") {
                    "This file isn't a recognised Yo! Coach backup."
                }
                require(manifest.optInt("version") == 2 && manifest.optBoolean("restoreSupported")) {
                    "This backup was created by an older export-only version. Create a new backup from the updated app before restoring."
                }
                require(manifest.getString("databaseEntry") == DATABASE_ENTRY)
                require(manifest.getString("profileSettingsEntry") == PROFILE_ENTRY)
                require(manifest.getString("coachSharingSettingsEntry") == COACH_SHARING_ENTRY)
                require(manifest.getString("photoDirectory") == FOOD_DIRECTORY)
                require(manifest.getString("progressPhotoDirectory") == PROGRESS_DIRECTORY)

                val foodHashes = parsePhotoHashes(manifest.getJSONObject("photoSha256"))
                val progressHashes = parsePhotoHashes(manifest.getJSONObject("progressPhotoSha256"))
                require(foodHashes.size == manifest.getInt("photoCount") && foodHashes.size <= MAX_PHOTO_COUNT)
                require(progressHashes.size == manifest.getInt("progressPhotoCount") && progressHashes.size <= MAX_PHOTO_COUNT)

                val expectedNames = buildSet {
                    add("manifest.json")
                    add(DATABASE_ENTRY)
                    add(PROFILE_ENTRY)
                    add(COACH_SHARING_ENTRY)
                    foodHashes.keys.forEach { add("$FOOD_DIRECTORY/$it") }
                    progressHashes.keys.forEach { add("$PROGRESS_DIRECTORY/$it") }
                }
                require(names.toSet() == expectedNames) {
                    "The backup contains missing or unexpected files."
                }

                val databaseEntry = zip.getEntry(DATABASE_ENTRY)
                    ?: throw IllegalArgumentException("The backup database is missing.")
                val expectedDatabaseBytes = manifest.getLong("databaseBytes")
                val expectedFoodBytes = manifest.getLong("photoBytes")
                val expectedProgressBytes = manifest.getLong("progressPhotoBytes")
                require(expectedDatabaseBytes in 1..MAX_ARCHIVE_BYTES)
                require(expectedFoodBytes in 0..MAX_ARCHIVE_BYTES)
                require(expectedProgressBytes in 0..MAX_ARCHIVE_BYTES)
                require(expectedDatabaseBytes + expectedFoodBytes + expectedProgressBytes <= MAX_ARCHIVE_BYTES) {
                    "The uncompressed backup exceeds the supported 500 MB limit."
                }
                copyEntryToFile(zip, databaseEntry, sourceDatabase, expectedDatabaseBytes)
                require(sha256(sourceDatabase) == manifest.getString("databaseSha256")) {
                    "The database checksum doesn't match. The backup may be damaged."
                }

                verifyAndExtractPhotos(
                    zip, FOOD_DIRECTORY, foodHashes, expectedFoodBytes, foodStage
                )
                verifyAndExtractPhotos(
                    zip, PROGRESS_DIRECTORY, progressHashes,
                    expectedProgressBytes, progressStage
                )

                val profileJson = JSONObject(readText(
                    zip,
                    zip.getEntry(PROFILE_ENTRY) ?: throw IllegalArgumentException("Profile settings are missing."),
                    MAX_SETTINGS_BYTES
                ))
                val backupAge = profileJson.optString("age")
                require(
                    isEligibleBackupProfile(backupAge, profileJson.optBoolean("onboarding_completed"))
                ) {
                    "This backup doesn't contain a completed eligible profile aged 14 or over and can't be restored into Yo! Coach."
                }
                val coachSharingJson = JSONObject(readText(
                    zip,
                    zip.getEntry(COACH_SHARING_ENTRY) ?: throw IllegalArgumentException("Coach privacy settings are missing."),
                    MAX_SETTINGS_BYTES
                ))
                ValidatedArchive(
                    databaseBytes = expectedDatabaseBytes,
                    foodPhotoNames = foodHashes.keys,
                    progressPhotoNames = progressHashes.keys,
                    profileSettings = profileJson,
                    coachSharingSettings = coachSharingJson
                )
            }

            validationName = "yo-coach-restore-validation-${UUID.randomUUID()}.db"
            val validatedDatabase = migrateAndValidateDatabase(
                appContext,
                sourceDatabase,
                validationName,
                validated.foodPhotoNames,
                validated.progressPhotoNames
            )

            installValidatedArchive(
                appContext,
                validatedDatabase,
                foodStage,
                progressStage,
                validated.profileSettings,
                validated.coachSharingSettings
            )

            return Result(
                databaseBytes = validated.databaseBytes,
                foodPhotoCount = validated.foodPhotoNames.size,
                progressPhotoCount = validated.progressPhotoNames.size
            )
        } finally {
            validationName?.let { appContext.deleteDatabase(it) }
            stageRoot.deleteRecursively()
        }
    }

    private data class ValidatedArchive(
        val databaseBytes: Long,
        val foodPhotoNames: Set<String>,
        val progressPhotoNames: Set<String>,
        val profileSettings: JSONObject,
        val coachSharingSettings: JSONObject
    )

    internal fun isEligibleBackupProfile(age: String?, onboardingCompleted: Boolean): Boolean =
        AgeEligibility.isAdult(age) && onboardingCompleted

    internal fun isSafePhotoName(name: String): Boolean =
        name.matches(Regex("[0-9a-fA-F-]{36}\\.jpg"))

    internal fun isWithinArchiveEntryLimit(count: Int): Boolean =
        count in 0..MAX_ARCHIVE_ENTRIES

    private fun parsePhotoHashes(json: JSONObject): Map<String, String> {
        val result = linkedMapOf<String, String>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val name = keys.next()
            require(isSafePhotoName(name)) { "The backup contains an unsafe photo filename." }
            val hash = json.getString(name)
            require(hash.matches(Regex("[0-9a-f]{64}"))) { "The backup contains an invalid photo checksum." }
            result[name] = hash
        }
        return result
    }

    private fun verifyAndExtractPhotos(
        zip: ZipFile,
        directory: String,
        expectedHashes: Map<String, String>,
        expectedBytes: Long,
        destination: File
    ) {
        require(expectedBytes in 0..MAX_ARCHIVE_BYTES)
        check(destination.mkdirs() || destination.isDirectory)
        var totalBytes = 0L
        expectedHashes.forEach { (name, expectedHash) ->
            val entry = zip.getEntry("$directory/$name")
                ?: throw IllegalArgumentException("A photo listed in the backup is missing.")
            val output = File(destination, name)
            val copied = copyEntryToFile(zip, entry, output, minOf(MAX_SINGLE_PHOTO_BYTES, MAX_ARCHIVE_BYTES - totalBytes))
            totalBytes += copied
            require(sha256(output) == expectedHash) {
                "A photo checksum doesn't match. The backup may be damaged."
            }
        }
        require(totalBytes == expectedBytes) { "The backup photo totals don't match its manifest." }
    }

    private fun migrateAndValidateDatabase(
        context: Context,
        source: File,
        validationName: String,
        foodPhotoNames: Set<String>,
        progressPhotoNames: Set<String>
    ): File {
        val validationFile = context.getDatabasePath(validationName)
        validationFile.parentFile?.let { check(it.exists() || it.mkdirs()) }
        source.copyTo(validationFile, overwrite = true)

        val room = Room.databaseBuilder(context, YoCoachDatabase::class.java, validationName)
            .addMigrations(*YO_COACH_MIGRATIONS)
            .build()
        try {
            val database = room.openHelper.writableDatabase
            assertDatabaseHealthy(database)
        } finally {
            room.close()
        }

        val sqlite = SQLiteDatabase.openDatabase(
            validationFile.absolutePath,
            null,
            SQLiteDatabase.OPEN_READWRITE
        )
        try {
            sqlite.beginTransaction()
            remapPhotoPaths(
                sqlite, "food_logs", "id", "photoPath", context, FOOD_DIRECTORY,
                foodPhotoNames
            )
            remapPhotoPaths(
                sqlite, "progress_photos", "id", "photoPath", context, PROGRESS_DIRECTORY,
                progressPhotoNames
            )
            sqlite.setTransactionSuccessful()
        } finally {
            sqlite.endTransaction()
            sqlite.close()
        }

        val verified = SQLiteDatabase.openDatabase(
            validationFile.absolutePath,
            null,
            SQLiteDatabase.OPEN_READONLY
        )
        try {
            verified.rawQuery("PRAGMA integrity_check", null).use { cursor ->
                require(cursor.moveToFirst() && cursor.getString(0) == "ok") {
                    "The restored database failed its integrity check."
                }
            }
            verified.rawQuery("PRAGMA foreign_key_check", null).use { cursor ->
                require(!cursor.moveToFirst()) { "The restored database contains broken references." }
            }
        } finally {
            verified.close()
        }
        return validationFile
    }

    private fun remapPhotoPaths(
        database: SQLiteDatabase,
        table: String,
        idColumn: String,
        pathColumn: String,
        context: Context,
        directory: String,
        archivedNames: Set<String>
    ) {
        val records = mutableListOf<Pair<String, String>>()
        database.rawQuery(
            "SELECT $idColumn, $pathColumn FROM $table WHERE $pathColumn IS NOT NULL",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                records += cursor.getString(0) to cursor.getString(1)
            }
        }
        records.forEach { (id, oldPath) ->
            val filename = File(oldPath).name
            require(isSafePhotoName(filename) && filename in archivedNames) {
                "A photo referenced by the database is missing from the backup."
            }
            // The filename is validated above; the destination is rebuilt from the app-private directory.
            val newPath = File(File(context.filesDir, directory), filename).absolutePath
            database.execSQL(
                "UPDATE $table SET $pathColumn = ? WHERE $idColumn = ?",
                arrayOf(newPath, id)
            )
        }
    }

    private fun assertDatabaseHealthy(database: androidx.sqlite.db.SupportSQLiteDatabase) {
        database.query("PRAGMA integrity_check").use { cursor ->
            check(cursor.moveToFirst() && cursor.getString(0) == "ok") {
                "The backup database failed its integrity check."
            }
        }
        database.query("PRAGMA foreign_key_check").use { cursor ->
            check(!cursor.moveToFirst()) { "The backup database contains broken references." }
        }
    }

    private fun installValidatedArchive(
        context: Context,
        validatedDatabase: File,
        foodStage: File,
        progressStage: File,
        profileSettings: JSONObject,
        coachSharingSettings: JSONObject
    ) {
        val databaseFile = context.getDatabasePath(DATABASE_NAME)
        val foodDirectory = File(context.filesDir, FOOD_DIRECTORY)
        val progressDirectory = File(context.filesDir, PROGRESS_DIRECTORY)
        val rollbackRoot = File(context.cacheDir, "yo-coach-rollback-${UUID.randomUUID()}")
        check(rollbackRoot.mkdirs())
        val databaseBackup = File(rollbackRoot, DATABASE_NAME)
        val foodBackup = File(rollbackRoot, FOOD_DIRECTORY)
        val progressBackup = File(rollbackRoot, PROGRESS_DIRECTORY)
        val hadDatabase = databaseFile.isFile
        val hadFoodDirectory = foodDirectory.isDirectory
        val hadProgressDirectory = progressDirectory.isDirectory
        val profilePreferences = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
        val coachPreferences = context.getSharedPreferences("yo_coach_ai_sharing", Context.MODE_PRIVATE)
        val originalProfile = profilePreferences.all.toMap()
        val originalCoach = coachPreferences.all.toMap()
        var rollbackFailed = false

        DatabaseProvider.closeForRestore()
        try {
            if (hadDatabase) databaseFile.copyTo(databaseBackup, overwrite = true)
            if (hadFoodDirectory) foodDirectory.copyRecursively(foodBackup, overwrite = true)
            if (hadProgressDirectory) progressDirectory.copyRecursively(progressBackup, overwrite = true)
            File(databaseFile.absolutePath + "-wal").delete()
            File(databaseFile.absolutePath + "-shm").delete()
            File(databaseFile.absolutePath + "-journal").delete()

            replaceDirectory(foodStage, foodDirectory)
            replaceDirectory(progressStage, progressDirectory)

            val installTemp = File(databaseFile.parentFile, "$DATABASE_NAME.restore.tmp")
            installTemp.delete()
            validatedDatabase.copyTo(installTemp, overwrite = true)
            if (databaseFile.exists()) check(databaseFile.delete()) { "Couldn't replace the current database file." }
            check(installTemp.renameTo(databaseFile)) { "Couldn't install the restored database file." }

            DatabaseProvider.get(context).openHelper.writableDatabase
            replacePreferences(profilePreferences, profileSettings, profileKeys)
            replacePreferences(coachPreferences, coachSharingSettings, coachSharingKeys)
            runCatching { CoachReminderScheduler.scheduleAll(context) }
            DatabaseProvider.closeForRestore()
        } catch (failure: Exception) {
            runCatching {
                DatabaseProvider.closeForRestore()
                databaseFile.delete()
                File(databaseFile.absolutePath + "-wal").delete()
                File(databaseFile.absolutePath + "-shm").delete()
                File(databaseFile.absolutePath + "-journal").delete()
                if (hadDatabase && databaseBackup.isFile) databaseBackup.copyTo(databaseFile, overwrite = true)
                restoreDirectory(foodBackup, foodDirectory, hadFoodDirectory)
                restoreDirectory(progressBackup, progressDirectory, hadProgressDirectory)
                restorePreferencesSnapshot(profilePreferences, originalProfile)
                restorePreferencesSnapshot(coachPreferences, originalCoach)
                DatabaseProvider.get(context).openHelper.writableDatabase
            }.onFailure { rollbackFailure ->
                rollbackFailed = true
                failure.addSuppressed(rollbackFailure)
            }
            throw IllegalStateException(
                "Restore couldn't be completed. Yo! Coach attempted to return the previous data to this device.",
                failure
            )
        } finally {
            if (!rollbackFailed) rollbackRoot.deleteRecursively()
        }
    }

    private fun replaceDirectory(source: File, destination: File) {
        if (destination.exists()) check(destination.deleteRecursively()) {
            "Couldn't replace the existing photo directory."
        }
        check(destination.mkdirs() || destination.isDirectory)
        if (source.isDirectory) source.copyRecursively(destination, overwrite = true)
    }

    private fun restoreDirectory(backup: File, destination: File, existedBefore: Boolean) {
        if (destination.exists()) destination.deleteRecursively()
        if (existedBefore && backup.isDirectory) backup.copyRecursively(destination, overwrite = true)
    }

    private fun replacePreferences(
        preferences: android.content.SharedPreferences,
        json: JSONObject,
        allowedKeys: Set<String>
    ) {
        val editor = preferences.edit().clear()
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            if (key !in allowedKeys && !key.startsWith("routine_feedback_") && !key.startsWith("weekly_workout_status_") && !key.startsWith("weekly_plan_")) continue
            when (val value = json.get(key)) {
                is String -> editor.putString(key, value)
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putString(key, value.toString())
                is Long -> editor.putString(key, value.toString())
                is Double -> editor.putString(key, value.toString())
            }
        }
        check(editor.commit()) { "Couldn't restore the saved profile settings." }
    }

    private fun restorePreferencesSnapshot(
        preferences: android.content.SharedPreferences,
        values: Map<String, *>
    ) {
        val editor = preferences.edit().clear()
        values.forEach { (key, value) ->
            when (value) {
                is String -> editor.putString(key, value)
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
            }
        }
        check(editor.commit()) { "Couldn't restore the previous settings during rollback." }
    }

    private fun readText(zip: ZipFile, entry: java.util.zip.ZipEntry, limit: Long): String =
        zip.getInputStream(entry).use { String(readLimited(it, limit), Charsets.UTF_8) }

    private fun copyEntryToFile(
        zip: ZipFile,
        entry: java.util.zip.ZipEntry,
        destination: File,
        limit: Long
    ): Long {
        require(!entry.isDirectory)
        if (entry.size >= 0L) require(entry.size <= limit) { "A backup entry is larger than supported." }
        destination.parentFile?.let { check(it.exists() || it.mkdirs()) }
        val copied = zip.getInputStream(entry).use { input ->
            FileOutputStream(destination).use { output ->
                val count = copyLimited(input, output, limit)
                output.flush()
                output.fd.sync()
                count
            }
        }
        if (entry.size >= 0L) require(copied == entry.size) { "A backup entry is truncated." }
        return copied
    }

    private fun readLimited(input: java.io.InputStream, limit: Long): ByteArray {
        val output = ByteArrayOutputStream()
        copyLimited(input, output, limit)
        return output.toByteArray()
    }

    private fun copyLimited(
        input: java.io.InputStream,
        output: java.io.OutputStream,
        limit: Long
    ): Long {
        val buffer = ByteArray(64 * 1024)
        var total = 0L
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            require(total <= limit) { "The backup exceeds the supported size limit." }
            output.write(buffer, 0, count)
        }
        return total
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
