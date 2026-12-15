package com.yocoach.android.domain.coach

import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.GenAiException
import com.google.mlkit.genai.prompt.ExperimentalGenAiApi
import com.google.mlkit.genai.prompt.Feature
import com.google.mlkit.genai.prompt.Content
import com.google.mlkit.genai.prompt.GenerateContentRequest
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.SystemInstruction
import com.google.mlkit.genai.prompt.TextPart
import kotlinx.coroutines.CancellationException

const val ON_DEVICE_GEMINI_NANO_PROVIDER_ID = "on_device_gemini_nano"

/** Gemini Nano runs through Android AICore. Prompts and replies stay on the device. */
class OnDeviceGeminiNanoCoachAiProvider : CoachAiProvider {
    @OptIn(ExperimentalGenAiApi::class)
    override suspend fun reply(request: CoachAiRequest): CoachAiReply {
        val model = try {
            Generation.getClient()
        } catch (_: Exception) {
            throw AiProviderRequestException(
                AiProviderFailure.TEMPORARY_UNAVAILABLE,
                "The on-device AI service could not be started."
            )
        }
        try {
            when (model.checkStatus()) {
                FeatureStatus.AVAILABLE -> {
                    if (Feature.SYSTEM_PROMPT !in model.getAvailableFeatures()) {
                        throw AiProviderRequestException(
                            AiProviderFailure.UNSUPPORTED_CAPABILITY,
                            "This on-device model does not support the system instructions required for safe coaching."
                        )
                    }
                }
                FeatureStatus.DOWNLOADABLE, FeatureStatus.DOWNLOADING ->
                    throw AiProviderRequestException(
                        AiProviderFailure.TEMPORARY_UNAVAILABLE,
                        "The on-device AI model is not ready yet. Download it in AI Connections."
                    )
                else -> throw AiProviderRequestException(
                    AiProviderFailure.UNSUPPORTED_CAPABILITY,
                    "Gemini Nano is not supported or available on this device."
                )
            }

            val systemPrompt = request.messages.firstOrNull { it.role == "system" }?.content.orEmpty()
            val history = request.messages.filter { it.role != "system" }.toMutableList()
            val tokenLimit = model.getTokenLimit()
            val maxOutputTokens = 600
            var generationRequest = buildRequest(systemPrompt, history, maxOutputTokens)
            var inputTokens = model.countTokens(generationRequest).totalTokens

            // Gemini Nano commonly has a much smaller context window than cloud models.
            // Retain the newest turns and the complete safety instruction envelope.
            while (history.size > 1 && inputTokens + maxOutputTokens > tokenLimit) {
                history.removeAt(0)
                generationRequest = buildRequest(systemPrompt, history, maxOutputTokens)
                inputTokens = model.countTokens(generationRequest).totalTokens
            }
            if (inputTokens + maxOutputTokens > tokenLimit) {
                throw AiProviderRequestException(
                    AiProviderFailure.CONTEXT_LIMIT,
                    "This conversation is too large for the on-device model. Shorten the latest message or use another selected AI."
                )
            }

            val response = model.generateContent(generationRequest)
            val text = response.candidates.firstOrNull()?.text?.trim().orEmpty()
            if (text.isBlank()) throw AiProviderRequestException(
                AiProviderFailure.INVALID_REQUEST,
                "The on-device AI returned an empty response."
            )
            CoachAiReply(text)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: AiProviderRequestException) {
            throw failure
        } catch (failure: GenAiException) {
            val category = when (failure.errorCode) {
                GenAiException.ErrorCode.BUSY,
                GenAiException.ErrorCode.RESOURCE_EXHAUSTED,
                GenAiException.ErrorCode.PER_APP_BATTERY_USE_QUOTA_EXCEEDED,
                GenAiException.ErrorCode.PER_DEVICE_BATTERY_USE_QUOTA_EXCEEDED ->
                    AiProviderFailure.QUOTA_OR_RATE_LIMIT
                GenAiException.ErrorCode.NOT_AVAILABLE,
                GenAiException.ErrorCode.NOT_SUPPORTED,
                GenAiException.ErrorCode.AICORE_INCOMPATIBLE,
                GenAiException.ErrorCode.NEEDS_SYSTEM_UPDATE,
                GenAiException.ErrorCode.FEATURE_NOT_FOUND ->
                    AiProviderFailure.UNSUPPORTED_CAPABILITY
                GenAiException.ErrorCode.PERMISSION_DENIED,
                GenAiException.ErrorCode.UNAUTHENTICATED ->
                    AiProviderFailure.AUTHENTICATION_REQUIRED
                GenAiException.ErrorCode.REQUEST_TOO_LARGE ->
                    AiProviderFailure.CONTEXT_LIMIT
                GenAiException.ErrorCode.REQUEST_PROCESSING_ERROR,
                GenAiException.ErrorCode.RESPONSE_GENERATION_ERROR,
                GenAiException.ErrorCode.RESPONSE_PROCESSING_ERROR ->
                    AiProviderFailure.INVALID_REQUEST
                else -> AiProviderFailure.TEMPORARY_UNAVAILABLE
            }
            throw AiProviderRequestException(category, "The on-device AI could not complete this request.")
        } catch (_: Exception) {
            throw AiProviderRequestException(
                AiProviderFailure.TEMPORARY_UNAVAILABLE,
                "The on-device AI could not complete this request."
            )
        } finally {
            model.close()
        }
    }

    @OptIn(ExperimentalGenAiApi::class)
    private fun buildRequest(
        systemPrompt: String,
        history: List<CoachPromptMessage>,
        maxOutputTokens: Int
    ): GenerateContentRequest {
        val contents = history.map { message ->
            Content.Builder()
                .setRole(if (message.role == "assistant") Content.Role.MODEL else Content.Role.USER)
                .addPart(TextPart(message.content))
                .build()
        }
        val builder = GenerateContentRequest.Builder(contents)
        builder.systemInstruction = SystemInstruction(systemPrompt)
        builder.maxOutputTokens = maxOutputTokens
        builder.enableThinking = false
        return builder.build()
    }
}
