package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.ChemicalInfo
import com.example.data.CropInfo
import com.example.data.SeedInfo
import com.example.ui.AppStrings
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.ReadAloudButton
import com.example.ui.components.parseHexColor
import com.example.ui.theme.AiMintGlow
import com.example.ui.theme.AiObsidian
import com.example.ui.theme.AiOnObsidian
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SoilBrown
import com.example.ui.theme.WarmAmberDark

private enum class EncyclopediaTab(val label: String) {
    CROPS("Crops & Fruits"),
    SEEDS("Seeds"),
    CHEMICALS("Chemicals")
}

@Composable
fun CropEncyclopediaScreen(
    crops: List<CropInfo>,
    seeds: List<SeedInfo> = emptyList(),
    chemicals: List<ChemicalInfo> = emptyList(),
    initialCropId: String?,
    language: AppLanguage,
    speakingId: String?,
    onToggleSpeak: (String, String) -> Unit,
    onOpenProfitForCrop: (String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    var selectedCrop by remember(initialCropId, crops) {
        mutableStateOf(crops.find { it.id == initialCropId })
    }
    var activeTab by remember { mutableStateOf(EncyclopediaTab.CROPS) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedSeedGroup by remember { mutableStateOf("All") }
    var selectedChemicalCategory by remember { mutableStateOf("All") }

    val categories = remember(crops) {
        listOf("All") + crops.map { it.category }.distinct()
    }
    val seedGroups = remember(seeds) {
        listOf("All") + seeds.map { it.cropGroup }.distinct()
    }
    val chemicalCategories = remember(chemicals) {
        listOf("All") + chemicals.map { it.category }.distinct()
    }

    val filteredCrops = remember(crops, selectedCategory, searchQuery) {
        val q = searchQuery.trim()
        crops.filter { crop ->
            val catOk = selectedCategory == "All" || crop.category == selectedCategory
            val qOk = q.isEmpty() ||
                crop.nameEn.contains(q, ignoreCase = true) ||
                crop.nameHi.contains(q, ignoreCase = true) ||
                crop.nameTe.contains(q, ignoreCase = true) ||
                crop.category.contains(q, ignoreCase = true) ||
                crop.season.contains(q, ignoreCase = true)
            catOk && qOk
        }
    }

    val filteredSeeds = remember(seeds, selectedSeedGroup, searchQuery) {
        val q = searchQuery.trim()
        seeds.filter { seed ->
            val grpOk = selectedSeedGroup == "All" || seed.cropGroup == selectedSeedGroup
            val qOk = q.isEmpty() ||
                seed.nameEn.contains(q, ignoreCase = true) ||
                seed.nameHi.contains(q, ignoreCase = true) ||
                seed.nameTe.contains(q, ignoreCase = true) ||
                seed.varieties.contains(q, ignoreCase = true) ||
                seed.cropGroup.contains(q, ignoreCase = true)
            grpOk && qOk
        }
    }

    val filteredChemicals = remember(chemicals, selectedChemicalCategory, searchQuery) {
        val q = searchQuery.trim()
        chemicals.filter { chem ->
            val catOk = selectedChemicalCategory == "All" || chem.category == selectedChemicalCategory
            val qOk = q.isEmpty() ||
                chem.nameEn.contains(q, ignoreCase = true) ||
                chem.nameHi.contains(q, ignoreCase = true) ||
                chem.nameTe.contains(q, ignoreCase = true) ||
                chem.category.contains(q, ignoreCase = true) ||
                chem.targetUse.contains(q, ignoreCase = true) ||
                chem.safeCrops.contains(q, ignoreCase = true)
            catOk && qOk
        }
    }

    if (selectedCrop != null) {
        BackHandler {
            selectedCrop = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = selectedCrop?.localizedName(language) ?: AppStrings.moduleEncyclopedia(language),
            subtitle = if (selectedCrop != null) {
                "${selectedCrop!!.season} • ${selectedCrop!!.category} Farming Calendar"
            } else {
                "${crops.size} crops & fruits • ${seeds.size} seeds • ${chemicals.size} chemicals"
            },
            icon = Icons.Default.MenuBook,
            language = language,
            onBackToHome = onBackToHome,
            onCycleLanguage = onCycleLanguage
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (selectedCrop == null) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 840.dp)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Segmented Tab Switcher: Crops & Fruits | Seeds | Chemicals
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EncyclopediaTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                val count = when (tab) {
                                    EncyclopediaTab.CROPS -> crops.size
                                    EncyclopediaTab.SEEDS -> seeds.size
                                    EncyclopediaTab.CHEMICALS -> chemicals.size
                                }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { activeTab = tab }
                                        .testTag("encyclopedia_tab_${tab.name.lowercase()}"),
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) AiObsidian else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) AiMintGlow else MaterialTheme.colorScheme.outline
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) AiOnObsidian else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$count items",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) AiMintGlow else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Search Bar
                    item {
                        val hintText = when (activeTab) {
                            EncyclopediaTab.CROPS -> "Search vegetables, fruits, cereals..."
                            EncyclopediaTab.SEEDS -> "Search seed varieties (e.g., Arka Rakshak, Teja)..."
                            EncyclopediaTab.CHEMICALS -> "Search chemicals, pests, or bio-agents..."
                        }
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(hintText, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = "Search", tint = EmeraldPrimary)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = EmeraldPrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("encyclopedia_search_input")
                        )
                    }

                    when (activeTab) {
                        EncyclopediaTab.CROPS -> {
                            item {
                                CatalogFilterChipsRow(
                                    options = categories,
                                    selected = selectedCategory,
                                    onSelect = { selectedCategory = it }
                                )
                            }

                            if (filteredCrops.isEmpty()) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "No matching crops found. Try clearing search or choosing 'All'.",
                                            modifier = Modifier.padding(16.dp),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                items(filteredCrops, key = { it.id }) { crop ->
                                    val accent = parseHexColor(crop.accentHex)
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(22.dp))
                                            .clickable { selectedCrop = crop }
                                            .testTag("crop_card_${crop.id}"),
                                        shape = RoundedCornerShape(22.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.25f)),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(60.dp)
                                                    .clip(RoundedCornerShape(18.dp))
                                                    .background(accent.copy(alpha = 0.14f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(text = crop.emoji, fontSize = 32.sp)
                                            }
                                            Spacer(modifier = Modifier.width(14.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = crop.localizedName(language),
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = EmeraldContainer
                                                    ) {
                                                        Text(
                                                            text = crop.category,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = OnEmeraldContainer,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                    }
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = AmberContainer
                                                    ) {
                                                        Text(
                                                            text = "pH ${crop.minPh}–${crop.maxPh}",
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = OnAmberContainer
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "${crop.season} • ${crop.minTempC.toInt()}–${crop.maxTempC.toInt()}°C • ₹${crop.mandiPricePerQuintal}/qtl",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        EncyclopediaTab.SEEDS -> {
                            item {
                                CatalogFilterChipsRow(
                                    options = seedGroups,
                                    selected = selectedSeedGroup,
                                    onSelect = { selectedSeedGroup = it }
                                )
                            }

                            if (filteredSeeds.isEmpty()) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "No matching seeds found. Try another name or variety.",
                                            modifier = Modifier.padding(16.dp),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                items(filteredSeeds, key = { it.id }) { seed ->
                                    SeedReferenceCard(
                                        seed = seed,
                                        language = language,
                                        isSpeaking = speakingId == "seed_${seed.id}",
                                        onToggleSpeak = {
                                            val speech = "${seed.localizedName(language)}. Type: ${seed.seedType}. Popular varieties: ${seed.varieties}. Seed rate: ${seed.seedRatePerAcre}. Seed treatment: ${seed.seedTreatment}. Expected yield: ${seed.expectedYield}."
                                            onToggleSpeak("seed_${seed.id}", speech)
                                        }
                                    )
                                }
                            }
                        }

                        EncyclopediaTab.CHEMICALS -> {
                            item {
                                CatalogFilterChipsRow(
                                    options = chemicalCategories,
                                    selected = selectedChemicalCategory,
                                    onSelect = { selectedChemicalCategory = it }
                                )
                            }

                            if (filteredChemicals.isEmpty()) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "No matching chemicals found. Try searching by pest, disease, or chemical name.",
                                            modifier = Modifier.padding(16.dp),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                items(filteredChemicals, key = { it.id }) { chemical ->
                                    ChemicalReferenceCard(
                                        chemical = chemical,
                                        language = language,
                                        isSpeaking = speakingId == "chem_${chemical.id}",
                                        onToggleSpeak = {
                                            val speech = "${chemical.localizedName(language)}. ${chemical.category}. Dosage: ${chemical.dosagePerLiter}. Targets: ${chemical.targetUse}. Waiting period: ${chemical.waitingPeriodPhi}. Safety: ${chemical.safetyTips}."
                                            onToggleSpeak("chem_${chemical.id}", speech)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                CropDetailView(
                    crop = selectedCrop!!,
                    language = language,
                    isSpeaking = speakingId == "crop_${selectedCrop!!.id}",
                    onBackToList = { selectedCrop = null },
                    onToggleSpeak = {
                        val c = selectedCrop!!
                        val speech = "${c.localizedName(language)}. Best season: ${c.season}. Soil requirement: ${c.soilRequirement}. Ideal pH ${c.minPh} to ${c.maxPh}, temperature ${c.minTempC.toInt()} to ${c.maxTempC.toInt()} degrees Celsius. Seed rate per acre: ${c.seedRatePerAcre}. Harvest timeline: ${c.harvestTimeline}"
                        onToggleSpeak("crop_${c.id}", speech)
                    },
                    onOpenProfit = { onOpenProfitForCrop(selectedCrop!!.id) }
                )
            }
        }
    }
}

@Composable
private fun CropDetailView(
    crop: CropInfo,
    language: AppLanguage,
    isSpeaking: Boolean,
    onBackToList: () -> Unit,
    onToggleSpeak: () -> Unit,
    onOpenProfit: () -> Unit
) {
    val accent = parseHexColor(crop.accentHex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Back to all crops + Read Aloud bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onBackToList,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, EmeraldPrimary)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "All crops",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("All Crops")
                }
                ReadAloudButton(
                    isSpeaking = isSpeaking,
                    language = language,
                    onClick = onToggleSpeak,
                    compact = true
                )
            }
        }

        // Visual Crop Summary Banner
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = crop.emoji, fontSize = 40.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = crop.localizedName(language),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${crop.category} • ${crop.season}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Avg Yield: ${crop.avgYieldQuintalsPerAcre} qtl/acre • ₹${crop.mandiPricePerQuintal}/qtl",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Ideal pH & Temperature Stat Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricStatCard(
                    icon = Icons.Default.Science,
                    label = "Ideal Soil pH",
                    value = "${crop.minPh} – ${crop.maxPh}",
                    tint = EmeraldPrimary,
                    bg = EmeraldContainer,
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    icon = Icons.Default.Thermostat,
                    label = "Ideal Temp",
                    value = "${crop.minTempC.toInt()}° – ${crop.maxTempC.toInt()}°C",
                    tint = WarmAmberDark,
                    bg = AmberContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Soil Requirement
        item {
            DetailSectionCard(
                icon = Icons.Default.Terrain,
                title = "Soil Requirement",
                tint = SoilBrown
            ) {
                Text(
                    text = crop.soilRequirement,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Seed Rate per Acre
        item {
            DetailSectionCard(
                icon = Icons.Default.Spa,
                title = "Seed Rate per Acre",
                tint = EmeraldPrimary
            ) {
                Text(
                    text = crop.seedRatePerAcre,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // NPK Fertilizer Schedule
        item {
            DetailSectionCard(
                icon = Icons.Default.Agriculture,
                title = "NPK Fertilizer Schedule",
                tint = ForestGreen
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    crop.npkSchedule.forEachIndexed { idx, step ->
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OnEmeraldContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Irrigation Stages Timeline
        item {
            DetailSectionCard(
                icon = Icons.Default.WaterDrop,
                title = "Irrigation Stages",
                tint = SkyBlue
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    crop.irrigationStages.forEachIndexed { idx, stage ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SkyContainer.copy(alpha = 0.55f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "💧",
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Stage ${idx + 1}: $stage",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Harvest Timeline
        item {
            DetailSectionCard(
                icon = Icons.Default.CalendarMonth,
                title = "Harvest Timeline",
                tint = WarmAmberDark
            ) {
                Text(
                    text = crop.harvestTimeline,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Estimate Profit CTA
        item {
            Button(
                onClick = onOpenProfit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("estimate_crop_profit_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Icon(
                    imageVector = Icons.Default.Calculate,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Estimate Profit for ${crop.localizedName(language)}",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun MetricStatCard(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bg)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = tint
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DetailSectionCard(
    icon: ImageVector,
    title: String,
    tint: Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(tint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            content()
        }
    }
}
