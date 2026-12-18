package com.yocoach.android.domain.coach

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiProviderCatalogTest {
    @Test
    fun openAiUsesCurrentGpt6LunaChatCompletionsModel() {
        assertEquals("gpt-6-luna", AiProviderId.OPENAI.model)
        assertEquals("https://api.openai.com/v1/chat/completions", AiProviderId.OPENAI.endpoint)
        assertTrue(AiProviderId.OPENAI.requiresPaidApproval)
    }
}
