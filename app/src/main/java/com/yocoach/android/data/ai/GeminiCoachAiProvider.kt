package com.yocoach.android.data.ai

import com.yocoach.android.domain.coach.AiProviderNotConfiguredException
import com.yocoach.android.domain.coach.AiProviderRateLimitException
import com.yocoach.android.domain.coach.CoachAiProvider
import com.yocoach.android.domain.coach.CoachAiReply
import com.yocoach.android.domain.coach.CoachAiRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * First-party Gemini REST adapter. The key is supplied at runtime and never embedded
 * in the APK or logged. Requests are made only after CoachConversationService checks consent.
 */
class GeminiCoachAiProvider(
    private val apiKey: String,
    private val model: String = DEFAULT_MODEL
) : CoachAiProvider {
    override suspend fun reply(request: CoachAiRequest): CoachAiReply = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) throw AiProviderNotConfiguredException("Add a Gemini API key in Coach settings.")
        require(model.matches(Regex("[A-Za-z0-9._-]{3,80}"))) { "The selected Gemini model is invalid." }

        val systemInstruction = request.messages.firstOrNull { it.role == "system" }?.content.orEmpty()
        val contents = JSONArray()
        request.messages.filter { it.role != "system" }.forEach { message ->
            val role = if (message.role.equals("assistant", ignoreCase = true) ||
                message.role.equals("model", ignoreCase = true)
            ) "model" else "user"
            contents.put(
                JSONObject()
                    .put("role", role)
                    .put("parts", JSONArray().put(JSONObject().put("text", message.content)))
            )
        }
        require(contents.length() > 0) { "There is no message to send to Gemini." }

        val body = JSONObject()
            .put(
                "systemInstruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
            )
            .put("contents", contents)
            .put(
                "generationConfig",
                JSONObject()
                    .put("temperature", 0.6)
                    .put("maxOutputTokens", 1200)
            )

        val connection = (URL("$BASE_URL/models/$model:generateContent").openConnection() as HttpURLConnection)
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.setRequestProperty("x-goog-api-key", apiKey)
            connection.outputStream.use { output ->
                output.write(body.toString().toByteArray(Charsets.UTF_8))
            }

            val status = connection.responseCode
            val responseText = (if (status in 200..299) connection.inputStream else connection.errorStream)
                ?.bufferedReader(Charsets.UTF_8)
                ?.use { it.readText() }
                .orEmpty()
            if (status == 429) throw AiProviderRateLimitException()
            if (status == 401 || status == 403) {
                throw AiProviderNotConfiguredException("Gemini rejected the API key or its access permissions.")
            }
            if (status !in 200..299) {
                throw IllegalStateException("Gemini request failed with HTTP $status.")
            }

            val response = JSONObject(responseText)
            val candidates = response.optJSONArray("candidates")
            val parts = candidates?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")
                ?: throw IllegalArgumentException("Gemini did not return a usable text response.")
            val reply = buildString {
                for (index in 0 until parts.length()) {
                    val part = parts.optJSONObject(index) ?: continue
                    part.optString("text").takeIf { it.isNotBlank() }?.let { append(it).append('\n') }
                }
            }.trim()
            if (reply.isBlank()) throw IllegalArgumentException("Gemini returned an empty response.")
            CoachAiReply(content = reply)
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        const val DEFAULT_MODEL = "gemini-3.8-flash"
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta"
        private const val CONNECT_TIMEOUT_MS = 15_000
        private const val READ_TIMEOUT_MS = 45_000
    }
}
