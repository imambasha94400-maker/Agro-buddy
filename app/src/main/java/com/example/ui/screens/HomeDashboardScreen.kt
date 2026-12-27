package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AgriDataset
import com.example.data.AppLanguage
import com.example.data.DiseaseReference
import com.example.data.FarmingTip
import com.example.data.WeatherAdvisoryData
import com.example.ui.AppStrings
import com.example.ui.components.AiCopilotCommandCard
import com.example.ui.components.AiVisionSpotlightBento
import com.example.ui.components.FloatingAiDock
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.LiveGoogleAiBannerCard
import com.example.ui.components.MandiAndProfitBentoRow
import com.example.ui.components.ReadAloudButton
import com.example.ui.components.SectionHeadingRow
import com.example.ui.components.SoilAndCropGuideBentoRow
import com.example.ui.components.WeatherAndMapsBentoRow
import com.example.ui.theme.AiCyanGlow
import com.example.ui.theme.AiMintGlow
import com.example.ui.theme.AiObsidian
import com.example.ui.theme.AiOnObsidian
import com.example.ui.theme.AiSolarGold
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.TerracottaRed
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberDark

private enum class HomeFeatureSection(
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    ALL("All Sections", Icons.Default.Apps, "section_tab_all"),
    AI_LAB("AI Lab", Icons.Default.AutoAwesome, "section_tab_ai"),
    CROPS_SOIL("Crops & Soil", Icons.Default.Grass, "section_tab_crops"),
    MARKET_KHATA("Market & Khata", Icons.Default.Storefront, "section_tab_market"),
    SCHEMES_HUB("Schemes & Dairy", Icons.Default.AccountBalance, "section_tab_schemes"),
    DAILY_TIPS("Field Tips", Icons.Default.Lightbulb, "section_tab_tips")
}

@Composable
fun HomeDashboardScreen(
    dataset: AgriDataset,
    language: AppLanguage,
    searchQuery: String,
    weather: WeatherAdvisoryData?,
    speakingId: String?,
    onSearchChange: (String) -> Unit,
    onCycleLanguage: () -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onOpenCropDoctor: () -> Unit,
    onOpenEncyclopedia: (String?) -> Unit,
    onOpenSoilAnalyzer: () -> Unit,
    onOpenWeather: () -> Unit,
    onOpenMandi: () -> Unit,
    onOpenProfit: () -> Unit,
    onOpenGoogleSearch: (String?) -> Unit,
    onOpenAgriMaps: () -> Unit,
    activeSchemeRemindersCount: Int = 0,
    morningAlertsTimeLabel: String = "7:00 AM",
    morningAlertsEnabled: Boolean = true,
    onOpenPlantSeedScanner: () -> Unit = {},
    onOpenTankMix: () -> Unit = {},
    onOpenVoiceAssistant: () -> Unit = {},
    onOpenCropCalendar: () -> Unit = {},
    onOpenDosageCalculator: () -> Unit = {},
    onOpenFarmKhata: () -> Unit = {},
    onOpenFarmReport: () -> Unit = {},
    onOpenGovtSchemes: () -> Unit = {},
    onOpenFarmAlerts: () -> Unit = {},
    onOpenIrrigationPlanner: () -> Unit = {},
    onOpenCropRotation: () -> Unit = {},
    onOpenFieldJournal: () -> Unit = {},
    onOpenCommunityBoard: () -> Unit = {},
    onOpenLivestockCare: () -> Unit = {},
    onOpenLiveChat: (String?) -> Unit = {},
    onOpenSeasonalCrops: () -> Unit = {},
    onOpenAgriQa: () -> Unit = {},
    onOpenDiseaseLibrary: () -> Unit = {}
) {
    var expandedDisease by remember { mutableStateOf<DiseaseReference?>(null) }
    var selectedSection by remember { mutableStateOf(HomeFeatureSection.ALL) }

    val filteredCrops = remember(searchQuery, dataset.crops) {
        if (searchQuery.isBlank()) emptyList()
        else dataset.crops.filter {
            it.nameEn.contains(searchQuery, ignoreCase = true) ||
                it.nameHi.contains(searchQuery, ignoreCase = true) ||
                it.nameTe.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true) ||
                it.season.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredDiseases = remember(searchQuery, dataset.diseases) {
        if (searchQuery.isBlank()) emptyList()
        else dataset.diseases.filter {
            it.nameEn.contains(searchQuery, ignoreCase = true) ||
                it.nameHi.contains(searchQuery, ignoreCase = true) ||
                it.nameTe.contains(searchQuery, ignoreCase = true) ||
                it.symptoms.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredTips = remember(searchQuery, dataset.tips) {
        if (searchQuery.isBlank()) dataset.tips
        else dataset.tips.filter {
            it.titleEn.contains(searchQuery, ignoreCase = true) ||
                it.titleHi.contains(searchQuery, ignoreCase = true) ||
                it.titleTe.contains(searchQuery, ignoreCase = true) ||
                it.bodyEn.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredSeeds = remember(searchQuery, dataset.seeds) {
        if (searchQuery.isBlank()) emptyList()
        else dataset.seeds.filter {
            it.nameEn.contains(searchQuery, ignoreCase = true) ||
                it.nameHi.contains(searchQuery, ignoreCase = true) ||
                it.nameTe.contains(searchQuery, ignoreCase = true) ||
                it.varieties.contains(searchQuery, ignoreCase = true) ||
                it.cropGroup.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredChemicals = remember(searchQuery, dataset.chemicals) {
        if (searchQuery.isBlank()) emptyList()
        else dataset.chemicals.filter {
            it.nameEn.contains(searchQuery, ignoreCase = true) ||
                it.nameHi.contains(searchQuery, ignoreCase = true) ||
                it.nameTe.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true) ||
                it.targetUse.contains(searchQuery, ignoreCase = true) ||
                it.safeCrops.contains(searchQuery, ignoreCase = true)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                // Soft ambient AI bioluminescent aurora mesh behind top canvas
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AiMintGlow.copy(alpha = 0.16f),
                            AiSolarGold.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.15f, size.height * 0.06f),
                        radius = size.width * 0.95f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AiCyanGlow.copy(alpha = 0.10f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.92f, size.height * 0.18f),
                        radius = size.width * 0.7f
                    )
                )
            },
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 112.dp // Generous breathing room above FloatingAiDock
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Minimal Editorial AI Top Bar (No chunky Play Store green banner!)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_agro_buddy_logo),
                            contentDescription = "Agro Buddy emblem",
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = AppStrings.appTitle(language),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onOpenWeather)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Selected district",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = weather?.districtName ?: "Guntur, AP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    LanguageTogglePill(
                        language = language,
                        onClick = onCycleLanguage
                    )
                }
            }

            // Signature Floating Obsidian AI Copilot Command Hub
            item {
                AiCopilotCommandCard(
                    searchQuery = searchQuery,
                    districtName = weather?.districtName ?: "Guntur, AP",
                    language = language,
                    onSearchChange = onSearchChange,
                    onAskAiLive = { q -> onOpenGoogleSearch(q) },
                    onOpenLeafScan = onOpenCropDoctor
                )
            }

            // Instant Local Search Results + Live AI Escalation
            if (searchQuery.isNotBlank()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Instant Matches (${filteredCrops.size + filteredDiseases.size + filteredTips.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestGreen,
                            fontWeight = FontWeight.Bold
                        )

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onOpenGoogleSearch(searchQuery) }
                                .testTag("home_search_ask_google_live"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = SkyContainer),
                            border = BorderStroke(1.2.dp, SkyBlue.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TravelExplore,
                                    contentDescription = "Search live on Google",
                                    tint = SkyBlue,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Ask Agro Buddy Live AI",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color(0xFF0C4A6E),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Get real-time web answer for \"$searchQuery\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF0369A1),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (filteredCrops.isEmpty() && filteredDiseases.isEmpty() && filteredTips.isEmpty() && filteredSeeds.isEmpty() && filteredChemicals.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Agriculture,
                                        contentDescription = null,
                                        tint = WarmAmberDark,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "No offline matches for \"$searchQuery\". Tap above to ask Live AI!",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        filteredCrops.forEach { crop ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenEncyclopedia(crop.id) },
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = crop.emoji, fontSize = 28.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = crop.localizedName(language),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${crop.season} • pH ${crop.minPh}–${crop.maxPh} • ₹${crop.mandiPricePerQuintal}/qtl",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = EmeraldContainer
                                    ) {
                                        Text(
                                            text = crop.category,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnEmeraldContainer
                                        )
                                    }
                                }
                            }
                        }

                        filteredSeeds.forEach { seed ->
                            SeedReferenceCard(
                                seed = seed,
                                language = language,
                                isSpeaking = speakingId == "home_seed_${seed.id}",
                                onToggleSpeak = {
                                    onToggleSpeak(
                                        "home_seed_${seed.id}",
                                        "${seed.localizedName(language)}. Varieties: ${seed.varieties}. Seed rate: ${seed.seedRatePerAcre}."
                                    )
                                }
                            )
                        }

                        filteredChemicals.forEach { chemical ->
                            ChemicalReferenceCard(
                                chemical = chemical,
                                language = language,
                                isSpeaking = speakingId == "home_chem_${chemical.id}",
                                onToggleSpeak = {
                                    onToggleSpeak(
                                        "home_chem_${chemical.id}",
                                        "${chemical.localizedName(language)}. Dosage: ${chemical.dosagePerLiter}. Targets: ${chemical.targetUse}."
                                    )
                                }
                            )
                        }

                        filteredDiseases.forEach { disease ->
                            val isOpen = expandedDisease?.id == disease.id
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedDisease = if (isOpen) null else disease
                                    },
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, WarmAmber.copy(alpha = 0.6f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.BugReport,
                                            contentDescription = "Disease",
                                            tint = TerracottaRed,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = disease.localizedName(language),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = disease.symptoms,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = if (isOpen) 5 else 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (isOpen) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "Organic: ${disease.organicRemedy}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = EmeraldPrimary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Chemical: ${disease.chemicalTreatment}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = WarmAmberDark
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        val speakText = "${disease.localizedName(language)}. Symptoms: ${disease.symptoms}. Organic remedy: ${disease.organicRemedy}."
                                        ReadAloudButton(
                                            isSpeaking = speakingId == "search_${disease.id}",
                                            language = language,
                                            onClick = { onToggleSpeak("search_${disease.id}", speakText) },
                                            compact = true
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Interactive Section Divider Tabs
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Browse by Section",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (selectedSection != HomeFeatureSection.ALL) {
                            Text(
                                text = "Showing ${selectedSection.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(HomeFeatureSection.entries) { section ->
                            val isSelected = selectedSection == section
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable { selectedSection = section }
                                    .testTag(section.testTag),
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) AiObsidian else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) AiMintGlow else MaterialTheme.colorScheme.outline
                                ),
                                shadowElevation = if (isSelected) 3.dp else 0.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = section.icon,
                                        contentDescription = null,
                                        tint = if (isSelected) AiMintGlow else EmeraldPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = section.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) AiOnObsidian else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // SECTION 1: AI SCANNERS & VOICE LAB
            // =========================================================================
            if (selectedSection == HomeFeatureSection.ALL || selectedSection == HomeFeatureSection.AI_LAB) {
                item {
                    SectionHeadingRow(
                        icon = Icons.Default.AutoAwesome,
                        title = "AI Scanners, Chat & Voice Lab",
                        subtitle = "Direct chat (no Google), leaf/seed scan, tank-mix & voice",
                        badge = "6 AI Tools",
                        tint = EmeraldPrimary
                    )
                }

                item {
                    AiVisionSpotlightBento(
                        language = language,
                        onClick = onOpenCropDoctor
                    )
                }

                item {
                    PlantSeedScannerSpotlightCard(
                        language = language,
                        onClick = onOpenPlantSeedScanner
                    )
                }

                item {
                    TankMixSpotlightCard(
                        onClick = onOpenTankMix
                    )
                }

                item {
                    VoiceAssistantSpotlightCard(
                        language = language,
                        onClick = onOpenVoiceAssistant
                    )
                }

                item {
                    LiveGoogleAiBannerCard(
                        language = language,
                        onClick = { onOpenGoogleSearch(null) }
                    )
                }

                item {
                    SmartToolBentoCard(
                        icon = Icons.Default.Forum,
                        title = "Live Agri Chat (No Google)",
                        subtitle = "Direct answers & offline library • Search Google only when needed",
                        badge = "Direct",
                        accentColor = EmeraldPrimary,
                        containerColor = MaterialTheme.colorScheme.surface,
                        testTag = "home_tile_live_chat",
                        onClick = { onOpenLiveChat(null) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // =========================================================================
            // SECTION 2: CROPS, SOIL & FIELD PLANNERS
            // =========================================================================
            if (selectedSection == HomeFeatureSection.ALL || selectedSection == HomeFeatureSection.CROPS_SOIL) {
                if (selectedSection == HomeFeatureSection.ALL) {
                    item { SectionDividerSpacer() }
                }
                item {
                    SectionHeadingRow(
                        icon = Icons.Default.Grass,
                        title = "Crops, Seasons & Knowledge Hub",
                        subtitle = "93 crops, 62 diseases, 75 Q&As & 793 districts weather",
                        badge = "10 Tools",
                        tint = SkyBlue
                    )
                }

                item {
                    WeatherAndMapsBentoRow(
                        weather = weather,
                        language = language,
                        onOpenWeather = onOpenWeather,
                        onOpenMaps = onOpenAgriMaps
                    )
                }

                item {
                    SoilAndCropGuideBentoRow(
                        language = language,
                        onOpenSoil = onOpenSoilAnalyzer,
                        onOpenCropGuide = { onOpenEncyclopedia(null) }
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SmartToolBentoCard(
                            icon = Icons.Default.CalendarMonth,
                            title = "Crops by Season",
                            subtitle = "Kharif, Rabi, Zaid & Year-round",
                            badge = "93 Crops",
                            accentColor = ForestGreen,
                            containerColor = MaterialTheme.colorScheme.surface,
                            testTag = "home_tile_seasonal_crops",
                            onClick = onOpenSeasonalCrops,
                            modifier = Modifier.weight(1f)
                        )
                        SmartToolBentoCard(
                            icon = Icons.Default.HelpOutline,
                            title = "Agri Q&A Guide",
                            subtitle = "75+ questions & answers",
                            badge = "13 Topics",
                            accentColor = SkyBlue,
                            containerColor = MaterialTheme.colorScheme.surface,
                            testTag = "home_tile_agri_qa",
                            onClick = onOpenAgriQa,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    SmartToolBentoCard(
                        icon = Icons.Default.BugReport,
                        title = "All Plant & Crop Diseases",
                        subtitle = "62 fungal, bacterial, viral, pest, nematode & deficiency guides",
                        badge = "6 Types",
                        accentColor = TerracottaRed,
                        containerColor = MaterialTheme.colorScheme.surface,
                        testTag = "home_tile_disease_library",
                        onClick = onOpenDiseaseLibrary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SmartToolBentoCard(
                            icon = Icons.Default.Calculate,
                            title = "Dosage Calculator",
                            subtitle = "Seed kg, Urea, DAP & MOP",
                            badge = "NPK",
                            accentColor = EmeraldPrimary,
                            containerColor = MaterialTheme.colorScheme.surface,
                            testTag = "home_tile_dosage_calc",
                            onClick = onOpenDosageCalculator,
                            modifier = Modifier.weight(1f)
                        )
                        SmartToolBentoCard(
                            icon = Icons.Default.WaterDrop,
                            title = "Smart Irrigation",
                            subtitle = "Rain-smart pump hours",
                            badge = "7-Day",
                            accentColor = SkyBlue,
                            containerColor = SkyContainer.copy(alpha = 0.65f),
                            testTag = "home_tile_irrigation",
                            onClick = onOpenIrrigationPlanner,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    SmartToolBentoCard(
                        icon = Icons.Default.Loop,
                        title = "Crop Rotation & Intercropping Advisor",
                        subtitle = "Break pest cycles, enrich soil NPK & pair companion crops",
                        badge = "AI Plan",
                        accentColor = ForestGreen,
                        containerColor = EmeraldContainer.copy(alpha = 0.45f),
                        testTag = "home_tile_crop_rotation",
                        onClick = onOpenCropRotation,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // =========================================================================
            // SECTION 3: MARKET, KHATA & FARM RECORDS
            // =========================================================================
            if (selectedSection == HomeFeatureSection.ALL || selectedSection == HomeFeatureSection.MARKET_KHATA) {
                if (selectedSection == HomeFeatureSection.ALL) {
                    item { SectionDividerSpacer() }
                }
                item {
                    SectionHeadingRow(
                        icon = Icons.Default.Storefront,
                        title = "Market, Khata & Records",
                        subtitle = "Mandi rates, ROI, ledger, calendar, journal & KCC PDF",
                        badge = "6 Tools",
                        tint = ForestGreen
                    )
                }

                item {
                    MandiAndProfitBentoRow(
                        language = language,
                        onOpenMandi = onOpenMandi,
                        onOpenProfit = onOpenProfit
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SmartToolBentoCard(
                            icon = Icons.Default.AccountBalanceWallet,
                            title = "Farm Khata",
                            subtitle = "Expense & profit ledger",
                            badge = "₹ Ledger",
                            accentColor = WarmAmberDark,
                            containerColor = AmberContainer.copy(alpha = 0.7f),
                            testTag = "home_tile_farm_khata",
                            onClick = onOpenFarmKhata,
                            modifier = Modifier.weight(1f)
                        )
                        SmartToolBentoCard(
                            icon = Icons.Default.CalendarMonth,
                            title = "Crop Calendar",
                            subtitle = "Stage reminders & tasks",
                            badge = "Saved",
                            accentColor = EmeraldPrimary,
                            containerColor = EmeraldContainer.copy(alpha = 0.55f),
                            testTag = "home_tile_crop_calendar",
                            onClick = onOpenCropCalendar,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SmartToolBentoCard(
                            icon = Icons.Default.HistoryEdu,
                            title = "Field Journal",
                            subtitle = "Saved scans & recovery",
                            badge = "History",
                            accentColor = ForestGreen,
                            containerColor = MaterialTheme.colorScheme.surface,
                            testTag = "home_tile_field_journal",
                            onClick = onOpenFieldJournal,
                            modifier = Modifier.weight(1f)
                        )
                        SmartToolBentoCard(
                            icon = Icons.Default.Description,
                            title = "Farm Report",
                            subtitle = "KCC & officer PDF share",
                            badge = "PDF/Text",
                            accentColor = SkyBlue,
                            containerColor = SkyContainer.copy(alpha = 0.55f),
                            testTag = "home_tile_farm_report",
                            onClick = onOpenFarmReport,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    SectionDividerSpacer()
                }
            }

            // =========================================================================
            // SECTION 4: KISAN SCHEMES, DAIRY & COMMUNITY
            // =========================================================================
            if (selectedSection == HomeFeatureSection.ALL || selectedSection == HomeFeatureSection.SCHEMES_HUB) {
                item {
                    SectionHeadingRow(
                        icon = Icons.Default.AccountBalance,
                        title = "Kisan Schemes, Alerts & Hub",
                        subtitle = "Scheme timings, daily alerts, dairy & equipment board",
                        badge = "4 Hubs",
                        tint = WarmAmberDark
                    )
                }

                item {
                    KisanGovtSchemesSpotlightCard(
                        activeRemindersCount = activeSchemeRemindersCount,
                        onClick = onOpenGovtSchemes
                    )
                }

                item {
                    MorningAlertsSpotlightCard(
                        enabled = morningAlertsEnabled,
                        timeLabel = morningAlertsTimeLabel,
                        onClick = onOpenFarmAlerts
                    )
                }

                item {
                    SmartToolBentoCard(
                        icon = Icons.Default.Pets,
                        title = "Livestock & Dairy Care",
                        subtitle = "Vaccination alerts, milk feed planner & AI vet triage",
                        badge = "Dairy + AI",
                        accentColor = TerracottaRed,
                        containerColor = MaterialTheme.colorScheme.surface,
                        testTag = "home_tile_livestock_care",
                        onClick = onOpenLivestockCare,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(onClick = onOpenCommunityBoard)
                            .testTag("home_tile_community_board"),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(EmeraldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Groups,
                                    contentDescription = "District Equipment and Mandi Board",
                                    tint = ForestGreen,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "District Equipment & Mandi Share Board",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Rent tractors/drones, share local mandi rates & district pest alerts",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = EmeraldPrimary
                            ) {
                                Text(
                                    text = "Live",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // SECTION 5: DAILY FIELD TIPS & ADVISORIES
            // =========================================================================
            if (selectedSection == HomeFeatureSection.ALL || selectedSection == HomeFeatureSection.DAILY_TIPS) {
                if (selectedSection == HomeFeatureSection.ALL) {
                    item { SectionDividerSpacer() }
                }
                item {
                    SectionHeadingRow(
                        icon = Icons.Default.Lightbulb,
                        title = AppStrings.dailyTipsHeading(language),
                        subtitle = "Practical field advisories with voice readout",
                        badge = "${filteredTips.size} Tips",
                        tint = WarmAmberDark
                    )
                }

                items(filteredTips, key = { it.id }) { tip ->
                    FarmingTipCard(
                        tip = tip,
                        language = language,
                        isSpeaking = speakingId == tip.id,
                        onToggleSpeak = {
                            onToggleSpeak(tip.id, "${tip.localizedTitle(language)}. ${tip.bodyEn}")
                        }
                    )
                }
            }
        }

        // Floating Obsidian Glass AI Navigation Dock (bottom safe-area aware)
        FloatingAiDock(
            activeTab = "home",
            onHome = { /* Already on Home */ },
            onScan = onOpenCropDoctor,
            onAskAi = { onOpenGoogleSearch(null) },
            onMaps = onOpenAgriMaps,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun SectionDividerSpacer() {
    HorizontalDivider(
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    )
}

@Composable
private fun FarmingTipCard(
    tip: FarmingTip,
    language: AppLanguage,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (tip.iconType) {
        "spray" -> Icons.Default.WaterDrop
        "soil" -> Icons.Default.Terrain
        "water" -> Icons.Default.WaterDrop
        "seed" -> Icons.Default.Spa
        "bug" -> Icons.Default.BugReport
        else -> Icons.Default.Grass
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AmberContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tip.localizedTitle(language),
                        tint = WarmAmberDark,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = tip.localizedTitle(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tip.bodyEn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            ReadAloudButton(
                isSpeaking = isSpeaking,
                language = language,
                onClick = onToggleSpeak,
                compact = true
            )
        }
    }
}

@Composable
private fun VoiceAssistantSpotlightCard(
    language: AppLanguage,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("home_tile_voice_assistant"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A150F)),
        border = BorderStroke(1.2.dp, AiMintGlow.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(AiMintGlow),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Open Voice-First Field Assistant",
                    tint = Color(0xFF0A150F),
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Voice-First Field Assistant",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFF2FAF5),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Speak hands-free in ${language.displayName} • Instant AI voice replies",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB5CEC0)
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = AiMintGlow.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, AiMintGlow.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "Speak",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = AiMintGlow,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SmartToolBentoCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String,
    accentColor: Color,
    containerColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accentColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = badge,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PlantSeedScannerSpotlightCard(
    language: AppLanguage,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("home_tile_plant_seed_scanner"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, EmeraldPrimary.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(EmeraldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = "Scan Plant, Seed or Vegetable",
                    tint = ForestGreen,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "AI Plant, Seed & Vegetable Scanner",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Scan seeds, plants, or vegetables for chemicals, soil medium, conditions & items (${language.shortLabel})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = EmeraldPrimary
            ) {
                Text(
                    text = "Scan",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun KisanGovtSchemesSpotlightCard(
    activeRemindersCount: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("home_tile_govt_schemes"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = AmberContainer.copy(alpha = 0.65f)),
        border = BorderStroke(1.4.dp, WarmAmberDark.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(WarmAmberDark.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = "Kisan Government Schemes",
                            tint = WarmAmberDark,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Kisan Schemes, Timings & Alerts",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF451A03)
                        )
                        Text(
                            text = "Release windows, eligibility & reminder types",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF78350F)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (activeRemindersCount > 0) EmeraldPrimary else WarmAmberDark
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (activeRemindersCount > 0) "$activeRemindersCount Alerts" else "Set Alerts",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PM-KISAN: Dec–Mar ₹2,000 Installment Batch",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "• PMFBY Insurance: Rabi Cutoff 31 Dec • KCC: Annual 4% Renewal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun TankMixSpotlightCard(
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("home_tile_tank_mix"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, SkyBlue.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(SkyContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Science,
                    contentDescription = "Tank-Mix Compatibility & Label Scanner",
                    tint = SkyBlue,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pesticide Tank-Mix & Label Scanner",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Scan bottle labels or pick 2 chemicals to prevent leaf burn & curdling",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = SkyBlue
            ) {
                Text(
                    text = "Mix AI",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MorningAlertsSpotlightCard(
    enabled: Boolean,
    timeLabel: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("home_tile_farm_alerts"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (enabled) EmeraldContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(EmeraldPrimary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = "Morning Farm Notifications",
                    tint = ForestGreen,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Scheduled Morning Farm Alerts",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Daily WorkManager reminders for schemes, spray window, tasks & vaccines",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = if (enabled) ForestGreen else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = if (enabled) timeLabel else "Paused",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}


