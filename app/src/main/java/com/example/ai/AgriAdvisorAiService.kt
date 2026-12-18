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
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "AgriAdvisorAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val ADVISOR_TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val ADVISOR_NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val ADVISOR_TRANSIENT_PHRASES = listOf(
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

/**
 * Shared Firebase AI Logic advisor powering:
 * 1. Voice-First Field Assistant (hands-free voice Q&A in EN/HI/TE)
 * 2. Livestock Veterinary First-Aid Assistant
 * 3. Custom Crop Rotation & Intercropping AI Planner
 */
class AgriAdvisorAiService {

    private fun createAdvisorModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "You are Agro Buddy, a practical Indian agricultural and livestock field advisor. " +
                        "Give clear, spoken-friendly, concise advice in short actionable sentences or bullet points. " +
                        "Always keep safety first (safe dosage, protective gear, and calling a local veterinary doctor for serious animal symptoms). " +
                        "Avoid markdown stars or heavy symbols so answers sound natural when read aloud via Text-to-Speech."
                )
            }
        )

    private val primaryModel by lazy {
        createAdvisorModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createAdvisorModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || ADVISOR_NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) {
                return false
            }
            return ADVISOR_TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                ADVISOR_TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary advisor timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary advisor hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun languageInstruction(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> "English"
        AppLanguage.HINDI -> "Hindi (Devanagari script)"
        AppLanguage.TELUGU -> "Telugu"
    }

    suspend fun askVoiceAssistantStreaming(
        question: String,
        districtName: String,
        weatherSummary: String,
        language: AppLanguage,
        onPartialText: (String) -> Unit
    ): String {
        val prompt = buildString {
            appendLine("Respond in ${languageInstruction(language)}.")
            appendLine("Location: $districtName. Weather right now: $weatherSummary.")
            appendLine("Keep answer concise (4 to 6 short spoken sentences) so it sounds natural when read aloud.")
            appendLine("Farmer asks: $question")
        }
        return streamText(prompt, onPartialText)
    }

    suspend fun askLivestockHealthStreaming(
        animalType: String,
        symptoms: String,
        language: AppLanguage,
        onPartialText: (String) -> Unit
    ): String {
        val prompt = buildString {
            appendLine("Respond in ${languageInstruction(language)}.")
            appendLine("Animal type: $animalType.")
            appendLine("Farmer reports symptoms: $symptoms")
            appendLine("Provide: 1) Likely causes, 2) Immediate safe home/first-aid care, 3) Clear warning signs to call a government veterinary doctor immediately.")
        }
        return streamText(prompt, onPartialText)
    }

    suspend fun askCustomRotationStreaming(
        previousCrop: String,
        soilName: String,
        districtName: String,
        language: AppLanguage,
        onPartialText: (String) -> Unit
    ): String {
        val prompt = buildString {
            appendLine("Respond in ${languageInstruction(language)}.")
            appendLine("Region: $districtName. Soil: $soilName. Previous harvested crop: $previousCrop.")
            appendLine("Recommend the best next-season crop rotation and 1 profitable intercrop combination with soil health and pest-break reasons in 5 short bullet points.")
        }
        return streamText(prompt, onPartialText)
    }

    private suspend fun streamText(
        prompt: String,
        onPartialText: (String) -> Unit
    ): String = runWithFallback { model ->
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onPartialText(buffer.toString())
            }
        }
        val finalText = buffer.toString().trim()
        if (finalText.isBlank()) {
            throw IllegalStateException("AI assistant returned an empty answer. Please try again.")
        }
        finalText
    }
}
