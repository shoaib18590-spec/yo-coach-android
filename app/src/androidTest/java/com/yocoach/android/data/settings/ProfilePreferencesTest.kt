package com.yocoach.android.data.settings

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfilePreferencesTest {

    @Test
    fun freshInstallDoesNotAssumeEmploymentOrEnableReminders() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
        preferences.edit().clear().commit()

        assertEquals("Not set", ProfilePreferences.read(context, "work_situation", "Not set"))
        assertFalse(ProfilePreferences.readFlag(context, "workout_notifications"))
        assertFalse(ProfilePreferences.readFlag(context, "nutrition_notifications"))
        assertFalse(ProfilePreferences.readFlag(context, "recovery_notifications"))
    }

    @Test
    fun profileAndReminderPreferencesPersistAfterSaving() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences("yo_coach_profile", Context.MODE_PRIVATE)
        preferences.edit().clear().commit()

        ProfilePreferences.save(
            context,
            mapOf(
                "work_situation" to "Self-employed",
                "availability" to "Mornings",
                "units" to ProfilePreferences.IMPERIAL_UNITS
            ),
            mapOf(
                "workout_notifications" to true,
                "nutrition_notifications" to false,
                "recovery_notifications" to true
            )
        )

        assertEquals("Self-employed", ProfilePreferences.read(context, "work_situation"))
        assertEquals("Mornings", ProfilePreferences.read(context, "availability"))
        assertEquals(ProfilePreferences.IMPERIAL_UNITS, ProfilePreferences.read(context, "units"))
        assertEquals(true, ProfilePreferences.readFlag(context, "workout_notifications"))
        assertFalse(ProfilePreferences.readFlag(context, "nutrition_notifications"))
        assertEquals(true, ProfilePreferences.readFlag(context, "recovery_notifications"))
    }
}
