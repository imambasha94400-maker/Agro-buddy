package com.example.ai

import android.util.Log
import com.example.data.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "AgriSearchAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val SEARCH_TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val SEARCH_AUTH_HTTP_REGEX = Regex("\\b(?:401|403)\\b")
private val SEARCH_TOOL_UNSUPPORTED_REGEX = Regex("\\b400\\b")
private val SEARCH_TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)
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
    "permission",
    "invalid argument",
    "invalid_argument",
    "serializ",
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

class AgriSearchAiService {

    private fun createSearchModel(
        modelName: String,
        level: ThinkingLevel,
        enableGoogleSearchTool: Boolean
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            tools = if (enableGoogleSearchTool) listOf(Tool.googleSearch()) else null,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "You are Agro Buddy Live Search, an agricultural search assistant for Indian farmers. " +
                        "Provide accurate, practical answers on crop prices, MSP rates, government schemes (like PM-KISAN and PMFBY), weather advisories, pest outbreaks, fertilizers, and modern farming techniques. " +
                        "Keep answers well-structured with short bullet points, clear practical numbers, and simple farmer-friendly wording."
                )
            }
        )

    private val primarySearchModel by lazy {
        createSearchModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW, enableGoogleSearchTool = true)
    }

    private val fallbackSearchModel by lazy {
        createSearchModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL, enableGoogleSearchTool = true)
    }

    private val primaryAdvisorFallbackModel by lazy {
        createSearchModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW, enableGoogleSearchTool = false)
    }

    private val secondaryAdvisorFallbackModel by lazy {
        createSearchModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL, enableGoogleSearchTool = false)
    }

    private fun isAppCheckOrAuthFailure(e: Exception): Boolean {
        val message = e.message.orEmpty().lowercase()
        return "app check" in message ||
            "appcheck" in message ||
            "attestation" in message ||
            SEARCH_AUTH_HTTP_REGEX.containsMatchIn(message)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (isAppCheckOrAuthFailure(e)) return false
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        val message = e.message.orEmpty().lowercase()
        if (e is ServerException) {
            return SEARCH_TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                SEARCH_TRANSIENT_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private fun isSearchToolOrStreamRejection(e: Exception): Boolean {
        if (isAppCheckOrAuthFailure(e)) return false
        val message = e.message.orEmpty().lowercase()
        return SEARCH_TOOL_UNSUPPORTED_REGEX.containsMatchIn(message) ||
            SEARCH_TOOL_REJECTION_PHRASES.any { phrase -> phrase in message } ||
            e is IllegalStateException
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary search model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e) && e !is IllegalStateException) {
                throw e
            }
            Log.w(TAG, "Primary search model hit recoverable error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun executeSearchStream(
        model: GenerativeModel,
        prompt: String,
        query: String,
        isLiveWebGrounded: Boolean,
        groundingNote: String?,
        onPartialText: (String) -> Unit
    ): GroundedSearchAnswer {
        val accumulated = StringBuilder()
        val webQueries = linkedSetOf<String>()
        val citationsMap = linkedMapOf<String, SearchCitation>()
        var entryPointHtml: String? = null

        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                accumulated.append(delta)
                onPartialText(accumulated.toString())
            }
            runCatching {
                val grounding = chunk.candidates.firstOrNull()?.groundingMetadata
                if (grounding != null) {
                    webQueries.addAll(grounding.webSearchQueries)
                    grounding.groundingChunks.forEach { gChunk ->
                        val web = gChunk.web
                        val uri = web?.uri
                        if (!uri.isNullOrBlank()) {
                            val title = web.title?.takeIf { it.isNotBlank() } ?: uri
                            citationsMap[uri] = SearchCitation(title = title, uri = uri)
                        }
                    }
                    val rendered = grounding.searchEntryPoint?.renderedContent
                    if (!rendered.isNullOrBlank()) {
                        entryPointHtml = rendered
                    }
                }
            }.onFailure { metadataErr ->
                Log.w(TAG, "Ignoring partial grounding metadata chunk issue", metadataErr)
            }
        }

        val finalAnswer = accumulated.toString().trim()
        if (finalAnswer.isBlank()) {
            throw IllegalStateException("Search returned an empty answer. Please try rephrasing your question.")
        }

        return GroundedSearchAnswer(
            query = query,
            answerText = finalAnswer,
            searchQueriesUsed = webQueries.toList(),
            citations = citationsMap.values.toList(),
            searchEntryPointHtml = entryPointHtml,
            isLiveWebGrounded = isLiveWebGrounded,
            groundingNote = groundingNote
        )
    }

    suspend fun searchLiveStreaming(
        query: String,
        regionHint: String,
        language: AppLanguage,
        onPartialText: (String) -> Unit
    ): GroundedSearchAnswer {
        val langLabel = when (language) {
            AppLanguage.ENGLISH -> "English"
            AppLanguage.HINDI -> "Hindi (Devanagari script)"
            AppLanguage.TELUGU -> "Telugu"
        }
        val groundedPrompt = "Farmer's Region: $regionHint. Answer in $langLabel. Use live Google Search for up-to-date facts.\nQuestion: $query"

        return try {
            runWithFallback(primarySearchModel, fallbackSearchModel) { model ->
                executeSearchStream(
                    model = model,
                    prompt = groundedPrompt,
                    query = query,
                    isLiveWebGrounded = true,
                    groundingNote = null,
                    onPartialText = onPartialText
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isSearchToolOrStreamRejection(e)) {
                throw e
            }
            Log.w(TAG, "Google Search grounding tool unavailable; falling back to standard AI advisor", e)
            val advisorPrompt = "Farmer's Region: $regionHint. Answer in $langLabel. Give accurate practical farming guidance.\nQuestion: $query"
            val fallbackNote = "Live web grounding was unavailable on this backend, so Agro Buddy provided a direct AI answer. Tap \"Explore Full Results on Google Search\" below for live web links."
            runWithFallback(primaryAdvisorFallbackModel, secondaryAdvisorFallbackModel) { model ->
                executeSearchStream(
                    model = model,
                    prompt = advisorPrompt,
                    query = query,
                    isLiveWebGrounded = false,
                    groundingNote = fallbackNote,
                    onPartialText = onPartialText
                )
            }
        }
    }
}
