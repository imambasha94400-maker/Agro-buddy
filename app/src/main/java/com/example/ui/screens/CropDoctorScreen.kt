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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.CropDiagnosisResult
import com.example.data.CropInfo
import com.example.data.DiseaseReference
import com.example.ui.AppStrings
import com.example.ui.DiagnosisUiState
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.AiSparkleBadge
import com.example.ui.components.AiViewfinderOverlay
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
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.TerracottaRed
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberDark
import java.io.File

private const val TAG = "CropDoctorScreen"

@Composable
fun CropDoctorScreen(
    crops: List<CropInfo>,
    diseases: List<DiseaseReference>,
    language: AppLanguage,
    selectedLeafUri: Uri?,
    selectedCropHint: String?,
    diagnosisState: DiagnosisUiState,
    speakingId: String?,
    onSelectCropHint: (String?) -> Unit,
    onLeafImageSelected: (Uri) -> Unit,
    onRetryDiagnosis: () -> Unit,
    onClearDiagnosis: () -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit,
    onSaveDiagnosisToJournal: (CropDiagnosisResult) -> Unit = {}
) {
    val context = LocalContext.current
    var cameraFeedback by remember { mutableStateOf<String?>(null) }
    var pendingCaptureUri by remember { mutableStateOf<Uri?>(null) }
    var expandedOfflineDiseaseId by remember { mutableStateOf<String?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCaptureUri
        if (success && uri != null) {
            cameraFeedback = null
            onLeafImageSelected(uri)
        } else {
            cameraFeedback = "Camera capture cancelled. You can also upload any leaf photo from your gallery."
        }
    }

    val launchCameraSafely: () -> Unit = {
        try {
            val uri = createTempLeafPhotoUri(context)
            pendingCaptureUri = uri
            cameraFeedback = null
            takePictureLauncher.launch(uri)
        } catch (e: Exception) {
            Log.e(TAG, "Unable to launch camera", e)
            cameraFeedback = "Camera unavailable on this device. Please use 'Upload Leaf Image' instead."
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraSafely()
        } else {
            cameraFeedback = "Camera permission was denied. You can still upload a leaf photo without permissions."
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            cameraFeedback = null
            onLeafImageSelected(uri)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = AppStrings.moduleCropDoctor(language),
            subtitle = "Capture or upload a leaf photo for instant AI disease diagnosis",
            icon = Icons.Default.CameraAlt,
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
                // Prominent Action Bar + Visual Leaf Scan Banner
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(176.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_ai_vision_hero_1797252892374),
                                    contentDescription = "AI Leaf Scanner visual",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0x330A150F), Color(0xE60A150F))
                                            )
                                        )
                                )
                                AiViewfinderOverlay(
                                    isScanning = diagnosisState is DiagnosisUiState.Analyzing
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(14.dp)
                                ) {
                                    AiSparkleBadge(label = "AI OPTICAL DIAGNOSTICS")
                                }
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "Point & Diagnose Crop Health",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = AiOnObsidian,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Capture a bright close-up of affected leaves or stems",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AiOnObsidianMuted
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Optional Crop Hint Chips
                                Text(
                                    text = "Optional: Select Crop Type (helps accuracy)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(crops.take(8), key = { it.id }) { crop ->
                                        val selected = selectedCropHint == crop.nameEn
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onSelectCropHint(crop.nameEn) },
                                            label = { Text("${crop.emoji} ${crop.localizedName(language)}") },
                                            shape = RoundedCornerShape(50),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = EmeraldContainer,
                                                selectedLabelColor = OnEmeraldContainer
                                            )
                                        )
                                    }
                                }

                                // Two Large Primary Action Buttons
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
                                            .testTag("capture_camera_button"),
                                        shape = RoundedCornerShape(18.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = "Capture Camera Photo",
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = AppStrings.capturePhoto(language),
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            try {
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(
                                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                                    )
                                                )
                                            } catch (e: Exception) {
                                                Log.e(TAG, "Photo picker unavailable", e)
                                                cameraFeedback = "Unable to open photo gallery on this device."
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(54.dp)
                                            .testTag("upload_leaf_button"),
                                        shape = RoundedCornerShape(18.dp),
                                        border = BorderStroke(1.5.dp, EmeraldPrimary),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ForestGreen)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhotoLibrary,
                                            contentDescription = "Upload Leaf Photo",
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = AppStrings.uploadLeafPhoto(language),
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1
                                        )
                                    }
                                }

                                cameraFeedback?.let { msg ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = AmberContainer
                                    ) {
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

                // Selected Image Preview + Diagnosis Output
                if (selectedLeafUri != null) {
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
                                        text = "Selected Leaf Photo",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    OutlinedButton(
                                        onClick = onClearDiagnosis,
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
                                        .height(220.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                ) {
                                    AsyncImage(
                                        model = selectedLeafUri,
                                        contentDescription = "Selected crop leaf photo for AI diagnosis",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    if (diagnosisState is DiagnosisUiState.Analyzing) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(AiObsidian.copy(alpha = 0.25f))
                                        )
                                        AiViewfinderOverlay(isScanning = true)
                                    }
                                }
                            }
                        }
                    }
                }

                when (diagnosisState) {
                    DiagnosisUiState.Idle -> Unit
                    DiagnosisUiState.Analyzing -> {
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
                                            text = "AI Crop Doctor is inspecting your leaf...",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = AiOnObsidian,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Detecting leaf spots, pest damage, organic & safe chemical dosages",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AiOnObsidianMuted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is DiagnosisUiState.Error -> {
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
                                        Icon(
                                            imageVector = Icons.Default.ErrorOutline,
                                            contentDescription = "Analysis error",
                                            tint = TerracottaRed,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Could Not Complete AI Scan",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color(0xFF7F1D1D),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = diagnosisState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF7F1D1D)
                                    )
                                    Button(
                                        onClick = onRetryDiagnosis,
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Retry AI Analysis")
                                    }
                                }
                            }
                        }
                    }

                    is DiagnosisUiState.Success -> {
                        item {
                            DiagnosisResultCard(
                                result = diagnosisState.result,
                                language = language,
                                isSpeaking = speakingId == "ai_diagnosis",
                                onToggleSpeak = {
                                    val r = diagnosisState.result
                                    val spoken = "${r.diseaseName} on ${r.affectedCrop}. Confidence ${r.confidencePercent} percent. Severity ${r.severity}. ${r.farmerSummary}. Organic remedy: ${r.organicRemedy}. Chemical treatment: ${r.chemicalTreatment}."
                                    onToggleSpeak("ai_diagnosis", spoken)
                                },
                                onSaveToJournal = { onSaveDiagnosisToJournal(diagnosisState.result) }
                            )
                        }
                    }
                }

                // Offline Visual Disease & Pest Reference Guide
                item {
                    SectionHeadingRow(
                        icon = Icons.Default.BugReport,
                        title = "Offline Disease & Pest Reference Guide",
                        tint = WarmAmberDark
                    )
                }

                items(diseases, key = { it.id }) { disease ->
                    val expanded = expandedOfflineDiseaseId == disease.id
                    OfflineDiseaseCard(
                        disease = disease,
                        language = language,
                        expanded = expanded,
                        isSpeaking = speakingId == "disease_${disease.id}",
                        onToggleExpand = {
                            expandedOfflineDiseaseId = if (expanded) null else disease.id
                        },
                        onToggleSpeak = {
                            val speech = "${disease.localizedName(language)}. Severity ${disease.severity}. Symptoms: ${disease.symptoms}. Organic remedy: ${disease.organicRemedy}. Chemical treatment: ${disease.chemicalTreatment}."
                            onToggleSpeak("disease_${disease.id}", speech)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DiagnosisResultCard(
    result: CropDiagnosisResult,
    language: AppLanguage,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onSaveToJournal: () -> Unit
) {
    var savedToJournal by remember(result) { mutableStateOf(false) }
    val (severityBg, severityFg) = when (result.severity.lowercase()) {
        "healthy", "low" -> EmeraldContainer to OnEmeraldContainer
        "moderate" -> AmberContainer to OnAmberContainer
        else -> DangerContainer to Color(0xFF7F1D1D)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("diagnosis_result_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, EmeraldPrimary.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: Disease Name + Severity Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = result.affectedCrop.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldPrimary
                    )
                    Text(
                        text = result.diseaseName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = severityBg
                ) {
                    Text(
                        text = "${result.severity} Severity",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = severityFg,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Confidence Score Gauge
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "AI Confidence Score",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${result.confidencePercent}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                }
                LinearProgressIndicator(
                    progress = { (result.confidencePercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = EmeraldPrimary,
                    trackColor = EmeraldContainer
                )
            }

            // Read Aloud + Save to Field Journal Row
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
                        if (!savedToJournal) {
                            savedToJournal = true
                            onSaveToJournal()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_diagnosis_journal_button"),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.2.dp, EmeraldPrimary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (savedToJournal) EmeraldContainer else Color.Transparent,
                        contentColor = ForestGreen
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.BookmarkAdded,
                        contentDescription = "Save diagnosis to field journal",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (savedToJournal) "Saved to Journal" else "Save to Journal",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
            }

            if (result.symptomsObserved.isNotBlank()) {
                AdvisoryDetailBlock(
                    icon = Icons.Default.BugReport,
                    title = "Observed Symptoms",
                    body = result.symptomsObserved,
                    accentColor = ForestGreen,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            // Organic Remedy
            AdvisoryDetailBlock(
                icon = Icons.Default.Eco,
                title = "Organic & Natural Remedy",
                body = result.organicRemedy,
                accentColor = EmeraldPrimary,
                containerColor = EmeraldContainer.copy(alpha = 0.65f)
            )

            // Chemical Treatment (Safe Dosage)
            AdvisoryDetailBlock(
                icon = Icons.Default.Science,
                title = "Chemical Treatment (Safe Dosage)",
                body = result.chemicalTreatment,
                accentColor = WarmAmberDark,
                containerColor = AmberContainer.copy(alpha = 0.8f)
            )

            // Prevention Steps
            if (result.preventionSteps.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Prevention Steps",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen
                            )
                        }
                        result.preventionSteps.forEach { step ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = step,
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

@Composable
private fun AdvisoryDetailBlock(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
    accentColor: Color,
    containerColor: Color
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun OfflineDiseaseCard(
    disease: DiseaseReference,
    language: AppLanguage,
    expanded: Boolean,
    isSpeaking: Boolean,
    onToggleExpand: () -> Unit,
    onToggleSpeak: () -> Unit
) {
    val (sevBg, sevFg) = when (disease.severity.lowercase()) {
        "high" -> DangerContainer to Color(0xFF7F1D1D)
        "moderate" -> AmberContainer to OnAmberContainer
        else -> EmeraldContainer to OnEmeraldContainer
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onToggleExpand),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(sevBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.BugReport,
                        contentDescription = disease.localizedName(language),
                        tint = sevFg,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = disease.localizedName(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = sevBg
                    ) {
                        Text(
                            text = "${disease.severity} Risk",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = sevFg
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = ForestGreen
                )
            }

            Text(
                text = disease.symptoms,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (expanded) {
                AdvisoryDetailBlock(
                    icon = Icons.Default.Eco,
                    title = "Organic Remedy",
                    body = disease.organicRemedy,
                    accentColor = EmeraldPrimary,
                    containerColor = EmeraldContainer.copy(alpha = 0.6f)
                )
                AdvisoryDetailBlock(
                    icon = Icons.Default.Science,
                    title = "Chemical Treatment (Safe Dosage)",
                    body = disease.chemicalTreatment,
                    accentColor = WarmAmberDark,
                    containerColor = AmberContainer.copy(alpha = 0.75f)
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Prevention Steps",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                    disease.preventionSteps.forEach { step ->
                        Text(
                            text = "• $step",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                ReadAloudButton(
                    isSpeaking = isSpeaking,
                    language = language,
                    onClick = onToggleSpeak,
                    compact = true
                )
            }
        }
    }
}

private fun createTempLeafPhotoUri(context: Context): Uri {
    val photoDir = File(context.cacheDir, "leaf_photos").apply { mkdirs() }
    val photoFile = File(photoDir, "leaf_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        photoFile
    )
}
