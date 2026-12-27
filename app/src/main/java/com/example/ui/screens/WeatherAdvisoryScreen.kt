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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.util.MapsLauncher
import com.example.data.AgriDistrict
import com.example.data.AppLanguage
import com.example.data.SpraySafetyLevel
import com.example.data.WeatherAdvisoryData
import com.example.ui.AppStrings
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.ReadAloudButton
import com.example.ui.components.SectionHeadingRow
import com.example.ui.components.StateDistrictSelector
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.TerracottaRed
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberDark

@Composable
fun WeatherAdvisoryScreen(
    districts: List<AgriDistrict>,
    selectedDistrict: AgriDistrict,
    weather: WeatherAdvisoryData?,
    isLoading: Boolean,
    language: AppLanguage,
    speakingId: String?,
    onSelectDistrict: (AgriDistrict) -> Unit,
    onRefresh: () -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = AppStrings.moduleWeather(language),
            subtitle = "Real-time wind, humidity, rain risk & spraying safety alert",
            icon = Icons.Default.Cloud,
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
                // District Selector + Refresh
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Select farming district",
                                    tint = ForestGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Farming Region",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalButton(
                                    onClick = {
                                        MapsLauncher.openLocationInGoogleMaps(
                                            context = context,
                                            latitude = selectedDistrict.latitude,
                                            longitude = selectedDistrict.longitude,
                                            label = selectedDistrict.name
                                        )
                                    },
                                    modifier = Modifier.testTag("weather_open_maps_button"),
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Map,
                                        contentDescription = "View region on Google Maps",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Map")
                                }
                                FilledTonalButton(
                                    onClick = onRefresh,
                                    modifier = Modifier.testTag("weather_refresh_button"),
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Refresh weather",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Refresh")
                                }
                            }
                        }

                        StateDistrictSelector(
                            districts = districts,
                            selectedDistrict = selectedDistrict,
                            onSelectDistrict = onSelectDistrict
                        )
                    }
                }

                // Hero Color-Coded Spraying Advisory Banner
                weather?.let { data ->
                    item {
                        val (bannerBg, bannerFg, icon, statusTitle) = when (data.safetyLevel) {
                            SpraySafetyLevel.SAFE -> Quad(
                                EmeraldPrimary,
                                Color.White,
                                Icons.Default.CheckCircle,
                                AppStrings.safeToSpray(language)
                            )
                            SpraySafetyLevel.CAUTION -> Quad(
                                WarmAmber,
                                OnAmberContainer,
                                Icons.Default.Warning,
                                AppStrings.cautionSpray(language)
                            )
                            SpraySafetyLevel.AVOID -> Quad(
                                TerracottaRed,
                                Color.White,
                                Icons.Default.Dangerous,
                                AppStrings.avoidSpraying(language)
                            )
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("spray_advisory_banner"),
                            shape = RoundedCornerShape(26.dp),
                            colors = CardDefaults.cardColors(containerColor = bannerBg),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(bannerFg.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = statusTitle,
                                                tint = bannerFg,
                                                modifier = Modifier.size(30.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = statusTitle,
                                                style = MaterialTheme.typography.headlineSmall,
                                                color = bannerFg,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${data.districtName} • ${data.conditionLabel}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = bannerFg.copy(alpha = 0.9f)
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = bannerFg.copy(alpha = 0.14f)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = data.advisoryHeadline,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = bannerFg,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = data.advisoryDetail,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = bannerFg.copy(alpha = 0.95f)
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = "Best spraying time",
                                        tint = bannerFg,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = data.bestSprayWindow,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = bannerFg
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.Black.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = data.lastUpdatedLabel,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                    }

                                    val speech = "Weather for ${data.districtName}. Temperature ${"%.1f".format(data.temperatureC)} degrees Celsius. Humidity ${data.humidityPercent} percent. Wind speed ${"%.1f".format(data.windSpeedKmh)} kilometers per hour. Rain probability ${data.rainProbabilityPercent} percent. ${data.advisoryHeadline}. ${data.advisoryDetail}."
                                    ReadAloudButton(
                                        isSpeaking = speakingId == "weather_advisory",
                                        language = language,
                                        onClick = { onToggleSpeak("weather_advisory", speech) },
                                        compact = true
                                    )
                                }
                            }
                        }
                    }

                    // 4 Large Visual Weather Metrics Grid (2x2)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                WeatherMetricCard(
                                    icon = Icons.Default.Thermostat,
                                    label = "Temperature",
                                    value = "${"%.1f".format(data.temperatureC)}°C",
                                    status = if (data.temperatureC <= 35.0) "Safe (<35°C)" else "Too Hot",
                                    tint = WarmAmberDark,
                                    bg = AmberContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                WeatherMetricCard(
                                    icon = Icons.Default.WaterDrop,
                                    label = "Humidity",
                                    value = "${data.humidityPercent}%",
                                    status = if (data.humidityPercent in 40..85) "Balanced" else "Watch Drift",
                                    tint = SkyBlue,
                                    bg = SkyContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                WeatherMetricCard(
                                    icon = Icons.Default.Air,
                                    label = "Wind Speed",
                                    value = "${"%.1f".format(data.windSpeedKmh)} km/h",
                                    status = when {
                                        data.windSpeedKmh <= 12.0 -> "Calm (<12)"
                                        data.windSpeedKmh <= 18.0 -> "Moderate"
                                        else -> "High Drift!"
                                    },
                                    tint = if (data.windSpeedKmh > 18.0) TerracottaRed else EmeraldPrimary,
                                    bg = if (data.windSpeedKmh > 18.0) DangerContainer else EmeraldContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                WeatherMetricCard(
                                    icon = Icons.Default.Umbrella,
                                    label = "Rain Risk",
                                    value = "${data.rainProbabilityPercent}%",
                                    status = when {
                                        data.rainProbabilityPercent < 25 -> "Low (<25%)"
                                        data.rainProbabilityPercent < 45 -> "Watch Clouds"
                                        else -> "Washout Risk!"
                                    },
                                    tint = if (data.rainProbabilityPercent >= 45) TerracottaRed else SkyBlue,
                                    bg = if (data.rainProbabilityPercent >= 45) DangerContainer else SkyContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    if (data.irrigationTip.isNotBlank() || data.feelsLikeC != null) {
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = SkyContainer.copy(alpha = 0.55f)),
                                border = BorderStroke(1.dp, SkyBlue.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WaterDrop,
                                        contentDescription = "Irrigation advice",
                                        tint = SkyBlue,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = buildString {
                                                append("Irrigation & Field Tip")
                                                data.feelsLikeC?.let { append(" • Feels like ${"%.1f".format(it)}°C") }
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = SkyBlue,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = data.irrigationTip.ifBlank { "Water crops early morning for optimal absorption." },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (data.forecastDays.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SectionHeadingRow(
                                    icon = Icons.Default.Cloud,
                                    title = "7-Day District Forecast",
                                    tint = ForestGreen
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(data.forecastDays) { day ->
                                        Card(
                                            shape = RoundedCornerShape(18.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .width(126.dp)
                                                    .padding(12.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = day.dateLabel,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = day.conditionLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = "${day.maxTempC.toInt()}° / ${day.minTempC.toInt()}°C",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = WarmAmberDark
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = if (day.rainProbabilityPercent >= 40) DangerContainer else SkyContainer
                                                ) {
                                                    Text(
                                                        text = "Rain ${day.rainProbabilityPercent}%",
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (day.rainProbabilityPercent >= 40) TerracottaRed else SkyBlue,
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
                }

                // Spraying Best Practices Card
                item {
                    SectionHeadingRow(
                        icon = Icons.Default.Shield,
                        title = "Safe Spraying Checklist",
                        tint = ForestGreen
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
                            listOf(
                                "Always spray perpendicular to light wind so mist drifts away from your face.",
                                "Wear gloves, full sleeves, eye protection, and a mask while mixing chemicals.",
                                "Avoid spraying during flowering peak midday hours to protect pollinating bees.",
                                "Use clean water and wash sprayer nozzles thoroughly after every field application."
                            ).forEach { tip ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldPrimary,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = tip,
                                        style = MaterialTheme.typography.bodyMedium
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

@Composable
private fun WeatherMetricCard(
    icon: ImageVector,
    label: String,
    value: String,
    status: String,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = bg
            ) {
                Text(
                    text = status,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = tint,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
