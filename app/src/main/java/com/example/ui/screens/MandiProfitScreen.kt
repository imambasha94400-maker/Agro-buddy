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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.MapsLauncher
import com.example.data.AppLanguage
import com.example.data.CropInfo
import com.example.data.PriceTrend
import com.example.ui.AppStrings
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.ReadAloudButton
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.TerracottaRed
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberDark
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

@Composable
fun MandiProfitScreen(
    crops: List<CropInfo>,
    initialTab: Int,
    selectedCropId: String,
    language: AppLanguage,
    speakingId: String?,
    onSelectCrop: (String) -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    val selectedCrop = crops.find { it.id == selectedCropId } ?: crops.firstOrNull()

    // Profit Calculator State
    var acresText by remember { mutableStateOf("2") }
    var seedCostText by remember { mutableStateOf("4500") }
    var fertilizerCostText by remember { mutableStateOf("8500") }
    var laborCostText by remember { mutableStateOf("12000") }
    var expectedYieldText by remember(selectedCrop?.id) {
        mutableStateOf(selectedCrop?.avgYieldQuintalsPerAcre?.toString() ?: "20")
    }
    var sellingPriceText by remember(selectedCrop?.id) {
        mutableStateOf(selectedCrop?.mandiPricePerQuintal?.toString() ?: "2400")
    }

    LaunchedEffect(selectedCrop?.id) {
        selectedCrop?.let {
            expectedYieldText = it.avgYieldQuintalsPerAcre.toString()
            sellingPriceText = it.mandiPricePerQuintal.toString()
        }
    }

    val indianFormat = remember {
        NumberFormat.getNumberInstance(Locale("en", "IN"))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = if (activeTab == 0) AppStrings.moduleMandi(language) else AppStrings.moduleProfit(language),
            subtitle = "Crop rates per quintal with trends & farm net profit estimator",
            icon = if (activeTab == 0) Icons.Default.Storefront else Icons.Default.Calculate,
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
                // Rounded Segmented Tab Switcher
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SegmentPillButton(
                                selected = activeTab == 0,
                                icon = Icons.Default.Storefront,
                                label = AppStrings.moduleMandi(language),
                                onClick = { activeTab = 0 },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_mandi_prices")
                            )
                            SegmentPillButton(
                                selected = activeTab == 1,
                                icon = Icons.Default.Calculate,
                                label = AppStrings.moduleProfit(language),
                                onClick = { activeTab = 1 },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_profit_calculator")
                            )
                        }
                    }
                }

                if (activeTab == 0) {
                    // TAB 1: MANDI MARKET PRICES TABLE
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = EmeraldContainer)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Today's Mandi Reference Rates",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OnEmeraldContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Tap any crop row to estimate farm profit",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnEmeraldContainer.copy(alpha = 0.85f)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                val marketSummary = crops.take(5).joinToString(". ") {
                                    val dir = if (it.trend == PriceTrend.UP) "up" else "down"
                                    "${it.localizedName(language)} is ${it.mandiPricePerQuintal} rupees per quintal, trending $dir"
                                }
                                ReadAloudButton(
                                    isSpeaking = speakingId == "mandi_summary",
                                    language = language,
                                    onClick = { onToggleSpeak("mandi_summary", marketSummary) },
                                    compact = true
                                )
                            }
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = {
                                MapsLauncher.searchNearbyInGoogleMaps(
                                    context = context,
                                    query = "APMC agricultural mandi market near me",
                                    latitude = null,
                                    longitude = null
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("mandi_find_on_maps_button"),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.2.dp, EmeraldPrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Map,
                                contentDescription = "Find nearest mandi on Google Maps",
                                tint = ForestGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Locate Nearest APMC Mandi on Google Maps",
                                color = ForestGreen,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    // Tabular Header + Rows inside Rounded Card
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                // Table Header
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ForestGreen)
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Crop & Mandi",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        modifier = Modifier.weight(1.4f)
                                    )
                                    Text(
                                        text = "₹ / Quintal",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.weight(0.85f)
                                    )
                                    Text(
                                        text = "Trend",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.weight(0.75f)
                                    )
                                }

                                crops.forEachIndexed { idx, crop ->
                                    val isUp = crop.trend == PriceTrend.UP
                                    val trendColor = if (isUp) EmeraldPrimary else TerracottaRed
                                    val trendBg = if (isUp) EmeraldContainer else DangerContainer
                                    val deltaStr = if (crop.priceDelta >= 0) "+₹${crop.priceDelta}" else "-₹${-crop.priceDelta}"

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onSelectCrop(crop.id)
                                                activeTab = 1
                                            }
                                            .padding(horizontal = 14.dp, vertical = 13.dp)
                                            .testTag("mandi_row_${crop.id}"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1.4f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = crop.emoji, fontSize = 24.sp)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = crop.localizedName(language),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = crop.mandiMarket,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Text(
                                            text = "₹${indianFormat.format(crop.mandiPricePerQuintal)}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.weight(0.85f)
                                        )

                                        Box(
                                            modifier = Modifier.weight(0.75f),
                                            contentAlignment = Alignment.CenterEnd
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = trendBg
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = if (isUp) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                                        contentDescription = if (isUp) "Price rising" else "Price falling",
                                                        tint = trendColor,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text(
                                                        text = deltaStr,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = trendColor,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (idx < crops.lastIndex) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // TAB 2: FARM PROFIT CALCULATOR
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "1. Select Crop to Estimate",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(crops, key = { it.id }) { crop ->
                                    FilterChip(
                                        selected = crop.id == selectedCrop?.id,
                                        onClick = { onSelectCrop(crop.id) },
                                        label = { Text("${crop.emoji} ${crop.localizedName(language)}") },
                                        shape = RoundedCornerShape(50),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EmeraldPrimary,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Inputs Card
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "2. Enter Farm Area & Input Costs (₹)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    NumericInputField(
                                        label = "Farm Size (Acres)",
                                        value = acresText,
                                        onValueChange = { acresText = filterDecimal(it) },
                                        tag = "profit_acres_input",
                                        modifier = Modifier.weight(1f)
                                    )
                                    NumericInputField(
                                        label = "Yield (Qtl/Acre)",
                                        value = expectedYieldText,
                                        onValueChange = { expectedYieldText = filterDecimal(it) },
                                        tag = "profit_yield_input",
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    NumericInputField(
                                        label = "Seed Cost (₹)",
                                        value = seedCostText,
                                        onValueChange = { seedCostText = filterDecimal(it) },
                                        tag = "profit_seed_input",
                                        modifier = Modifier.weight(1f)
                                    )
                                    NumericInputField(
                                        label = "Fertilizer & Spray (₹)",
                                        value = fertilizerCostText,
                                        onValueChange = { fertilizerCostText = filterDecimal(it) },
                                        tag = "profit_fertilizer_input",
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    NumericInputField(
                                        label = "Labor & Irrigation (₹)",
                                        value = laborCostText,
                                        onValueChange = { laborCostText = filterDecimal(it) },
                                        tag = "profit_labor_input",
                                        modifier = Modifier.weight(1f)
                                    )
                                    NumericInputField(
                                        label = "Mandi Price (₹/Qtl)",
                                        value = sellingPriceText,
                                        onValueChange = { sellingPriceText = filterDecimal(it) },
                                        tag = "profit_price_input",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // Live Profit Summary Output Card
                    item {
                        val acres = acresText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        val yieldPerAcre = expectedYieldText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        val pricePerQuintal = sellingPriceText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        val seedCost = seedCostText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        val fertCost = fertilizerCostText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        val laborCost = laborCostText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

                        val totalYield = acres * yieldPerAcre
                        val grossRevenue = totalYield * pricePerQuintal
                        val totalCost = seedCost + fertCost + laborCost
                        val netProfit = grossRevenue - totalCost
                        val isProfitable = netProfit >= 0.0
                        val roiPct = if (totalCost > 0) ((netProfit / totalCost) * 100.0) else 0.0
                        val costRatio = if (grossRevenue > 0) (totalCost / grossRevenue).toFloat().coerceIn(0f, 1f) else 1f

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profit_result_card"),
                            shape = RoundedCornerShape(26.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isProfitable) ForestGreen else TerracottaRed
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = if (isProfitable) "ESTIMATED NET PROFIT" else "ESTIMATED NET LOSS",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = WarmAmber
                                        )
                                        Text(
                                            text = "₹${indianFormat.format(netProfit.roundToLong())}",
                                            style = MaterialTheme.typography.displaySmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = WarmAmber
                                    ) {
                                        Text(
                                            text = "ROI ${"%.0f".format(roiPct)}%",
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = OnAmberContainer
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ProfitStatBox(
                                        label = "Estimated Yield",
                                        value = "${"%.1f".format(totalYield)} qtl",
                                        modifier = Modifier.weight(1f)
                                    )
                                    ProfitStatBox(
                                        label = "Gross Revenue",
                                        value = "₹${indianFormat.format(grossRevenue.roundToLong())}",
                                        modifier = Modifier.weight(1f)
                                    )
                                    ProfitStatBox(
                                        label = "Total Cost",
                                        value = "₹${indianFormat.format(totalCost.roundToLong())}",
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Cost Share of Revenue",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                        Text(
                                            text = "${(costRatio * 100).toInt()}% cost / ${((1f - costRatio) * 100).toInt()}% margin",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { costRatio },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = WarmAmber,
                                        trackColor = Color.White.copy(alpha = 0.28f)
                                    )
                                }

                                val cropName = selectedCrop?.localizedName(language) ?: "your crop"
                                val speech = "Profit estimate for $acres acres of $cropName. Estimated yield is ${"%.1f".format(totalYield)} quintals. Gross revenue is ${grossRevenue.roundToLong()} rupees. Total input cost is ${totalCost.roundToLong()} rupees. Estimated net ${if (isProfitable) "profit" else "loss"} is ${kotlin.math.abs(netProfit.roundToLong())} rupees."
                                ReadAloudButton(
                                    isSpeaking = speakingId == "profit_summary",
                                    language = language,
                                    onClick = { onToggleSpeak("profit_summary", speech) },
                                    compact = true
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentPillButton(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) EmeraldPrimary else Color.Transparent
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else ForestGreen,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else ForestGreen,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun NumericInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.testTag(tag)
    )
}

@Composable
private fun ProfitStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.14f)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun filterDecimal(input: String): String {
    var dotSeen = false
    val sb = StringBuilder()
    for (ch in input) {
        if (ch.isDigit()) {
            sb.append(ch)
        } else if (ch == '.' && !dotSeen) {
            dotSeen = true
            sb.append(ch)
        }
    }
    return sb.toString().take(10)
}
