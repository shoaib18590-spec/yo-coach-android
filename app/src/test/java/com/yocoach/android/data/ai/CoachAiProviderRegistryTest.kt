package com.yocoach.android.data.ai

import com.yocoach.android.data.settings.CoachProviderPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CoachAiProviderRegistryTest {
    @Test
    fun createsOnlySelectedConfiguredIntegratedAdapters() {
        assertTrue(
            CoachAiProviderRegistry.createEnabledProviders(
                enabledProviderIds = emptySet(),
                geminiApiKey = "test-key"
            ).isEmpty()
        )
        assertTrue(
            CoachAiProviderRegistry.createEnabledProviders(
                enabledProviderIds = setOf(CoachProviderPreferences.GEMINI),
                geminiApiKey = null
            ).isEmpty()
        )
        val selected = CoachAiProviderRegistry.createEnabledProviders(
            enabledProviderIds = setOf(CoachProviderPreferences.GEMINI, "NOT_INTEGRATED"),
            geminiApiKey = "test-key"
        )
        assertEquals(1, selected.size)
        assertTrue(selected.single() is GeminiCoachAiProvider)
    }
}
