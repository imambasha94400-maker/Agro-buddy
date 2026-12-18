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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AgriKnowledgeEngine
import com.example.data.AppLanguage
import com.example.data.CropGrowthStage
import com.example.data.CropInfo
import com.example.data.IrrigationMethod
import com.example.data.SoilProfile
import com.example.data.WeatherAdvisoryData
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.ReadAloudButton
import com.example.ui.components.SectionHeadingRow
import com.example.ui.theme.AiCyanGlow
import com.example.ui.theme.AiMintGlow
import com.example.ui.theme.AiObsidian
import com.example.ui.theme.AiOnObsidian
import com.example.ui.theme.AiOnObsidianMuted
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyContainer

@Composable
fun IrrigationPlannerScreen(
    crops: List<CropInfo>,
    soils: List<SoilProfile>,
    weather: WeatherAdvisoryData?,
    language: AppLanguage,
    speakingId: String?,
    onToggleSpeak: (String, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    var selectedCrop by remember { mutableStateOf(crops.firstOrNull()) }
    var selectedSoil by remember { mutableStateOf(soils.firstOrNull()) }
    var selectedStage by remember { mutableStateOf(CropGrowthStage.VEGETATIVE) }
    var selectedMethod by remember { mutableStateOf(IrrigationMethod.DRIP) }
    var acresText by remember { mutableStateOf("2.0") }

    val crop = selectedCrop ?: crops.firstOrNull()
    val acres = acresText.toDoubleOrNull()?.coerceIn(0.1, 2000.0) ?: 1.0
    val plan = remember(crop, selectedStage, selectedSoil, selectedMethod, acres, weather) {
        crop?.let {
            AgriKnowledgeEngine.calculateIrrigationPlan(it, selectedStage, selectedSoil, selectedMethod, acres, weather)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = "Smart Irrigation Planner",
            subtitle = "Weather-aware watering schedule, pump runtime & drip savings",
            icon = Icons.Default.WaterDrop,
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
                // Live Weather Telemetry Strip
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SkyContainer,
                        border = BorderStroke(1.dp, SkyBlue.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if ((weather?.rainProbabilityPercent ?: 0) >= 50) Icons.Default.Cloud else Icons.Default.WbSunny,
                                contentDescription = "Live weather input",
                                tint = SkyBlue,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Live Weather Input: ${weather?.districtName ?: "Selected Region"}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color(0xFF0C4A6E),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Temp ${weather?.let { "%.1f°C".format(it.temperatureC) } ?: "31°C"} • Humidity ${weather?.humidityPercent ?: 58}% • Rain Chance ${weather?.rainProbabilityPercent ?: 20}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF0369A1)
                                )
                            }
                        }
                    }
                }

                // Configuration Card
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Crop & Plot Size", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(crops, key = { it.id }) { c ->
                                    FilterChip(
                                        selected = crop?.id == c.id,
                                        onClick = { selectedCrop = c },
                                        label = { Text("${c.emoji} ${c.localizedName(language)}") },
                                        shape = RoundedCornerShape(50),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EmeraldContainer,
                                            selectedLabelColor = OnEmeraldContainer
                                        )
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = acresText,
                                onValueChange = { acresText = it },
                                label = { Text("Irrigated Area (Acres)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("irrigation_acres_input"),
                                shape = RoundedCornerShape(16.dp)
                            )

                            Text("Growth Stage", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(CropGrowthStage.entries) { st ->
                                    FilterChip(
                                        selected = selectedStage == st,
                                        onClick = { selectedStage = st },
                                        label = { Text(st.label) },
                                        shape = RoundedCornerShape(50)
                                    )
                                }
                            }

                            Text("Soil Type", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen)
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

                            Text("Irrigation Method", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(IrrigationMethod.entries) { method ->
                                    FilterChip(
                                        selected = selectedMethod == method,
                                        onClick = { selectedMethod = method },
                                        label = { Text("${method.label} (-${method.waterSavingPct}% water)") },
                                        shape = RoundedCornerShape(50)
                                    )
                                }
                            }
                        }
                    }
                }

                // Recommendation Output
                if (plan != null) {
                    item {
                        val (accent, badgeLabel) = when (plan.decision) {
                            "DELAY_RAIN" -> AiCyanGlow to "RAIN EXPECTED — PAUSE"
                            "IRRIGATE_TODAY" -> AiMintGlow to "WATER TODAY"
                            else -> Color(0xFFFBBF24) to "EVERY ${plan.intervalDays} DAYS"
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("irrigation_plan_card"),
                            shape = RoundedCornerShape(26.dp),
                            colors = CardDefaults.cardColors(containerColor = AiObsidian),
                            border = BorderStroke(1.3.dp, accent.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = accent.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = badgeLabel,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = plan.headline,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = AiOnObsidian,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = plan.detail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AiOnObsidianMuted
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    IrrigationStatBox(
                                        title = "Plot Volume",
                                        value = "${plan.totalLitersForPlot / 1000}k L",
                                        sub = "${plan.litersPerAcre / 1000}k L / acre",
                                        color = AiCyanGlow,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IrrigationStatBox(
                                        title = "5HP Pump Time",
                                        value = "${"%.1f".format(plan.estimatedPumpHours)} hrs",
                                        sub = "Every ${plan.intervalDays} days",
                                        color = AiMintGlow,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                if (plan.waterSavedLiters > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = EmeraldContainer
                                    ) {
                                        Text(
                                            text = "💧 You save ~${plan.waterSavedLiters / 1000}k liters per cycle compared to flood irrigation!",
                                            modifier = Modifier.padding(12.dp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnEmeraldContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Text(
                                    text = "Best Window: ${plan.bestTimeOfDay}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFFBBF24)
                                )

                                val speech = "${plan.headline}. ${plan.detail}. Run your 5 horsepower pump for about ${"%.1f".format(plan.estimatedPumpHours)} hours during ${plan.bestTimeOfDay}."
                                ReadAloudButton(
                                    isSpeaking = speakingId == "irrigation_plan",
                                    language = language,
                                    onClick = { onToggleSpeak("irrigation_plan", speech) },
                                    compact = true
                                )
                            }
                        }
                    }

                    // 7-Day Timeline
                    item {
                        SectionHeadingRow(
                            icon = Icons.Default.Schedule,
                            title = "7-Day Watering Schedule",
                            tint = SkyBlue
                        )
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                plan.sevenDayPlan.forEach { (day, action) ->
                                    val isWater = action.startsWith("Water")
                                    val isSkip = action.startsWith("Skip")
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                when {
                                                    isWater -> SkyContainer.copy(alpha = 0.65f)
                                                    isSkip -> AmberContainer.copy(alpha = 0.65f)
                                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                                },
                                                RoundedCornerShape(14.dp)
                                            )
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(day, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = action,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = when {
                                                isWater -> Color(0xFF0369A1)
                                                isSkip -> OnAmberContainer
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IrrigationStatBox(
    title: String,
    value: String,
    sub: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF13261D),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = AiOnObsidianMuted)
            Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = AiOnObsidian.copy(alpha = 0.75f))
        }
    }
}
