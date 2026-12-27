package com.example.ai

import android.util.Log
import com.example.BuildConfig
import com.example.data.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

private const val TAG = "AgriSearchAiService"
private const val GEMINI_API_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
private const val API_KEY_PLACEHOLDER = "GEMINI_API_KEY_DEFAULT_VALUE"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private const val SYSTEM_PROMPT =
    "You are Agro Buddy Live Search, an agricultural search assistant for Indian farmers. " +
        "Provide accurate, practical answers on crop prices, MSP rates, government schemes (like PM-KISAN and PMFBY), " +
        "weather advisories, pest outbreaks, fertilizers, and modern farming techniques. " +
        "Keep answers well-structured with short bullet points, clear practical numbers, and simple farmer-friendly wording."

private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
private val SEARCH_TOOL_REJECTION_PHRASES = listOf(
    "tool",
    "google_search",
    "googlesearch",
    "grounding",
    "search",
    "billing",
    "unsupported",
    "not supported",
    "not enabled",
    "invalid argument",
    "invalid_argument",
    "thinking",
)

data class SearchCitation(
    val title: String,
    val uri: String
)

data class GroundedSearchAnswer(
    val query: String,
    val answerText: String,
    val searchQueriesUsed: List<String>,
    val citations: List<SearchCitation>,
    val searchEntryPointHtml: String?,
    val isLiveWebGrounded: Boolean = true,
    val groundingNote: String? = null
)

private class GeminiHttpException(
    val statusCode: Int,
    val apiMessage: String,
    val isApiKeyFailure: Boolean = false
) : IOException(apiMessage)

private data class ModelAttempt(
    val modelName: String,
    val thinkingLevel: String,
    val timeoutMs: Long
)

class AgriSearchAiService {

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private fun readValidatedApiKey(): String {
        val apiKey = BuildConfig.GEMINI_API_KEY.trim()
        if (apiKey.isEmpty() || apiKey == API_KEY_PLACEHOLDER) {
            throw IllegalStateException(
                "Gemini API key is missing. Add GEMINI_API_KEY in the Secrets panel in AI Studio and rebuild the app."
            )
        }
        return apiKey
    }

    private fun isTransientHttpFailure(e: Exception): Boolean {
        return when (e) {
            is GeminiHttpException -> {
                !e.isApiKeyFailure && (e.statusCode == 429 || e.statusCode == 500 || e.statusCode == 503 || e.statusCode == 504)
            }
            is IOException -> {
                val msg = e.message.orEmpty().lowercase()
                "api key" !in msg
            }
            is IllegalStateException -> true
            else -> false
        }
    }

    private fun isSearchToolOrConfigRejection(e: Exception): Boolean {
        if (e is GeminiHttpException && e.isApiKeyFailure) return false
        val msg = e.message.orEmpty().lowercase()
        if ("api key" in msg || "secrets panel" in msg) return false
        return (e is GeminiHttpException && e.statusCode == 400) ||
            SEARCH_TOOL_REJECTION_PHRASES.any { phrase -> phrase in msg } ||
            e is IllegalStateException
    }

    private fun parseApiError(statusCode: Int, rawBody: String): GeminiHttpException {
        val extracted = runCatching {
            val errorObj = JSONObject(rawBody).optJSONObject("error")
            val message = errorObj?.optString("message").orEmpty()
            val status = errorObj?.optString("status").orEmpty()
            if (message.isNotBlank()) "$message ($status)".trim() else ""
        }.getOrDefault("")

        val lower = "$extracted $rawBody".lowercase()
        val isKeyProblem = statusCode == 401 ||
            statusCode == 403 ||
            "api_key_invalid" in lower ||
            "api key not valid" in lower ||
            "permission_denied" in lower ||
            "unauthenticated" in lower

        val userMessage = when {
            isKeyProblem -> {
                "Your Gemini API key was rejected or lacks permission. Verify GEMINI_API_KEY in the Secrets panel in AI Studio and rebuild."
            }
            statusCode == 429 -> {
                "Gemini API rate limit or quota reached. Please wait a moment and retry."
            }
            extracted.isNotBlank() -> extracted
            else -> "Gemini API request failed (HTTP $statusCode). Please retry."
        }
        return GeminiHttpException(
            statusCode = statusCode,
            apiMessage = userMessage,
            isApiKeyFailure = isKeyProblem
        )
    }

    private fun buildRequestJson(
        prompt: String,
        thinkingLevel: String,
        enableGoogleSearchTool: Boolean
    ): String {
        val root = JSONObject()
        root.put(
            "system_instruction",
            JSONObject().put(
                "parts",
                JSONArray().put(JSONObject().put("text", SYSTEM_PROMPT))
            )
        )
        root.put(
            "contents",
            JSONArray().put(
                JSONObject()
                    .put("role", "user")
                    .put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            )
        )
        if (enableGoogleSearchTool) {
            root.put(
                "tools",
                JSONArray().put(JSONObject().put("googleSearch", JSONObject()))
            )
        }
        root.put(
            "generationConfig",
            JSONObject().put(
                "thinkingConfig",
                JSONObject().put("thinkingLevel", thinkingLevel)
            )
        )
        return root.toString()
    }

    private suspend fun executeHttpSearchStream(
        apiKey: String,
        attempt: ModelAttempt,
        prompt: String,
        query: String,
        enableGoogleSearchTool: Boolean,
        isLiveWebGrounded: Boolean,
        groundingNote: String?,
        onPartialText: (String) -> Unit
    ): GroundedSearchAnswer = withContext(Dispatchers.IO) {
        val url = "$GEMINI_API_BASE_URL/${attempt.modelName}:streamGenerateContent?alt=sse"
        val payload = buildRequestJson(
            prompt = prompt,
            thinkingLevel = attempt.thinkingLevel,
            enableGoogleSearchTool = enableGoogleSearchTool
        )
        val request = Request.Builder()
            .url(url)
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept", "text/event-stream")
            .addHeader("x-goog-api-key", apiKey)
            .post(payload.toRequestBody(JSON_MEDIA_TYPE))
            .build()

        val call = httpClient.newCall(request)
        val accumulated = StringBuilder()
        val webQueries = linkedSetOf<String>()
        val citationsMap = linkedMapOf<String, SearchCitation>()
        var entryPointHtml: String? = null

        try {
            call.execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string().orEmpty()
                    Log.w(TAG, "Gemini HTTP ${response.code} on ${attempt.modelName}: $errorBody")
                    throw parseApiError(response.code, errorBody)
                }

                val body = response.body ?: throw IOException("Empty HTTP response body from Gemini API.")
                val source = body.source()

                while (true) {
                    currentCoroutineContext().ensureActive()
                    val line = source.readUtf8Line() ?: break
                    if (!line.startsWith("data:")) continue
                    val jsonPayload = line.removePrefix("data:").trim()
                    if (jsonPayload.isEmpty() || jsonPayload == "[DONE]") continue

                    runCatching {
                        val root = JSONObject(jsonPayload)
                        val candidates = root.optJSONArray("candidates") ?: return@runCatching
                        val candidate = candidates.optJSONObject(0) ?: return@runCatching

                        val content = candidate.optJSONObject("content")
                        val parts = content?.optJSONArray("parts")
                        if (parts != null) {
                            var appended = false
                            for (i in 0 until parts.length()) {
                                val part = parts.optJSONObject(i) ?: continue
                                if (part.optBoolean("thought", false)) continue
                                val delta = part.optString("text", "")
                                if (delta.isNotEmpty()) {
                                    accumulated.append(delta)
                                    appended = true
                                }
                            }
                            if (appended) {
                                onPartialText(accumulated.toString())
                            }
                        }

                        val grounding = candidate.optJSONObject("groundingMetadata")
                        if (grounding != null) {
                            val queriesArray = grounding.optJSONArray("webSearchQueries")
                            if (queriesArray != null) {
                                for (i in 0 until queriesArray.length()) {
                                    val q = queriesArray.optString(i).trim()
                                    if (q.isNotEmpty()) webQueries.add(q)
                                }
                            }
                            val chunksArray = grounding.optJSONArray("groundingChunks")
                            if (chunksArray != null) {
                                for (i in 0 until chunksArray.length()) {
                                    val web = chunksArray.optJSONObject(i)?.optJSONObject("web") ?: continue
                                    val uri = web.optString("uri").trim()
                                    if (uri.isNotEmpty()) {
                                        val title = web.optString("title").trim().ifEmpty { uri }
                                        citationsMap[uri] = SearchCitation(title = title, uri = uri)
                                    }
                                }
                            }
                            val rendered = grounding.optJSONObject("searchEntryPoint")
                                ?.optString("renderedContent")
                                ?.trim()
                            if (!rendered.isNullOrEmpty()) {
                                entryPointHtml = rendered
                            }
                        }
                    }.onFailure { parseErr ->
                        Log.w(TAG, "Ignoring malformed SSE chunk from Gemini stream", parseErr)
                    }
                }
            }
        } catch (e: CancellationException) {
            call.cancel()
            throw e
        }

        val finalAnswer = accumulated.toString().trim()
        if (finalAnswer.isBlank()) {
            throw IllegalStateException("Search returned an empty answer. Please try rephrasing your question.")
        }

        GroundedSearchAnswer(
            query = query,
            answerText = finalAnswer,
            searchQueriesUsed = webQueries.toList(),
            citations = citationsMap.values.toList(),
            searchEntryPointHtml = entryPointHtml,
            isLiveWebGrounded = isLiveWebGrounded,
            groundingNote = groundingNote
        )
    }

    private suspend fun runWithFallback(
        apiKey: String,
        prompt: String,
        query: String,
        enableGoogleSearchTool: Boolean,
        isLiveWebGrounded: Boolean,
        groundingNote: String?,
        onPartialText: (String) -> Unit
    ): GroundedSearchAnswer {
        val primary = ModelAttempt(PRIMARY_MODEL, "LOW", PRIMARY_TIMEOUT_MS)
        val fallback = ModelAttempt(FALLBACK_MODEL, "MINIMAL", FALLBACK_TIMEOUT_MS)

        try {
            return withTimeout(primary.timeoutMs) {
                executeHttpSearchStream(
                    apiKey = apiKey,
                    attempt = primary,
                    prompt = prompt,
                    query = query,
                    enableGoogleSearchTool = enableGoogleSearchTool,
                    isLiveWebGrounded = isLiveWebGrounded,
                    groundingNote = groundingNote,
                    onPartialText = onPartialText
                )
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary direct Gemini search timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientHttpFailure(e)) throw e
            Log.w(TAG, "Primary direct Gemini search hit recoverable error; falling back", e)
        }

        return withTimeout(fallback.timeoutMs) {
            executeHttpSearchStream(
                apiKey = apiKey,
                attempt = fallback,
                prompt = prompt,
                query = query,
                enableGoogleSearchTool = enableGoogleSearchTool,
                isLiveWebGrounded = isLiveWebGrounded,
                groundingNote = groundingNote,
                onPartialText = onPartialText
            )
        }
    }

    suspend fun searchLiveStreaming(
        query: String,
        regionHint: String,
        language: AppLanguage,
        onPartialText: (String) -> Unit
    ): GroundedSearchAnswer {
        val apiKey = readValidatedApiKey()
        val langLabel = when (language) {
            AppLanguage.ENGLISH -> "English"
            AppLanguage.HINDI -> "Hindi (Devanagari script)"
            AppLanguage.TELUGU -> "Telugu"
        }
        val groundedPrompt =
            "Farmer's Region: $regionHint. Answer in $langLabel. Use live Google Search for up-to-date facts.\nQuestion: $query"

        return try {
            runWithFallback(
                apiKey = apiKey,
                prompt = groundedPrompt,
                query = query,
                enableGoogleSearchTool = true,
                isLiveWebGrounded = true,
                groundingNote = null,
                onPartialText = onPartialText
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isSearchToolOrConfigRejection(e)) throw e
            Log.w(TAG, "Google Search tool rejected by Gemini API; falling back to direct AI answer", e)
            val advisorPrompt =
                "Farmer's Region: $regionHint. Answer in $langLabel. Give accurate practical farming guidance.\nQuestion: $query"
            val fallbackNote =
                "Live web grounding was unavailable for this API request, so Agro Buddy provided a direct Gemini answer. Tap \"Explore Full Results on Google Search\" below for live web links."
            runWithFallback(
                apiKey = apiKey,
                prompt = advisorPrompt,
                query = query,
                enableGoogleSearchTool = false,
                isLiveWebGrounded = false,
                groundingNote = fallbackNote,
                onPartialText = onPartialText
            )
        }
    }

    suspend fun chatWithoutGoogleStreaming(
        history: List<Pair<String, String>>,
        question: String,
        regionHint: String,
        language: AppLanguage,
        onPartialText: (String) -> Unit
    ): String {
        val apiKey = readValidatedApiKey()
        val langLabel = when (language) {
            AppLanguage.ENGLISH -> "English"
            AppLanguage.HINDI -> "Hindi (Devanagari script)"
            AppLanguage.TELUGU -> "Telugu"
        }
        val chatSystemPrompt =
            "You are Agro Buddy Chat, a helpful agricultural expert for Indian farmers and gardeners. " +
                "Answer directly using your knowledge WITHOUT calling web search. " +
                "Give practical steps, numbers, organic & chemical options, and safety tips in simple farmer-friendly $langLabel. " +
                "If the user asks for today's live market price, real-time news, exact current weather, or latest 2026 policy dates that require live web search, " +
                "still give the best general guidance and end with a single short line: 'Tip: Tap Search Google below for live verified updates.'"

        val contentsArray = JSONArray()
        history.takeLast(8).forEach { (role, text) ->
            if (text.isNotBlank()) {
                contentsArray.put(
                    JSONObject()
                        .put("role", if (role == "assistant") "model" else "user")
                        .put("parts", JSONArray().put(JSONObject().put("text", text)))
                )
            }
        }
        contentsArray.put(
            JSONObject()
                .put("role", "user")
                .put(
                    "parts",
                    JSONArray().put(
                        JSONObject().put(
                            "text",
                            "Farmer Region: $regionHint. Answer in $langLabel.\nQuestion: $question"
                        )
                    )
                )
        )

        val attempt = ModelAttempt(PRIMARY_MODEL, "LOW", PRIMARY_TIMEOUT_MS)
        val fallbackAttempt = ModelAttempt(FALLBACK_MODEL, "MINIMAL", FALLBACK_TIMEOUT_MS)

        return try {
            withTimeout(attempt.timeoutMs) {
                executeChatStream(apiKey, attempt, chatSystemPrompt, contentsArray, onPartialText)
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            withTimeout(fallbackAttempt.timeoutMs) {
                executeChatStream(apiKey, fallbackAttempt, chatSystemPrompt, contentsArray, onPartialText)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientHttpFailure(e)) throw e
            withTimeout(fallbackAttempt.timeoutMs) {
                executeChatStream(apiKey, fallbackAttempt, chatSystemPrompt, contentsArray, onPartialText)
            }
        }
    }

    private suspend fun executeChatStream(
        apiKey: String,
        attempt: ModelAttempt,
        systemPrompt: String,
        contentsArray: JSONArray,
        onPartialText: (String) -> Unit
    ): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
            .put(
                "system_instruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
            )
            .put("contents", contentsArray)
            .put(
                "generationConfig",
                JSONObject().put(
                    "thinkingConfig",
                    JSONObject().put("thinkingLevel", attempt.thinkingLevel)
                )
            )

        val request = Request.Builder()
            .url("$GEMINI_API_BASE_URL/${attempt.modelName}:streamGenerateContent?alt=sse")
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept", "text/event-stream")
            .addHeader("x-goog-api-key", apiKey)
            .post(root.toString().toRequestBody(JSON_MEDIA_TYPE))
            .build()

        val call = httpClient.newCall(request)
        val accumulated = StringBuilder()

        try {
            call.execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string().orEmpty()
                    throw parseApiError(response.code, errorBody)
                }
                val source = response.body?.source() ?: throw IOException("Empty response body.")
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val line = source.readUtf8Line() ?: break
                    if (!line.startsWith("data:")) continue
                    val jsonPayload = line.removePrefix("data:").trim()
                    if (jsonPayload.isEmpty() || jsonPayload == "[DONE]") continue
                    runCatching {
                        val obj = JSONObject(jsonPayload)
                        val parts = obj.optJSONArray("candidates")
                            ?.optJSONObject(0)
                            ?.optJSONObject("content")
                            ?.optJSONArray("parts")
                        if (parts != null) {
                            var appended = false
                            for (i in 0 until parts.length()) {
                                val p = parts.optJSONObject(i) ?: continue
                                if (p.optBoolean("thought", false)) continue
                                val delta = p.optString("text", "")
                                if (delta.isNotEmpty()) {
                                    accumulated.append(delta)
                                    appended = true
                                }
                            }
                            if (appended) onPartialText(accumulated.toString())
                        }
                    }
                }
            }
        } catch (e: CancellationException) {
            call.cancel()
            throw e
        }

        val finalText = accumulated.toString().trim()
        if (finalText.isBlank()) {
            throw IllegalStateException("Chat returned an empty reply. Please try rephrasing.")
        }
        finalText
    }

    companion object {
        private val LIVE_INFO_KEYWORDS = listOf(
            "today", "latest", "current", "news", "rate", "price", "msp",
            "installment", "status", "2025", "2026", "2027", "live", "update",
            "subsidy amount", "deadline", "scheme date", "outbreak", "forecast"
        )

        fun shouldSuggestWebSearch(question: String, answer: String = ""): Boolean {
            val q = question.lowercase()
            val a = answer.lowercase()
            return LIVE_INFO_KEYWORDS.any { it in q } ||
                "search google" in a ||
                "live update" in a ||
                "real-time" in a
        }
    }
}
