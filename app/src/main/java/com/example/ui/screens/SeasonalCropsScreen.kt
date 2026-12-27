package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.ui.components.AgriSubScreenHeader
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
import com.example.ui.theme.WarmAmberDark

private enum class CropSeasonBucket(
    val title: String,
    val months: String,
    val climateNote: String,
    val icon: ImageVector,
    val accentColor: Color,
    val badgeBg: Color
) {
    KHARIF(
        title = "Kharif",
        months = "June – Oct (Monsoon)",
        climateNote = "Warm humid monsoon season. Best for paddy, cotton, soybean, maize, millets, pulses, and turmeric.",
        icon = Icons.Default.WaterDrop,
        accentColor = ForestGreen,
        badgeBg = EmeraldContainer
    ),
    RABI(
        title = "Rabi",
        months = "Nov – Apr (Winter)",
        climateNote = "Cool dry winter season. Best for wheat, mustard, chickpea, barley, potato, onion, garlic, and coriander.",
        icon = Icons.Default.AcUnit,
        accentColor = SkyBlue,
        badgeBg = SkyContainer
    ),
    ZAID(
        title = "Zaid / Summer",
        months = "Mar – June (Summer)",
        climateNote = "Hot dry summer crops with irrigation. Best for watermelon, muskmelon, cucumber, gourds, moong, and sesame.",
        icon = Icons.Default.WbSunny,
        accentColor = WarmAmberDark,
        badgeBg = AmberContainer
    ),
    PERENNIAL(
        title = "Perennial",
        months = "Year-Round / Multi-Year",
        climateNote = "Orchards, plantation, fodder, and long-term income crops like mango, coconut, coffee, tea, banana, and aloe vera.",
        icon = Icons.Default.AllInclusive,
        accentColor = Color(0xFF6A1B9A),
        badgeBg = Color(0xFFF3E5F5)
    )
}

private fun CropInfo.matchesSeasonBucket(bucket: CropSeasonBucket): Boolean {
    val s = season.lowercase()
    return when (bucket) {
        CropSeasonBucket.KHARIF -> "kharif" in s || "all-season" in s
        CropSeasonBucket.RABI -> "rabi" in s || "cool" in s || "all-season" in s
        CropSeasonBucket.ZAID -> "zaid" in s || "summer" in s || "all-season" in s
        CropSeasonBucket.PERENNIAL -> "perennial" in s || "annual" in s || "year-round" in s || "months" in s
    }
}

@Composable
fun SeasonalCropsScreen(
    crops: List<CropInfo>,
    language: AppLanguage,
    onOpenCropDetail: (String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    var activeSeason by remember { mutableStateOf(CropSeasonBucket.KHARIF) }
    var selectedCategory by remember { mutableStateOf("All") }
    var query by remember { mutableStateOf("") }

    val seasonCrops = remember(crops, activeSeason) {
        crops.filter { it.matchesSeasonBucket(activeSeason) }
    }
    val categories = remember(seasonCrops) {
        listOf("All") + seasonCrops.map { it.category }.distinct().sorted()
    }
    val filteredCrops = remember(seasonCrops, selectedCategory, query) {
        val q = query.trim()
        seasonCrops.filter { c ->
            val catOk = selectedCategory == "All" || c.category == selectedCategory
            val qOk = q.isEmpty() ||
                c.nameEn.contains(q, ignoreCase = true) ||
                c.nameHi.contains(q, ignoreCase = true) ||
                c.nameTe.contains(q, ignoreCase = true) ||
                c.category.contains(q, ignoreCase = true)
            catOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = "Crops by Season",
            subtitle = "What to grow in Kharif, Rabi, Zaid & Year-Round (${crops.size} crops)",
            icon = Icons.Default.CalendarMonth,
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Season Selector Row
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CropSeasonBucket.entries) { bucket ->
                            val selected = bucket == activeSeason
                            val count = remember(crops, bucket) {
                                crops.count { it.matchesSeasonBucket(bucket) }
                            }
                            Surface(
                                onClick = {
                                    activeSeason = bucket
                                    selectedCategory = "All"
                                },
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) AiObsidian else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (selected) AiMintGlow else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.testTag("season_tab_${bucket.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = bucket.icon,
                                        contentDescription = null,
                                        tint = if (selected) AiMintGlow else bucket.accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = bucket.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) AiOnObsidian else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "$count crops",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) AiMintGlow else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Active Season Overview Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = activeSeason.badgeBg),
                        border = BorderStroke(1.dp, activeSeason.accentColor.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${activeSeason.title} Season",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = activeSeason.accentColor
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = activeSeason.accentColor
                                ) {
                                    Text(
                                        text = activeSeason.months,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = activeSeason.climateNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Search & Category Chips
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search ${activeSeason.title} crops...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = EmeraldPrimary) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = EmeraldPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("season_search_input")
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = cat == selectedCategory,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) },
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
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onOpenCropDetail(crop.id) }
                            .testTag("seasonal_crop_${crop.id}"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(crop.emoji, fontSize = 28.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = crop.localizedName(language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${crop.category} • ${crop.season}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Thermostat, null, tint = WarmAmberDark, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = " ${crop.minTempC.toInt()}–${crop.maxTempC.toInt()}°C",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(shape = RoundedCornerShape(50), color = AmberContainer) {
                                        Text(
                                            text = "pH ${crop.minPh}–${crop.maxPh}",
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnAmberContainer
                                        )
                                    }
                                    Surface(shape = RoundedCornerShape(50), color = EmeraldContainer) {
                                        Text(
                                            text = "₹${crop.mandiPricePerQuintal}/qtl",
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnEmeraldContainer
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
