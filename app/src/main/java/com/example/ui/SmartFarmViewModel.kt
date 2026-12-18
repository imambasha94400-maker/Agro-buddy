package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AgriAdvisorAiService
import com.example.data.AppLanguage
import com.example.data.CommunityPost
import com.example.data.CropDiagnosisResult
import com.example.data.CropPlan
import com.example.data.JournalEntry
import com.example.data.KhataEntry
import com.example.data.LivestockRecord
import com.example.data.PlantSeedScanResult
import com.example.data.SchemeReminder
import com.example.data.SmartFarmRepository
import com.example.data.SoilAnalysisResult
import com.example.data.TankMixResult
import com.example.data.VoiceChatTurn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "SmartFarmViewModel"
private const val STOP_TIMEOUT_MS = 5000L

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

sealed interface AiTextState {
    data object Idle : AiTextState
    data object Loading : AiTextState
    data class Streaming(val text: String) : AiTextState
    data class Success(val text: String) : AiTextState
    data class Error(val message: String) : AiTextState
}

@OptIn(ExperimentalCoroutinesApi::class)
class SmartFarmViewModel(
    private val repository: SmartFarmRepository,
    val currentUserId: String = "local_farmer",
    private val aiAdvisor: AgriAdvisorAiService = AgriAdvisorAiService()
) : ViewModel() {

    private fun <T> Flow<T>.toCloudState(fallbackError: String): StateFlow<CloudUiState<T>> =
        this.map<T, CloudUiState<T>> { CloudUiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, fallbackError, error)
                emit(CloudUiState.Error(error.message ?: fallbackError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = CloudUiState.Loading
            )

    val cropPlansState: StateFlow<CloudUiState<List<CropPlan>>> =
        repository.observeCropPlans(currentUserId).toCloudState("Failed to load crop calendar")

    val khataState: StateFlow<CloudUiState<List<KhataEntry>>> =
        repository.observeKhataEntries(currentUserId).toCloudState("Failed to load Farm Khata")

    val journalState: StateFlow<CloudUiState<List<JournalEntry>>> =
        repository.observeJournalEntries(currentUserId).toCloudState("Failed to load Field Journal")

    val livestockState: StateFlow<CloudUiState<List<LivestockRecord>>> =
        repository.observeLivestock(currentUserId).toCloudState("Failed to load Livestock records")

    private val _communityDistrictFilter = MutableStateFlow<String?>(null)
    val communityDistrictFilter: StateFlow<String?> = _communityDistrictFilter.asStateFlow()

    val communityPostsState: StateFlow<CloudUiState<List<CommunityPost>>> =
        _communityDistrictFilter
            .flatMapLatest { district ->
                repository.observeCommunityPosts(currentUserId, district)
            }
            .toCloudState("Failed to load district board")

    val schemeRemindersState: StateFlow<CloudUiState<List<SchemeReminder>>> =
        repository.observeSchemeReminders().toCloudState("Failed to load Kisan scheme reminders")

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    // Voice-First Field Assistant State
    private val _voiceTurns = MutableStateFlow<List<VoiceChatTurn>>(emptyList())
    val voiceTurns: StateFlow<List<VoiceChatTurn>> = _voiceTurns.asStateFlow()

    private val _voiceAiState = MutableStateFlow<AiTextState>(AiTextState.Idle)
    val voiceAiState: StateFlow<AiTextState> = _voiceAiState.asStateFlow()

    // Livestock AI Vet Helper State
    private val _livestockAiState = MutableStateFlow<AiTextState>(AiTextState.Idle)
    val livestockAiState: StateFlow<AiTextState> = _livestockAiState.asStateFlow()

    // Custom Crop Rotation AI State
    private val _rotationAiState = MutableStateFlow<AiTextState>(AiTextState.Idle)
    val rotationAiState: StateFlow<AiTextState> = _rotationAiState.asStateFlow()

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun setCommunityDistrictFilter(district: String?) {
        _communityDistrictFilter.value = district
    }

    // ==================== CROP CALENDAR MUTATIONS ====================

    fun addCropPlan(
        cropId: String,
        cropName: String,
        plotName: String,
        acres: Double,
        sowingDateEpochMs: Long,
        notes: String? = null
    ) {
        viewModelScope.launch {
            val res = repository.addCropPlan(cropId, cropName, plotName, acres, sowingDateEpochMs, notes)
            _actionMessage.value = res.fold(
                onSuccess = { "Crop calendar created for $cropName ($plotName)." },
                onFailure = { it.localizedMessage ?: "Could not save crop plan." }
            )
        }
    }

    fun toggleCropStage(plan: CropPlan, stageIndex: Int) {
        val key = stageIndex.toString()
        val updated = if (key in plan.completedStages) {
            plan.completedStages - key
        } else {
            plan.completedStages + key
        }
        viewModelScope.launch {
            val res = repository.toggleCropStage(plan.id, updated)
            res.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Could not update task status."
            }
        }
    }

    fun deleteCropPlan(planId: String) {
        viewModelScope.launch {
            val res = repository.deleteCropPlan(planId)
            _actionMessage.value = res.fold(
                onSuccess = { "Crop plan removed." },
                onFailure = { it.localizedMessage ?: "Could not delete crop plan." }
            )
        }
    }

    // ==================== FARM KHATA MUTATIONS ====================

    fun addKhataEntry(
        entryType: String,
        category: String,
        cropName: String,
        amountInr: Double,
        entryDateEpochMs: Long = System.currentTimeMillis(),
        note: String? = null
    ) {
        viewModelScope.launch {
            val res = repository.addKhataEntry(entryType, category, cropName, amountInr, entryDateEpochMs, note)
            _actionMessage.value = res.fold(
                onSuccess = {
                    val label = if (entryType == "INCOME") "Income" else "Expense"
                    "$label of ₹${amountInr.toInt()} logged in Farm Khata."
                },
                onFailure = { it.localizedMessage ?: "Could not save Farm Khata entry." }
            )
        }
    }

    fun deleteKhataEntry(entryId: String) {
        viewModelScope.launch {
            val res = repository.deleteKhataEntry(entryId)
            res.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Could not delete ledger entry."
            }
        }
    }

    // ==================== FIELD JOURNAL MUTATIONS ====================

    fun saveDiagnosisToJournal(result: CropDiagnosisResult, plotName: String = "Main Field") {
        viewModelScope.launch {
            val treatment = "Organic: ${result.organicRemedy}\nChemical: ${result.chemicalTreatment}"
            val res = repository.addJournalEntry(
                entryKind = "DIAGNOSIS",
                plotName = plotName,
                cropName = result.affectedCrop,
                title = "${result.diseaseName} (${result.confidencePercent}% AI)",
                severity = result.severity,
                summary = result.symptomsObserved.ifBlank { result.farmerSummary },
                treatmentPlan = treatment
            )
            _actionMessage.value = res.fold(
                onSuccess = { "Saved diagnosis to your Field Journal." },
                onFailure = { it.localizedMessage ?: "Could not save diagnosis." }
            )
        }
    }

    fun savePlantSeedScanToJournal(result: PlantSeedScanResult, plotName: String = "Main Field") {
        viewModelScope.launch {
            val chemicals = result.recommendedChemicals.joinToString("; ")
            val items = result.requiredItemsAndTools.joinToString(", ")
            val treatment = buildString {
                if (chemicals.isNotBlank()) appendLine("Chemicals: $chemicals")
                if (result.organicAlternatives.isNotBlank()) appendLine("Organic: ${result.organicAlternatives}")
                if (items.isNotBlank()) append("Items needed: $items")
            }.trim()
            val summary = "${result.itemCategory} • Grow in: ${result.growingMediumAndSoil}".trim()
            val res = repository.addJournalEntry(
                entryKind = "DIAGNOSIS",
                plotName = plotName,
                cropName = result.identifiedName,
                title = "Grow & Input Plan: ${result.identifiedName}",
                severity = result.itemCategory,
                summary = summary,
                treatmentPlan = treatment
            )
            _actionMessage.value = res.fold(
                onSuccess = { "Saved grow & chemical plan to Field Journal." },
                onFailure = { it.localizedMessage ?: "Could not save grow plan." }
            )
        }
    }

    fun saveTankMixToJournal(result: TankMixResult, plotName: String = "Main Field") {
        viewModelScope.launch {
            val treatment = buildString {
                if (result.mixingOrderSteps.isNotEmpty()) {
                    appendLine("Order: ${result.mixingOrderSteps.joinToString(" -> ")}")
                }
                if (result.safetyAndPhiNotes.isNotBlank()) {
                    append("Safety/PHI: ${result.safetyAndPhiNotes}")
                }
            }.trim()
            val res = repository.addJournalEntry(
                entryKind = "DIAGNOSIS",
                plotName = plotName,
                cropName = "${result.chemicalA} + ${result.chemicalB}",
                title = "Tank-Mix (${result.compatibilityStatus}): ${result.compatibilityTitle}",
                severity = result.compatibilityStatus,
                summary = result.compatibilitySummary,
                treatmentPlan = treatment
            )
            _actionMessage.value = res.fold(
                onSuccess = { "Saved tank-mix check to Field Journal." },
                onFailure = { it.localizedMessage ?: "Could not save tank-mix check." }
            )
        }
    }

    fun saveSoilTestToJournal(
        soilName: String,
        ph: Float,
        moisturePct: Int,
        tempC: Float,
        analysis: SoilAnalysisResult,
        plotName: String = "Main Field"
    ) {
        viewModelScope.launch {
            val topCrops = analysis.topMatches.joinToString(", ") { it.crop.nameEn }
            val summary = "$soilName • pH ${"%.1f".format(ph)}, Moisture $moisturePct%, Temp ${tempC.toInt()}°C. ${analysis.healthSummary}"
            val treatment = "Amendments: ${analysis.amendments.joinToString("; ")}. Top crops: $topCrops"
            val res = repository.addJournalEntry(
                entryKind = "SOIL_TEST",
                plotName = plotName,
                cropName = analysis.topMatches.firstOrNull()?.crop?.nameEn ?: "Multi-Crop",
                title = "Soil Test: ${analysis.healthStatus}",
                severity = analysis.healthLevel,
                summary = summary,
                treatmentPlan = treatment
            )
            _actionMessage.value = res.fold(
                onSuccess = { "Soil test saved to your Field Journal." },
                onFailure = { it.localizedMessage ?: "Could not save soil test." }
            )
        }
    }

    fun addFieldNote(plotName: String, cropName: String, title: String, summary: String, treatmentPlan: String?) {
        viewModelScope.launch {
            val res = repository.addJournalEntry(
                entryKind = "FIELD_NOTE",
                plotName = plotName,
                cropName = cropName,
                title = title,
                severity = "Note",
                summary = summary,
                treatmentPlan = treatmentPlan
            )
            _actionMessage.value = res.fold(
                onSuccess = { "Field journal note saved." },
                onFailure = { it.localizedMessage ?: "Could not save note." }
            )
        }
    }

    fun updateJournalRecoveryStatus(entryId: String, status: String) {
        viewModelScope.launch {
            val res = repository.updateJournalRecoveryStatus(entryId, status)
            res.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Could not update status."
            }
        }
    }

    fun deleteJournalEntry(entryId: String) {
        viewModelScope.launch {
            val res = repository.deleteJournalEntry(entryId)
            res.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Could not delete journal entry."
            }
        }
    }

    // ==================== LIVESTOCK MUTATIONS & AI ====================

    fun addLivestockRecord(
        animalType: String,
        tagName: String,
        count: Long,
        avgWeightKg: Double,
        dailyMilkLiters: Double,
        lastVaccineName: String?,
        nextVaccineDueEpochMs: Long,
        healthNotes: String?
    ) {
        viewModelScope.launch {
            val res = repository.addLivestockRecord(
                animalType, tagName, count, avgWeightKg, dailyMilkLiters,
                lastVaccineName, nextVaccineDueEpochMs, healthNotes
            )
            _actionMessage.value = res.fold(
                onSuccess = { "Saved $tagName to Livestock Care." },
                onFailure = { it.localizedMessage ?: "Could not save livestock record." }
            )
        }
    }

    fun logLivestockVaccination(animalId: String, vaccineName: String, nextDueEpochMs: Long) {
        viewModelScope.launch {
            val res = repository.logLivestockVaccination(animalId, vaccineName, nextDueEpochMs)
            _actionMessage.value = res.fold(
                onSuccess = { "Vaccination updated: $vaccineName." },
                onFailure = { it.localizedMessage ?: "Could not update vaccination." }
            )
        }
    }

    fun deleteLivestockRecord(animalId: String) {
        viewModelScope.launch {
            val res = repository.deleteLivestockRecord(animalId)
            res.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Could not remove livestock record."
            }
        }
    }

    fun askLivestockVetAi(animalType: String, symptoms: String, language: AppLanguage) {
        val clean = symptoms.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            _livestockAiState.value = AiTextState.Loading
            try {
                val answer = aiAdvisor.askLivestockHealthStreaming(
                    animalType = animalType,
                    symptoms = clean,
                    language = language,
                    onPartialText = { _livestockAiState.value = AiTextState.Streaming(it) }
                )
                _livestockAiState.value = AiTextState.Success(answer)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Livestock vet AI timed out", e)
                _livestockAiState.value = AiTextState.Error("Request timed out. Please retry or contact your nearest veterinary clinic.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Livestock vet AI failed", e)
                _livestockAiState.value = AiTextState.Error(e.localizedMessage ?: "Could not reach AI advisor right now.")
            }
        }
    }

    // ==================== COMMUNITY BOARD MUTATIONS ====================

    fun createCommunityPost(
        postType: String,
        district: String,
        state: String,
        title: String,
        details: String,
        priceOrRate: String?,
        locationNote: String?
    ) {
        viewModelScope.launch {
            val res = repository.createCommunityPost(postType, district, state, title, details, priceOrRate, locationNote)
            _actionMessage.value = res.fold(
                onSuccess = { "Posted to $district Farmer Board!" },
                onFailure = { it.localizedMessage ?: "Could not publish post." }
            )
        }
    }

    fun closeCommunityPost(postId: String) {
        viewModelScope.launch {
            val res = repository.closeCommunityPost(postId)
            _actionMessage.value = res.fold(
                onSuccess = { "Post marked as closed." },
                onFailure = { it.localizedMessage ?: "Could not close post." }
            )
        }
    }

    fun deleteCommunityPost(postId: String) {
        viewModelScope.launch {
            val res = repository.deleteCommunityPost(postId)
            res.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Could not delete post."
            }
        }
    }

    // ==================== VOICE-FIRST FIELD ASSISTANT AI ====================

    fun askVoiceAssistant(
        question: String,
        districtName: String,
        weatherSummary: String,
        language: AppLanguage,
        onAnswerReadyToSpeak: (String) -> Unit
    ) {
        val clean = question.trim()
        if (clean.isBlank()) return
        val timeFmt = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val userTurn = VoiceChatTurn(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = clean,
            timestampLabel = timeFmt.format(Date())
        )
        _voiceTurns.value = _voiceTurns.value + userTurn

        viewModelScope.launch {
            _voiceAiState.value = AiTextState.Loading
            try {
                val answer = aiAdvisor.askVoiceAssistantStreaming(
                    question = clean,
                    districtName = districtName,
                    weatherSummary = weatherSummary,
                    language = language,
                    onPartialText = { _voiceAiState.value = AiTextState.Streaming(it) }
                )
                val botTurn = VoiceChatTurn(
                    id = "a_${System.currentTimeMillis()}",
                    isUser = false,
                    text = answer,
                    timestampLabel = timeFmt.format(Date())
                )
                _voiceTurns.value = _voiceTurns.value + botTurn
                _voiceAiState.value = AiTextState.Success(answer)
                onAnswerReadyToSpeak(answer)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Voice AI timed out", e)
                _voiceAiState.value = AiTextState.Error("Voice assistant timed out. Tap mic to ask again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Voice AI failed", e)
                _voiceAiState.value = AiTextState.Error(e.localizedMessage ?: "Unable to get an answer right now.")
            }
        }
    }

    fun clearVoiceConversation() {
        _voiceTurns.value = emptyList()
        _voiceAiState.value = AiTextState.Idle
    }

    // ==================== CUSTOM CROP ROTATION AI ====================

    fun askCustomRotationAi(
        previousCrop: String,
        soilName: String,
        districtName: String,
        language: AppLanguage
    ) {
        viewModelScope.launch {
            _rotationAiState.value = AiTextState.Loading
            try {
                val answer = aiAdvisor.askCustomRotationStreaming(
                    previousCrop = previousCrop,
                    soilName = soilName,
                    districtName = districtName,
                    language = language,
                    onPartialText = { _rotationAiState.value = AiTextState.Streaming(it) }
                )
                _rotationAiState.value = AiTextState.Success(answer)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Rotation AI timed out", e)
                _rotationAiState.value = AiTextState.Error("Rotation planner timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Rotation AI failed", e)
                _rotationAiState.value = AiTextState.Error(e.localizedMessage ?: "Unable to generate custom rotation plan.")
            }
        }
    }

    // ==================== KISAN GOVT SCHEME REMINDERS ====================

    fun addSchemeReminder(
        schemeId: String,
        schemeName: String,
        reminderType: String,
        remindAtEpochMs: Long,
        releaseWindowLabel: String,
        note: String?
    ) {
        viewModelScope.launch {
            val res = repository.addSchemeReminder(
                schemeId = schemeId,
                schemeName = schemeName,
                reminderType = reminderType,
                remindAtEpochMs = remindAtEpochMs,
                releaseWindowLabel = releaseWindowLabel,
                note = note
            )
            _actionMessage.value = res.fold(
                onSuccess = { "Reminder set for $schemeName." },
                onFailure = { it.localizedMessage ?: "Could not save scheme reminder." }
            )
        }
    }

    fun toggleSchemeReminderDone(reminderId: String, completed: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleSchemeReminderDone(reminderId, completed)
            res.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Could not update reminder."
            }
        }
    }

    fun deleteSchemeReminder(reminderId: String) {
        viewModelScope.launch {
            val res = repository.deleteSchemeReminder(reminderId)
            res.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Could not remove reminder."
            }
        }
    }
}
