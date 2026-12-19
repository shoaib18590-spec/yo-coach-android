package com.yocoach.android.data.local

import android.content.Context
import com.yocoach.android.data.notifications.CoachReminderScheduler
import com.yocoach.android.data.settings.AiConnectionPreferences
import com.yocoach.android.data.auth.GoogleSignInManager
import com.yocoach.android.data.settings.AiCredentialStore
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
 * Removes user-created records and private media while preserving bundled food/exercise
 * catalogues and their media metadata. Database deletion is atomic; later cleanup failures
 * are reported so a partial reset is never presented as complete.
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
                dao.deleteProgressPhotos()
                dao.deleteHabitCompletions()
                dao.deleteHabits()
                dao.deletePlannedMeals()
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            return PersonalDataResetResult(
                databaseCleared = false,
                cleanupFailures = listOf(
                    "Personal records could not be cleared from the database: ${failure.message ?: "unknown database error"}"
                )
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
                "Some private food photographs could not be deleted; retry the reset."
            }
        }
        attempt("Progress photographs") {
            check(ProgressPhotoStorage.deleteAllPrivatePhotos(app)) {
                "Some private progress photographs could not be deleted; retry the reset."
            }
        }
        attempt("Profile settings") { ProfilePreferences.clearAll(app) }
        attempt("Coach sharing permissions") { CoachSharingPreferences.disableAll(app) }
        attempt("AI connection preferences") { AiConnectionPreferences.clearAll(app) }
        attempt("Stored AI provider credentials") { AiCredentialStore(app).clearAll() }
        attempt("Workout reminders") { CoachReminderScheduler.cancelAll(app) }
        attempt("Legacy meal planner preferences") {
            check(app.getSharedPreferences("yo_coach_meal_planner", Context.MODE_PRIVATE).edit().clear().commit()) {
                "Could not clear legacy meal planner preferences."
            }
        }
        attempt("Dashboard card preferences") {
            check(app.getSharedPreferences("yo_coach_dashboard", Context.MODE_PRIVATE).edit().clear().commit()) {
                "Could not clear dashboard preferences."
            }
        }
        attempt("Health sync metadata") {
            check(app.getSharedPreferences("yo_coach_health_sync", Context.MODE_PRIVATE).edit().clear().commit()) {
                "Could not clear Health Connect sync metadata."
            }
        }
        attemptSuspend("Google account sign-out", failures) { GoogleSignInManager.signOut(app) }
        attempt("Temporary backup and restore files") {
            check(deleteOwnedTemporaryFiles(app)) {
                "Some app-owned temporary backup or restore files could not be deleted; retry the reset."
            }
        }

        return PersonalDataResetResult(databaseCleared = true, cleanupFailures = failures)
    }

    private suspend fun attemptSuspend(
        label: String,
        failures: MutableList<String>,
        action: suspend () -> Unit
    ) {
        try {
            action()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            failures += "$label: ${failure.message ?: "operation failed"}"
        }
    }

    private fun deleteOwnedTemporaryFiles(context: Context): Boolean {
        val roots = listOf(context.cacheDir, context.noBackupFilesDir)
        val ownedPrefixes = listOf("yo-coach-backup-", "yo-coach-restore-", "yo-coach-rollback-")
        var success = true
        roots.forEach { root ->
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
            children.filter { child -> ownedPrefixes.any(child.name::startsWith) }.forEach { child ->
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
