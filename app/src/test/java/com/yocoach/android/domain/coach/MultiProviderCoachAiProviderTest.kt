package com.yocoach.android.domain.coach

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MultiProviderCoachAiProviderTest {
    private val request = CoachAiRequest(
        messages = listOf(CoachPromptMessage("system", "Coach"), CoachPromptMessage("user", "Plan my meals")),
        context = CoachUserContext(),
        userApprovedContextSharing = true,
        sharedCategories = setOf(CoachContextCategory.COACH_MESSAGES)
    )

    @Test
    fun fallsBackToNextSelectedProviderAfterRateLimit() {
        val calls = mutableListOf<String>()
        val provider = MultiProviderCoachAiProvider(
            providerOrder = { listOf("primary", "backup") },
            credentialAvailable = { true },
            automaticFallbackEnabled = { true },
            providerFactory = { id ->
                object : CoachAiProvider {
                    override suspend fun reply(request: CoachAiRequest): CoachAiReply {
                        calls += id
                        if (id == "primary") throw AiProviderRequestException(
                            AiProviderFailure.QUOTA_OR_RATE_LIMIT, "limit"
                        )
                        return CoachAiReply("Backup response")
                    }
                }
            }
        )

        assertEquals("Backup response", runBlocking { provider.reply(request) }.content)
        assertEquals(listOf("primary", "backup"), calls)
    }

    @Test
    fun doesNotFallbackWhenAutomaticFallbackIsDisabled() {
        val calls = mutableListOf<String>()
        val provider = MultiProviderCoachAiProvider(
            providerOrder = { listOf("primary", "backup") },
            credentialAvailable = { true },
            automaticFallbackEnabled = { false },
            providerFactory = { id ->
                object : CoachAiProvider {
                    override suspend fun reply(request: CoachAiRequest): CoachAiReply {
                        calls += id
                        throw AiProviderRequestException(AiProviderFailure.QUOTA_OR_RATE_LIMIT, "limit")
                    }
                }
            }
        )

        assertThrows(AiProviderRequestException::class.java) {
            runBlocking { provider.reply(request) }
        }
        assertEquals(listOf("primary"), calls)
    }

    @Test
    fun doesNotFallbackAfterAuthenticationFailure() {
        val calls = mutableListOf<String>()
        val provider = MultiProviderCoachAiProvider(
            providerOrder = { listOf("primary", "backup") },
            credentialAvailable = { true },
            automaticFallbackEnabled = { true },
            providerFactory = { id ->
                object : CoachAiProvider {
                    override suspend fun reply(request: CoachAiRequest): CoachAiReply {
                        calls += id
                        throw AiProviderRequestException(AiProviderFailure.AUTHENTICATION_REQUIRED, "auth")
                    }
                }
            }
        )

        assertThrows(AiProviderRequestException::class.java) {
            runBlocking { provider.reply(request) }
        }
        assertEquals(listOf("primary"), calls)
    }

    @Test
    fun neverUsesProvidersNotSelectedOrWithoutCredentials() {
        val calls = mutableListOf<String>()
        val provider = MultiProviderCoachAiProvider(
            providerOrder = { listOf("selected", "no-key", "not-selected") },
            credentialAvailable = { it == "selected" },
            automaticFallbackEnabled = { true },
            providerFactory = { id ->
                object : CoachAiProvider {
                    override suspend fun reply(request: CoachAiRequest): CoachAiReply {
                        calls += id
                        return CoachAiReply("ok")
                    }
                }
            }
        )

        runBlocking { provider.reply(request) }
        assertEquals(listOf("selected"), calls)
    }
    @Test
    fun reportsUnavailableWhenNoProviderWasSelected() {
        val provider = MultiProviderCoachAiProvider(
            providerOrder = { emptyList() },
            credentialAvailable = { true },
            automaticFallbackEnabled = { true },
            providerFactory = { null }
        )
        assertThrows(AiProviderNotConfiguredException::class.java) {
            runBlocking { provider.reply(request) }
        }
    }

    @Test
    fun doesNotFallbackAfterInvalidRequest() {
        val calls = mutableListOf<String>()
        val provider = MultiProviderCoachAiProvider(
            providerOrder = { listOf("primary", "backup") },
            credentialAvailable = { true },
            automaticFallbackEnabled = { true },
            providerFactory = { id ->
                object : CoachAiProvider {
                    override suspend fun reply(request: CoachAiRequest): CoachAiReply {
                        calls += id
                        throw AiProviderRequestException(AiProviderFailure.INVALID_REQUEST, "invalid")
                    }
                }
            }
        )
        assertThrows(AiProviderRequestException::class.java) {
            runBlocking { provider.reply(request) }
        }
        assertEquals(listOf("primary"), calls)
    }

    @Test
    fun disablingFallbackNeverSkipsUnavailablePrimaryProvider() {
        val calls = mutableListOf<String>()
        val provider = MultiProviderCoachAiProvider(
            providerOrder = { listOf("on-device", "cloud-backup") },
            credentialAvailable = { it == "cloud-backup" },
            automaticFallbackEnabled = { false },
            providerFactory = { id ->
                object : CoachAiProvider {
                    override suspend fun reply(request: CoachAiRequest): CoachAiReply {
                        calls += id
                        return CoachAiReply("Cloud response")
                    }
                }
            }
        )
        assertThrows(AiProviderNotConfiguredException::class.java) {
            runBlocking { provider.reply(request) }
        }
        assertEquals(emptyList<String>(), calls)
    }

    @Test
    fun enabledFallbackCanSkipUnavailablePrimaryAndUseNextSelectedProvider() {
        val calls = mutableListOf<String>()
        val provider = MultiProviderCoachAiProvider(
            providerOrder = { listOf("on-device", "cloud-backup") },
            credentialAvailable = { it == "cloud-backup" },
            automaticFallbackEnabled = { true },
            providerFactory = { id ->
                object : CoachAiProvider {
                    override suspend fun reply(request: CoachAiRequest): CoachAiReply {
                        calls += id
                        return CoachAiReply("Cloud response")
                    }
                }
            }
        )
        assertEquals("Cloud response", runBlocking { provider.reply(request) }.content)
        assertEquals(listOf("cloud-backup"), calls)
    }

}
