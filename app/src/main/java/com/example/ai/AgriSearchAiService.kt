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
private val SEARCH_NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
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

data class SearchCitation(
    val title: String,
    val uri: String
)

data class GroundedSearchAnswer(
    val query: String,
    val answerText: String,
    val searchQueriesUsed: List<String>,
    val citations: List<SearchCitation>,
    val searchEntryPointHtml: String?
)

class AgriSearchAiService {

    private fun createSearchModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            tools = listOf(Tool.googleSearch()),
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "You are Agro Buddy Live Search, an agricultural real-time search assistant powered by Google Search grounding. " +
                        "Use Google Search to provide accurate, up-to-date answers for farmers on crop prices, MSP rates, government schemes (like PM-KISAN, PMFBY), weather alerts, pest outbreaks, fertilizers, and modern farming techniques. " +
                        "Keep answers well-structured with short bullet points, clear practical numbers, and simple farmer-friendly wording."
                )
            }
        )

    private val primarySearchModel by lazy {
        createSearchModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackSearchModel by lazy {
        createSearchModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || SEARCH_NON_TRANSIENT_HTTP_REGEX.containsMatchIn(message)) {
                return false
            }
            return SEARCH_TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                SEARCH_TRANSIENT_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primarySearchModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary search model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary search model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackSearchModel) }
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
        val prompt = "Farmer's Region: $regionHint. Answer in $langLabel. Use live Google Search for up-to-date facts.\nQuestion: $query"

        return runWithFallback { model ->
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
                searchEntryPointHtml = entryPointHtml
            )
        }
    }
}
