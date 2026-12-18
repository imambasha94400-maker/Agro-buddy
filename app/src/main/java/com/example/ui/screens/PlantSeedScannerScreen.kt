package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.data.AppLanguage
import com.example.data.PlantSeedScanResult
import com.example.ui.PlantSeedScanUiState
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.AiSparkleBadge
import com.example.ui.components.AiViewfinderOverlay
import com.example.ui.components.ReadAloudButton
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
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SoilBrown
import com.example.ui.theme.TerracottaRed
import com.example.ui.theme.WarmAmberDark
import java.io.File

private const val TAG = "PlantSeedScannerScreen"

@Composable
fun PlantSeedScannerScreen(
    language: AppLanguage,
    selectedImageUri: Uri?,
    selectedModeHint: String?,
    scanState: PlantSeedScanUiState,
    speakingId: String?,
    onSelectModeHint: (String?) -> Unit,
    onImageSelected: (Uri) -> Unit,
    onRetryScan: () -> Unit,
    onClearScan: () -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onSaveToJournal: (PlantSeedScanResult) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    val context = LocalContext.current
    var cameraFeedback by remember { mutableStateOf<String?>(null) }
    var pendingCaptureUri by remember { mutableStateOf<Uri?>(null) }

    val scanModes = listOf("Seed / Grain", "Vegetable", "Plant / Sapling", "Seed Packet")

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCaptureUri
        if (success && uri != null) {
            cameraFeedback = null
            onImageSelected(uri)
        } else {
            cameraFeedback = "Camera capture cancelled. You can also pick any plant, seed, or vegetable photo from your gallery."
        }
    }

    val launchCameraSafely: () -> Unit = {
        try {
            val uri = createTempPlantSeedUri(context)
            pendingCaptureUri = uri
            cameraFeedback = null
            takePictureLauncher.launch(uri)
        } catch (e: Exception) {
            Log.e(TAG, "Unable to launch camera", e)
            cameraFeedback = "Camera unavailable on this device. Please use 'Upload Photo' instead."
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraSafely()
        } else {
            cameraFeedback = "Camera permission was denied. You can still upload a photo without permissions."
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            cameraFeedback = null
            onImageSelected(uri)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = "Plant, Seed & Veg Scanner",
            subtitle = "Scan any plant, seed, or vegetable for chemicals, soil & items needed",
            icon = Icons.Default.QrCodeScanner,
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
                // Hero Scanner Card
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.2.dp, AiSolarGold.copy(alpha = 0.45f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(152.dp)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(AiObsidian, Color(0xFF153827), Color(0xFF214A2B))
                                        )
                                    )
                            ) {
                                AiViewfinderOverlay(
                                    isScanning = scanState is PlantSeedScanUiState.Scanning
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(14.dp)
                                ) {
                                    AiSparkleBadge(label = "AI GROW & INPUT SCANNER")
                                }
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "Scan Seeds, Plants & Vegetables",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = AiOnObsidian,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Get exact chemicals, soil medium, climate conditions & required items",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AiOnObsidianMuted
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Optional: What are you scanning?",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(scanModes) { mode ->
                                        val selected = selectedModeHint == mode
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onSelectModeHint(mode) },
                                            label = { Text(mode) },
                                            shape = RoundedCornerShape(50),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = EmeraldContainer,
                                                selectedLabelColor = OnEmeraldContainer
                                            )
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            val hasCamPerm = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.CAMERA
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (hasCamPerm) {
                                                launchCameraSafely()
                                            } else {
                                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(54.dp)
                                            .testTag("plant_seed_capture_button"),
                                        shape = RoundedCornerShape(18.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = "Capture Photo",
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Scan Camera",
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            runCatching {
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            }.onFailure {
                                                Log.e(TAG, "Photo picker unavailable", it)
                                                cameraFeedback = "Unable to open gallery on this device."
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(54.dp)
                                            .testTag("plant_seed_upload_button"),
                                        shape = RoundedCornerShape(18.dp),
                                        border = BorderStroke(1.5.dp, EmeraldPrimary),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ForestGreen)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhotoLibrary,
                                            contentDescription = "Upload Photo",
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Upload Photo",
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1
                                        )
                                    }
                                }

                                cameraFeedback?.let { msg ->
                                    Surface(shape = RoundedCornerShape(14.dp), color = AmberContainer) {
                                        Text(
                                            text = msg,
                                            modifier = Modifier.padding(12.dp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnAmberContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Selected Photo Preview
                if (selectedImageUri != null) {
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Scanned Photo",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    OutlinedButton(
                                        onClick = onClearScan,
                                        shape = RoundedCornerShape(50),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text("Clear", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(210.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                ) {
                                    AsyncImage(
                                        model = selectedImageUri,
                                        contentDescription = "Scanned plant, seed, or vegetable photo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    if (scanState is PlantSeedScanUiState.Scanning) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(AiObsidian.copy(alpha = 0.28f))
                                        )
                                        AiViewfinderOverlay(isScanning = true)
                                    }
                                }
                            }
                        }
                    }
                }

                when (scanState) {
                    PlantSeedScanUiState.Idle -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = EmeraldContainer.copy(alpha = 0.45f)),
                                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Spa, contentDescription = null, tint = ForestGreen)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "What this AI Scanner tells you",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ForestGreen
                                        )
                                    }
                                    Text("• Identifies the exact plant, seed, grain, or vegetable.", style = MaterialTheme.typography.bodySmall)
                                    Text("• Chemicals, seed treatments & NPK fertilizers with safe dosage.", style = MaterialTheme.typography.bodySmall)
                                    Text("• Soil type, pH, seedbed/pot medium & spacing to grow in.", style = MaterialTheme.typography.bodySmall)
                                    Text("• Climate, sunlight, watering & tools/items checklist required.", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    PlantSeedScanUiState.Scanning -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = AiObsidian),
                                border = BorderStroke(1.2.dp, AiMintGlow.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        color = AiMintGlow,
                                        modifier = Modifier.size(34.dp),
                                        strokeWidth = 3.5.dp
                                    )
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(
                                            text = "Scanning Plant / Seed & Preparing Grow Plan...",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = AiOnObsidian,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Checking chemicals, soil medium, climate conditions & required farm items",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AiOnObsidianMuted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is PlantSeedScanUiState.Error -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = DangerContainer),
                                border = BorderStroke(1.dp, TerracottaRed.copy(alpha = 0.4f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = TerracottaRed)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Could Not Complete Scan",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF7F1D1D)
                                        )
                                    }
                                    Text(scanState.message, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF7F1D1D))
                                    Button(
                                        onClick = onRetryScan,
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Retry AI Scan")
                                    }
                                }
                            }
                        }
                    }

                    is PlantSeedScanUiState.Success -> {
                        item {
                            PlantSeedResultView(
                                result = scanState.result,
                                language = language,
                                isSpeaking = speakingId == "plant_seed_scan",
                                onToggleSpeak = {
                                    val r = scanState.result
                                    val spoken = "${r.identifiedName}, ${r.itemCategory}. ${r.farmerSummary}. Grow in: ${r.growingMediumAndSoil}. Chemicals: ${r.recommendedChemicals.joinToString(". ")}. Required items: ${r.requiredItemsAndTools.joinToString(", ")}."
                                    onToggleSpeak("plant_seed_scan", spoken)
                                },
                                onSaveToJournal = { onSaveToJournal(scanState.result) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlantSeedResultView(
    result: PlantSeedScanResult,
    language: AppLanguage,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onSaveToJournal: () -> Unit
) {
    var saved by remember(result) { mutableStateOf(false) }
    var checkedItems by remember(result) { mutableStateOf(emptySet<Int>()) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("plant_seed_result_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, EmeraldPrimary.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Identification Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(shape = RoundedCornerShape(50), color = EmeraldContainer) {
                        Text(
                            text = result.itemCategory,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = OnEmeraldContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = result.identifiedName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(shape = RoundedCornerShape(50), color = EmeraldPrimary) {
                    Text(
                        text = "${result.confidencePercent}% Match",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (result.confidencePercent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = EmeraldPrimary,
                trackColor = EmeraldContainer
            )

            // Action Row: Speak + Save to Journal
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ReadAloudButton(
                    isSpeaking = isSpeaking,
                    language = language,
                    onClick = onToggleSpeak,
                    compact = true
                )
                OutlinedButton(
                    onClick = {
                        if (!saved) {
                            saved = true
                            onSaveToJournal()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_plant_seed_journal_button"),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.2.dp, EmeraldPrimary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (saved) EmeraldContainer else Color.Transparent,
                        contentColor = ForestGreen
                    )
                ) {
                    Icon(Icons.Default.BookmarkAdded, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (saved) "Saved to Journal" else "Save to Journal", maxLines = 1)
                }
            }

            // 2. Recommended Chemicals & Fertilizers
            if (result.recommendedChemicals.isNotEmpty()) {
                ScannerSectionBlock(
                    icon = Icons.Default.Science,
                    title = "Recommended Chemicals & Treatments",
                    accentColor = WarmAmberDark,
                    containerColor = AmberContainer.copy(alpha = 0.78f)
                ) {
                    result.recommendedChemicals.forEach { chem ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = WarmAmberDark,
                                modifier = Modifier.padding(top = 2.dp).size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(chem, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (result.organicAlternatives.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldContainer.copy(alpha = 0.85f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Default.Eco, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Organic Option: ${result.organicAlternatives}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnEmeraldContainer,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // 3. Soil & Growing Medium ("In which it has to grow")
            if (result.growingMediumAndSoil.isNotBlank()) {
                ScannerSectionBlock(
                    icon = Icons.Default.Terrain,
                    title = "Where & What Soil/Medium to Grow In",
                    accentColor = SoilBrown,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                ) {
                    Text(result.growingMediumAndSoil, style = MaterialTheme.typography.bodyMedium)
                }
            }

            // 4. Required Growing Conditions
            if (result.requiredConditions.isNotEmpty()) {
                ScannerSectionBlock(
                    icon = Icons.Default.Thermostat,
                    title = "Conditions Required (Temp, Sunlight & Water)",
                    accentColor = SkyBlue,
                    containerColor = SkyContainer.copy(alpha = 0.7f)
                ) {
                    result.requiredConditions.forEach { cond ->
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(SkyBlue)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(cond, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // 5. Required Items, Tools & Supplies (Interactive Checklist)
            if (result.requiredItemsAndTools.isNotEmpty()) {
                ScannerSectionBlock(
                    icon = Icons.Default.Inventory2,
                    title = "Required Items, Tools & Supplies (${checkedItems.size}/${result.requiredItemsAndTools.size} ready)",
                    accentColor = ForestGreen,
                    containerColor = EmeraldContainer.copy(alpha = 0.55f)
                ) {
                    result.requiredItemsAndTools.forEachIndexed { idx, itemText ->
                        val isChecked = idx in checkedItems
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    checkedItems = if (isChecked) checkedItems - idx else checkedItems + idx
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isChecked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                contentDescription = if (isChecked) "Checked" else "Unchecked",
                                tint = if (isChecked) EmeraldPrimary else ForestGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = itemText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // 6. Step-by-Step Grow Guide
            if (result.stepByStepGrowGuide.isNotEmpty()) {
                ScannerSectionBlock(
                    icon = Icons.Default.FormatListNumbered,
                    title = "Step-by-Step Grow & Application Guide",
                    accentColor = ForestGreen,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                    result.stepByStepGrowGuide.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}. $step",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannerSectionBlock(
    icon: ImageVector,
    title: String,
    accentColor: Color,
    containerColor: Color,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }
            content()
        }
    }
}

private fun createTempPlantSeedUri(context: Context): Uri {
    val photoDir = File(context.cacheDir, "plant_seed_photos").apply { mkdirs() }
    val photoFile = File(photoDir, "scan_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        photoFile
    )
}
