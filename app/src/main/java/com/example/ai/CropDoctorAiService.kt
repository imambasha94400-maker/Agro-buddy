package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.AppLanguage
import com.example.data.CropDiagnosisResult
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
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
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.roundToInt

private const val TAG = "CropDoctorAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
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

class CropDoctorAiService {

    private val diagnosisSchema = Schema.obj(
        properties = mapOf(
            "diseaseName" to Schema.string(
                description = "Name of the plant disease, pest, nutrient deficiency, or 'Healthy Plant'"
            ),
            "affectedCrop" to Schema.string(
                description = "Identified crop or plant name (e.g., Tomato, Paddy, Cotton, Chilli, Unknown Crop)"
            ),
            "confidencePercent" to Schema.integer(
                description = "Diagnostic confidence score from 0 to 100"
            ),
            "severity" to Schema.enumeration(
                values = listOf("Healthy", "Low", "Moderate", "High"),
                description = "Overall severity level of the leaf condition"
            ),
            "symptomsObserved" to Schema.string(
                description = "Short, clear visual symptoms noticed on the leaf or plant"
            ),
            "organicRemedy" to Schema.string(
                description = "Practical, farmer-friendly organic or biological treatment with mixing ratio"
            ),
            "chemicalTreatment" to Schema.string(
                description = "Targeted fungicide or pesticide with safe dosage per liter/acre and safety precautions, or 'None needed' if healthy"
            ),
            "preventionSteps" to Schema.array(
                items = Schema.string(),
                description = "3 concise prevention practices for future crops"
            ),
            "farmerSummary" to Schema.string(
                description = "A simple 2-sentence spoken advisory summary easy to listen to aloud"
            )
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = diagnosisSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = buildConfig(level),
            systemInstruction = content {
                text(
                    "You are an expert agricultural plant pathologist helping farmers diagnose crop leaf diseases, pests, and nutrient deficiencies from photos. " +
                        "Be accurate, concise, safety-conscious with chemical dosages (always mention dilution per liter of water and protective gear), " +
                        "and use clear everyday farming language. If the image is not a plant or leaf, set diseaseName to 'Not a Plant Image', severity to 'Low', confidencePercent under 30, and kindly ask for a clear close-up leaf photo."
                )
            }
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun diagnoseLeaf(
        bitmap: Bitmap,
        cropHint: String?,
        language: AppLanguage
    ): CropDiagnosisResult {
        val scaledBitmap = scaleBitmapSafely(bitmap, maxDimension = 1024)
        val langName = when (language) {
            AppLanguage.ENGLISH -> "English"
            AppLanguage.HINDI -> "Hindi (Devanagari script)"
            AppLanguage.TELUGU -> "Telugu"
        }
        val hintClause = if (!cropHint.isNullOrBlank()) {
            "The farmer thinks this crop might be: $cropHint."
        } else {
            "Identify the crop from the photo if visible."
        }

        val prompt = content {
            image(scaledBitmap)
            text(
                "Analyze this crop/leaf image carefully. $hintClause " +
                    "Write the values of diseaseName, affectedCrop, symptomsObserved, organicRemedy, chemicalTreatment, preventionSteps, and farmerSummary in $langName. " +
                    "Keep severity strictly one of: Healthy, Low, Moderate, High."
            )
        }

        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty diagnosis. Please try again with a clearer leaf photo.")
        }

        val json = JSONObject(jsonString)
        val stepsArray = json.optJSONArray("preventionSteps")
        val steps = if (stepsArray != null) {
            (0 until stepsArray.length()).map { stepsArray.getString(it) }
        } else {
            emptyList()
        }

        return CropDiagnosisResult(
            diseaseName = json.optString("diseaseName", "Leaf Condition Detected"),
            affectedCrop = json.optString("affectedCrop", cropHint ?: "Crop"),
            confidencePercent = json.optInt("confidencePercent", 80).coerceIn(0, 100),
            severity = json.optString("severity", "Moderate"),
            symptomsObserved = json.optString("symptomsObserved", ""),
            organicRemedy = json.optString("organicRemedy", ""),
            chemicalTreatment = json.optString("chemicalTreatment", ""),
            preventionSteps = steps,
            farmerSummary = json.optString("farmerSummary", "")
        )
    }

    private fun scaleBitmapSafely(source: Bitmap, maxDimension: Int): Bitmap {
        val largestSide = max(source.width, source.height)
        if (largestSide <= maxDimension) return source
        val ratio = maxDimension.toFloat() / largestSide.toFloat()
        val targetW = (source.width * ratio).roundToInt().coerceAtLeast(1)
        val targetH = (source.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, targetW, targetH, true)
    }
}
