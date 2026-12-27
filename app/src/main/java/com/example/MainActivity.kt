package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ai.configureAppCheck
import com.example.data.SmartFarmDatabase
import com.example.data.SmartFarmRepository
import com.example.notifications.FarmAlertPreferencesRepository
import com.example.notifications.FarmAlertScheduler
import com.example.notifications.FarmAlertSettings
import com.example.ui.AgriViewModel
import com.example.ui.CloudUiState
import com.example.ui.SmartFarmViewModel
import com.example.ui.screens.AgriKnowledgeHubScreen
import com.example.ui.screens.AgriSearchScreen
import com.example.ui.screens.CommunityBoardScreen
import com.example.ui.screens.CropCalendarScreen
import com.example.ui.screens.CropDoctorScreen
import com.example.ui.screens.CropEncyclopediaScreen
import com.example.ui.screens.CropRotationScreen
import com.example.ui.screens.KnowledgeHubTab
import com.example.ui.screens.LiveAgriChatScreen
import com.example.ui.screens.SeasonalCropsScreen
import com.example.ui.screens.DosageCalculatorScreen
import com.example.ui.screens.FarmAlertsScreen
import com.example.ui.screens.FarmKhataScreen
import com.example.ui.screens.FarmMapsScreen
import com.example.ui.screens.FarmReportScreen
import com.example.ui.screens.FieldJournalScreen
import com.example.ui.screens.GovtSchemesScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.IrrigationPlannerScreen
import com.example.ui.screens.LivestockCareScreen
import com.example.ui.screens.MandiProfitScreen
import com.example.ui.screens.PlantSeedScannerScreen
import com.example.ui.screens.SoilAnalyzerScreen
import com.example.ui.screens.TankMixScreen
import com.example.ui.screens.VoiceAssistantScreen
import com.example.ui.screens.WeatherAdvisoryScreen
import com.example.ui.theme.KrishiMitraTheme
import kotlinx.coroutines.launch

private const val ROUTE_HOME = "home"
private const val ROUTE_CROP_DOCTOR = "crop_doctor"
private const val ROUTE_PLANT_SEED_SCANNER = "plant_seed_scanner"
private const val ROUTE_ENCYCLOPEDIA = "encyclopedia"
private const val ROUTE_SOIL_ANALYZER = "soil_analyzer"
private const val ROUTE_WEATHER = "weather"
private const val ROUTE_MANDI_PROFIT = "mandi_profit"
private const val ROUTE_GOOGLE_SEARCH = "google_search"
private const val ROUTE_AGRI_MAPS = "agri_maps"

// 10 Agro Buddy Smart Farm Routes
private const val ROUTE_VOICE_ASSISTANT = "voice_assistant"
private const val ROUTE_CROP_CALENDAR = "crop_calendar"
private const val ROUTE_DOSAGE_CALCULATOR = "dosage_calculator"
private const val ROUTE_FARM_KHATA = "farm_khata"
private const val ROUTE_GOVT_SCHEMES = "govt_schemes"
private const val ROUTE_IRRIGATION_PLANNER = "irrigation_planner"
private const val ROUTE_CROP_ROTATION = "crop_rotation"
private const val ROUTE_FIELD_JOURNAL = "field_journal"
private const val ROUTE_COMMUNITY_BOARD = "community_board"
private const val ROUTE_LIVESTOCK_CARE = "livestock_care"
private const val ROUTE_TANK_MIX = "tank_mix"
private const val ROUTE_FARM_REPORT = "farm_report"
private const val ROUTE_FARM_ALERTS = "farm_alerts"
private const val ROUTE_LIVE_CHAT = "live_chat"
private const val ROUTE_SEASONAL_CROPS = "seasonal_crops"
private const val ROUTE_KNOWLEDGE_HUB = "knowledge_hub"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or Firebase AI calls
        configureAppCheck(this, intent)

        // STEP 2: Enable edge-to-edge layout
        enableEdgeToEdge()

        setContent {
            KrishiMitraTheme {
                KrishiMitraApp()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureAppCheck(this, intent)
    }
}

@Composable
fun KrishiMitraApp(
    viewModel: AgriViewModel = viewModel(),
    smartFarmViewModel: SmartFarmViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dao = SmartFarmDatabase.getInstance(app).smartFarmDao()
                SmartFarmViewModel(repository = SmartFarmRepository(dao))
            }
        }
    )
) {
    val navController = rememberNavController()

    val language by viewModel.language.collectAsStateWithLifecycle()
    val speakingId by viewModel.speakingId.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedDistrict by viewModel.selectedDistrict.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val isLoadingWeather by viewModel.isLoadingWeather.collectAsStateWithLifecycle()

    val selectedSoilId by viewModel.selectedSoilId.collectAsStateWithLifecycle()
    val soilPh by viewModel.soilPh.collectAsStateWithLifecycle()
    val soilMoisture by viewModel.soilMoisture.collectAsStateWithLifecycle()
    val soilTempC by viewModel.soilTempC.collectAsStateWithLifecycle()
    val soilAnalysis by viewModel.soilAnalysis.collectAsStateWithLifecycle()

    val selectedLeafUri by viewModel.selectedLeafUri.collectAsStateWithLifecycle()
    val selectedCropHint by viewModel.selectedCropHint.collectAsStateWithLifecycle()
    val diagnosisState by viewModel.diagnosisState.collectAsStateWithLifecycle()

    val selectedPlantSeedUri by viewModel.selectedPlantSeedUri.collectAsStateWithLifecycle()
    val selectedScanModeHint by viewModel.selectedScanModeHint.collectAsStateWithLifecycle()
    val plantSeedScanState by viewModel.plantSeedScanState.collectAsStateWithLifecycle()

    val selectedLabelUri by viewModel.selectedLabelUri.collectAsStateWithLifecycle()
    val tankMixState by viewModel.tankMixState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val appScope = rememberCoroutineScope()
    val alertPrefsRepo = remember(context) { FarmAlertPreferencesRepository(context) }
    val alertSettings by alertPrefsRepo.settingsFlow.collectAsStateWithLifecycle(
        initialValue = FarmAlertSettings()
    )

    LaunchedEffect(
        alertSettings.morningAlertsEnabled,
        alertSettings.alertHour,
        alertSettings.alertMinute
    ) {
        FarmAlertScheduler.syncSchedule(context, alertSettings)
    }

    val profitSelectedCropId by viewModel.profitSelectedCropId.collectAsStateWithLifecycle()

    val liveSearchInput by viewModel.liveSearchInput.collectAsStateWithLifecycle()
    val liveSearchState by viewModel.liveSearchState.collectAsStateWithLifecycle()
    val recentLiveSearches by viewModel.recentLiveSearches.collectAsStateWithLifecycle()

    val liveChatMessages by viewModel.liveChatMessages.collectAsStateWithLifecycle()
    val liveChatStreamingText by viewModel.liveChatStreamingText.collectAsStateWithLifecycle()
    val isLiveChatBusy by viewModel.isLiveChatBusy.collectAsStateWithLifecycle()

    val userGpsLocation by viewModel.userGpsLocation.collectAsStateWithLifecycle()
    val locationStatusMessage by viewModel.locationStatusMessage.collectAsStateWithLifecycle()

    // Locally persisted SmartFarmViewModel states (no login required)
    val cropPlansState by smartFarmViewModel.cropPlansState.collectAsStateWithLifecycle()
    val khataState by smartFarmViewModel.khataState.collectAsStateWithLifecycle()
    val journalState by smartFarmViewModel.journalState.collectAsStateWithLifecycle()
    val livestockState by smartFarmViewModel.livestockState.collectAsStateWithLifecycle()
    val communityPostsState by smartFarmViewModel.communityPostsState.collectAsStateWithLifecycle()
    val communityDistrictFilter by smartFarmViewModel.communityDistrictFilter.collectAsStateWithLifecycle()
    val schemeRemindersState by smartFarmViewModel.schemeRemindersState.collectAsStateWithLifecycle()
    val actionMessage by smartFarmViewModel.actionMessage.collectAsStateWithLifecycle()
    val voiceTurns by smartFarmViewModel.voiceTurns.collectAsStateWithLifecycle()
    val voiceAiState by smartFarmViewModel.voiceAiState.collectAsStateWithLifecycle()
    val livestockAiState by smartFarmViewModel.livestockAiState.collectAsStateWithLifecycle()
    val rotationAiState by smartFarmViewModel.rotationAiState.collectAsStateWithLifecycle()

    val navigateHomeCleanly: () -> Unit = {
        viewModel.stopSpeaking()
        navController.navigate(ROUTE_HOME) {
            popUpTo(ROUTE_HOME) { inclusive = true }
            launchSingleTop = true
        }
    }

    val navigateTo: (String) -> Unit = { route ->
        viewModel.stopSpeaking()
        navController.navigate(route)
    }

    val openLiveSearchWithQuery: (String?) -> Unit = { initialQuery ->
        viewModel.stopSpeaking()
        val dest = if (!initialQuery.isNullOrBlank()) {
            "$ROUTE_GOOGLE_SEARCH?query=${Uri.encode(initialQuery)}"
        } else {
            ROUTE_GOOGLE_SEARCH
        }
        navController.navigate(dest)
    }

    NavHost(
        navController = navController,
        startDestination = ROUTE_HOME
    ) {
        composable(ROUTE_HOME) {
            HomeDashboardScreen(
                dataset = viewModel.dataset,
                language = language,
                searchQuery = searchQuery,
                weather = weatherState,
                speakingId = speakingId,
                onSearchChange = viewModel::updateSearchQuery,
                onCycleLanguage = viewModel::cycleLanguage,
                onToggleSpeak = viewModel::toggleSpeak,
                onOpenCropDoctor = { navigateTo(ROUTE_CROP_DOCTOR) },
                onOpenEncyclopedia = { cropId ->
                    val dest = if (cropId != null) "$ROUTE_ENCYCLOPEDIA?cropId=$cropId" else ROUTE_ENCYCLOPEDIA
                    navigateTo(dest)
                },
                onOpenSoilAnalyzer = { navigateTo(ROUTE_SOIL_ANALYZER) },
                onOpenWeather = { navigateTo(ROUTE_WEATHER) },
                onOpenMandi = { navigateTo("$ROUTE_MANDI_PROFIT?tab=0") },
                onOpenProfit = { navigateTo("$ROUTE_MANDI_PROFIT?tab=1") },
                onOpenGoogleSearch = openLiveSearchWithQuery,
                onOpenAgriMaps = { navigateTo(ROUTE_AGRI_MAPS) },
                activeSchemeRemindersCount = (schemeRemindersState as? CloudUiState.Success)
                    ?.data?.count { !it.isCompleted } ?: 0,
                morningAlertsTimeLabel = alertSettings.formattedTimeLabel,
                morningAlertsEnabled = alertSettings.morningAlertsEnabled,
                onOpenPlantSeedScanner = { navigateTo(ROUTE_PLANT_SEED_SCANNER) },
                onOpenTankMix = { navigateTo(ROUTE_TANK_MIX) },
                onOpenVoiceAssistant = { navigateTo(ROUTE_VOICE_ASSISTANT) },
                onOpenCropCalendar = { navigateTo(ROUTE_CROP_CALENDAR) },
                onOpenDosageCalculator = { navigateTo(ROUTE_DOSAGE_CALCULATOR) },
                onOpenFarmKhata = { navigateTo(ROUTE_FARM_KHATA) },
                onOpenFarmReport = { navigateTo(ROUTE_FARM_REPORT) },
                onOpenGovtSchemes = { navigateTo(ROUTE_GOVT_SCHEMES) },
                onOpenFarmAlerts = { navigateTo(ROUTE_FARM_ALERTS) },
                onOpenIrrigationPlanner = { navigateTo(ROUTE_IRRIGATION_PLANNER) },
                onOpenCropRotation = { navigateTo(ROUTE_CROP_ROTATION) },
                onOpenFieldJournal = { navigateTo(ROUTE_FIELD_JOURNAL) },
                onOpenCommunityBoard = { navigateTo(ROUTE_COMMUNITY_BOARD) },
                onOpenLivestockCare = { navigateTo(ROUTE_LIVESTOCK_CARE) },
                onOpenLiveChat = { initialQ ->
                    val dest = if (!initialQ.isNullOrBlank()) {
                        "$ROUTE_LIVE_CHAT?query=${Uri.encode(initialQ)}"
                    } else {
                        ROUTE_LIVE_CHAT
                    }
                    navigateTo(dest)
                },
                onOpenSeasonalCrops = { navigateTo(ROUTE_SEASONAL_CROPS) },
                onOpenAgriQa = { navigateTo("$ROUTE_KNOWLEDGE_HUB?tab=0") },
                onOpenDiseaseLibrary = { navigateTo("$ROUTE_KNOWLEDGE_HUB?tab=1") }
            )
        }

        composable(ROUTE_CROP_DOCTOR) {
            CropDoctorScreen(
                crops = viewModel.dataset.crops,
                diseases = viewModel.dataset.diseases,
                language = language,
                selectedLeafUri = selectedLeafUri,
                selectedCropHint = selectedCropHint,
                diagnosisState = diagnosisState,
                speakingId = speakingId,
                onSelectCropHint = viewModel::selectCropHint,
                onLeafImageSelected = viewModel::onLeafImageSelected,
                onRetryDiagnosis = viewModel::retryLeafDiagnosis,
                onClearDiagnosis = viewModel::clearDiagnosis,
                onToggleSpeak = viewModel::toggleSpeak,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly,
                onSaveDiagnosisToJournal = { result ->
                    smartFarmViewModel.saveDiagnosisToJournal(result)
                }
            )
        }

        composable(ROUTE_PLANT_SEED_SCANNER) {
            PlantSeedScannerScreen(
                language = language,
                selectedImageUri = selectedPlantSeedUri,
                selectedModeHint = selectedScanModeHint,
                scanState = plantSeedScanState,
                speakingId = speakingId,
                onSelectModeHint = viewModel::selectScanModeHint,
                onImageSelected = viewModel::onPlantSeedImageSelected,
                onRetryScan = viewModel::retryPlantSeedScan,
                onClearScan = viewModel::clearPlantSeedScan,
                onToggleSpeak = viewModel::toggleSpeak,
                onSaveToJournal = { result ->
                    smartFarmViewModel.savePlantSeedScanToJournal(result)
                },
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(
            route = "$ROUTE_ENCYCLOPEDIA?cropId={cropId}",
            arguments = listOf(
                navArgument("cropId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val cropId = backStackEntry.arguments?.getString("cropId")
            CropEncyclopediaScreen(
                crops = viewModel.dataset.crops,
                seeds = viewModel.dataset.seeds,
                chemicals = viewModel.dataset.chemicals,
                initialCropId = cropId,
                language = language,
                speakingId = speakingId,
                onToggleSpeak = viewModel::toggleSpeak,
                onOpenProfitForCrop = { selectedId ->
                    viewModel.stopSpeaking()
                    viewModel.selectProfitCrop(selectedId)
                    navController.navigate("$ROUTE_MANDI_PROFIT?tab=1")
                },
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(ROUTE_SOIL_ANALYZER) {
            val activeSoilName = viewModel.dataset.soils.find { it.id == selectedSoilId }?.nameEn ?: "Soil Sample"
            SoilAnalyzerScreen(
                soils = viewModel.dataset.soils,
                selectedSoilId = selectedSoilId,
                ph = soilPh,
                moisturePct = soilMoisture,
                tempC = soilTempC,
                analysis = soilAnalysis,
                language = language,
                speakingId = speakingId,
                onSelectSoil = viewModel::updateSoilType,
                onPhChange = viewModel::updateSoilPh,
                onMoistureChange = viewModel::updateSoilMoisture,
                onTempChange = viewModel::updateSoilTemp,
                onOpenCropDetail = { cropId ->
                    navigateTo("$ROUTE_ENCYCLOPEDIA?cropId=$cropId")
                },
                onToggleSpeak = viewModel::toggleSpeak,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly,
                onSaveSoilTestToJournal = {
                    smartFarmViewModel.saveSoilTestToJournal(
                        soilName = activeSoilName,
                        ph = soilPh,
                        moisturePct = soilMoisture,
                        tempC = soilTempC,
                        analysis = soilAnalysis
                    )
                }
            )
        }

        composable(ROUTE_WEATHER) {
            WeatherAdvisoryScreen(
                districts = viewModel.dataset.districts,
                selectedDistrict = selectedDistrict,
                weather = weatherState,
                isLoading = isLoadingWeather,
                language = language,
                speakingId = speakingId,
                onSelectDistrict = viewModel::selectDistrict,
                onRefresh = { viewModel.refreshWeather() },
                onToggleSpeak = viewModel::toggleSpeak,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(
            route = "$ROUTE_MANDI_PROFIT?tab={tab}",
            arguments = listOf(
                navArgument("tab") {
                    type = NavType.IntType
                    defaultValue = 0
                }
            )
        ) { backStackEntry ->
            val initialTab = backStackEntry.arguments?.getInt("tab") ?: 0
            MandiProfitScreen(
                crops = viewModel.dataset.crops,
                initialTab = initialTab,
                selectedCropId = profitSelectedCropId,
                language = language,
                speakingId = speakingId,
                onSelectCrop = viewModel::selectProfitCrop,
                onToggleSpeak = viewModel::toggleSpeak,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(
            route = "$ROUTE_GOOGLE_SEARCH?query={query}",
            arguments = listOf(
                navArgument("query") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val incomingQuery = backStackEntry.arguments?.getString("query")
            LaunchedEffect(incomingQuery) {
                if (!incomingQuery.isNullOrBlank()) {
                    viewModel.submitLiveGoogleSearch(incomingQuery)
                }
            }
            AgriSearchScreen(
                searchInput = liveSearchInput,
                searchState = liveSearchState,
                recentSearches = recentLiveSearches,
                regionName = selectedDistrict.name,
                language = language,
                speakingId = speakingId,
                onInputChange = viewModel::updateLiveSearchInput,
                onSubmitSearch = viewModel::submitLiveGoogleSearch,
                onToggleSpeak = viewModel::toggleSpeak,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(ROUTE_AGRI_MAPS) {
            FarmMapsScreen(
                landmarks = viewModel.dataset.landmarks,
                districts = viewModel.dataset.districts,
                selectedDistrict = selectedDistrict,
                userGpsLocation = userGpsLocation,
                locationStatusMessage = locationStatusMessage,
                language = language,
                speakingId = speakingId,
                onSelectDistrict = viewModel::selectDistrict,
                onRequestGpsRefresh = viewModel::refreshUserGpsLocation,
                onToggleSpeak = viewModel::toggleSpeak,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        // ==================== 10 SMART FARMING SCREENS ====================

        composable(ROUTE_VOICE_ASSISTANT) {
            val summary = weatherState?.let {
                "${it.temperatureC.toInt()}°C, ${it.conditionLabel}, Humidity ${it.humidityPercent}%, Rain ${it.rainProbabilityPercent}%"
            } ?: "Clear skies, warm farming weather"
            VoiceAssistantScreen(
                districtName = selectedDistrict.name,
                weatherSummary = summary,
                voiceTurns = voiceTurns,
                voiceAiState = voiceAiState,
                language = language,
                speakingId = speakingId,
                onAskVoiceQuestion = { question, autoSpeak ->
                    smartFarmViewModel.askVoiceAssistant(
                        question = question,
                        districtName = selectedDistrict.name,
                        weatherSummary = summary,
                        language = language,
                        onAnswerReadyToSpeak = { answer ->
                            if (autoSpeak) {
                                viewModel.toggleSpeak("voice_latest", answer)
                            }
                        }
                    )
                },
                onClearConversation = {
                    viewModel.stopSpeaking()
                    smartFarmViewModel.clearVoiceConversation()
                },
                onToggleSpeak = viewModel::toggleSpeak,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(ROUTE_CROP_CALENDAR) {
            CropCalendarScreen(
                crops = viewModel.dataset.crops,
                plansState = cropPlansState,
                actionMessage = actionMessage,
                language = language,
                speakingId = speakingId,
                onAddPlan = smartFarmViewModel::addCropPlan,
                onToggleStage = smartFarmViewModel::toggleCropStage,
                onDeletePlan = smartFarmViewModel::deleteCropPlan,
                onDismissMessage = smartFarmViewModel::clearActionMessage,
                onToggleSpeak = viewModel::toggleSpeak,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(ROUTE_DOSAGE_CALCULATOR) {
            DosageCalculatorScreen(
                crops = viewModel.dataset.crops,
                language = language,
                speakingId = speakingId,
                onLogCostToKhata = { cropName, amountInr, note ->
                    smartFarmViewModel.addKhataEntry(
                        entryType = "EXPENSE",
                        category = "Fertilizer",
                        cropName = cropName,
                        amountInr = amountInr,
                        note = note
                    )
                },
                onToggleSpeak = viewModel::toggleSpeak,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(ROUTE_FARM_KHATA) {
            FarmKhataScreen(
                crops = viewModel.dataset.crops,
                khataState = khataState,
                actionMessage = actionMessage,
                language = language,
                speakingId = speakingId,
                onAddEntry = { entryType, category, cropName, amountInr, note ->
                    smartFarmViewModel.addKhataEntry(
                        entryType = entryType,
                        category = category,
                        cropName = cropName,
                        amountInr = amountInr,
                        note = note
                    )
                },
                onDeleteEntry = smartFarmViewModel::deleteKhataEntry,
                onDismissMessage = smartFarmViewModel::clearActionMessage,
                onToggleSpeak = viewModel::toggleSpeak,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(ROUTE_GOVT_SCHEMES) {
            GovtSchemesScreen(
                selectedDistrict = selectedDistrict,
                remindersState = schemeRemindersState,
                actionMessage = actionMessage,
                language = language,
                speakingId = speakingId,
                onAddSchemeReminder = smartFarmViewModel::addSchemeReminder,
                onToggleReminderDone = smartFarmViewModel::toggleSchemeReminderDone,
                onDeleteReminder = smartFarmViewModel::deleteSchemeReminder,
                onDismissMessage = smartFarmViewModel::clearActionMessage,
                onAskLiveAiForScheme = { query -> openLiveSearchWithQuery(query) },
                onToggleSpeak = viewModel::toggleSpeak,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(ROUTE_IRRIGATION_PLANNER) {
            IrrigationPlannerScreen(
                crops = viewModel.dataset.crops,
                soils = viewModel.dataset.soils,
                weather = weatherState,
                language = language,
                speakingId = speakingId,
                onToggleSpeak = viewModel::toggleSpeak,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(ROUTE_CROP_ROTATION) {
            CropRotationScreen(
                crops = viewModel.dataset.crops,
                soils = viewModel.dataset.soils,
                districtName = selectedDistrict.name,
                rotationAiState = rotationAiState,
                language = language,
                speakingId = speakingId,
                onAskCustomAi = { previousCrop, soilName ->
                    smartFarmViewModel.askCustomRotationAi(
                        previousCrop = previousCrop,
                        soilName = soilName,
                        districtName = selectedDistrict.name,
                        language = language
                    )
                },
                onToggleSpeak = viewModel::toggleSpeak,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(ROUTE_FIELD_JOURNAL) {
            FieldJournalScreen(
                journalState = journalState,
                actionMessage = actionMessage,
                language = language,
                onAddFieldNote = smartFarmViewModel::addFieldNote,
                onUpdateRecoveryStatus = smartFarmViewModel::updateJournalRecoveryStatus,
                onDeleteEntry = smartFarmViewModel::deleteJournalEntry,
                onDismissMessage = smartFarmViewModel::clearActionMessage,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(ROUTE_COMMUNITY_BOARD) {
            CommunityBoardScreen(
                currentUserId = smartFarmViewModel.currentUserId,
                selectedDistrict = selectedDistrict,
                districtFilter = communityDistrictFilter,
                postsState = communityPostsState,
                actionMessage = actionMessage,
                language = language,
                onSetDistrictFilter = smartFarmViewModel::setCommunityDistrictFilter,
                onCreatePost = smartFarmViewModel::createCommunityPost,
                onClosePost = smartFarmViewModel::closeCommunityPost,
                onDeletePost = smartFarmViewModel::deleteCommunityPost,
                onDismissMessage = smartFarmViewModel::clearActionMessage,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(ROUTE_LIVESTOCK_CARE) {
            LivestockCareScreen(
                livestockState = livestockState,
                livestockAiState = livestockAiState,
                actionMessage = actionMessage,
                language = language,
                speakingId = speakingId,
                onAddLivestock = smartFarmViewModel::addLivestockRecord,
                onLogVaccination = smartFarmViewModel::logLivestockVaccination,
                onDeleteLivestock = smartFarmViewModel::deleteLivestockRecord,
                onAskVetAi = { animalType, symptoms ->
                    smartFarmViewModel.askLivestockVetAi(animalType, symptoms, language)
                },
                onDismissMessage = smartFarmViewModel::clearActionMessage,
                onToggleSpeak = viewModel::toggleSpeak,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(ROUTE_TANK_MIX) {
            TankMixScreen(
                language = language,
                selectedLabelUri = selectedLabelUri,
                tankMixState = tankMixState,
                speakingId = speakingId,
                onScanLabel = viewModel::scanLabelForTankMix,
                onCheckPair = viewModel::checkTankMixPair,
                onClear = viewModel::clearTankMix,
                onToggleSpeak = viewModel::toggleSpeak,
                onSaveToJournal = { res -> smartFarmViewModel.saveTankMixToJournal(res) },
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(ROUTE_FARM_REPORT) {
            FarmReportScreen(
                settings = alertSettings,
                districtName = selectedDistrict.name,
                khataEntries = (khataState as? CloudUiState.Success)?.data.orEmpty(),
                cropPlans = (cropPlansState as? CloudUiState.Success)?.data.orEmpty(),
                schemeReminders = (schemeRemindersState as? CloudUiState.Success)?.data.orEmpty(),
                journalEntries = (journalState as? CloudUiState.Success)?.data.orEmpty(),
                language = language,
                onUpdateProfileSettings = { transform ->
                    appScope.launch { alertPrefsRepo.updateAlertSettings(transform) }
                },
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(ROUTE_FARM_ALERTS) {
            FarmAlertsScreen(
                settings = alertSettings,
                schemeReminders = (schemeRemindersState as? CloudUiState.Success)?.data.orEmpty(),
                cropPlans = (cropPlansState as? CloudUiState.Success)?.data.orEmpty(),
                livestockRecords = (livestockState as? CloudUiState.Success)?.data.orEmpty(),
                weather = weatherState,
                language = language,
                onUpdateSettings = { transform ->
                    appScope.launch { alertPrefsRepo.updateAlertSettings(transform) }
                },
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(
            route = "$ROUTE_LIVE_CHAT?query={query}",
            arguments = listOf(
                navArgument("query") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val incoming = backStackEntry.arguments?.getString("query")
            LaunchedEffect(incoming) {
                if (!incoming.isNullOrBlank()) {
                    viewModel.sendLiveChatMessage(incoming)
                }
            }
            LiveAgriChatScreen(
                messages = liveChatMessages,
                streamingText = liveChatStreamingText,
                isBusy = isLiveChatBusy,
                regionName = "${selectedDistrict.name}, ${selectedDistrict.state}",
                language = language,
                speakingId = speakingId,
                onSendMessage = viewModel::sendLiveChatMessage,
                onSearchGoogleForQuery = { q -> openLiveSearchWithQuery(q) },
                onClearChat = viewModel::clearLiveChat,
                onToggleSpeak = viewModel::toggleSpeak,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(ROUTE_SEASONAL_CROPS) {
            SeasonalCropsScreen(
                crops = viewModel.dataset.crops,
                language = language,
                onOpenCropDetail = { cropId -> navigateTo("$ROUTE_ENCYCLOPEDIA?cropId=$cropId") },
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }

        composable(
            route = "$ROUTE_KNOWLEDGE_HUB?tab={tab}",
            arguments = listOf(
                navArgument("tab") {
                    type = NavType.IntType
                    defaultValue = 0
                }
            )
        ) { backStackEntry ->
            val tabIdx = backStackEntry.arguments?.getInt("tab") ?: 0
            AgriKnowledgeHubScreen(
                qaItems = viewModel.dataset.qaItems,
                diseases = viewModel.dataset.diseases,
                crops = viewModel.dataset.crops,
                initialTab = if (tabIdx == 1) KnowledgeHubTab.DISEASES else KnowledgeHubTab.QA,
                language = language,
                speakingId = speakingId,
                onAskInLiveChat = { q -> navigateTo("$ROUTE_LIVE_CHAT?query=${Uri.encode(q)}") },
                onToggleSpeak = viewModel::toggleSpeak,
                onCycleLanguage = viewModel::cycleLanguage,
                onBackToHome = navigateHomeCleanly
            )
        }
    }
}
