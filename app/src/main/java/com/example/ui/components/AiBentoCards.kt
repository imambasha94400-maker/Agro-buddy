package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.SpraySafetyLevel
import com.example.data.WeatherAdvisoryData
import com.example.ui.AppStrings
import com.example.ui.theme.AiCyanGlow
import com.example.ui.theme.AiGlassBorder
import com.example.ui.theme.AiMintGlow
import com.example.ui.theme.AiObsidian
import com.example.ui.theme.AiObsidianElevated
import com.example.ui.theme.AiObsidianSurface
import com.example.ui.theme.AiOnObsidian
import com.example.ui.theme.AiOnObsidianMuted
import com.example.ui.theme.AiSolarGold
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SoilBrown
import com.example.ui.theme.TerracottaRed
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberDark

/**
 * Signature Obsidian Glass AI Copilot Command Center at the top of the Home Dashboard.
 * Combines instant local filtering, 1-tap Live AI Google Search, quick AI prompt chips,
 * and 1-tap Vision Leaf Scan.
 */
@Composable
fun AiCopilotCommandCard(
    searchQuery: String,
    districtName: String,
    language: AppLanguage,
    onSearchChange: (String) -> Unit,
    onAskAiLive: (String) -> Unit,
    onOpenLeafScan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val starterPrompts = listOf(
        "Chilli leaf curl cure",
        "Today's AP mandi rates",
        "Paddy NPK schedule",
        "AP drip subsidy scheme"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = AiObsidian),
        border = BorderStroke(
            width = 1.4.dp,
            brush = Brush.linearGradient(
                listOf(
                    AiMintGlow.copy(alpha = 0.7f),
                    AiSolarGold.copy(alpha = 0.45f),
                    AiCyanGlow.copy(alpha = 0.6f)
                )
            )
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF173624),
                            AiObsidian
                        ),
                        center = Offset(720f, 40f),
                        radius = 780f
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AiSparkleBadge(label = "AGRO BUDDY AI • LIVE")
                Text(
                    text = districtName,
                    style = MaterialTheme.typography.labelMedium,
                    color = AiOnObsidianMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = when (language) {
                        AppLanguage.HINDI -> "आपकी खेती के लिए स्मार्ट AI सहायक"
                        AppLanguage.TELUGU -> "మీ వ్యవసాయానికి స్మార్ట్ AI సహాయకుడు"
                        AppLanguage.ENGLISH -> "Your AI Field Intelligence"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = AiOnObsidian,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = when (language) {
                        AppLanguage.HINDI -> "रोग पहचानें, लाइव मंडी भाव या खेती के सवाल पूछें"
                        AppLanguage.TELUGU -> "తెగుళ్ల నిర్ధారణ, మండీ ధరలు లేదా ఏదైనా అడగండి"
                        AppLanguage.ENGLISH -> "Diagnose leaves, analyze soil, or ask live web questions"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = AiOnObsidianMuted
                )
            }

            // Sleek Dark-Glass Prompt Input with built-in AI Send + Camera Scan triggers
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_search_input"),
                    placeholder = {
                        Text(
                            text = AppStrings.searchPlaceholder(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = AiOnObsidianMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Ask AI or Search",
                            tint = AiMintGlow,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear search",
                                    tint = AiOnObsidianMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (searchQuery.isNotBlank()) onAskAiLive(searchQuery)
                        }
                    ),
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AiObsidianSurface,
                        unfocusedContainerColor = AiObsidianElevated,
                        focusedBorderColor = AiMintGlow,
                        unfocusedBorderColor = AiGlassBorder,
                        focusedTextColor = AiOnObsidian,
                        unfocusedTextColor = AiOnObsidian,
                        cursorColor = AiMintGlow
                    )
                )

                // Quick Camera Vision Scan Orb inside the AI bar
                Surface(
                    modifier = Modifier
                        .size(52.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenLeafScan)
                        .testTag("home_quick_scan_button"),
                    shape = RoundedCornerShape(18.dp),
                    color = AiMintGlow
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Scan leaf with AI Camera",
                            tint = AiObsidian,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }
            }

            // One-tap Live AI Starter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(starterPrompts) { prompt ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onAskAiLive(prompt) },
                        shape = RoundedCornerShape(50),
                        color = AiObsidianSurface,
                        border = BorderStroke(1.dp, AiGlassBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = AiSolarGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.labelSmall,
                                color = AiOnObsidian
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full-width Spotlight Bento Card for AI Crop Doctor featuring custom optical leaf artwork
 * and live animated viewfinder reticle.
 */
@Composable
fun AiVisionSpotlightBento(
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(178.dp)
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
            .testTag("module_crop_doctor"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = AiObsidian),
        border = BorderStroke(1.2.dp, AiMintGlow.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_ai_vision_hero_1797252892374),
                contentDescription = "AI Crop Doctor botanical optical scanner",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                AiObsidian.copy(alpha = 0.92f),
                                AiObsidian.copy(alpha = 0.62f),
                                AiObsidian.copy(alpha = 0.25f)
                            )
                        )
                    )
            )
            // Subtle optical viewfinder brackets on the right side
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(150.dp)
                    .fillMaxHeight()
            ) {
                AiViewfinderOverlay(isScanning = false)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                AiSparkleBadge(label = "VISION AI LAB", accentColor = AiMintGlow)

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = AppStrings.moduleCropDoctor(language),
                        style = MaterialTheme.typography.headlineSmall,
                        color = AiOnObsidian,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Instant leaf disease detection, organic cure & safe dosage",
                        style = MaterialTheme.typography.bodySmall,
                        color = AiOnObsidianMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(0.76f)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = AiMintGlow
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = AiObsidian,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = AppStrings.moduleCropDoctorSub(language),
                            style = MaterialTheme.typography.labelLarge,
                            color = AiObsidian,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = AiObsidian,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Asymmetric Bento Row: Live Weather & Spray Telemetry (left 58%) + Agri Maps Radar (right 42%).
 */
@Composable
fun WeatherAndMapsBentoRow(
    weather: WeatherAdvisoryData?,
    language: AppLanguage,
    onOpenWeather: () -> Unit,
    onOpenMaps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safety = weather?.safetyLevel ?: SpraySafetyLevel.SAFE
    val (badgeBg, badgeFg, badgeLabel) = when (safety) {
        SpraySafetyLevel.SAFE -> Triple(AiMintGlow, AiObsidian, AppStrings.safeToSpray(language))
        SpraySafetyLevel.CAUTION -> Triple(AiSolarGold, OnAmberContainer, AppStrings.cautionSpray(language))
        SpraySafetyLevel.AVOID -> Triple(TerracottaRed, Color.White, AppStrings.avoidSpraying(language))
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left 58%: Live Weather & Spray Radar Telemetry Card
        Card(
            modifier = Modifier
                .weight(1.35f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onOpenWeather)
                .testTag("home_weather_banner"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF10241A)),
            border = BorderStroke(1.dp, AiGlassBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF143123), Color(0xFF0D1D15))
                        )
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WbSunny,
                            contentDescription = "Weather",
                            tint = AiSolarGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = weather?.districtName ?: "Guntur, AP",
                            style = MaterialTheme.typography.labelLarge,
                            color = AiOnObsidian,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (weather != null) "${"%.1f".format(weather.temperatureC)}°C" else "--°C",
                    style = MaterialTheme.typography.displaySmall,
                    color = AiOnObsidian,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "💧 ${weather?.humidityPercent ?: "--"}%  •  💨 ${weather?.let { "%.0f".format(it.windSpeedKmh) } ?: "--"} km/h  •  🌧️ ${weather?.rainProbabilityPercent ?: "--"}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = AiOnObsidianMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBg
                ) {
                    Text(
                        text = badgeLabel,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeFg,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Right 42%: Agri Maps & AP Hubs Radar Bento Card
        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onOpenMaps)
                .testTag("module_agri_maps"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.25f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Stylized Mini Radar Canvas Graphic
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(EmeraldContainer.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(
                            color = EmeraldPrimary.copy(alpha = 0.14f),
                            radius = size.minDimension * 0.44f,
                            center = c,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawCircle(
                            color = EmeraldPrimary.copy(alpha = 0.24f),
                            radius = size.minDimension * 0.27f,
                            center = c,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawCircle(
                            color = WarmAmber,
                            radius = 3.5.dp.toPx(),
                            center = Offset(c.x + 22.dp.toPx(), c.y - 12.dp.toPx())
                        )
                        drawCircle(
                            color = SkyBlue,
                            radius = 3.5.dp.toPx(),
                            center = Offset(c.x - 20.dp.toPx(), c.y + 10.dp.toPx())
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = ForestGreen,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Agri Maps",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column {
                    Text(
                        text = AppStrings.moduleAgriMaps(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "26 AP Districts • Mandis",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Precision Agronomy Bento Row: Soil & Water Analyzer (with pH Spectrum Bar) + Crop Guide.
 */
@Composable
fun SoilAndCropGuideBentoRow(
    language: AppLanguage,
    onOpenSoil: () -> Unit,
    onOpenCropGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Soil & Water AI Analyzer Card with Rainbow pH Spectrum Visual
        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onOpenSoil)
                .testTag("module_soil_analyzer"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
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
                            .background(Color(0xFFF3E6DD)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Terrain,
                            contentDescription = "Soil Analyzer",
                            tint = SoilBrown,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = "pH 4–9",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoilBrown,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Custom pH Spectrum Gauge Bar
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                ) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color(0xFFEF4444),
                                Color(0xFFF59E0B),
                                Color(0xFF22C55E),
                                Color(0xFF06B6D4),
                                Color(0xFF3B82F6)
                            )
                        ),
                        cornerRadius = CornerRadius(20f, 20f)
                    )
                    // Neutral pH 6.8 indicator marker
                    drawCircle(
                        color = Color.White,
                        radius = 6.dp.toPx(),
                        center = Offset(size.width * 0.56f, size.height / 2f)
                    )
                    drawCircle(
                        color = AiObsidian,
                        radius = 3.5.dp.toPx(),
                        center = Offset(size.width * 0.56f, size.height / 2f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column {
                    Text(
                        text = AppStrings.moduleSoilAnalyzer(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = AppStrings.moduleSoilAnalyzerSub(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Crop Encyclopedia & Sowing Calendar Card
        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onOpenCropGuide)
                .testTag("module_crop_guide"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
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
                            .background(EmeraldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "Crop Guide",
                            tint = ForestGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = EmeraldContainer
                    ) {
                        Text(
                            text = "130+ Items",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = OnEmeraldContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Visual crop icon cluster
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("🍅", "🥭", "🧅", "🍇").forEach { emoji ->
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = emoji, fontSize = 15.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column {
                    Text(
                        text = AppStrings.moduleEncyclopedia(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "93 crops, seeds & chemicals",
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

/**
 * Farm Economics Bento Row: Mandi Prices (with live sparkline Canvas) + Profit Estimator.
 */
@Composable
fun MandiAndProfitBentoRow(
    language: AppLanguage,
    onOpenMandi: () -> Unit,
    onOpenProfit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Mandi Prices Card with Canvas Sparkline
        Card(
            modifier = Modifier
                .weight(1.15f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onOpenMandi)
                .testTag("module_mandi_prices"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, WarmAmber.copy(alpha = 0.4f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AmberContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = WarmAmberDark,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "₹ / Quintal",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnAmberContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Smooth Market Trend Sparkline
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                ) {
                    val pts = listOf(0.75f, 0.55f, 0.65f, 0.35f, 0.42f, 0.15f)
                    val stepX = size.width / (pts.size - 1)
                    val linePath = Path().apply {
                        pts.forEachIndexed { idx, yFrac ->
                            val x = idx * stepX
                            val y = size.height * yFrac
                            if (idx == 0) moveTo(x, y) else lineTo(x, y)
                        }
                    }
                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            listOf(EmeraldPrimary.copy(alpha = 0.25f), Color.Transparent)
                        )
                    )
                    drawPath(
                        path = linePath,
                        color = EmeraldPrimary,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawCircle(
                        color = EmeraldPrimary,
                        radius = 4.dp.toPx(),
                        center = Offset(size.width, size.height * pts.last())
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column {
                    Text(
                        text = AppStrings.moduleMandi(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = AppStrings.moduleMandiSub(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Profit Estimator Jewel Card
        Card(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onOpenProfit)
                .testTag("module_profit_calc"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E4D44)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF126458), Color(0xFF0A3A33))
                        )
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Calculate,
                        contentDescription = "Profit Estimator",
                        tint = AiSolarGold,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column {
                    Text(
                        text = "₹ ROI",
                        style = MaterialTheme.typography.headlineSmall,
                        color = AiMintGlow,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = AppStrings.moduleProfit(language),
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = AppStrings.moduleProfitSub(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Sleek Wide Live Google AI Search Card.
 */
@Composable
fun LiveGoogleAiBannerCard(
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("module_google_search"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.horizontalGradient(listOf(SkyBlue.copy(alpha = 0.6f), AiMintGlow.copy(alpha = 0.6f)))
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SkyContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.TravelExplore,
                    contentDescription = "Live Google Search",
                    tint = SkyBlue,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = AppStrings.moduleGoogleSearch(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Real-time web citations, MSP rates & subsidies",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = CircleShape,
                color = AiObsidian,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Live Google Search",
                        tint = AiMintGlow,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
