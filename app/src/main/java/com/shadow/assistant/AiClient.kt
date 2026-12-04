package com.shadow.assistant

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import javax.net.ssl.SSLException

data class ChatTurn(val role: String, val content: String)

sealed class AiResult {
    data class Success(val text: String) : AiResult()
    data class Failure(val message: String) : AiResult()
}

/**
 * Minimal OpenAI-compatible Chat Completions client (Groq + OpenRouter).
 * Blocking: always call from a background thread.
 */
object AiClient {
    const val PROVIDER_GROQ = "groq"
    const val PROVIDER_OPENROUTER = "openrouter"

    const val DEFAULT_GROQ_MODEL = "llama-3.3-70b-versatile"
    const val DEFAULT_OPENROUTER_MODEL = "meta-llama/llama-3.3-70b-instruct:free"

    private const val GROQ_URL = "https://api.groq.com/openai/v1/chat/completions"
    private const val OPENROUTER_URL = "https://openrouter.ai/api/v1/chat/completions"

    fun providerLabel(provider: String): String =
        if (provider == PROVIDER_OPENROUTER) "OpenRouter" else "Groq"

    fun chat(
        provider: String,
        apiKey: String,
        model: String,
        systemPrompt: String,
        history: List<ChatTurn>
    ): AiResult {
        val label = providerLabel(provider)
        if (apiKey.isBlank()) {
            return AiResult.Failure("Missing $label API key. Open ⚙ Settings and save your key.")
        }
        val endpoint = if (provider == PROVIDER_OPENROUTER) OPENROUTER_URL else GROQ_URL

        val messages = JSONArray().put(
            JSONObject().put("role", "system").put("content", systemPrompt)
        )
        history.forEach {
            messages.put(JSONObject().put("role", it.role).put("content", it.content))
        }
        val payload = JSONObject()
            .put("model", model)
            .put("messages", messages)
            .put("temperature", 0.8)
            .put("max_tokens", 512)

        var conn: HttpURLConnection? = null
        try {
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 45_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json")
                setRequestProperty("Authorization", "Bearer $apiKey")
                if (provider == PROVIDER_OPENROUTER) {
                    setRequestProperty("HTTP-Referer", "https://shadow.assistant.app")
                    setRequestProperty("X-Title", "SHADOW")
                }
            }
            conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            if (code !in 200..299) {
                val raw = try {
                    conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                } catch (_: IOException) {
                    ""
                }
                return AiResult.Failure(httpError(label, code, raw))
            }

            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val content = JSONObject(body)
                .optJSONArray("choices")
                ?.optJSONObject(0)
                ?.optJSONObject("message")
                ?.optString("content")
                ?.trim()
                .orEmpty()
            return if (content.isEmpty()) {
                AiResult.Failure("$label returned an empty reply (HTTP $code). Try again or switch model.")
            } else {
                AiResult.Success(content)
            }
        } catch (_: UnknownHostException) {
            return AiResult.Failure("Network error: cannot reach $label. Check your internet connection.")
        } catch (_: SocketTimeoutException) {
            return AiResult.Failure("Network error: $label timed out. Try again.")
        } catch (e: SSLException) {
            return AiResult.Failure("Network error: secure connection to $label failed (${e.message}).")
        } catch (e: IOException) {
            return AiResult.Failure("Network error: ${e.message ?: "connection failed"}.")
        } catch (e: JSONException) {
            return AiResult.Failure("$label sent an unreadable response (${e.message}).")
        } finally {
            conn?.disconnect()
        }
    }

    private fun httpError(label: String, code: Int, raw: String): String {
        val detail = (try {
            val err = JSONObject(raw).opt("error")
            when (err) {
                is JSONObject -> err.optString("message")
                is String -> err
                else -> ""
            }
        } catch (_: JSONException) {
            raw.take(200)
        }).trim()

        val hint = when (code) {
            400 -> "Bad request (check the model name in Settings)."
            401 -> "Invalid or expired API key."
            402 -> "Insufficient credits."
            403 -> "Access denied for this key or model."
            404 -> "Model or endpoint not found (check the model name)."
            429 -> "Rate limit reached. Wait a moment and try again."
            in 500..599 -> "$label server problem. Try again shortly."
            else -> "Request failed."
        }
        return "$label error — HTTP $code: $hint" + if (detail.isNotEmpty()) "\n$detail" else ""
    }
}
