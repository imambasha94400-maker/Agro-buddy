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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.SoilAnalysisResult
import com.example.data.SoilProfile
import com.example.ui.AppStrings
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.ReadAloudButton
import com.example.ui.components.SectionHeadingRow
import com.example.ui.components.parseHexColor
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoilBrown
import com.example.ui.theme.TerracottaRed
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberDark
import kotlin.math.roundToInt

@Composable
fun SoilAnalyzerScreen(
    soils: List<SoilProfile>,
    selectedSoilId: String,
    ph: Float,
    moisturePct: Int,
    tempC: Float,
    analysis: SoilAnalysisResult,
    language: AppLanguage,
    speakingId: String?,
    onSelectSoil: (String) -> Unit,
    onPhChange: (Float) -> Unit,
    onMoistureChange: (Int) -> Unit,
    onTempChange: (Float) -> Unit,
    onOpenCropDetail: (String) -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit,
    onSaveSoilTestToJournal: () -> Unit = {}
) {
    val activeSoil = soils.find { it.id == selectedSoilId }
    var soilSaved by remember(selectedSoilId, ph, moisturePct, tempC) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = AppStrings.moduleSoilAnalyzer(language),
            subtitle = "Adjust soil type, pH, moisture & temperature to get top crop matches",
            icon = Icons.Default.Terrain,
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
                // Visual Soil Cross-Section Banner
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_soil_earth_1797083992574),
                            contentDescription = "Soil layers and plant roots diagram",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(145.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                // 1. Visual Soil Type Selector
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeadingRow(
                            icon = Icons.Default.Terrain,
                            title = "1. Select Your Soil Type",
                            tint = SoilBrown
                        )
                        val rows = soils.chunked(2)
                        rows.forEach { rowSoils ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowSoils.forEach { soil ->
                                    val isSelected = soil.id == selectedSoilId
                                    val swatch = parseHexColor(soil.colorHex, SoilBrown)
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable { onSelectSoil(soil.id) }
                                            .testTag("soil_selector_${soil.id}"),
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) EmeraldContainer else MaterialTheme.colorScheme.surface
                                        ),
                                        border = BorderStroke(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.outline
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(swatch)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = soil.localizedName(language),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "pH ${soil.idealPhRange}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        activeSoil?.let {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "${it.waterRetention}. ${it.descriptionEn}",
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // 2. Interactive Sliders for pH, Moisture %, Temperature °C
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "2. Set Soil & Climate Readings",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen
                            )

                            // Soil pH Slider (4.0 - 9.0)
                            val phTag = when {
                                ph < 5.8f -> "Acidic"
                                ph > 7.8f -> "Alkaline"
                                else -> "Ideal Neutral"
                            }
                            val phColor = when {
                                ph < 5.8f -> TerracottaRed
                                ph > 7.8f -> WarmAmberDark
                                else -> EmeraldPrimary
                            }
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Science,
                                            contentDescription = "Soil pH",
                                            tint = phColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Soil pH",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = phColor.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "${"%.1f".format(ph)} • $phTag",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = phColor
                                        )
                                    }
                                }
                                Slider(
                                    value = ph,
                                    onValueChange = { onPhChange((it * 10f).roundToInt() / 10f) },
                                    valueRange = 4.0f..9.0f,
                                    modifier = Modifier.testTag("soil_ph_slider"),
                                    colors = SliderDefaults.colors(
                                        thumbColor = phColor,
                                        activeTrackColor = phColor
                                    )
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("4.0 (Acidic)", style = MaterialTheme.typography.labelSmall)
                                    Text("7.0 (Neutral)", style = MaterialTheme.typography.labelSmall)
                                    Text("9.0 (Alkaline)", style = MaterialTheme.typography.labelSmall)
                                }
                            }

                            // Moisture Slider (10% - 100%)
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.WaterDrop,
                                            contentDescription = "Soil moisture",
                                            tint = SkyBlue,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Soil Moisture",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = SkyBlue.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "$moisturePct%",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = SkyBlue
                                        )
                                    }
                                }
                                Slider(
                                    value = moisturePct.toFloat(),
                                    onValueChange = { onMoistureChange(it.roundToInt()) },
                                    valueRange = 10f..100f,
                                    modifier = Modifier.testTag("soil_moisture_slider"),
                                    colors = SliderDefaults.colors(
                                        thumbColor = SkyBlue,
                                        activeTrackColor = SkyBlue
                                    )
                                )
                            }

                            // Temperature Slider (10°C - 45°C)
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Thermostat,
                                            contentDescription = "Temperature",
                                            tint = WarmAmberDark,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Field Temperature",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = AmberContainer
                                    ) {
                                        Text(
                                            text = "${tempC.roundToInt()}°C",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = OnAmberContainer
                                        )
                                    }
                                }
                                Slider(
                                    value = tempC,
                                    onValueChange = { onTempChange(it.roundToInt().toFloat()) },
                                    valueRange = 10f..45f,
                                    modifier = Modifier.testTag("soil_temp_slider"),
                                    colors = SliderDefaults.colors(
                                        thumbColor = WarmAmber,
                                        activeTrackColor = WarmAmber
                                    )
                                )
                            }
                        }
                    }
                }

                // 3. Soil Health Status & Corrective Amendments Card
                item {
                    val (statusBg, statusFg, statusIcon) = when (analysis.healthLevel) {
                        "OPTIMAL" -> Triple(EmeraldContainer, OnEmeraldContainer, Icons.Default.CheckCircle)
                        "ACTION_NEEDED" -> Triple(DangerContainer, Color(0xFF7F1D1D), Icons.Default.Warning)
                        else -> Triple(AmberContainer, OnAmberContainer, Icons.Default.Warning)
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("soil_health_card"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = statusBg),
                        border = BorderStroke(1.dp, statusFg.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = statusIcon,
                                    contentDescription = analysis.healthStatus,
                                    tint = statusFg,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = analysis.healthStatus,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = statusFg
                                )
                            }
                            Text(
                                text = analysis.healthSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = statusFg
                            )
                            Text(
                                text = "Recommended Soil Amendments:",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = statusFg
                            )
                            analysis.amendments.forEach { tip ->
                                Text(
                                    text = "• $tip",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = statusFg
                                )
                            }

                            val topNames = analysis.topMatches.joinToString(", ") { it.crop.localizedName(language) }
                            val speechText = "${analysis.healthStatus}. ${analysis.healthSummary}. Recommended amendments: ${analysis.amendments.joinToString(". ")}. Top matching crops are $topNames."
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ReadAloudButton(
                                    isSpeaking = speakingId == "soil_analysis",
                                    language = language,
                                    onClick = { onToggleSpeak("soil_analysis", speechText) },
                                    compact = true
                                )
                                OutlinedButton(
                                    onClick = {
                                        if (!soilSaved) {
                                            soilSaved = true
                                            onSaveSoilTestToJournal()
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("save_soil_journal_button"),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.2.dp, statusFg.copy(alpha = 0.55f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = statusFg
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.BookmarkAdded,
                                        contentDescription = "Save soil test to field journal",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (soilSaved) "Saved to Journal" else "Save to Journal",
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Top 3 Matching Crops
                item {
                    SectionHeadingRow(
                        icon = Icons.Default.Eco,
                        title = "Top 3 Recommended Crops",
                        tint = EmeraldPrimary
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        analysis.topMatches.forEachIndexed { index, match ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable { onOpenCropDetail(match.crop.id) }
                                    .testTag("soil_match_crop_${index + 1}"),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.25f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(50.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(EmeraldContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = match.crop.emoji, fontSize = 28.sp)
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "#${index + 1} ${match.crop.localizedName(language)}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = match.matchReason,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = EmeraldPrimary
                                        ) {
                                            Text(
                                                text = "${match.scorePercent}%",
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White
                                            )
                                        }
                                    }

                                    LinearProgressIndicator(
                                        progress = { (match.scorePercent / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = EmeraldPrimary,
                                        trackColor = EmeraldContainer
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
