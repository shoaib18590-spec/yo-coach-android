package com.yocoach.android.data.ai

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GeminiApiKeyStoreTest {
    @Test
    fun keyIsEncryptedAtRestAndCanBeRemoved() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferences = context.getSharedPreferences("yo_coach_secure_secrets", Context.MODE_PRIVATE)
        val originalKey = GeminiApiKeyStore.read(context)
        val testKey = "test-gemini-key-that-is-long-enough-12345"
        try {
            GeminiApiKeyStore.save(context, testKey)
            assertTrue(GeminiApiKeyStore.hasKey(context))
            assertEquals(testKey, GeminiApiKeyStore.read(context))
            val storedValues = preferences.all.values.joinToString("|")
            assertFalse("The raw API key must never be stored in preferences", storedValues.contains(testKey))
            assertNotNull(preferences.getString("gemini_api_key_v1", null))
            GeminiApiKeyStore.clear(context)
            assertFalse(GeminiApiKeyStore.hasKey(context))
            assertEquals(null, GeminiApiKeyStore.read(context))
        } finally {
            GeminiApiKeyStore.clear(context)
            originalKey?.let { GeminiApiKeyStore.save(context, it) }
        }
    }
}
