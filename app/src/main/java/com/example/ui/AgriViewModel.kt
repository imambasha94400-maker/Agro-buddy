package com.example.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AgriSearchAiService
import com.example.ai.CropDoctorAiService
import com.example.ai.GroundedSearchAnswer
import com.example.ai.PlantSeedScannerAiService
import com.example.ai.TankMixScannerAiService
import com.example.data.AgriDataRepository
import com.example.data.AgriDataset
import com.example.data.AgriDistrict
import com.example.data.AppLanguage
import com.example.data.CropDiagnosisResult
import com.example.data.OfflineAgriResponder
import com.example.data.PlantSeedScanResult
import com.example.data.SoilAnalysisResult
import com.example.data.TankMixResult
import com.example.data.WeatherAdvisoryData
import com.example.network.WeatherRepository
import com.example.ui.screens.AgriChatMessage
import com.example.ui.screens.ChatSourceBadge
import com.example.util.TtsManager
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "AgriViewModel"

sealed interface DiagnosisUiState {
    data object Idle : DiagnosisUiState
    data object Analyzing : DiagnosisUiState
    data class Success(val result: CropDiagnosisResult) : DiagnosisUiState
    data class Error(val message: String) : DiagnosisUiState
}

sealed interface PlantSeedScanUiState {
    data object Idle : PlantSeedScanUiState
    data object Scanning : PlantSeedScanUiState
    data class Success(val result: PlantSeedScanResult) : PlantSeedScanUiState
    data class Error(val message: String) : PlantSeedScanUiState
}

sealed interface TankMixUiState {
    data object Idle : TankMixUiState
    data object Analyzing : TankMixUiState
    data class Success(val result: TankMixResult) : TankMixUiState
    data class Error(val message: String) : TankMixUiState
}

sealed interface LiveSearchUiState {
    data object Idle : LiveSearchUiState
    data class Loading(val query: String) : LiveSearchUiState
    data class Streaming(val query: String, val partialText: String) : LiveSearchUiState
    data class Success(val result: GroundedSearchAnswer) : LiveSearchUiState
    data class Error(val query: String, val message: String) : LiveSearchUiState
}

class AgriViewModel(application: Application) : AndroidViewModel(application) {

    private val dataRepository = AgriDataRepository(application)
    private val weatherRepository = WeatherRepository()
    private val aiService = CropDoctorAiService()
    private val plantSeedAiService = PlantSeedScannerAiService()
    private val tankMixAiService = TankMixScannerAiService()
    private val searchAiService = AgriSearchAiService()
    private val ttsManager = TtsManager(application)

    val dataset: AgriDataset = dataRepository.dataset

    // Global Language & TTS State
    private val _language = MutableStateFlow(AppLanguage.ENGLISH)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    val speakingId: StateFlow<String?> = ttsManager.speakingId

    // Home Search State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Weather & Spraying Advisory State
    private val _selectedDistrict = MutableStateFlow(dataset.districts.first())
    val selectedDistrict: StateFlow<AgriDistrict> = _selectedDistrict.asStateFlow()

    private val _weatherState = MutableStateFlow<WeatherAdvisoryData?>(null)
    val weatherState: StateFlow<WeatherAdvisoryData?> = _weatherState.asStateFlow()

    private val _isLoadingWeather = MutableStateFlow(false)
    val isLoadingWeather: StateFlow<Boolean> = _isLoadingWeather.asStateFlow()

    // Soil & Water Analyzer State
    private val _selectedSoilId = MutableStateFlow(dataset.soils.firstOrNull()?.id ?: "black_cotton")
    val selectedSoilId: StateFlow<String> = _selectedSoilId.asStateFlow()

    private val _soilPh = MutableStateFlow(6.8f)
    val soilPh: StateFlow<Float> = _soilPh.asStateFlow()

    private val _soilMoisture = MutableStateFlow(60)
    val soilMoisture: StateFlow<Int> = _soilMoisture.asStateFlow()

    private val _soilTempC = MutableStateFlow(28f)
    val soilTempC: StateFlow<Float> = _soilTempC.asStateFlow()

    private val _soilAnalysis = MutableStateFlow(
        dataRepository.analyzeSoil(_selectedSoilId.value, _soilPh.value, _soilMoisture.value, _soilTempC.value)
    )
    val soilAnalysis: StateFlow<SoilAnalysisResult> = _soilAnalysis.asStateFlow()

    // AI Crop Doctor State
    private val _selectedLeafUri = MutableStateFlow<Uri?>(null)
    val selectedLeafUri: StateFlow<Uri?> = _selectedLeafUri.asStateFlow()

    private val _selectedCropHint = MutableStateFlow<String?>(null)
    val selectedCropHint: StateFlow<String?> = _selectedCropHint.asStateFlow()

    private val _diagnosisState = MutableStateFlow<DiagnosisUiState>(DiagnosisUiState.Idle)
    val diagnosisState: StateFlow<DiagnosisUiState> = _diagnosisState.asStateFlow()

    // AI Plant, Seed & Vegetable Grow Scanner State
    private val _selectedPlantSeedUri = MutableStateFlow<Uri?>(null)
    val selectedPlantSeedUri: StateFlow<Uri?> = _selectedPlantSeedUri.asStateFlow()

    private val _selectedScanModeHint = MutableStateFlow<String?>(null)
    val selectedScanModeHint: StateFlow<String?> = _selectedScanModeHint.asStateFlow()

    private val _plantSeedScanState = MutableStateFlow<PlantSeedScanUiState>(PlantSeedScanUiState.Idle)
    val plantSeedScanState: StateFlow<PlantSeedScanUiState> = _plantSeedScanState.asStateFlow()

    // AI Pesticide Tank-Mix & Label Scanner State
    private val _selectedLabelUri = MutableStateFlow<Uri?>(null)
    val selectedLabelUri: StateFlow<Uri?> = _selectedLabelUri.asStateFlow()

    private val _tankMixState = MutableStateFlow<TankMixUiState>(TankMixUiState.Idle)
    val tankMixState: StateFlow<TankMixUiState> = _tankMixState.asStateFlow()

    // Mandi & Profit Estimator State
    private val _profitSelectedCropId = MutableStateFlow(dataset.crops.firstOrNull()?.id ?: "paddy")
    val profitSelectedCropId: StateFlow<String> = _profitSelectedCropId.asStateFlow()

    // Live Google Search Grounding State
    private val _liveSearchInput = MutableStateFlow("")
    val liveSearchInput: StateFlow<String> = _liveSearchInput.asStateFlow()

    private val _liveSearchState = MutableStateFlow<LiveSearchUiState>(LiveSearchUiState.Idle)
    val liveSearchState: StateFlow<LiveSearchUiState> = _liveSearchState.asStateFlow()

    private val _recentLiveSearches = MutableStateFlow<List<String>>(emptyList())
    val recentLiveSearches: StateFlow<List<String>> = _recentLiveSearches.asStateFlow()

    // Live Agri Chat State (No Google Search unless user taps it)
    private val _liveChatMessages = MutableStateFlow<List<AgriChatMessage>>(emptyList())
    val liveChatMessages: StateFlow<List<AgriChatMessage>> = _liveChatMessages.asStateFlow()

    private val _liveChatStreamingText = MutableStateFlow<String?>(null)
    val liveChatStreamingText: StateFlow<String?> = _liveChatStreamingText.asStateFlow()

    private val _isLiveChatBusy = MutableStateFlow(false)
    val isLiveChatBusy: StateFlow<Boolean> = _isLiveChatBusy.asStateFlow()

    // Optional User GPS Location for Google Maps
    private val _userGpsLocation = MutableStateFlow<Pair<Double, Double>?>(null)
    val userGpsLocation: StateFlow<Pair<Double, Double>?> = _userGpsLocation.asStateFlow()

    private val _locationStatusMessage = MutableStateFlow<String?>(null)
    val locationStatusMessage: StateFlow<String?> = _locationStatusMessage.asStateFlow()

    init {
        refreshWeather(_selectedDistrict.value)
    }

    fun cycleLanguage() {
        val next = when (_language.value) {
            AppLanguage.ENGLISH -> AppLanguage.HINDI
            AppLanguage.HINDI -> AppLanguage.TELUGU
            AppLanguage.TELUGU -> AppLanguage.ENGLISH
        }
        _language.value = next
        ttsManager.stop()
    }

    fun toggleSpeak(id: String, text: String) {
        ttsManager.toggleSpeak(id, text, _language.value)
    }

    fun stopSpeaking() {
        ttsManager.stop()
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Weather actions
    fun selectDistrict(district: AgriDistrict) {
        _selectedDistrict.value = district
        refreshWeather(district)
    }

    fun refreshWeather(district: AgriDistrict = _selectedDistrict.value) {
        viewModelScope.launch {
            _isLoadingWeather.value = true
            try {
                val result = weatherRepository.fetchWeatherForDistrict(district)
                _weatherState.value = result
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected weather refresh error", e)
            } finally {
                _isLoadingWeather.value = false
            }
        }
    }

    // Soil Analyzer actions
    fun updateSoilType(soilId: String) {
        _selectedSoilId.value = soilId
        recomputeSoilAnalysis()
    }

    fun updateSoilPh(ph: Float) {
        _soilPh.value = ph.coerceIn(4.0f, 9.0f)
        recomputeSoilAnalysis()
    }

    fun updateSoilMoisture(moisture: Int) {
        _soilMoisture.value = moisture.coerceIn(10, 100)
        recomputeSoilAnalysis()
    }

    fun updateSoilTemp(tempC: Float) {
        _soilTempC.value = tempC.coerceIn(10f, 45f)
        recomputeSoilAnalysis()
    }

    private fun recomputeSoilAnalysis() {
        _soilAnalysis.value = dataRepository.analyzeSoil(
            soilId = _selectedSoilId.value,
            ph = _soilPh.value,
            moisturePct = _soilMoisture.value,
            tempC = _soilTempC.value
        )
    }

    // AI Crop Doctor actions
    fun selectCropHint(hint: String?) {
        _selectedCropHint.value = if (_selectedCropHint.value == hint) null else hint
    }

    fun onLeafImageSelected(uri: Uri) {
        _selectedLeafUri.value = uri
        analyzeSelectedLeaf(uri)
    }

    fun retryLeafDiagnosis() {
        val currentUri = _selectedLeafUri.value ?: return
        analyzeSelectedLeaf(currentUri)
    }

    fun clearDiagnosis() {
        _selectedLeafUri.value = null
        _diagnosisState.value = DiagnosisUiState.Idle
        ttsManager.stop()
    }

    private fun analyzeSelectedLeaf(uri: Uri) {
        viewModelScope.launch {
            _diagnosisState.value = DiagnosisUiState.Analyzing
            try {
                val bitmap = decodeBitmapFromUri(uri)
                    ?: throw IllegalArgumentException("Could not open the selected image. Please try another photo.")
                val diagnosis = aiService.diagnoseLeaf(
                    bitmap = bitmap,
                    cropHint = _selectedCropHint.value,
                    language = _language.value
                )
                _diagnosisState.value = DiagnosisUiState.Success(diagnosis)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Leaf diagnosis timed out after fallback attempt", e)
                _diagnosisState.value = DiagnosisUiState.Error(
                    "Analysis timed out due to slow network. Please retry or check the Offline Disease Guide below."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Leaf diagnosis failed", e)
                _diagnosisState.value = DiagnosisUiState.Error(
                    e.localizedMessage ?: "Unable to analyze the image right now. Check internet connection or view the Offline Disease Guide below."
                )
            }
        }
    }

    // AI Plant, Seed & Vegetable Grow Scanner actions
    fun selectScanModeHint(hint: String?) {
        _selectedScanModeHint.value = if (_selectedScanModeHint.value == hint) null else hint
    }

    fun onPlantSeedImageSelected(uri: Uri) {
        _selectedPlantSeedUri.value = uri
        analyzeSelectedPlantOrSeed(uri)
    }

    fun retryPlantSeedScan() {
        val currentUri = _selectedPlantSeedUri.value ?: return
        analyzeSelectedPlantOrSeed(currentUri)
    }

    fun clearPlantSeedScan() {
        _selectedPlantSeedUri.value = null
        _plantSeedScanState.value = PlantSeedScanUiState.Idle
        ttsManager.stop()
    }

    private fun analyzeSelectedPlantOrSeed(uri: Uri) {
        viewModelScope.launch {
            _plantSeedScanState.value = PlantSeedScanUiState.Scanning
            try {
                val bitmap = decodeBitmapFromUri(uri)
                    ?: throw IllegalArgumentException("Could not open the selected image. Please try another photo.")
                val scanResult = plantSeedAiService.scanPlantOrSeed(
                    bitmap = bitmap,
                    scanModeHint = _selectedScanModeHint.value,
                    language = _language.value
                )
                _plantSeedScanState.value = PlantSeedScanUiState.Success(scanResult)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Plant/seed scan timed out after fallback attempt", e)
                _plantSeedScanState.value = PlantSeedScanUiState.Error(
                    "Scan timed out due to slow network. Please retry with a clear photo."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Plant/seed scan failed", e)
                _plantSeedScanState.value = PlantSeedScanUiState.Error(
                    e.localizedMessage ?: "Unable to scan the photo right now. Check internet connection and try again."
                )
            }
        }
    }

    // AI Pesticide Tank-Mix Compatibility & Label Scanner actions
    fun scanLabelForTankMix(uri: Uri, partnerChemical: String?, cropContext: String?) {
        _selectedLabelUri.value = uri
        viewModelScope.launch {
            _tankMixState.value = TankMixUiState.Analyzing
            try {
                val bitmap = decodeBitmapFromUri(uri)
                    ?: throw IllegalArgumentException("Could not open the label photo. Please try another photo.")
                val res = tankMixAiService.analyzeBottleLabelAndMix(
                    bitmap = bitmap,
                    partnerChemical = partnerChemical?.trim()?.ifBlank { null },
                    cropContext = cropContext?.trim()?.ifBlank { null },
                    language = _language.value
                )
                _tankMixState.value = TankMixUiState.Success(res)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Label tank-mix scan timed out", e)
                _tankMixState.value = TankMixUiState.Error("Label scan timed out. Please retry with a clearer label photo.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Label tank-mix scan failed", e)
                _tankMixState.value = TankMixUiState.Error(
                    e.localizedMessage ?: "Could not scan the chemical label right now."
                )
            }
        }
    }

    fun checkTankMixPair(chemicalA: String, chemicalB: String, cropContext: String?) {
        val cleanA = chemicalA.trim()
        val cleanB = chemicalB.trim()
        if (cleanA.isBlank() || cleanB.isBlank()) return
        viewModelScope.launch {
            _tankMixState.value = TankMixUiState.Analyzing
            try {
                val res = tankMixAiService.checkTwoChemicalsCompatibility(
                    chemicalA = cleanA,
                    chemicalB = cleanB,
                    cropContext = cropContext?.trim()?.ifBlank { null },
                    language = _language.value
                )
                _tankMixState.value = TankMixUiState.Success(res)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Tank-mix check timed out", e)
                _tankMixState.value = TankMixUiState.Error("Tank-mix check timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tank-mix check failed", e)
                _tankMixState.value = TankMixUiState.Error(
                    e.localizedMessage ?: "Unable to verify tank-mix compatibility right now."
                )
            }
        }
    }

    fun clearTankMix() {
        _selectedLabelUri.value = null
        _tankMixState.value = TankMixUiState.Idle
        ttsManager.stop()
    }

    private suspend fun decodeBitmapFromUri(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val resolver = getApplication<Application>().contentResolver
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(resolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            } else {
                resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to decode bitmap from URI: $uri", e)
            null
        }
    }

    fun selectProfitCrop(cropId: String) {
        _profitSelectedCropId.value = cropId
    }

    // Live Google Search Grounding actions
    fun updateLiveSearchInput(text: String) {
        _liveSearchInput.value = text
    }

    fun submitLiveGoogleSearch(customQuery: String? = null) {
        val query = (customQuery ?: _liveSearchInput.value).trim()
        if (query.isBlank()) return
        _liveSearchInput.value = query
        ttsManager.stop()

        val updatedHistory = (listOf(query) + _recentLiveSearches.value.filterNot { it.equals(query, ignoreCase = true) }).take(6)
        _recentLiveSearches.value = updatedHistory

        viewModelScope.launch {
            _liveSearchState.value = LiveSearchUiState.Loading(query)
            try {
                val result = searchAiService.searchLiveStreaming(
                    query = query,
                    regionHint = _selectedDistrict.value.name,
                    language = _language.value,
                    onPartialText = { partial ->
                        _liveSearchState.value = LiveSearchUiState.Streaming(query, partial)
                    }
                )
                _liveSearchState.value = LiveSearchUiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Live Google Search timed out after fallback attempt", e)
                _liveSearchState.value = LiveSearchUiState.Error(
                    query = query,
                    message = "Live search timed out. Tap Retry or open your query directly on Google Search below."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Live Google Search failed", e)
                _liveSearchState.value = LiveSearchUiState.Error(
                    query = query,
                    message = e.localizedMessage ?: "Could not reach live Google Search right now. You can retry or open Google.com directly."
                )
            }
        }
    }

    // Live Agri Chat actions (Direct Gemini / Offline Library — NO Google Search unless requested)
    fun sendLiveChatMessage(rawQuestion: String) {
        val question = rawQuestion.trim()
        if (question.isBlank() || _isLiveChatBusy.value) return
        ttsManager.stop()

        val historySnapshot = _liveChatMessages.value.map { msg ->
            (if (msg.isUser) "user" else "assistant") to msg.text
        }
        val userMsg = AgriChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = question
        )
        _liveChatMessages.value = _liveChatMessages.value + userMsg
        _isLiveChatBusy.value = true
        _liveChatStreamingText.value = ""

        viewModelScope.launch {
            try {
                val aiReply = searchAiService.chatWithoutGoogleStreaming(
                    history = historySnapshot,
                    question = question,
                    regionHint = "${_selectedDistrict.value.name}, ${_selectedDistrict.value.state}",
                    language = _language.value,
                    onPartialText = { partial -> _liveChatStreamingText.value = partial }
                )
                val suggestSearch = AgriSearchAiService.shouldSuggestWebSearch(question, aiReply)
                _liveChatMessages.value = _liveChatMessages.value + AgriChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = aiReply,
                    source = ChatSourceBadge.DIRECT_AI,
                    originalQuery = question,
                    suggestGoogleSearch = suggestSearch
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Direct chat unavailable; answering from offline Agro Buddy library", e)
                val offline = OfflineAgriResponder.answerFromDataset(question, dataset)
                _liveChatMessages.value = _liveChatMessages.value + AgriChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = offline.text,
                    source = ChatSourceBadge.OFFLINE_LIBRARY,
                    originalQuery = question,
                    suggestGoogleSearch = offline.suggestGoogleSearch
                )
            } finally {
                _liveChatStreamingText.value = null
                _isLiveChatBusy.value = false
            }
        }
    }

    fun clearLiveChat() {
        _liveChatMessages.value = emptyList()
        _liveChatStreamingText.value = null
        _isLiveChatBusy.value = false
        ttsManager.stop()
    }

    // Optional Coarse GPS location for Google Maps Locator
    @SuppressLint("MissingPermission")
    fun refreshUserGpsLocation() {
        val app = getApplication<Application>()
        val hasCoarse = ContextCompat.checkSelfPermission(
            app,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasCoarse) {
            _locationStatusMessage.value = "Location permission not granted. Using ${_selectedDistrict.value.name}."
            return
        }
        try {
            val locationManager = app.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            val providers = locationManager?.getProviders(true).orEmpty()
            var bestLocation: android.location.Location? = null
            for (provider in providers) {
                val loc = try {
                    locationManager?.getLastKnownLocation(provider)
                } catch (_: SecurityException) {
                    null
                }
                if (loc != null && (bestLocation == null || loc.accuracy < bestLocation.accuracy)) {
                    bestLocation = loc
                }
            }
            if (bestLocation != null) {
                _userGpsLocation.value = bestLocation.latitude to bestLocation.longitude
                _locationStatusMessage.value = "Using live GPS (${"%.3f".format(bestLocation.latitude)}, ${"%.3f".format(bestLocation.longitude)})"
            } else {
                _locationStatusMessage.value = "GPS fix unavailable right now; distances centered on ${_selectedDistrict.value.name}."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to read device location", e)
            _locationStatusMessage.value = "Using selected farming region (${_selectedDistrict.value.name})."
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
