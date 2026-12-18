package com.yocoach.android.data.local

import android.content.Context
import java.io.File
import java.security.KeyStore

/** Permanently removes user-created local records and app-private media after explicit confirmation. */
object LocalDataWiper {
    fun erase(context: Context) {
        val appContext = context.applicationContext
        DatabaseProvider.closeForRestore()
        // Cancel pending one-shot alarms before removing the preferences that own them.
        runCatching { com.yocoach.android.data.notifications.CoachReminderScheduler.cancelAll(appContext) }

        val privateDataDirectories = listOf(
            File(appContext.applicationInfo.dataDir, "databases"),
            File(appContext.applicationInfo.dataDir, "shared_prefs"),
            appContext.filesDir,
            appContext.cacheDir,
            appContext.codeCacheDir,
            appContext.noBackupFilesDir
        ).distinctBy { it.canonicalPath }

        val failures = mutableListOf<String>()
        privateDataDirectories.forEach { directory ->
            if (directory.exists() && !runCatching { directory.deleteRecursively() }.getOrDefault(false)) {
                failures += directory.name
            }
        }

        runCatching {
            val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            if (keyStore.containsAlias(AI_CREDENTIAL_KEY_ALIAS)) {
                keyStore.deleteEntry(AI_CREDENTIAL_KEY_ALIAS)
            }
        }.onFailure { failures += "Android Keystore credential key" }

        check(failures.isEmpty()) {
            "Some local data could not be removed: ${failures.distinct().joinToString(", ")}."
        }
    }

    private const val AI_CREDENTIAL_KEY_ALIAS = "yo_coach_ai_credentials_v1"
}
