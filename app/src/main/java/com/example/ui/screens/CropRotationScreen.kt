package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AgriKnowledgeEngine
import com.example.data.AppLanguage
import com.example.data.CropInfo
import com.example.data.SoilProfile
import com.example.ui.AiTextState
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.AiErrorActionCard
import com.example.ui.components.AiSparkleBadge
import com.example.ui.components.ReadAloudButton
import com.example.ui.components.SectionHeadingRow
import com.example.ui.theme.AiMintGlow
import com.example.ui.theme.AiObsidian
import com.example.ui.theme.AiOnObsidian
import com.example.ui.theme.AiOnObsidianMuted
import com.example.ui.theme.AiSolarGold
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.WarmAmberDark

@Composable
fun CropRotationScreen(
    crops: List<CropInfo>,
    soils: List<SoilProfile>,
    districtName: String,
    rotationAiState: AiTextState,
    language: AppLanguage,
    speakingId: String?,
    onAskCustomAi: (previousCrop: String, soilName: String) -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    var selectedCrop by remember { mutableStateOf(crops.firstOrNull()) }
    var selectedSoil by remember { mutableStateOf(soils.firstOrNull()) }

    val crop = selectedCrop ?: crops.firstOrNull()
    val rotations = remember(crop) {
        crop?.let { AgriKnowledgeEngine.getRotationRecommendations(it.id) }.orEmpty()
    }
    val intercrops = remember(crop) {
        crop?.let { AgriKnowledgeEngine.getIntercropPairs(it.id) }.orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = "Crop Rotation & Intercropping",
            subtitle = "Break pest cycles, restore natural soil nitrogen & earn bonus row income",
            icon = Icons.Default.Autorenew,
            language = language,
            onBackToHome = onBackToHome,
            onCycleLanguage = onCycleLanguage
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Selector Card
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Previous or Main Crop Grown",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(crops, key = { it.id }) { item ->
                                    FilterChip(
                                        selected = crop?.id == item.id,
                                        onClick = { selectedCrop = item },
                                        label = { Text("${item.emoji} ${item.localizedName(language)}") },
                                        shape = RoundedCornerShape(50),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EmeraldContainer,
                                            selectedLabelColor = OnEmeraldContainer
                                        )
                                    )
                                }
                            }

                            Text(
                                text = "Field Soil Type",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(soils, key = { it.id }) { soil ->
                                    FilterChip(
                                        selected = selectedSoil?.id == soil.id,
                                        onClick = { selectedSoil = soil },
                                        label = { Text(soil.localizedName(language)) },
                                        shape = RoundedCornerShape(50)
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    if (crop != null) {
                                        onAskCustomAi(crop.nameEn, selectedSoil?.nameEn ?: "Black Cotton Soil")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("rotation_ask_ai_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AiObsidian, contentColor = AiMintGlow)
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generate Custom AI Plan for $districtName", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // AI Custom Rotation Output
                when (rotationAiState) {
                    AiTextState.Idle -> Unit
                    AiTextState.Loading -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = AiObsidian)
                            ) {
                                Row(
                                    modifier = Modifier.padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(color = AiMintGlow, modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Designing personalized crop rotation for $districtName...", color = AiOnObsidian)
                                }
                            }
                        }
                    }
                    is AiTextState.Streaming, is AiTextState.Success -> {
                        val text = when (rotationAiState) {
                            is AiTextState.Streaming -> rotationAiState.text
                            is AiTextState.Success -> rotationAiState.text
                            else -> ""
                        }
                        item {
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = AiObsidian),
                                border = BorderStroke(1.2.dp, AiMintGlow.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AiSparkleBadge(label = "AI ROTATION PLANNER")
                                    Text(text = text, style = MaterialTheme.typography.bodyMedium, color = AiOnObsidian)
                                    ReadAloudButton(
                                        isSpeaking = speakingId == "rotation_ai",
                                        language = language,
                                        onClick = { onToggleSpeak("rotation_ai", text) },
                                        compact = true
                                    )
                                }
                            }
                        }
                    }
                    is AiTextState.Error -> {
                        item {
                            AiErrorActionCard(
                                title = "Rotation AI Unavailable",
                                message = rotationAiState.message
                            )
                        }
                    }
                }

                // Best Next-Season Rotation Crops
                item {
                    SectionHeadingRow(
                        icon = Icons.Default.Eco,
                        title = "Best Next-Season Crops",
                        tint = EmeraldPrimary
                    )
                }

                items(rotations) { rec ->
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(rec.emoji, fontSize = 30.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rec.nextCropName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(rec.benefitTitle, style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)
                                }
                                Surface(shape = RoundedCornerShape(50), color = EmeraldContainer) {
                                    Text(
                                        text = "+${rec.estimatedBonusYieldPct}% Yield",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnEmeraldContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text("Soil Recovery: ${rec.soilBenefit}", style = MaterialTheme.typography.bodySmall)
                            Text("Pest Break: ${rec.pestBreakBenefit}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                // Profitable Intercropping Companion Pairs
                item {
                    SectionHeadingRow(
                        icon = Icons.Default.GridView,
                        title = "Companion Intercropping Pairs",
                        tint = WarmAmberDark
                    )
                }

                items(intercrops) { pair ->
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, AiSolarGold.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(pair.emoji, fontSize = 28.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(pair.companionCropName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Surface(shape = RoundedCornerShape(50), color = AmberContainer) {
                                        Text(
                                            text = pair.rowRatio,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnAmberContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(pair.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "Bonus income potential: ~₹${pair.extraIncomeEstimateInrPerAcre}/acre",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
