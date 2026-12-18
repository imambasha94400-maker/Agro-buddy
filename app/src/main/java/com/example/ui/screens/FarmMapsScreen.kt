package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.AgriDistrict
import com.example.data.AgriLandmark
import com.example.data.AppLanguage
import com.example.ui.AppStrings
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.ReadAloudButton
import com.example.ui.components.SectionHeadingRow
import com.example.ui.components.StateDistrictSelector
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SoftOffWhite
import com.example.ui.theme.SoilBrown
import com.example.ui.theme.TerracottaRed
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberDark
import com.example.util.MapsLauncher
import kotlin.math.roundToInt

private data class NearbyMapAction(
    val id: String,
    val title: String,
    val emoji: String,
    val mapsQuery: String,
    val icon: ImageVector,
    val accent: Color,
    val bg: Color
)

@Composable
fun FarmMapsScreen(
    landmarks: List<AgriLandmark>,
    districts: List<AgriDistrict>,
    selectedDistrict: AgriDistrict,
    userGpsLocation: Pair<Double, Double>?,
    locationStatusMessage: String?,
    language: AppLanguage,
    speakingId: String?,
    onSelectDistrict: (AgriDistrict) -> Unit,
    onRequestGpsRefresh: () -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf("All") }
    var customMapQuery by remember { mutableStateOf("") }
    var mapFeedback by remember { mutableStateOf<String?>(null) }

    val activeLat = userGpsLocation?.first ?: selectedDistrict.latitude
    val activeLng = userGpsLocation?.second ?: selectedDistrict.longitude

    val filteredLandmarks = remember(landmarks, selectedFilter, activeLat, activeLng) {
        val base = if (selectedFilter == "All") landmarks else landmarks.filter { it.type == selectedFilter }
        base.sortedBy { MapsLauncher.distanceKm(activeLat, activeLng, it.latitude, it.longitude) }
    }

    var selectedLandmark by remember(filteredLandmarks) {
        mutableStateOf(filteredLandmarks.firstOrNull())
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onRequestGpsRefresh()
        } else {
            mapFeedback = "Location permission denied. Using ${selectedDistrict.name} as your map center."
        }
    }

    val nearbyServices = remember {
        listOf(
            NearbyMapAction(
                id = "nearby_seeds",
                title = "Seed & Fertilizer Shops",
                emoji = "🌱",
                mapsQuery = "seed and fertilizer shop near me",
                icon = Icons.Default.Spa,
                accent = EmeraldPrimary,
                bg = EmeraldContainer
            ),
            NearbyMapAction(
                id = "nearby_mandi",
                title = "Nearest APMC Mandi",
                emoji = "🏪",
                mapsQuery = "APMC agricultural mandi market near me",
                icon = Icons.Default.Storefront,
                accent = WarmAmberDark,
                bg = AmberContainer
            ),
            NearbyMapAction(
                id = "nearby_soil_lab",
                title = "Soil Testing Lab / KVK",
                emoji = "🧪",
                mapsQuery = "soil testing laboratory Krishi Vigyan Kendra near me",
                icon = Icons.Default.Science,
                accent = SoilBrown,
                bg = Color(0xFFEFE4DC)
            ),
            NearbyMapAction(
                id = "nearby_cold_storage",
                title = "Cold Storage & Godown",
                emoji = "❄️",
                mapsQuery = "agricultural cold storage warehouse near me",
                icon = Icons.Default.AcUnit,
                accent = SkyBlue,
                bg = SkyContainer
            ),
            NearbyMapAction(
                id = "nearby_tractor",
                title = "Tractor & Pump Repair",
                emoji = "🚜",
                mapsQuery = "tractor and agricultural pump repair center near me",
                icon = Icons.Default.Build,
                accent = ForestGreen,
                bg = Color(0xFFDCEEE0)
            ),
            NearbyMapAction(
                id = "nearby_bank",
                title = "Agri Bank / Kisan Credit",
                emoji = "🏦",
                mapsQuery = "agricultural rural bank Kisan Credit Card near me",
                icon = Icons.Default.AccountBalance,
                accent = Color(0xFF0F766E),
                bg = Color(0xFFCCFBF1)
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = AppStrings.moduleAgriMaps(language),
            subtitle = "Find Mandis, Soil Labs, Seed Shops & Google Maps directions",
            icon = Icons.Default.Map,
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
                // Current Center & Live GPS Button
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MyLocation,
                                            contentDescription = "Your farm location",
                                            tint = ForestGreen,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = if (userGpsLocation != null) "Live GPS Location Active" else "Centered on ${selectedDistrict.name}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${"%.3f".format(activeLat)}°N, ${"%.3f".format(activeLng)}°E",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                FilledTonalButton(
                                    onClick = {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            onRequestGpsRefresh()
                                        } else {
                                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                        }
                                    },
                                    modifier = Modifier.testTag("use_gps_location_button"),
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MyLocation,
                                        contentDescription = "Use GPS",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Use GPS")
                                }
                            }

                            (mapFeedback ?: locationStatusMessage)?.let { note ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = AmberContainer
                                ) {
                                    Text(
                                        text = note,
                                        modifier = Modifier.padding(10.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnAmberContainer
                                    )
                                }
                            }

                            StateDistrictSelector(
                                districts = districts,
                                selectedDistrict = selectedDistrict,
                                onSelectDistrict = onSelectDistrict
                            )
                        }
                    }
                }

                // Custom Google Maps Search & Route Planner
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Search Any Farm, Mandi or Shop on Google Maps",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen
                            )
                            OutlinedTextField(
                                value = customMapQuery,
                                onValueChange = { customMapQuery = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("maps_custom_search_input"),
                                placeholder = { Text("e.g., Guntur Chilli Yard, fertilizer shop, village...") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = ForestGreen
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(18.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SoftOffWhite,
                                    unfocusedContainerColor = SoftOffWhite,
                                    focusedBorderColor = EmeraldPrimary
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val q = customMapQuery.trim().ifBlank { "agriculture market near ${selectedDistrict.name}" }
                                        val ok = MapsLauncher.searchNearbyInGoogleMaps(context, q, activeLat, activeLng)
                                        mapFeedback = if (ok) null else "Unable to launch Google Maps on this device."
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("maps_search_launch_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Map,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Open Maps", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val dest = customMapQuery.trim().ifBlank { selectedDistrict.name }
                                        val ok = MapsLauncher.startDirections(context, null, null, dest)
                                        mapFeedback = if (ok) null else "Unable to start Google Maps navigation."
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("maps_navigate_custom_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.2.dp, ForestGreen)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Directions,
                                        contentDescription = null,
                                        tint = ForestGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Directions", color = ForestGreen, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                // 6 One-Tap Nearby Services on Google Maps
                item {
                    SectionHeadingRow(
                        icon = Icons.Default.LocationOn,
                        title = "Find Nearby on Google Maps",
                        tint = EmeraldPrimary
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        nearbyServices.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { action ->
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable {
                                                val ok = MapsLauncher.searchNearbyInGoogleMaps(
                                                    context = context,
                                                    query = action.mapsQuery,
                                                    latitude = activeLat,
                                                    longitude = activeLng
                                                )
                                                mapFeedback = if (ok) null else "Could not open Google Maps."
                                            }
                                            .testTag(action.id),
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.2.dp, action.accent.copy(alpha = 0.28f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(action.bg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(text = action.emoji, fontSize = 22.sp)
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = action.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Interactive Agricultural Hubs Map & Pin Explorer
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeadingRow(
                            icon = Icons.Default.Map,
                            title = "Interactive Agri Hubs Map",
                            tint = ForestGreen
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("All", "Mandi", "Soil Lab & KVK", "Cold Storage")) { cat ->
                                FilterChip(
                                    selected = selectedFilter == cat,
                                    onClick = { selectedFilter = cat },
                                    label = { Text(cat) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        InteractiveAgriMapCanvas(
                            landmarks = filteredLandmarks,
                            selectedLandmark = selectedLandmark,
                            userLat = activeLat,
                            userLng = activeLng,
                            onSelectLandmark = { selectedLandmark = it }
                        )
                    }
                }

                // Selected Landmark Detail & Directions Card
                selectedLandmark?.let { landmark ->
                    item {
                        val distKm = MapsLauncher.distanceKm(activeLat, activeLng, landmark.latitude, landmark.longitude)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("selected_landmark_card"),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.5.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = EmeraldContainer
                                        ) {
                                            Text(
                                                text = landmark.type,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OnEmeraldContainer,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = landmark.name,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = landmark.cityState,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = AmberContainer
                                    ) {
                                        Text(
                                            text = "${distKm.roundToInt()} km",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = OnAmberContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Text(
                                    text = landmark.services,
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = "Open hours",
                                        tint = ForestGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Hours: ${landmark.openHours}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ForestGreen
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            MapsLauncher.startDirections(
                                                context = context,
                                                latitude = landmark.latitude,
                                                longitude = landmark.longitude,
                                                destinationLabel = landmark.name
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("landmark_directions_button"),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Navigation,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Navigate")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            MapsLauncher.openLocationInGoogleMaps(
                                                context = context,
                                                latitude = landmark.latitude,
                                                longitude = landmark.longitude,
                                                label = landmark.name
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("landmark_open_maps_button"),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.2.dp, ForestGreen)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Map,
                                            contentDescription = null,
                                            tint = ForestGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Pin on Maps", color = ForestGreen)
                                    }
                                }

                                val speech = "${landmark.name} in ${landmark.cityState}. Approximately ${distKm.roundToInt()} kilometers away. Services: ${landmark.services}. Open ${landmark.openHours}."
                                ReadAloudButton(
                                    isSpeaking = speakingId == "landmark_${landmark.id}",
                                    language = language,
                                    onClick = { onToggleSpeak("landmark_${landmark.id}", speech) },
                                    compact = true
                                )
                            }
                        }
                    }
                }

                // List of All Agricultural Centers Sorted by Distance
                items(filteredLandmarks, key = { it.id }) { landmark ->
                    val distKm = MapsLauncher.distanceKm(activeLat, activeLng, landmark.latitude, landmark.longitude)
                    val isSelected = selectedLandmark?.id == landmark.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { selectedLandmark = landmark },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) EmeraldContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 1.8.dp else 1.dp,
                            color = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val pinEmoji = when (landmark.type) {
                                "Mandi" -> "🏪"
                                "Soil Lab & KVK" -> "🧪"
                                else -> "❄️"
                            }
                            Text(text = pinEmoji, fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = landmark.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${landmark.cityState} • ${distKm.roundToInt()} km",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.Directions,
                                contentDescription = "Directions to ${landmark.name}",
                                tint = EmeraldPrimary,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        MapsLauncher.startDirections(
                                            context = context,
                                            latitude = landmark.latitude,
                                            longitude = landmark.longitude,
                                            destinationLabel = landmark.name
                                        )
                                    }
                                    .padding(4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractiveAgriMapCanvas(
    landmarks: List<AgriLandmark>,
    selectedLandmark: AgriLandmark?,
    userLat: Double,
    userLng: Double,
    onSelectLandmark: (AgriLandmark) -> Unit
) {
    // Bounding box covering major Indian agricultural corridors (Lat 8..33, Lng 70..84)
    val minLat = 9.0
    val maxLat = 32.5
    val minLng = 71.5
    val maxLng = 83.0

    fun project(lat: Double, lng: Double, widthPx: Float, heightPx: Float): Offset {
        val xNorm = ((lng - minLng) / (maxLng - minLng)).toFloat().coerceIn(0.08f, 0.92f)
        val yNorm = (1.0 - ((lat - minLat) / (maxLat - minLat))).toFloat().coerceIn(0.1f, 0.9f)
        return Offset(xNorm * widthPx, yNorm * heightPx)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.5.dp, EmeraldPrimary.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFE3F2E5), Color(0xFFD4ECDC), Color(0xFFE9F4EA))
                    )
                )
        ) {
            val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
            val userPos = project(userLat, userLng, widthPx, heightPx)

            // Map grid, topography contours & dashed route line to selected landmark
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gridColor = ForestGreen.copy(alpha = 0.1f)
                val cols = 6
                val rows = 5
                for (c in 1 until cols) {
                    val x = size.width * c / cols
                    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.5f)
                }
                for (r in 1 until rows) {
                    val y = size.height * r / rows
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
                }

                // Draw route line from user location to selected landmark
                selectedLandmark?.let { target ->
                    val targetPos = project(target.latitude, target.longitude, size.width, size.height)
                    drawLine(
                        color = WarmAmberDark,
                        start = userPos,
                        end = targetPos,
                        strokeWidth = 5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                    )
                }

                // User current region / GPS pulse ring
                drawCircle(
                    color = SkyBlue.copy(alpha = 0.22f),
                    radius = 28f,
                    center = userPos
                )
                drawCircle(
                    color = SkyBlue,
                    radius = 11f,
                    center = userPos
                )
                drawCircle(
                    color = Color.White,
                    radius = 5f,
                    center = userPos
                )
            }

            // Interactive Landmark Pins
            landmarks.forEach { landmark ->
                val pos = project(landmark.latitude, landmark.longitude, widthPx, heightPx)
                val isSelected = selectedLandmark?.id == landmark.id
                val pinColor = when (landmark.type) {
                    "Mandi" -> EmeraldPrimary
                    "Soil Lab & KVK" -> WarmAmberDark
                    else -> SkyBlue
                }
                val pinSizePx = if (isSelected) 42 else 32
                Surface(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (pos.x - pinSizePx * 1.4f).roundToInt(),
                                y = (pos.y - pinSizePx * 1.4f).roundToInt()
                            )
                        }
                        .size(if (isSelected) 40.dp else 32.dp)
                        .clip(CircleShape)
                        .clickable { onSelectLandmark(landmark) },
                    shape = CircleShape,
                    color = if (isSelected) TerracottaRed else pinColor,
                    border = BorderStroke(2.dp, Color.White),
                    shadowElevation = if (isSelected) 6.dp else 2.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = landmark.name,
                            tint = Color.White,
                            modifier = Modifier.size(if (isSelected) 24.dp else 18.dp)
                        )
                    }
                }
            }

            // Compact Legend Pill
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.9f)
            ) {
                Text(
                    text = "🔵 You  🟢 Mandi  🟠 Soil Lab  🩵 Storage • Tap any pin",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = ForestGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
