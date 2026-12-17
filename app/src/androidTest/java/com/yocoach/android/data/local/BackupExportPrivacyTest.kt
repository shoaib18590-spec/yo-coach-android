package com.yocoach.android.data.local

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

/** The data layer, not only the Profile UI, must enforce the youth export restriction. */
@RunWith(AndroidJUnit4::class)
class BackupExportPrivacyTest {
    @Test
    fun restoreFailsClosedBeforeReadingASelectedFileWhileVerificationIsPending() {
        assertFalse(BackupRestorePolicy.ENABLED)
        val context = ApplicationProvider.getApplicationContext<Context>()
        val failure = runCatching {
            BackupRestore.restore(context, Uri.parse("content://test-provider/not-a-backup.zip"))
        }.exceptionOrNull()
        assertTrue(failure is IllegalStateException)
        assertTrue(failure?.message?.contains("disabled until rollback") == true)
    }

    @Test
    fun under18ProfileCannotExportArchiveThroughDirectRepositoryCall() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
        val hadAge = preferences.contains("age")
        val originalAge = preferences.getString("age", null)
        try {
            preferences.edit().putString("age", "17").commit()

            val failure = runCatching {
                BackupExport.export(context, Uri.parse("content://test-provider/backup.zip"))
            }.exceptionOrNull()

            assertTrue(
                "Direct export must reject an under-18 profile before touching the database or destination",
                failure is IllegalStateException
            )
            assertTrue(
                "The rejection should explain the adult-profile requirement",
                failure?.message?.contains("eligible adult profile") == true
            )
        } finally {
            val editor = preferences.edit()
            if (hadAge) editor.putString("age", originalAge) else editor.remove("age")
            editor.commit()
        }
    }

    @Test
    fun missingAgeCannotExportArchiveThroughDirectRepositoryCall() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
        val hadAge = preferences.contains("age")
        val originalAge = preferences.getString("age", null)
        try {
            preferences.edit().remove("age").commit()

            val failure = runCatching {
                BackupExport.export(context, Uri.parse("content://test-provider/backup.zip"))
            }.exceptionOrNull()

            assertTrue("An unset age must fail closed for archive export", failure is IllegalStateException)
        } finally {
            val editor = preferences.edit()
            if (hadAge) editor.putString("age", originalAge) else editor.remove("age")
            editor.commit()
        }
    }
}
