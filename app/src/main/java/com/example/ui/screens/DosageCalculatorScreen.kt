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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.data.CropInfo
import com.example.data.LandUnit
import com.example.data.NutrientLevel
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.ReadAloudButton
import com.example.ui.components.SectionHeadingRow
import com.example.ui.theme.AiMintGlow
import com.example.ui.theme.AiObsidian
import com.example.ui.theme.AiOnObsidian
import com.example.ui.theme.AiOnObsidianMuted
import com.example.ui.theme.AiSolarGold
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SkyContainer

@Composable
fun DosageCalculatorScreen(
    crops: List<CropInfo>,
    language: AppLanguage,
    speakingId: String?,
    onLogCostToKhata: (cropName: String, amountInr: Double, note: String) -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    var selectedCrop by remember { mutableStateOf(crops.firstOrNull()) }
    var areaInput by remember { mutableStateOf("2.0") }
    var selectedUnit by remember { mutableStateOf(LandUnit.ACRE) }
    var nLevel by remember { mutableStateOf(NutrientLevel.MEDIUM) }
    var pLevel by remember { mutableStateOf(NutrientLevel.MEDIUM) }
    var kLevel by remember { mutableStateOf(NutrientLevel.MEDIUM) }
    var loggedMessage by remember { mutableStateOf<String?>(null) }

    val crop = selectedCrop ?: crops.firstOrNull()
    val areaVal = areaInput.toDoubleOrNull()?.coerceIn(0.05, 5000.0) ?: 1.0
    val dosage = remember(crop, areaVal, selectedUnit, nLevel, pLevel, kLevel) {
        crop?.let {
            AgriKnowledgeEngine.calculateDosage(it, areaVal, selectedUnit, nLevel, pLevel, kLevel)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = "Fertilizer & Seed Calculator",
            subtitle = "Exact seed kg, Urea/DAP/MOP bag count & split dosage schedule",
            icon = Icons.Default.Science,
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
                // Input Card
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
                            Text(
                                text = "1. Select Crop & Field Area",
                                style = MaterialTheme.typography.titleMedium,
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

                            OutlinedTextField(
                                value = areaInput,
                                onValueChange = { areaInput = it },
                                label = { Text("Plot Area (${selectedUnit.label})") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dosage_area_input"),
                                shape = RoundedCornerShape(16.dp)
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(LandUnit.entries) { unit ->
                                    FilterChip(
                                        selected = selectedUnit == unit,
                                        onClick = { selectedUnit = unit },
                                        label = { Text(unit.label) },
                                        shape = RoundedCornerShape(50)
                                    )
                                }
                            }

                            Text(
                                text = "2. Soil Nutrient Status (from Soil Health Card)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen
                            )

                            NutrientSelectorRow("Nitrogen (N)", nLevel) { nLevel = it }
                            NutrientSelectorRow("Phosphorus (P)", pLevel) { pLevel = it }
                            NutrientSelectorRow("Potash (K)", kLevel) { kLevel = it }
                        }
                    }
                }

                // Calculated Output Card
                if (dosage != null && crop != null) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dosage_result_card"),
                            shape = RoundedCornerShape(26.dp),
                            colors = CardDefaults.cardColors(containerColor = AiObsidian),
                            border = BorderStroke(1.2.dp, AiMintGlow.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "${crop.emoji} ${crop.localizedName(language)}",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = AiOnObsidian,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Area equivalent: ${"%.2f".format(dosage.areaInAcres)} Acres",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AiOnObsidianMuted
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = AiSolarGold.copy(alpha = 0.18f),
                                        border = BorderStroke(1.dp, AiSolarGold.copy(alpha = 0.45f))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            horizontalAlignment = Alignment.End
                                        ) {
                                            Text("Estimated Input Cost", style = MaterialTheme.typography.labelSmall, color = AiOnObsidianMuted)
                                            Text(
                                                text = "₹${dosage.totalInputCostInr}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = AiSolarGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // 2x2 Bag & Seed Metric Grid
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    DosageMetricTile(
                                        label = "Seed Quantity",
                                        value = "${"%.1f".format(dosage.seedKg)} kg",
                                        sub = "Estimated ₹${dosage.estimatedSeedCostInr}",
                                        accent = AiMintGlow,
                                        modifier = Modifier.weight(1f)
                                    )
                                    DosageMetricTile(
                                        label = "Urea (45kg bags)",
                                        value = "${"%.1f".format(dosage.ureaBags45Kg)} bags",
                                        sub = "Nitrogen (46% N)",
                                        accent = AiSolarGold,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    DosageMetricTile(
                                        label = "DAP (50kg bags)",
                                        value = "${"%.1f".format(dosage.dapBags50Kg)} bags",
                                        sub = "Phosphorus + Basal N",
                                        accent = Color(0xFF38BDF8),
                                        modifier = Modifier.weight(1f)
                                    )
                                    DosageMetricTile(
                                        label = "MOP (50kg bags)",
                                        value = "${"%.1f".format(dosage.mopBags50Kg)} bags",
                                        sub = "Potash • +${"%.1f".format(dosage.fymTonnes)}t FYM",
                                        accent = Color(0xFFF472B6),
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            val note = "${"%.1f".format(dosage.ureaBags45Kg)} Urea, ${"%.1f".format(dosage.dapBags50Kg)} DAP, ${"%.1f".format(dosage.mopBags50Kg)} MOP bags + ${"%.1f".format(dosage.seedKg)}kg seed"
                                            onLogCostToKhata(crop.nameEn, dosage.totalInputCostInr.toDouble(), note)
                                            loggedMessage = "Logged ₹${dosage.totalInputCostInr} input cost to Farm Khata!"
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("dosage_log_khata_button"),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AiMintGlow,
                                            contentColor = AiObsidian
                                        )
                                    ) {
                                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Log to Khata", fontWeight = FontWeight.Bold)
                                    }

                                    val speakSummary = "For ${"%.1f".format(dosage.areaInAcres)} acres of ${crop.localizedName(language)}, you need ${"%.1f".format(dosage.seedKg)} kg seed, ${"%.1f".format(dosage.ureaBags45Kg)} bags Urea, ${"%.1f".format(dosage.dapBags50Kg)} bags DAP, and ${"%.1f".format(dosage.mopBags50Kg)} bags MOP. Total estimated cost is ${dosage.totalInputCostInr} rupees."
                                    ReadAloudButton(
                                        isSpeaking = speakingId == "dosage_calc",
                                        language = language,
                                        onClick = { onToggleSpeak("dosage_calc", speakSummary) },
                                        compact = true
                                    )
                                }

                                if (loggedMessage != null) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = EmeraldContainer
                                    ) {
                                        Text(
                                            text = loggedMessage ?: "",
                                            modifier = Modifier.padding(10.dp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnEmeraldContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Split Application Schedule
                    item {
                        SectionHeadingRow(
                            icon = Icons.Default.Spa,
                            title = "Recommended Split Schedule",
                            tint = EmeraldPrimary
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
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                dosage.splitSchedule.forEachIndexed { idx, step ->
                                    val bg = when (idx) {
                                        0 -> EmeraldContainer.copy(alpha = 0.55f)
                                        1 -> SkyContainer.copy(alpha = 0.7f)
                                        else -> AmberContainer.copy(alpha = 0.7f)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = bg
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = if (idx == 2) OnAmberContainer else ForestGreen,
                                                modifier = Modifier
                                                    .padding(top = 2.dp)
                                                    .size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = step,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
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
}

@Composable
private fun NutrientSelectorRow(
    label: String,
    selected: NutrientLevel,
    onSelect: (NutrientLevel) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            NutrientLevel.entries.forEach { level ->
                FilterChip(
                    selected = selected == level,
                    onClick = { onSelect(level) },
                    label = { Text(level.label, style = MaterialTheme.typography.labelSmall) },
                    shape = RoundedCornerShape(50)
                )
            }
        }
    }
}

@Composable
private fun DosageMetricTile(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF14281E),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = AiOnObsidianMuted)
            Text(text = value, style = MaterialTheme.typography.titleLarge, color = accent, fontWeight = FontWeight.Bold)
            Text(text = sub, style = MaterialTheme.typography.labelSmall, color = AiOnObsidian.copy(alpha = 0.78f))
        }
    }
}
