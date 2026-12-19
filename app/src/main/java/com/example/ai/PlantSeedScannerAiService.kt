package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.AppLanguage
import com.example.data.PlantSeedScanResult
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
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.roundToInt

private const val TAG = "PlantSeedScannerAi"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val SCANNER_TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val SCANNER_NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val SCANNER_TRANSIENT_PHRASES = listOf(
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
 * Multimodal Firebase AI Logic service for scanning any plant, seed, grain, or vegetable
 * and returning recommended chemicals, ideal growing medium/soil, environmental conditions,
 * and a checklist of required tools and materials.
 */
class PlantSeedScannerAiService {

    private val scanSchema = Schema.obj(
        properties = mapOf(
            "identifiedName" to Schema.string(
                description = "Identified plant, seed, grain, or vegetable name (e.g., Green Chilli Seeds, Roma Tomato Plant, Groundnut Pods)"
            ),
            "itemCategory" to Schema.enumeration(
                values = listOf("Seed / Grain", "Vegetable", "Plant / Sapling", "Fruit / Herb", "Unknown"),
                description = "Category of the scanned agricultural specimen"
            ),
            "confidencePercent" to Schema.integer(
                description = "Identification confidence score from 0 to 100"
            ),
            "recommendedChemicals" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 specific chemicals, seed treatments, basal fertilizers, or crop protection sprays with exact safe dosages (e.g., Carbendazim 2g/kg, DAP 50kg/acre, Imidacloprid 0.3ml/L)"
            ),
            "organicAlternatives" to Schema.string(
                description = "Safe bio/organic seed treatment and nutrient alternatives (e.g., Trichoderma viride, Neem cake, Panchagavya with mixing ratio)"
            ),
            "growingMediumAndSoil" to Schema.string(
                description = "Where and in what medium it must grow: best soil type, ideal pH range, seedbed/raised-bed/pot/nursery tray depth and spacing"
            ),
            "requiredConditions" to Schema.array(
                items = Schema.string(),
                description = "4 to 5 exact growing conditions: temperature °C, sunlight hours, watering frequency, humidity, and best Indian season (Kharif/Rabi/Zaid)"
            ),
            "requiredItemsAndTools" to Schema.array(
                items = Schema.string(),
                description = "5 to 6 practical tools, materials, and supplies needed to grow and treat it (e.g., compost/FYM, cocopeat pro-tray, drip/sprinkler, sprayer, gloves/mask, mulch/stakes)"
            ),
            "stepByStepGrowGuide" to Schema.array(
                items = Schema.string(),
                description = "4 sequential action steps from seed/plant treatment to sowing, nurturing, and harvest"
            ),
            "farmerSummary" to Schema.string(
                description = "A clear 2-sentence spoken summary in simple farming language ready for Text-to-Speech"
            )
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = scanSchema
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
                    "You are an expert Indian agronomist and seed/horticulture specialist helping farmers scan plants, seeds, grains, or vegetables. " +
                        "When given a photo, identify it accurately and advise: (1) exact recommended seed-treatment chemicals, basal fertilizers, and protective sprays with safe water/kg dilution ratios plus protective gear reminders, " +
                        "(2) the exact soil/growing medium, pH, bed type, and spacing in which it should grow, " +
                        "(3) climate & irrigation conditions required, and (4) practical items/tools/supplies needed. " +
                        "If the image is NOT a plant, seed, grain, fruit, or vegetable, set itemCategory to 'Unknown', confidencePercent under 30, and kindly ask the farmer for a clear close-up photo of the plant, seed, or vegetable."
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
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || SCANNER_NON_TRANSIENT_HTTP_REGEX.containsMatchIn(message)) {
                return false
            }
            return SCANNER_TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                SCANNER_TRANSIENT_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary scanner model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary scanner model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun scanPlantOrSeed(
        bitmap: Bitmap,
        scanModeHint: String?,
        language: AppLanguage
    ): PlantSeedScanResult {
        val scaledBitmap = scaleBitmapSafely(bitmap, maxDimension = 1024)
        val langName = when (language) {
            AppLanguage.ENGLISH -> "English"
            AppLanguage.HINDI -> "Hindi (Devanagari script)"
            AppLanguage.TELUGU -> "Telugu"
        }
        val modeClause = if (!scanModeHint.isNullOrBlank()) {
            "The farmer selected scan focus: $scanModeHint."
        } else {
            "Auto-detect whether the photo shows seeds/grains, a vegetable, or a plant/sapling."
        }

        val prompt = content {
            image(scaledBitmap)
            text(
                "Identify this plant, seed, or vegetable photo. $modeClause " +
                    "Write all descriptive values (identifiedName, recommendedChemicals, organicAlternatives, growingMediumAndSoil, requiredConditions, requiredItemsAndTools, stepByStepGrowGuide, farmerSummary) in $langName. " +
                    "Keep itemCategory strictly one of: Seed / Grain, Vegetable, Plant / Sapling, Fruit / Herb, Unknown."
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
            throw IllegalStateException("AI scanner returned an empty response. Please try again with a clearer photo.")
        }

        val json = JSONObject(jsonString)

        return PlantSeedScanResult(
            identifiedName = json.optString("identifiedName", "Agricultural Specimen"),
            itemCategory = json.optString("itemCategory", "Plant / Sapling"),
            confidencePercent = json.optInt("confidencePercent", 80).coerceIn(0, 100),
            recommendedChemicals = json.optJSONArray("recommendedChemicals").toStringList(),
            organicAlternatives = json.optString("organicAlternatives", ""),
            growingMediumAndSoil = json.optString("growingMediumAndSoil", ""),
            requiredConditions = json.optJSONArray("requiredConditions").toStringList(),
            requiredItemsAndTools = json.optJSONArray("requiredItemsAndTools").toStringList(),
            stepByStepGrowGuide = json.optJSONArray("stepByStepGrowGuide").toStringList(),
            farmerSummary = json.optString("farmerSummary", "")
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { idx -> optString(idx).takeIf { it.isNotBlank() } }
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
