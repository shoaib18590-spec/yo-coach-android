package com.yocoach.android.data.local

import android.content.Context
import java.io.File
import java.security.KeyStore

/** Permanently removes user-created local records and app-private media after explicit confirmation. */
object LocalDataWiper {
    fun erase(context: Context) {
        val appContext = context.applicationContext
        DatabaseProvider.closeForRestore()

        val privateDataDirectories = listOf(
            File(appContext.applicationInfo.dataDir, "databases"),
            File(appContext.applicationInfo.dataDir, "shared_prefs"),
            appContext.filesDir,
            appContext.cacheDir,
            appContext.codeCacheDir,
            appContext.noBackupFilesDir
        ).distinctBy { it.canonicalPath }

        privateDataDirectories.forEach { directory ->
            if (directory.exists()) {
                check(directory.deleteRecursively()) {
                    "Couldn't completely remove local app data from ${directory.name}."
                }
            }
        }

        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        if (keyStore.containsAlias(AI_CREDENTIAL_KEY_ALIAS)) {
            keyStore.deleteEntry(AI_CREDENTIAL_KEY_ALIAS)
        }
    }

    private const val AI_CREDENTIAL_KEY_ALIAS = "yo_coach_ai_credentials_v1"
}
