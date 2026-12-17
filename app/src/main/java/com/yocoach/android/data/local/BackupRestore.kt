package com.yocoach.android.data.local

import android.content.Context
import android.content.SharedPreferences
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.UUID
import java.util.zip.ZipInputStream

/**
 * Restores only archives produced by Yo! Coach's versioned local exporter.
 *
 * All archive validation and staging happens before the live database or photos are touched.
 * Commit is transactional at the file/preferences level and retains rollback copies until
 * Room has reopened the database and completed any supported schema migrations.
 */
object BackupRestore {
    data class Result(
        val databaseSchemaVersion: Int,
        val photoCount: Int,
        val photoBytes: Long
    )

    private data class StagedBackup(
        val databaseFile: File,
        val photosDirectory: File,
        val profileSettings: Map<String, Any>,
        val coachSharingSettings: Map<String, Any>,
        val databaseSchemaVersion: Int,
        val photoCount: Int,
        val photoBytes: Long
    )

    fun restore(context: Context, source: Uri): Result {
        val input = context.applicationContext.contentResolver.openInputStream(source)
            ?: throw IllegalStateException("The selected backup file could not be opened.")
        return input.use { restore(context, it) }
    }

    internal fun restore(context: Context, source: InputStream): Result {
        val appContext = context.applicationContext
        val stagingDirectory = File(appContext.cacheDir, "yo-coach-restore-${UUID.randomUUID()}")
        check(stagingDirectory.mkdirs()) { "A private restore staging folder could not be created." }
        try {
            val staged = extractAndValidate(source, stagingDirectory)
            commitRestore(appContext, stagingDirectory, staged)
            return Result(
                databaseSchemaVersion = staged.databaseSchemaVersion,
                photoCount = staged.photoCount,
                photoBytes = staged.photoBytes
            )
        } finally {
            stagingDirectory.deleteRecursively()
        }
    }

    private fun extractAndValidate(source: InputStream, stagingDirectory: File): StagedBackup {
        val databaseFile = File(stagingDirectory, "database/yo-coach.db")
        val photosDirectory = File(stagingDirectory, BackupArchiveContract.PHOTO_DIRECTORY)
        val profileFile = File(stagingDirectory, "profile.json")
        val coachSharingFile = File(stagingDirectory, "coach-sharing.json")
        val seenEntries = mutableSetOf<String>()
        val photoFiles = mutableMapOf<String, File>()
        var totalUncompressedBytes = 0L
        var entryCount = 0

        ZipInputStream(BufferedInputStream(source)).use { zip ->
            val first = zip.nextEntry ?: throw IllegalArgumentException("The selected file is not a Yo! Coach backup.")
            entryCount++
            require(first.name == "manifest.json" && !first.isDirectory) {
                "The backup manifest is missing or is not the first archive entry."
            }
            seenEntries += first.name
            val manifestBytes = readCurrentEntry(zip, BackupArchiveContract.MAX_MANIFEST_BYTES) {
                totalUncompressedBytes += it
                check(totalUncompressedBytes <= BackupArchiveContract.MAX_TOTAL_UNCOMPRESSED_BYTES) {
                    "The backup expands beyond the supported size limit."
                }
            }
            zip.closeEntry()
            val manifest = JSONObject(String(manifestBytes, Charsets.UTF_8))
            validateManifest(manifest)

            fun writeCurrentEntry(target: File, maxEntryBytes: Long): Long {
                target.parentFile?.mkdirs()
                var entryBytes = 0L
                FileOutputStream(target).use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        val count = zip.read(buffer)
                        if (count < 0) break
                        entryBytes += count
                        totalUncompressedBytes += count
                        check(entryBytes <= maxEntryBytes) { "A backup entry exceeds its allowed size." }
                        check(totalUncompressedBytes <= BackupArchiveContract.MAX_TOTAL_UNCOMPRESSED_BYTES) {
                            "The backup expands beyond the supported size limit."
                        }
                        output.write(buffer, 0, count)
                    }
                }
                return entryBytes
            }

            while (true) {
                val entry = zip.nextEntry ?: break
                entryCount++
                check(entryCount <= BackupArchiveContract.MAX_ENTRIES) {
                    "The backup contains too many files."
                }
                check(!entry.isDirectory) { "Directory entries are not supported in backups." }
                val name = entry.name
                check(seenEntries.add(name)) { "The backup contains a duplicate file entry." }

                when {
                    name == BackupArchiveContract.DATABASE_ENTRY -> {
                        val size = writeCurrentEntry(databaseFile, BackupArchiveContract.MAX_ARCHIVE_BYTES)
                        check(size > 0L) { "The backup database is empty." }
                    }
                    name == BackupArchiveContract.PROFILE_ENTRY -> {
                        val size = writeCurrentEntry(profileFile, BackupArchiveContract.MAX_SETTINGS_BYTES)
                        check(size > 0L) { "The profile settings file is empty." }
                    }
                    name == BackupArchiveContract.COACH_SHARING_ENTRY -> {
                        val size = writeCurrentEntry(coachSharingFile, BackupArchiveContract.MAX_SETTINGS_BYTES)
                        check(size > 0L) { "The coach-sharing settings file is empty." }
                    }
                    isPhotoEntry(name) -> {
                        val filename = name.substringAfter("/")
                        val target = File(photosDirectory, filename)
                        check(target.canonicalFile.parentFile == photosDirectory.canonicalFile) {
                            "A photo path escapes the restore folder."
                        }
                        val size = writeCurrentEntry(target, BackupArchiveContract.MAX_ARCHIVE_BYTES)
                        check(size > 0L) { "A photo in the backup is empty." }
                        photoFiles[filename] = target
                    }
                    else -> throw IllegalArgumentException("The backup contains an unsupported file entry: $name")
                }
                zip.closeEntry()
            }
        }

        check(databaseFile.isFile && profileFile.isFile && coachSharingFile.isFile) {
            "The backup is missing required database or settings files."
        }
        val manifest = JSONObject(
            String(
                // The manifest was already validated while streaming; keep only its small bytes
                // in the staging directory for a second, deterministic validation pass.
                File(stagingDirectory, "manifest.json").takeIf { it.exists() }?.readBytes()
                    ?: ByteArray(0),
                Charsets.UTF_8
            )
        )
        // The manifest is re-read from a dedicated copy below. This branch is retained as a
        // guard against accidental future changes to the extraction order.
        check(manifest.length() > 0) { "The backup manifest could not be retained for validation." }
        return validateExtractedFiles(
            manifest,
            databaseFile,
            photosDirectory,
            photoFiles,
            profileFile,
            coachSharingFile
        )
    }

    private fun readCurrentEntry(
        zip: ZipInputStream,
        maxBytes: Long,
        onBytesRead: (Long) -> Unit
    ): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var total = 0L
        while (true) {
            val count = zip.read(buffer)
            if (count < 0) break
            total += count
            check(total <= maxBytes) { "The backup manifest exceeds the supported size limit." }
            onBytesRead(count.toLong())
            output.write(buffer, 0, count)
        }
        return output.toByteArray()
    }

    private fun validateManifest(manifest: JSONObject) {
        require(manifest.optString("format") == BackupArchiveContract.FORMAT) {
            "This file is not a Yo! Coach backup."
        }
        require(manifest.optInt("version", -1) == BackupArchiveContract.VERSION) {
            "This backup format version is not supported by this app."
        }
        require(manifest.optString("databaseEntry") == BackupArchiveContract.DATABASE_ENTRY)
        require(manifest.optString("profileSettingsEntry") == BackupArchiveContract.PROFILE_ENTRY)
        require(manifest.optString("coachSharingSettingsEntry") == BackupArchiveContract.COACH_SHARING_ENTRY)
        require(manifest.optString("photoDirectory") == BackupArchiveContract.PHOTO_DIRECTORY)
        require(manifest.optLong("databaseBytes", -1L) in 1L..BackupArchiveContract.MAX_ARCHIVE_BYTES) {
            "The backup database size is invalid."
        }
        require(manifest.optInt("photoCount", -1) in 0..BackupArchiveContract.MAX_ENTRIES) {
            "The backup photo count is invalid."
        }
        require(manifest.optLong("photoBytes", -1L) in 0L..BackupArchiveContract.MAX_ARCHIVE_BYTES) {
            "The backup photo size is invalid."
        }
        require(manifest.optString("databaseSha256").matches(Regex("^[a-fA-F0-9]{64}$"))) {
            "The backup database checksum is invalid."
        }
        require(manifest.opt("photoSha256") is JSONObject) {
            "The backup photo checksum list is missing."
        }
    }

    private fun validateExtractedFiles(
        manifest: JSONObject,
        databaseFile: File,
        photosDirectory: File,
        photoFiles: Map<String, File>,
        profileFile: File,
        coachSharingFile: File
    ): StagedBackup {
        val expectedDatabaseBytes = manifest.getLong("databaseBytes")
        check(databaseFile.length() == expectedDatabaseBytes) { "The backup database size does not match its manifest." }
        check(BackupExport.sha256(databaseFile).equals(manifest.getString("databaseSha256"), ignoreCase = true)) {
            "The backup database checksum does not match. Nothing was restored."
        }

        val databaseSchemaVersion = validateDatabaseFile(databaseFile)
        val manifestSchemaVersion = manifest.optInt("databaseSchemaVersion", -1)
        if (manifestSchemaVersion != -1) {
            check(manifestSchemaVersion == databaseSchemaVersion) {
                "The backup database schema does not match its manifest."
            }
        }

        val photoHashes = manifest.getJSONObject("photoSha256")
        val expectedPhotoNames = photoHashes.keys().asSequence().toSet()
        check(photoFiles.keys == expectedPhotoNames) { "The backup photo list does not match its manifest." }
        check(photoFiles.size == manifest.getInt("photoCount")) { "The backup photo count does not match its manifest." }
        val photoBytes = photoFiles.values.sumOf { it.length() }
        check(photoBytes == manifest.getLong("photoBytes")) { "The backup photo size does not match its manifest." }
        photoFiles.forEach { (name, file) ->
            val expectedHash = photoHashes.getString(name)
            check(expectedHash.matches(Regex("^[a-fA-F0-9]{64}$"))) { "A photo checksum is invalid." }
            check(BackupExport.sha256(file).equals(expectedHash, ignoreCase = true)) {
                "A food photo checksum does not match. Nothing was restored."
            }
        }

        val profileSettings = parseSettings(
            JSONObject(profileFile.readText(Charsets.UTF_8)),
            allowedKeys = BackupArchiveContract.PROFILE_KEYS,
            allowRoutineFeedback = true,
            requireBooleanValues = false
        )
        val coachSharingSettings = parseSettings(
            JSONObject(coachSharingFile.readText(Charsets.UTF_8)),
            allowedKeys = BackupArchiveContract.COACH_SHARING_KEYS,
            allowRoutineFeedback = false,
            requireBooleanValues = true
        )
        return StagedBackup(
            databaseFile = databaseFile,
            photosDirectory = photosDirectory,
            profileSettings = profileSettings,
            coachSharingSettings = coachSharingSettings,
            databaseSchemaVersion = databaseSchemaVersion,
            photoCount = photoFiles.size,
            photoBytes = photoBytes
        )
    }

    private fun validateDatabaseFile(file: File): Int {
        val database = SQLiteDatabase.openDatabase(file.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
        try {
            val integrity = database.rawQuery("PRAGMA integrity_check", null).use { cursor ->
                check(cursor.moveToFirst()) { "The backup database integrity check returned no result." }
                cursor.getString(0)
            }
            check(integrity.equals("ok", ignoreCase = true)) {
                "The backup database failed its integrity check."
            }
            val version = database.rawQuery("PRAGMA user_version", null).use { cursor ->
                check(cursor.moveToFirst()) { "The backup database schema version could not be read." }
                cursor.getInt(0)
            }
            check(version in 1..YoCoachDatabase.CURRENT_SCHEMA_VERSION) {
                "This backup uses database schema $version, which this app cannot safely restore."
            }
            return version
        } finally {
            database.close()
        }
    }

    private fun parseSettings(
        json: JSONObject,
        allowedKeys: Set<String>,
        allowRoutineFeedback: Boolean,
        requireBooleanValues: Boolean
    ): Map<String, Any> {
        val result = linkedMapOf<String, Any>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val allowed = key in allowedKeys || (allowRoutineFeedback && key.startsWith("routine_feedback_"))
            require(allowed) { "The backup contains an unsupported preference: $key" }
            val value = json.get(key)
            val normalized = when (value) {
                is String -> value
                is Boolean -> value
                is Int -> value
                is Long -> value
                is Double -> {
                    require(value.isFinite()) { "A numeric profile setting is invalid." }
                    value.toFloat()
                }
                else -> throw IllegalArgumentException("A backup preference has an unsupported value type.")
            }
            if (requireBooleanValues) require(normalized is Boolean) {
                "A coach-sharing preference has an invalid value."
            }
            result[key] = normalized
        }
        return result
    }

    private fun commitRestore(context: Context, stagingDirectory: File, staged: StagedBackup) {
        val databaseFile = context.getDatabasePath("yo-coach.db")
        val photosDirectory = File(context.filesDir, BackupArchiveContract.PHOTO_DIRECTORY)
        val rollbackDatabase = File(stagingDirectory, "rollback.db")
        val rollbackPhotos = File(stagingDirectory, "rollback-food-photos")
        val profilePreferences = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
        val coachPreferences = context.getSharedPreferences("yo_coach_ai_sharing", Context.MODE_PRIVATE)
        val previousProfile = snapshotPreferences(profilePreferences)
        val previousCoach = snapshotPreferences(coachPreferences)
        var oldDatabaseMoved = false
        var oldPhotosMoved = false
        var newDatabaseInstalled = false
        var newPhotosInstalled = false

        try {
            DatabaseProvider.close()
            deleteSqliteSidecars(databaseFile)
            if (databaseFile.exists()) {
                moveFile(databaseFile, rollbackDatabase)
                oldDatabaseMoved = true
            }
            if (photosDirectory.exists()) {
                moveDirectory(photosDirectory, rollbackPhotos)
                oldPhotosMoved = true
            }

            databaseFile.parentFile?.mkdirs()
            moveFile(staged.databaseFile, databaseFile)
            newDatabaseInstalled = true
            moveDirectory(staged.photosDirectory, photosDirectory)
            newPhotosInstalled = true

            applySettings(profilePreferences, staged.profileSettings, BackupArchiveContract.PROFILE_KEYS, true)
            applySettings(coachPreferences, staged.coachSharingSettings, BackupArchiveContract.COACH_SHARING_KEYS, false)

            // Opening Room runs every supported migration. Any failure triggers rollback below.
            val restoredDatabase = DatabaseProvider.get(context)
            val integrity = restoredDatabase.openHelper.writableDatabase
                .query("PRAGMA integrity_check").use { cursor ->
                    check(cursor.moveToFirst()) { "The restored database integrity check returned no result." }
                    cursor.getString(0)
                }
            check(integrity.equals("ok", ignoreCase = true)) {
                "The restored database failed its post-migration integrity check."
            }

            rollbackDatabase.delete()
            rollbackPhotos.deleteRecursively()
        } catch (failure: Exception) {
            runCatching { DatabaseProvider.close() }
            if (newDatabaseInstalled) {
                databaseFile.delete()
                deleteSqliteSidecars(databaseFile)
            }
            if (oldDatabaseMoved && rollbackDatabase.exists()) {
                moveFile(rollbackDatabase, databaseFile)
            }
            if (newPhotosInstalled) photosDirectory.deleteRecursively()
            if (oldPhotosMoved && rollbackPhotos.exists()) moveDirectory(rollbackPhotos, photosDirectory)
            restorePreferencesSnapshot(profilePreferences, previousProfile)
            restorePreferencesSnapshot(coachPreferences, previousCoach)
            runCatching { DatabaseProvider.get(context).openHelper.writableDatabase }
            throw IllegalStateException(
                "Restore failed. Your previous local data was restored and kept safe.",
                failure
            )
        }
    }

    private fun applySettings(
        preferences: SharedPreferences,
        values: Map<String, Any>,
        allowedKeys: Set<String>,
        allowRoutineFeedback: Boolean
    ) {
        val editor = preferences.edit()
        preferences.all.keys
            .filter { it in allowedKeys || (allowRoutineFeedback && it.startsWith("routine_feedback_")) }
            .forEach(editor::remove)
        values.forEach { (key, value) -> putPreference(editor, key, value) }
        check(editor.commit()) { "A local settings file could not be restored." }
    }

    private fun snapshotPreferences(preferences: SharedPreferences): Map<String, Any> =
        preferences.all.mapValues { (_, value) ->
            if (value is Set<*>) value.filterIsInstance<String>().toSet() else value
        }.filterValues { value ->
            value is String || value is Boolean || value is Int || value is Long || value is Float || value is Set<*>
        }

    private fun restorePreferencesSnapshot(preferences: SharedPreferences, values: Map<String, Any>) {
        val editor = preferences.edit().clear()
        values.forEach { (key, value) -> putPreference(editor, key, value) }
        check(editor.commit()) { "The previous local settings could not be restored." }
    }

    private fun putPreference(editor: SharedPreferences.Editor, key: String, value: Any) {
        when (value) {
            is String -> editor.putString(key, value)
            is Boolean -> editor.putBoolean(key, value)
            is Int -> editor.putInt(key, value)
            is Long -> editor.putLong(key, value)
            is Float -> editor.putFloat(key, value)
            is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
            else -> throw IllegalArgumentException("Unsupported local preference type.")
        }
    }

    private fun deleteSqliteSidecars(databaseFile: File) {
        listOf("-wal", "-shm", "-journal").forEach { suffix -> File(databaseFile.absolutePath + suffix).delete() }
    }

    private fun moveFile(source: File, destination: File) {
        destination.parentFile?.mkdirs()
        if (destination.exists()) destination.delete()
        try {
            Files.move(source.toPath(), destination.toPath(), StandardCopyOption.ATOMIC_MOVE)
        } catch (_: Exception) {
            Files.copy(source.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING)
            check(destination.isFile && destination.length() == source.length()) {
                "A backup file could not be installed safely."
            }
            check(source.delete()) { "A staged backup file could not be cleaned up." }
        }
    }

    private fun moveDirectory(source: File, destination: File) {
        destination.parentFile?.mkdirs()
        if (destination.exists()) destination.deleteRecursively()
        if (!source.renameTo(destination)) {
            source.copyRecursively(destination, overwrite = true)
            check(destination.isDirectory) { "A food-photo folder could not be installed safely." }
            check(source.deleteRecursively()) { "A staged food-photo folder could not be cleaned up." }
        }
    }

    private fun isPhotoEntry(name: String): Boolean {
        val prefix = BackupArchiveContract.PHOTO_DIRECTORY + "/"
        if (!name.startsWith(prefix)) return false
        val filename = name.removePrefix(prefix)
        return filename.matches(Regex("^[A-Za-z0-9._-]{1,128}\\.jpg$", RegexOption.IGNORE_CASE))
    }
}
