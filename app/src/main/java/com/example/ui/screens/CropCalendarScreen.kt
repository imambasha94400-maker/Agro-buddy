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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.AgriKnowledgeEngine
import com.example.data.AppLanguage
import com.example.data.CropInfo
import com.example.data.CropPlan
import com.example.ui.CloudUiState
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
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.TerracottaRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val DAY_MS = 86_400_000L

@Composable
fun CropCalendarScreen(
    crops: List<CropInfo>,
    plansState: CloudUiState<List<CropPlan>>,
    actionMessage: String?,
    language: AppLanguage,
    speakingId: String?,
    onAddPlan: (cropId: String, cropName: String, plotName: String, acres: Double, sowingEpochMs: Long, notes: String?) -> Unit,
    onToggleStage: (CropPlan, Int) -> Unit,
    onDeletePlan: (String) -> Unit,
    onDismissMessage: () -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    var showCreateForm by remember { mutableStateOf(false) }
    var selectedCrop by remember { mutableStateOf(crops.firstOrNull()) }
    var plotName by remember { mutableStateOf("North Plot") }
    var acresText by remember { mutableStateOf("2.0") }
    var daysAgoOffset by remember { mutableIntStateOf(0) }
    var notesText by remember { mutableStateOf("") }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = "Crop Calendar & Reminders",
            subtitle = "Sowing-to-harvest stage schedule synced to your cloud account",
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!actionMessage.isNullOrBlank()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onDismissMessage),
                            shape = RoundedCornerShape(16.dp),
                            color = EmeraldContainer,
                            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "$actionMessage (tap to dismiss)",
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = OnEmeraldContainer,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Header CTA Card
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = AiObsidian),
                        border = BorderStroke(1.2.dp, AiMintGlow.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Smart Stage Tracker",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = AiOnObsidian,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Auto-calculates weeding, fertilizer splits, pest watch & harvest dates",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AiOnObsidianMuted
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Button(
                                onClick = { showCreateForm = !showCreateForm },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("toggle_add_crop_plan_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AiMintGlow,
                                    contentColor = AiObsidian
                                )
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add crop plan", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (showCreateForm) "Close" else "New Plan", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Create Crop Plan Form
                if (showCreateForm) {
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Start a New Crop Schedule",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen
                                )

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(crops, key = { it.id }) { crop ->
                                        FilterChip(
                                            selected = selectedCrop?.id == crop.id,
                                            onClick = { selectedCrop = crop },
                                            label = { Text("${crop.emoji} ${crop.localizedName(language)}") },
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
                                    OutlinedTextField(
                                        value = plotName,
                                        onValueChange = { plotName = it },
                                        label = { Text("Plot Name") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .testTag("crop_plan_plot_input"),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    OutlinedTextField(
                                        value = acresText,
                                        onValueChange = { acresText = it },
                                        label = { Text("Acres") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier
                                            .weight(0.7f)
                                            .testTag("crop_plan_acres_input"),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                }

                                Text(
                                    text = "When was this crop sown?",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val presets = listOf(0 to "Today", 15 to "15d ago", 30 to "30d ago", 50 to "50d ago")
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(presets) { (days, label) ->
                                        FilterChip(
                                            selected = daysAgoOffset == days,
                                            onClick = { daysAgoOffset = days },
                                            label = { Text(label) },
                                            shape = RoundedCornerShape(50)
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = notesText,
                                    onValueChange = { notesText = it },
                                    label = { Text("Optional variety / irrigation note") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp)
                                )

                                Button(
                                    onClick = {
                                        val crop = selectedCrop ?: return@Button
                                        val acres = acresText.toDoubleOrNull()?.coerceIn(0.1, 5000.0) ?: 1.0
                                        val sowingEpoch = System.currentTimeMillis() - (daysAgoOffset * DAY_MS)
                                        onAddPlan(crop.id, crop.nameEn, plotName, acres, sowingEpoch, notesText)
                                        showCreateForm = false
                                        notesText = ""
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("save_crop_plan_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                ) {
                                    Text("Generate Crop Calendar", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Active Crop Plans List
                when (plansState) {
                    CloudUiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = EmeraldPrimary)
                            }
                        }
                    }

                    is CloudUiState.Error -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = DangerContainer
                            ) {
                                Text(
                                    text = plansState.message,
                                    modifier = Modifier.padding(16.dp),
                                    color = Color(0xFF7F1D1D)
                                )
                            }
                        }
                    }

                    is CloudUiState.Success -> {
                        val plans = plansState.data
                        if (plans.isEmpty()) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(22.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.NotificationsActive,
                                            contentDescription = null,
                                            tint = EmeraldPrimary,
                                            modifier = Modifier.size(38.dp)
                                        )
                                        Text(
                                            text = "No Active Crop Calendars Yet",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Tap 'New Plan' above to select your crop and sowing date. Agro Buddy will schedule every irrigation, fertilizer split, and harvest task.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            item {
                                SectionHeadingRow(
                                    icon = Icons.Default.CalendarMonth,
                                    title = "Active Field Schedules (${plans.size})",
                                    tint = EmeraldPrimary
                                )
                            }

                            items(plans, key = { it.id }) { plan ->
                                val cropInfo = crops.find { it.id.equals(plan.cropId, ignoreCase = true) }
                                val stages = remember(plan.id, plan.sowingDateEpochMs) {
                                    AgriKnowledgeEngine.generateStagesForPlan(plan, cropInfo)
                                }
                                val completedCount = plan.completedStages.size.coerceAtMost(stages.size)
                                val progress = if (stages.isEmpty()) 0f else completedCount.toFloat() / stages.size
                                val nowMs = System.currentTimeMillis()
                                val daysSinceSowing = ((nowMs - plan.sowingDateEpochMs) / DAY_MS).coerceAtLeast(0L)

                                Card(
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.28f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(EmeraldContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(text = cropInfo?.emoji ?: "🌱", style = MaterialTheme.typography.titleLarge)
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${plan.cropName} • ${plan.plotName}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "${"%.1f".format(plan.acres)} acres • Day $daysSinceSowing • Sown ${dateFormatter.format(Date(plan.sowingDateEpochMs))}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            IconButton(onClick = { onDeletePlan(plan.id) }) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteOutline,
                                                    contentDescription = "Delete crop plan",
                                                    tint = TerracottaRed
                                                )
                                            }
                                        }

                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "Season Progress",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = "$completedCount / ${stages.size} tasks done",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ForestGreen
                                                )
                                            }
                                            LinearProgressIndicator(
                                                progress = { progress },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(8.dp)
                                                    .clip(RoundedCornerShape(50)),
                                                color = EmeraldPrimary,
                                                trackColor = EmeraldContainer
                                            )
                                        }

                                        stages.forEach { stage ->
                                            val isDone = stage.stageIndex.toString() in plan.completedStages
                                            val daysUntil = ((stage.dueDateEpochMs - nowMs) / DAY_MS).toInt()
                                            val (badgeText, badgeBg, badgeFg) = when {
                                                isDone -> Triple("Done", EmeraldContainer, OnEmeraldContainer)
                                                daysUntil < 0 -> Triple("Overdue ${-daysUntil}d", DangerContainer, Color(0xFF7F1D1D))
                                                daysUntil <= 3 -> Triple("Due soon", AmberContainer, OnAmberContainer)
                                                else -> Triple("In ${daysUntil}d", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                                            }

                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .clickable { onToggleStage(plan, stage.stageIndex) },
                                                shape = RoundedCornerShape(16.dp),
                                                color = if (isDone) EmeraldContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalAlignment = Alignment.Top
                                                ) {
                                                    Icon(
                                                        imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                                        contentDescription = if (isDone) "Stage completed" else "Mark stage complete",
                                                        tint = if (isDone) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier
                                                            .padding(top = 2.dp)
                                                            .size(22.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = "Day ${stage.dayOffset}: ${stage.title}",
                                                                style = MaterialTheme.typography.titleSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Surface(
                                                                shape = RoundedCornerShape(50),
                                                                color = badgeBg
                                                            ) {
                                                                Text(
                                                                    text = badgeText,
                                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = badgeFg,
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                            }
                                                        }
                                                        Text(
                                                            text = "${dateFormatter.format(Date(stage.dueDateEpochMs))} • ${stage.actionSummary}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        val nextPending = stages.firstOrNull { it.stageIndex.toString() !in plan.completedStages }
                                        val speakText = if (nextPending != null) {
                                            "${plan.cropName} in ${plan.plotName}. Next task is ${nextPending.title} on ${dateFormatter.format(Date(nextPending.dueDateEpochMs))}. ${nextPending.actionSummary}"
                                        } else {
                                            "All scheduled tasks for ${plan.cropName} in ${plan.plotName} are completed!"
                                        }
                                        ReadAloudButton(
                                            isSpeaking = speakingId == "cal_${plan.id}",
                                            language = language,
                                            onClick = { onToggleSpeak("cal_${plan.id}", speakText) },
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
    }
}
