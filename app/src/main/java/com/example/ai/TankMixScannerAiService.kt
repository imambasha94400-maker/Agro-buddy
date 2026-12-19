package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.AppLanguage
import com.example.data.TankMixPresetPair
import com.example.data.TankMixResult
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

private const val TAG = "TankMixAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TANKMIX_TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val TANKMIX_NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TANKMIX_TRANSIENT_PHRASES = listOf(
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

val COMMON_TANK_MIX_PRESETS = listOf(
    TankMixPresetPair("tm_1", "Neem Oil + Imidacloprid", "Neem Oil (Azadirachtin 1500 ppm)", "Imidacloprid 17.8% SL"),
    TankMixPresetPair("tm_2", "Carbendazim + Mancozeb", "Carbendazim 50% WP", "Mancozeb 75% WP"),
    TankMixPresetPair("tm_3", "Copper Oxychloride + Urea", "Copper Oxychloride 50% WP", "Foliar Urea"),
    TankMixPresetPair("tm_4", "Sulphur + Neem/Mineral Oil", "Wettable Sulphur 80% WP", "Neem / Horticultural Oil"),
    TankMixPresetPair("tm_5", "Bordeaux + Chlorpyrifos", "Bordeaux Mixture (Alkaline)", "Chlorpyrifos 20% EC"),
    TankMixPresetPair("tm_6", "Trichoderma + Chemical Fungicide", "Trichoderma viride (Bio)", "Carbendazim / Copper Fungicide"),
    TankMixPresetPair("tm_7", "Calcium Nitrate + 0-52-34", "Calcium Nitrate", "Mono Potassium Phosphate (0-52-34)"),
    TankMixPresetPair("tm_8", "Calcium Nitrate + Boron", "Calcium Nitrate", "Solubor / Chelated Boron"),
    TankMixPresetPair("tm_9", "Emamectin + Mancozeb", "Emamectin Benzoate 5% SG", "Mancozeb 75% WP"),
    TankMixPresetPair("tm_10", "Chlorantraniliprole + Azoxystrobin", "Chlorantraniliprole 18.5% SC", "Azoxystrobin 23% SC"),
    TankMixPresetPair("tm_11", "Copper + Streptocycline", "Copper Oxychloride 50% WP", "Streptocycline (Bactericide)"),
    TankMixPresetPair("tm_12", "Glyphosate + Muddy Water", "Glyphosate 41% SL", "Hard / Muddy Canal Water")
)

class TankMixScannerAiService {

    private val tankMixSchema = Schema.obj(
        properties = mapOf(
            "chemicalA" to Schema.string(description = "Active ingredient / product name of Chemical A"),
            "chemicalB" to Schema.string(description = "Active ingredient / product name of Chemical B or safe partner advice"),
            "compatibilityStatus" to Schema.enumeration(
                values = listOf("SAFE", "CAUTION", "INCOMPATIBLE"),
                description = "Overall tank-mix compatibility status"
            ),
            "compatibilityTitle" to Schema.string(description = "Short 3-6 word headline verdict"),
            "compatibilitySummary" to Schema.string(description = "Clear explanation of why these chemicals are safe, need caution, or must never be mixed"),
            "chemicalRisks" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 chemical/crop risks: phytotoxicity, leaf burn, precipitation/clogged nozzle, alkaline hydrolysis, or bio-agent kill"
            ),
            "mixingOrderSteps" to Schema.array(
                items = Schema.string(),
                description = "3 to 4 WALES tank-mixing order steps (WP/WDG first, liquids/EC next, adjuvants/oils last) or separate-spray schedule if incompatible"
            ),
            "jarTestSteps" to Schema.array(
                items = Schema.string(),
                description = "3 simple bottle jar-test steps farmers can do with 1L water before filling the sprayer"
            ),
            "safetyAndPhiNotes" to Schema.string(description = "Water pH guidance, sprayer cleaning, PPE, and Pre-Harvest Interval (PHI) waiting days"),
            "organicSaferOption" to Schema.string(description = "Low-risk organic/bio alternative or safest single-spray replacement"),
            "farmerSummary" to Schema.string(description = "Short 2-sentence spoken summary ready for Text-to-Speech")
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = tankMixSchema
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
                    "You are an expert Indian agricultural chemist and plant-protection specialist. " +
                        "Evaluate pesticide, fungicide, herbicide, foliar fertilizer, and bio-agent tank-mix compatibility and bottle labels accurately. " +
                        "Never approve dangerous alkaline mixes (e.g., Bordeaux/lime + organophosphates, Sulphur + oils causing leaf burn, Chemical fungicides + live Trichoderma/Pseudomonas, Copper + Urea scorching, or Glyphosate + muddy/hard water deactivation). " +
                        "Always explain WALES mixing order (Wettable Powders/Granules -> Agitate -> Liquid/Suspension -> Emulsifiable Concentrates -> Surfactants/Oils) and practical 1-liter jar test steps."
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
            if ("app check" in message || TANKMIX_NON_TRANSIENT_HTTP_REGEX.containsMatchIn(message)) {
                return false
            }
            return TANKMIX_TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                TANKMIX_TRANSIENT_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary tank-mix model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary tank-mix model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun analyzeBottleLabelAndMix(
        bitmap: Bitmap,
        partnerChemical: String?,
        cropContext: String?,
        language: AppLanguage
    ): TankMixResult {
        val scaled = scaleBitmapSafely(bitmap, 1024)
        val langName = languagePromptName(language)
        val partnerClause = if (!partnerChemical.isNullOrBlank()) {
            "Check if the scanned chemical on this bottle/packet label is safe to tank-mix with: '$partnerChemical'."
        } else {
            "Read the active ingredient(s) from this bottle/packet label, identify its chemical class and pH sensitivity, and in chemicalB summarize its safest compatible tank-mix partners vs chemicals to strictly avoid."
        }
        val cropClause = if (!cropContext.isNullOrBlank()) "Target crop: $cropContext." else ""

        val prompt = content {
            image(scaled)
            text(
                "Inspect this pesticide, fungicide, herbicide, or fertilizer bottle/packet label. $partnerClause $cropClause " +
                    "Return all text fields in $langName, keeping compatibilityStatus strictly one of: SAFE, CAUTION, INCOMPATIBLE."
            )
        }
        return executeAndParse(prompt)
    }

    suspend fun checkTwoChemicalsCompatibility(
        chemicalA: String,
        chemicalB: String,
        cropContext: String?,
        language: AppLanguage
    ): TankMixResult {
        val langName = languagePromptName(language)
        val cropClause = if (!cropContext.isNullOrBlank()) "Target crop: $cropContext." else ""
        val prompt = content {
            text(
                "Check tank-mix compatibility between Chemical A: '$chemicalA' and Chemical B: '$chemicalB'. $cropClause " +
                    "Write all descriptive values in $langName, keeping compatibilityStatus strictly one of: SAFE, CAUTION, INCOMPATIBLE."
            )
        }
        return executeAndParse(prompt)
    }

    private suspend fun executeAndParse(prompt: com.google.firebase.ai.type.Content): TankMixResult {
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
            throw IllegalStateException("Tank-mix advisor returned an empty response. Please retry.")
        }

        val json = JSONObject(jsonString)
        return TankMixResult(
            chemicalA = json.optString("chemicalA", "Chemical A"),
            chemicalB = json.optString("chemicalB", "Chemical B"),
            compatibilityStatus = json.optString("compatibilityStatus", "CAUTION"),
            compatibilityTitle = json.optString("compatibilityTitle", "Jar Test Recommended"),
            compatibilitySummary = json.optString("compatibilitySummary", ""),
            chemicalRisks = json.optJSONArray("chemicalRisks").toStringList(),
            mixingOrderSteps = json.optJSONArray("mixingOrderSteps").toStringList(),
            jarTestSteps = json.optJSONArray("jarTestSteps").toStringList(),
            safetyAndPhiNotes = json.optString("safetyAndPhiNotes", ""),
            organicSaferOption = json.optString("organicSaferOption", ""),
            farmerSummary = json.optString("farmerSummary", "")
        )
    }

    private fun languagePromptName(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> "English"
        AppLanguage.HINDI -> "Hindi (Devanagari script)"
        AppLanguage.TELUGU -> "Telugu"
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
