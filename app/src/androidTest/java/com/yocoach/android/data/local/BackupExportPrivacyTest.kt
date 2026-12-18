package com.yocoach.android.data.local

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupExportPrivacyTest {
    @Test
    fun under18ProfileCannotExportAndRestoreIsDisabled() {
        withProfile(age = "17") { context ->
            val exportFailure = runCatching {
                BackupExport.export(context, Uri.parse("content://test-provider/backup.zip"))
            }.exceptionOrNull()
            val restoreFailure = runCatching {
                BackupRestore.restore(context, Uri.parse("content://test-provider/backup.zip"))
            }.exceptionOrNull()
            assertTrue(exportFailure is IllegalStateException)
            assertTrue(exportFailure?.message?.contains("eligible adult profile") == true)
            assertTrue(restoreFailure is IllegalStateException)
            assertTrue(restoreFailure?.message?.contains(BackupRestore.RESTORE_DISABLED_MESSAGE) == true)
        }
    }

    @Test
    fun missingAgeCannotExportAndRestoreRemainsDisabled() {
        withProfile(age = null) { context ->
            val exportFailure = runCatching {
                BackupExport.export(context, Uri.parse("content://test-provider/backup.zip"))
            }.exceptionOrNull()
            val restoreFailure = runCatching {
                BackupRestore.restore(context, Uri.parse("content://test-provider/backup.zip"))
            }.exceptionOrNull()
            assertTrue(exportFailure is IllegalStateException)
            assertTrue(restoreFailure is IllegalStateException)
        }
    }

    @Test
    fun adultProfileCannotRestoreWhileGlobalRestoreSafeguardIsActive() {
        withProfile(age = "36") { context ->
            val restoreFailure = runCatching {
                BackupRestore.restore(context, Uri.parse("content://test-provider/backup.zip"))
            }.exceptionOrNull()
            assertTrue(restoreFailure is IllegalStateException)
            assertTrue(restoreFailure?.message?.contains(BackupRestore.RESTORE_DISABLED_MESSAGE) == true)
        }
    }

    private fun withProfile(age: String?, block: (Context) -> Unit) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
        val hadAge = preferences.contains("age")
        val originalAge = preferences.getString("age", null)
        val hadOnboarding = preferences.contains("onboarding_completed")
        val originalOnboarding = preferences.getBoolean("onboarding_completed", false)
        try {
            val editor = preferences.edit().putBoolean("onboarding_completed", true)
            if (age == null) editor.remove("age") else editor.putString("age", age)
            editor.commit()
            block(context)
        } finally {
            val editor = preferences.edit()
            if (hadAge) editor.putString("age", originalAge) else editor.remove("age")
            if (hadOnboarding) editor.putBoolean("onboarding_completed", originalOnboarding)
            else editor.remove("onboarding_completed")
            editor.commit()
        }
    }
}
