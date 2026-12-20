package com.yocoach.android.domain.coach

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class AiProviderRequestException(
    val failure: AiProviderFailure,
    message: String
) : IOException(message)

/** Direct user-key API connector. Endpoints are fixed in AiProviderId and HTTPS is mandatory. */
class HttpCoachAiProvider(
    private val providerId: AiProviderId,
    private val apiKey: String,
    private val connectTimeoutMillis: Int = 15_000,
    private val readTimeoutMillis: Int = 45_000
) : CoachAiProvider {
    override suspend fun reply(request: CoachAiRequest): CoachAiReply = withContext(Dispatchers.IO) {
        require(apiKey.isNotBlank()) { "An API key is required." }
        val endpoint = URL(providerId.endpoint)
        require(endpoint.protocol == "https") { "AI providers must use HTTPS." }
        val connection = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = connectTimeoutMillis
            readTimeout = readTimeoutMillis
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
            if (providerId.protocol == AiProviderProtocol.GEMINI) {
                setRequestProperty("x-goog-api-key", apiKey)
            } else {
                setRequestProperty("Authorization", "Bearer $apiKey")
                if (providerId == AiProviderId.OPENROUTER) {
                    setRequestProperty("HTTP-Referer", "https://github.com/shoaib18590-spec/yo-coach-android")
                    setRequestProperty("X-Title", "Yo! Coach")
                }
            }
        }
        try {
            val payload = when (providerId.protocol) {
                AiProviderProtocol.GEMINI -> geminiPayload(request)
                AiProviderProtocol.OPENAI_COMPATIBLE -> chatPayload(request)
            }
            connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val responseBody = stream?.let { readLimited(it, MAX_RESPONSE_CHARS) }.orEmpty()
            if (status !in 200..299) throw mapHttpFailure(status, responseBody)
            val response = JSONObject(responseBody)
            val text = when (providerId.protocol) {
                AiProviderProtocol.GEMINI -> response.optJSONArray("candidates")
                    ?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")
                    ?.let(::joinGeminiParts)
                AiProviderProtocol.OPENAI_COMPATIBLE -> response.optJSONArray("choices")
                    ?.optJSONObject(0)?.optJSONObject("message")?.opt("content") as? String
            }.orEmpty().trim()
            if (text.isBlank()) throw AiProviderRequestException(
                AiProviderFailure.INVALID_REQUEST,
                "The selected AI returned an empty response."
            )
            CoachAiReply(text)
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (failure: AiProviderRequestException) {
            throw failure
        } catch (failure: Exception) {
            throw AiProviderRequestException(
                AiProviderFailure.TEMPORARY_UNAVAILABLE,
                "The AI provider could not be reached. Check your connection and try again."
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun chatPayload(request: CoachAiRequest): JSONObject {
        val messages = JSONArray()
        request.messages.forEach { message ->
            messages.put(JSONObject().put("role", message.role).put("content", message.content))
        }
        val payload = JSONObject()
            .put("model", providerId.model)
            .put("messages", messages)
        if (providerId == AiProviderId.OPENROUTER) {
            payload.put("max_tokens", 1200)
        } else {
            payload.put("max_completion_tokens", 1200)
        }
        if (providerId == AiProviderId.OPENAI) {
            payload.put("reasoning_effort", "none")
        }
        return payload
    }

    private fun geminiPayload(request: CoachAiRequest): JSONObject {
        val system = request.messages.firstOrNull { it.role == "system" }?.content.orEmpty()
        val contents = JSONArray()
        request.messages.filter { it.role != "system" }.forEach { message ->
            contents.put(
                JSONObject()
                    .put("role", if (message.role == "assistant") "model" else "user")
                    .put("parts", JSONArray().put(JSONObject().put("text", message.content)))
            )
        }
        return JSONObject()
            .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", system))))
            .put("contents", contents)
            .put("generationConfig", JSONObject().put("maxOutputTokens", 1200))
    }

    private fun joinGeminiParts(parts: JSONArray): String = buildString {
        for (index in 0 until parts.length()) {
            val part = parts.optJSONObject(index) ?: continue
            if (part.has("text")) append(part.optString("text"))
        }
    }

    private fun readLimited(stream: java.io.InputStream, limit: Int): String =
        stream.bufferedReader().use { reader ->
            val result = StringBuilder()
            val buffer = CharArray(2048)
            while (result.length < limit) {
                val count = reader.read(buffer, 0, minOf(buffer.size, limit - result.length))
                if (count < 0) break
                result.append(buffer, 0, count)
            }
            result.toString()
        }

    private fun mapHttpFailure(status: Int, body: String): AiProviderRequestException = when {
        status == 413 || (status == 400 && (
            (body.contains("context", true) && body.contains("limit", true)) ||
                (body.contains("token", true) && body.contains("limit", true))
            )) -> AiProviderRequestException(
            AiProviderFailure.CONTEXT_LIMIT, "This AI provider reached its context or request-size limit."
        )
        status == 402 || status == 429 || (status == 403 && (body.contains("RESOURCE_EXHAUSTED", true) || body.contains("quota", true))) -> AiProviderRequestException(
            AiProviderFailure.QUOTA_OR_RATE_LIMIT, "This AI provider has reached its usage limit."
        )
        status == 401 || status == 403 -> AiProviderRequestException(
            AiProviderFailure.AUTHENTICATION_REQUIRED, "This AI connection was rejected. Check its API key and provider account."
        )
        status == 404 || status in 500..599 -> AiProviderRequestException(
            AiProviderFailure.TEMPORARY_UNAVAILABLE, "This AI provider is temporarily unavailable."
        )
        else -> AiProviderRequestException(
            AiProviderFailure.INVALID_REQUEST, "This AI provider rejected the request (HTTP $status)."
        )
    }

    companion object {
        private const val MAX_RESPONSE_CHARS = 32_000
    }
}
