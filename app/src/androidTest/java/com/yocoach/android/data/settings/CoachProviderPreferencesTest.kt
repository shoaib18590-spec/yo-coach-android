package com.yocoach.android.data.settings

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CoachProviderPreferencesTest {
    @Test
    fun storesOnlyExplicitlyIntegratedProviderChoices() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences(CoachProviderPreferences.PREFERENCES_NAME, Context.MODE_PRIVATE)
        val original = preferences.all
        try {
            preferences.edit().clear().commit()
            assertEquals(setOf(CoachProviderPreferences.GEMINI), CoachProviderPreferences.enabledProviders(context))
            CoachProviderPreferences.setEnabled(context, CoachProviderPreferences.GEMINI, false)
            assertTrue(CoachProviderPreferences.enabledProviders(context).isEmpty())
            assertFalse(CoachProviderPreferences.isEnabled(context, CoachProviderPreferences.GEMINI))
            CoachProviderPreferences.setEnabled(context, CoachProviderPreferences.GEMINI, true)
            assertTrue(CoachProviderPreferences.isEnabled(context, CoachProviderPreferences.GEMINI))
            val unsupported = runCatching {
                CoachProviderPreferences.setEnabled(context, "ARBITRARY_INSTALLED_AI", true)
            }.exceptionOrNull()
            assertTrue(unsupported is IllegalArgumentException)
        } finally {
            val editor = preferences.edit().clear()
            original.forEach { (key, value) ->
                if (value is Set<*>) editor.putStringSet(key, value.filterIsInstance<String>().toSet())
            }
            editor.commit()
        }
    }
}
