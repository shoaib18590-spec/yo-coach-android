package com.yocoach.android.domain.coach

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiProviderCatalogTest {
    @Test
    fun openAiUsesDocumentedGpt41MiniChatCompletionsModel() {
        assertEquals("gpt-4.1-mini", AiProviderId.OPENAI.model)
        assertEquals("https://api.openai.com/v1/chat/completions", AiProviderId.OPENAI.endpoint)
        assertTrue(AiProviderId.OPENAI.requiresPaidApproval)
    }

    @Test
    fun allProviderEndpointsUseSupportedCurrentModelsAndPaidApprovals() {
        assertEquals("gemini-3.5-flash-lite", AiProviderId.GEMINI.model)
        assertEquals("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent", AiProviderId.GEMINI.endpoint)
        assertEquals("openai/gpt-oss-120b", AiProviderId.GROQ.model)
        assertEquals("openrouter/free", AiProviderId.OPENROUTER.model)
        assertTrue(AiProviderId.GEMINI.requiresPaidApproval)
        assertTrue(AiProviderId.GROQ.requiresPaidApproval)
        assertTrue(AiProviderId.OPENAI.requiresPaidApproval)
        assertTrue(!AiProviderId.OPENROUTER.requiresPaidApproval)
    }
}
