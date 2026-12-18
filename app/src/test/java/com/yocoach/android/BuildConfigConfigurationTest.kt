package com.yocoach.android

import org.junit.Assert.assertFalse
import org.junit.Test

class BuildConfigConfigurationTest {
    @Test
    fun generatedFirebaseAndOAuthValuesNeverContainUnexpandedGradlePlaceholders() {
        val values = listOf(
            BuildConfig.FIREBASE_API_KEY,
            BuildConfig.FIREBASE_APP_ID,
            BuildConfig.FIREBASE_PROJECT_ID,
            BuildConfig.GOOGLE_WEB_CLIENT_ID,
            BuildConfig.PRIVACY_POLICY_URL
        )
        values.forEach { value ->
            assertFalse(value, value.contains("${'$'}{escaped}"))
        }
    }
}
