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
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Science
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.CropInfo
import com.example.ui.AppStrings
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.ReadAloudButton
import com.example.ui.components.parseHexColor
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

@Composable
fun CropEncyclopediaScreen(
    crops: List<CropInfo>,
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
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = remember(crops) {
        listOf("All") + crops.map { it.category }.distinct()
    }
    val filteredCrops = remember(crops, selectedCategory) {
        if (selectedCategory == "All") crops else crops.filter { it.category == selectedCategory }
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
                "Soil, NPK fertilizer schedule, irrigation stages & harvest calendar"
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
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(categories) { category ->
                                FilterChip(
                                    selected = selectedCategory == category,
                                    onClick = { selectedCategory = category },
                                    label = { Text(category) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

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
                                                text = crop.season,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OnEmeraldContainer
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
                                        text = "${crop.minTempC.toInt()}–${crop.maxTempC.toInt()}°C • Mandi ₹${crop.mandiPricePerQuintal}/qtl",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
