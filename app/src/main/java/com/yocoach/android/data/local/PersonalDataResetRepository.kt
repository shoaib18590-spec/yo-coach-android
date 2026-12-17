package com.yocoach.android.data.local

import android.content.Context
import com.yocoach.android.data.ai.GeminiApiKeyStore
import com.yocoach.android.data.ai.LocalCoachAiUsageLimiter
import com.yocoach.android.data.settings.CoachProviderPreferences
import com.yocoach.android.data.notifications.CoachReminderScheduler
import com.yocoach.android.data.settings.CoachSharingPreferences
import com.yocoach.android.data.settings.ProfilePreferences
import androidx.room.withTransaction
import java.io.File
import kotlinx.coroutines.CancellationException

data class PersonalDataResetResult(
    val databaseCleared: Boolean,
    val cleanupFailures: List<String>
) {
    val complete: Boolean get() = databaseCleared && cleanupFailures.isEmpty()
}

/**
 * Full user-data reset. Catalogue tables are intentionally preserved.
 * Database deletion is atomic; filesystem/preferences/alarms are cleaned afterward and
 * failures are reported so a partial cleanup is never presented as complete.
 */
object PersonalDataResetRepository {
    suspend fun deleteAll(context: Context, database: YoCoachDatabase): PersonalDataResetResult {
        val app = context.applicationContext
        try {
            database.withTransaction {
                val dao = database.personalDataResetDao()
                dao.deleteWorkoutSets()
                dao.deleteWorkoutSessionExercises()
                dao.deleteTrainingAdjustmentProposals()
                dao.deleteWorkoutSessions()
                dao.deleteProgrammeExercises()
                dao.deleteProgrammes()
                dao.deleteFoodLogs()
                dao.deleteHydrationEntries()
                dao.deleteBodyWeightEntries()
                dao.deleteBodyMeasurements()
                dao.deleteRecoveryCheckIns()
                dao.deleteCoachMessages()
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            return PersonalDataResetResult(
                databaseCleared = false,
                cleanupFailures = listOf("Personal records could not be cleared from the database: ${failure.message ?: "unknown database error"}")
            )
        }

        val failures = mutableListOf<String>()
        fun attempt(label: String, action: () -> Unit) {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                failures += "$label: ${failure.message ?: "operation failed"}"
            }
        }

        attempt("Food photographs") {
            check(FoodPhotoStorage.deleteAllPrivatePhotos(app)) {
                "Some private photographs could not be deleted; retry the reset."
            }
        }
        attempt("Profile settings") { ProfilePreferences.clearAll(app) }
        attempt("Coach sharing permissions") { CoachSharingPreferences.disableAll(app) }
        attempt("AI provider selections") { CoachProviderPreferences.disableAll(app) }
        attempt("Stored AI credential") { GeminiApiKeyStore.clear(app) }
        attempt("AI usage history") {
            check(app.getSharedPreferences(LocalCoachAiUsageLimiter.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit())
        }
        attempt("Workout reminders") { CoachReminderScheduler.cancelAll(app) }
        attempt("Temporary export and restore files") {
            check(deleteOwnedTemporaryFiles(app)) {
                "Some app-owned temporary files could not be deleted; retry the reset."
            }
        }
        return PersonalDataResetResult(databaseCleared = true, cleanupFailures = failures)
    }

    private fun deleteOwnedTemporaryFiles(context: Context): Boolean {
        val roots = listOf(context.cacheDir, context.noBackupFilesDir)
        val ownedNames = setOf("yo-coach-backup-", "yo-coach-restore-")
        var success = true
        roots.forEach { root ->
            // A missing cache/no-backup directory contains nothing to clean. An existing
            // path that is not a directory, or cannot be listed, is a genuine cleanup error.
            if (!root.exists()) return@forEach
            if (!root.isDirectory) {
                success = false
                return@forEach
            }
            val children = root.listFiles()
            if (children == null) {
                success = false
                return@forEach
            }
            children.filter { child -> ownedNames.any { child.name.startsWith(it) } }.forEach { child ->
                if (!deleteRecursively(child)) success = false
            }
        }
        return success
    }

    private fun deleteRecursively(file: File): Boolean {
        if (!file.exists()) return true
        if (file.isDirectory) {
            val children = file.listFiles() ?: return false
            if (!children.all(::deleteRecursively)) return false
        }
        return file.delete()
    }
}
