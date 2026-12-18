package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.ai.COMMON_TANK_MIX_PRESETS
import com.example.data.AppLanguage
import com.example.data.TankMixResult
import com.example.ui.TankMixUiState
import com.example.ui.components.AiSparkleBadge
import com.example.ui.components.AiViewfinderOverlay
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.ReadAloudButton
import com.example.ui.components.SectionHeadingRow
import com.example.ui.theme.AiMintGlow
import com.example.ui.theme.AiObsidian
import com.example.ui.theme.AiOnObsidian
import com.example.ui.theme.AiOnObsidianMuted
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.TerracottaRed
import com.example.ui.theme.WarmAmberDark
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun TankMixScreen(
    language: AppLanguage,
    selectedLabelUri: Uri?,
    tankMixState: TankMixUiState,
    speakingId: String?,
    onScanLabel: (Uri, String?, String?) -> Unit,
    onCheckPair: (String, String, String?) -> Unit,
    onClear: () -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onSaveToJournal: (TankMixResult) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    BackHandler { onBackToHome() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var chemicalA by remember { mutableStateOf("") }
    var chemicalB by remember { mutableStateOf("") }
    var cropContext by remember { mutableStateOf("") }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onScanLabel(uri, chemicalB.ifBlank { null }, cropContext.ifBlank { null })
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            onScanLabel(uri, chemicalB.ifBlank { null }, cropContext.ifBlank { null })
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createTempLabelPhotoUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Camera permission denied. Choose a bottle photo from Gallery instead.")
            }
        }
    }

    fun launchCameraScan() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            val uri = createTempLabelPhotoUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    AgriSubScreenHeader(
                        title = "Tank-Mix & Label AI",
                        subtitle = "Check chemical compatibility & scan bottle labels",
                        icon = Icons.Default.Science,
                        language = language,
                        onBackToHome = onBackToHome,
                        onCycleLanguage = onCycleLanguage
                    )
                }

                // Label Vision Scanner Card
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = AiObsidian),
                        border = BorderStroke(1.2.dp, AiMintGlow.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AiSparkleBadge(label = "BOTTLE LABEL SCANNER")
                                if (selectedLabelUri != null || tankMixState != TankMixUiState.Idle) {
                                    Surface(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(50))
                                            .clickable { onClear() },
                                        shape = RoundedCornerShape(50),
                                        color = Color.White.copy(alpha = 0.12f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = "Clear",
                                                tint = AiOnObsidian,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Reset",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AiOnObsidian
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "Scan Pesticide or Fertilizer Bottle Label",
                                style = MaterialTheme.typography.titleMedium,
                                color = AiOnObsidian,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "AI reads active ingredients from the bottle and checks if it's safe to mix with Chemical B below.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AiOnObsidianMuted
                            )

                            if (selectedLabelUri != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                ) {
                                    AsyncImage(
                                        model = selectedLabelUri,
                                        contentDescription = "Scanned bottle label",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    AiViewfinderOverlay(
                                        isScanning = tankMixState is TankMixUiState.Analyzing
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { launchCameraScan() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("tankmix_camera_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AiMintGlow,
                                        contentColor = AiObsidian
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Scan Label", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("tankmix_gallery_button"),
                                    border = BorderStroke(1.dp, AiMintGlow.copy(alpha = 0.6f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoLibrary,
                                        contentDescription = null,
                                        tint = AiOnObsidian,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Gallery", color = AiOnObsidian)
                                }
                            }
                        }
                    }
                }

                // Manual Two-Chemical Tank-Mix Checker
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Or Enter 2 Chemicals to Check Mixing",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Common Indian Farm Pairs (1-Tap Test)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(COMMON_TANK_MIX_PRESETS, key = { it.id }) { preset ->
                                    Surface(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                chemicalA = preset.chemicalA
                                                chemicalB = preset.chemicalB
                                                onCheckPair(
                                                    preset.chemicalA,
                                                    preset.chemicalB,
                                                    cropContext.ifBlank { null }
                                                )
                                            },
                                        shape = RoundedCornerShape(50),
                                        color = EmeraldContainer.copy(alpha = 0.65f),
                                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            text = preset.label,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = OnEmeraldContainer,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = chemicalA,
                                onValueChange = { chemicalA = it },
                                label = { Text("Chemical / Fertilizer A") },
                                placeholder = { Text("e.g., Imidacloprid 17.8% SL or Neem Oil") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("tankmix_chemical_a_input"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = chemicalB,
                                onValueChange = { chemicalB = it },
                                label = { Text("Chemical / Fertilizer B (or Mix Partner)") },
                                placeholder = { Text("e.g., Mancozeb, Copper Oxychloride, Urea") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("tankmix_chemical_b_input"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = cropContext,
                                onValueChange = { cropContext = it },
                                label = { Text("Crop (optional)") },
                                placeholder = { Text("e.g., Chilli, Paddy, Cotton, Tomato") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Button(
                                onClick = {
                                    if (chemicalA.isBlank() || chemicalB.isBlank()) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Enter both Chemical A and Chemical B (or scan a bottle label above).")
                                        }
                                    } else {
                                        onCheckPair(chemicalA, chemicalB, cropContext.ifBlank { null })
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("check_tankmix_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Science,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Check Tank-Mix Safety")
                            }
                        }
                    }
                }

                // AI State Results
                when (tankMixState) {
                    is TankMixUiState.Idle -> Unit

                    is TankMixUiState.Analyzing -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        color = EmeraldPrimary,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = "Analyzing chemical compatibility...",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Checking pH sensitivity, precipitation, phytotoxicity & WALES order",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is TankMixUiState.Error -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = DangerContainer),
                                border = BorderStroke(1.dp, TerracottaRed.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Could Not Complete Check",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TerracottaRed
                                    )
                                    Text(
                                        text = tankMixState.message,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }

                    is TankMixUiState.Success -> {
                        val res = tankMixState.result
                        val (verdictBg, verdictTint, verdictIcon) = when (res.compatibilityStatus.uppercase()) {
                            "SAFE" -> Triple(EmeraldContainer, ForestGreen, Icons.Default.CheckCircle)
                            "INCOMPATIBLE" -> Triple(DangerContainer, TerracottaRed, Icons.Default.Dangerous)
                            else -> Triple(AmberContainer, WarmAmberDark, Icons.Default.Warning)
                        }

                        item {
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = verdictBg),
                                border = BorderStroke(1.5.dp, verdictTint.copy(alpha = 0.55f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = verdictIcon,
                                            contentDescription = res.compatibilityStatus,
                                            tint = verdictTint,
                                            modifier = Modifier.size(30.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${res.compatibilityStatus} • ${res.compatibilityTitle}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = verdictTint
                                            )
                                            Text(
                                                text = "${res.chemicalA}  +  ${res.chemicalB}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    if (res.compatibilitySummary.isNotBlank()) {
                                        Text(
                                            text = res.compatibilitySummary,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ReadAloudButton(
                                            isSpeaking = speakingId == "tankmix_result",
                                            language = language,
                                            onClick = {
                                                val speakText = "${res.compatibilityTitle}. ${res.farmerSummary.ifBlank { res.compatibilitySummary }}"
                                                onToggleSpeak("tankmix_result", speakText)
                                            },
                                            compact = true
                                        )
                                        Button(
                                            onClick = {
                                                onSaveToJournal(res)
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Saved tank-mix advisory to Field Journal.")
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = verdictTint),
                                            modifier = Modifier.testTag("save_tankmix_journal_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.BookmarkAdd,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Save Log")
                                        }
                                    }
                                }
                            }
                        }

                        if (res.chemicalRisks.isNotEmpty()) {
                            item {
                                SectionHeadingRow(
                                    icon = Icons.Default.Warning,
                                    title = "Risks & Reactions to Watch",
                                    tint = TerracottaRed
                                )
                            }
                            item {
                                TankMixBulletCard(
                                    items = res.chemicalRisks,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    borderColor = TerracottaRed.copy(alpha = 0.35f)
                                )
                            }
                        }

                        if (res.mixingOrderSteps.isNotEmpty()) {
                            item {
                                SectionHeadingRow(
                                    icon = Icons.Default.FormatListNumbered,
                                    title = "WALES Mixing / Spray Order",
                                    tint = EmeraldPrimary
                                )
                            }
                            item {
                                TankMixBulletCard(
                                    items = res.mixingOrderSteps,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    borderColor = EmeraldPrimary.copy(alpha = 0.35f),
                                    numbered = true
                                )
                            }
                        }

                        if (res.jarTestSteps.isNotEmpty()) {
                            item {
                                SectionHeadingRow(
                                    icon = Icons.Default.Science,
                                    title = "1-Liter Bottle Jar Test",
                                    tint = SkyBlue
                                )
                            }
                            item {
                                TankMixBulletCard(
                                    items = res.jarTestSteps,
                                    containerColor = SkyContainer.copy(alpha = 0.45f),
                                    borderColor = SkyBlue.copy(alpha = 0.35f),
                                    numbered = true
                                )
                            }
                        }

                        if (res.safetyAndPhiNotes.isNotBlank() || res.organicSaferOption.isNotBlank()) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (res.safetyAndPhiNotes.isNotBlank()) {
                                            Row(verticalAlignment = Alignment.Top) {
                                                Icon(
                                                    imageVector = Icons.Default.Shield,
                                                    contentDescription = null,
                                                    tint = WarmAmberDark,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(
                                                        text = "Water pH, PPE & Waiting Period",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = res.safetyAndPhiNotes,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                        if (res.organicSaferOption.isNotBlank()) {
                                            Row(verticalAlignment = Alignment.Top) {
                                                Icon(
                                                    imageVector = Icons.Default.Eco,
                                                    contentDescription = null,
                                                    tint = ForestGreen,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(
                                                        text = "Safer Organic / Single-Spray Option",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = ForestGreen
                                                    )
                                                    Text(
                                                        text = res.organicSaferOption,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
    }
}

@Composable
private fun TankMixBulletCard(
    items: List<String>,
    containerColor: Color,
    borderColor: Color,
    numbered: Boolean = false
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEachIndexed { index, item ->
                Text(
                    text = if (numbered) "${index + 1}. $item" else "• $item",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

private fun createTempLabelPhotoUri(context: Context): Uri {
    val dir = File(context.cacheDir, "label_photos").apply { mkdirs() }
    val file = File(dir, "label_scan_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
