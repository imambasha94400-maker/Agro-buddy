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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AgriKnowledgeEngine
import com.example.data.AppLanguage
import com.example.data.LivestockRecord
import com.example.ui.AiTextState
import com.example.ui.CloudUiState
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.AiErrorActionCard
import com.example.ui.components.AiSparkleBadge
import com.example.ui.components.ReadAloudButton
import com.example.ui.components.SectionHeadingRow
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
import com.example.ui.theme.TerracottaRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val VACCINE_DAY_MS = 86_400_000L

@Composable
fun LivestockCareScreen(
    livestockState: CloudUiState<List<LivestockRecord>>,
    livestockAiState: AiTextState,
    actionMessage: String?,
    language: AppLanguage,
    speakingId: String?,
    onAddLivestock: (animalType: String, tagName: String, count: Long, avgWeightKg: Double, milkLiters: Double, lastVaccine: String?, nextDueEpochMs: Long, notes: String?) -> Unit,
    onLogVaccination: (animalId: String, vaccineName: String, nextDueEpochMs: Long) -> Unit,
    onDeleteLivestock: (String) -> Unit,
    onAskVetAi: (animalType: String, symptoms: String) -> Unit,
    onDismissMessage: () -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0: My Herd & Vaccines, 1: Feed Ration, 2: AI Vet Helper

    // Add herd form state
    var showAddForm by remember { mutableStateOf(false) }
    var newType by remember { mutableStateOf("BUFFALO") }
    var tagName by remember { mutableStateOf("") }
    var countText by remember { mutableStateOf("2") }
    var weightText by remember { mutableStateOf("450") }
    var milkText by remember { mutableStateOf("12") }
    var dueDaysText by remember { mutableStateOf("30") }

    // Feed ration calculator state
    var rationType by remember { mutableStateOf("BUFFALO") }
    var rationCount by remember { mutableStateOf("2") }
    var rationWeight by remember { mutableStateOf("450") }
    var rationMilk by remember { mutableStateOf("14") }

    // AI vet symptom helper state
    var vetAnimalType by remember { mutableStateOf("CATTLE") }
    var symptomInput by remember { mutableStateOf("") }

    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = "Livestock & Dairy Care",
            subtitle = "Herd vaccination tracker, feed ration calculator & AI vet helper",
            icon = Icons.Default.Pets,
            language = language,
            onBackToHome = onBackToHome,
            onCycleLanguage = onCycleLanguage
        )

        TabRow(selectedTabIndex = activeTab, containerColor = MaterialTheme.colorScheme.surface) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Herd & Vaccines") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Feed Ration") })
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("AI Vet Helper") })
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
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
                            modifier = Modifier.fillMaxWidth().clickable(onClick = onDismissMessage),
                            shape = RoundedCornerShape(16.dp),
                            color = EmeraldContainer
                        ) {
                            Text(
                                text = "$actionMessage (tap to dismiss)",
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = OnEmeraldContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                when (activeTab) {
                    // TAB 0: MY HERD & VACCINES
                    0 -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = AiObsidian),
                                border = BorderStroke(1.2.dp, AiMintGlow.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Dairy & Livestock Tracker", style = MaterialTheme.typography.titleLarge, color = AiOnObsidian, fontWeight = FontWeight.Bold)
                                        Text("Never miss FMD, HS, BQ, PPR, or Ranikhet boosters.", style = MaterialTheme.typography.bodySmall, color = AiOnObsidianMuted)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = { showAddForm = !showAddForm },
                                        modifier = Modifier.testTag("livestock_add_button"),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AiMintGlow, contentColor = AiObsidian)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Add livestock", modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (showAddForm) "Close" else "Add", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        if (showAddForm) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.4f))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Register Animals / Flock", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            listOf("CATTLE", "BUFFALO", "GOAT", "POULTRY").forEach { type ->
                                                FilterChip(
                                                    selected = newType == type,
                                                    onClick = {
                                                        newType = type
                                                        weightText = when (type) {
                                                            "CATTLE" -> "380"
                                                            "BUFFALO" -> "480"
                                                            "GOAT" -> "32"
                                                            else -> "2"
                                                        }
                                                        milkText = if (type in listOf("CATTLE", "BUFFALO")) "10" else "0"
                                                    },
                                                    label = { Text(type.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall) },
                                                    shape = RoundedCornerShape(50)
                                                )
                                            }
                                        }
                                        OutlinedTextField(
                                            value = tagName,
                                            onValueChange = { tagName = it },
                                            label = { Text("Name / Group Label (e.g. Murrah Dairy Shed)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth().testTag("livestock_name_input"),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(
                                                value = countText,
                                                onValueChange = { countText = it },
                                                label = { Text("Count") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            OutlinedTextField(
                                                value = weightText,
                                                onValueChange = { weightText = it },
                                                label = { Text("Avg kg") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                singleLine = true,
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            OutlinedTextField(
                                                value = milkText,
                                                onValueChange = { milkText = it },
                                                label = { Text("Milk L/d") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                singleLine = true,
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                        }
                                        OutlinedTextField(
                                            value = dueDaysText,
                                            onValueChange = { dueDaysText = it },
                                            label = { Text("Next vaccine due in (days)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        Button(
                                            onClick = {
                                                if (tagName.isNotBlank()) {
                                                    val count = countText.toLongOrNull()?.coerceIn(1, 50000) ?: 1L
                                                    val wt = weightText.toDoubleOrNull()?.coerceIn(0.5, 2000.0) ?: 350.0
                                                    val milk = milkText.toDoubleOrNull()?.coerceIn(0.0, 5000.0) ?: 0.0
                                                    val dueDays = dueDaysText.toLongOrNull()?.coerceAtLeast(0L) ?: 30L
                                                    val dueMs = System.currentTimeMillis() + dueDays * VACCINE_DAY_MS
                                                    val defaultVax = AgriKnowledgeEngine.recommendedVaccinesFor(newType).firstOrNull()?.first
                                                    onAddLivestock(newType, tagName, count, wt, milk, defaultVax, dueMs, null)
                                                    tagName = ""
                                                    showAddForm = false
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("livestock_save_button"),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                        ) {
                                            Text("Save Herd Record", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        when (livestockState) {
                            CloudUiState.Loading -> item {
                                Box(modifier = Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = EmeraldPrimary)
                                }
                            }
                            is CloudUiState.Error -> item {
                                Surface(shape = RoundedCornerShape(16.dp), color = DangerContainer) {
                                    Text(livestockState.message, modifier = Modifier.padding(14.dp), color = Color(0xFF7F1D1D))
                                }
                            }
                            is CloudUiState.Success -> {
                                val records = livestockState.data
                                if (records.isEmpty()) {
                                    item {
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Text(
                                                text = "No animals added yet. Tap 'Add' above to track dairy cattle, buffalo, goats, or poultry vaccines.",
                                                modifier = Modifier.padding(18.dp),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                } else {
                                    items(records, key = { it.id }) { rec ->
                                        val daysLeft = ((rec.nextVaccineDueEpochMs - System.currentTimeMillis()) / VACCINE_DAY_MS).toInt()
                                        val (vBg, vFg, vLabel) = when {
                                            daysLeft < 0 -> Triple(DangerContainer, Color(0xFF7F1D1D), "Vaccine Overdue ${-daysLeft}d")
                                            daysLeft <= 10 -> Triple(AmberContainer, OnAmberContainer, "Vaccine Due in ${daysLeft}d")
                                            else -> Triple(EmeraldContainer, OnEmeraldContainer, "Next Vaccine: ${dateFmt.format(Date(rec.nextVaccineDueEpochMs))}")
                                        }
                                        Card(
                                            shape = RoundedCornerShape(22.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("${rec.tagName} (${rec.count} ${rec.animalType.lowercase()})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                        Text("Avg ${rec.avgWeightKg.toInt()} kg • Milk ${"%.1f".format(rec.dailyMilkLiters)} L/day", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                    IconButton(onClick = { onDeleteLivestock(rec.id) }) {
                                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete record", tint = TerracottaRed)
                                                    }
                                                }
                                                Surface(shape = RoundedCornerShape(50), color = vBg) {
                                                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(Icons.Default.Vaccines, contentDescription = null, tint = vFg, modifier = Modifier.size(14.dp))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(vLabel, style = MaterialTheme.typography.labelSmall, color = vFg, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        val nextDue = System.currentTimeMillis() + 180L * VACCINE_DAY_MS
                                                        onLogVaccination(rec.id, rec.lastVaccineName ?: "FMD / Routine Booster", nextDue)
                                                    },
                                                    shape = RoundedCornerShape(14.dp)
                                                ) {
                                                    Icon(Icons.Default.Vaccines, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Mark Vaccinated (+6 Months)", style = MaterialTheme.typography.labelMedium)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Standard Vaccination Reference Guide
                        item {
                            SectionHeadingRow(icon = Icons.Default.Vaccines, title = "Standard Vaccine Calendar", tint = EmeraldPrimary)
                        }
                        item {
                            val schedule = AgriKnowledgeEngine.recommendedVaccinesFor(newType)
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    schedule.forEach { (name, timing) ->
                                        Column {
                                            Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen)
                                            Text(timing, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // TAB 1: FEED RATION CALCULATOR
                    1 -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Daily Feed Ration Inputs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("CATTLE", "BUFFALO", "GOAT", "POULTRY").forEach { type ->
                                            FilterChip(
                                                selected = rationType == type,
                                                onClick = {
                                                    rationType = type
                                                    rationWeight = when (type) {
                                                        "CATTLE" -> "380"
                                                        "BUFFALO" -> "480"
                                                        "GOAT" -> "32"
                                                        else -> "2"
                                                    }
                                                },
                                                label = { Text(type.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall) },
                                                shape = RoundedCornerShape(50),
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = EmeraldContainer,
                                                    selectedLabelColor = OnEmeraldContainer
                                                )
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(value = rationCount, onValueChange = { rationCount = it }, label = { Text("Animals") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp))
                                        OutlinedTextField(value = rationWeight, onValueChange = { rationWeight = it }, label = { Text("Avg kg") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp))
                                        OutlinedTextField(value = rationMilk, onValueChange = { rationMilk = it }, label = { Text("Milk L/d") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp))
                                    }
                                }
                            }
                        }

                        item {
                            val plan = AgriKnowledgeEngine.calculateLivestockRation(
                                animalType = rationType,
                                count = rationCount.toIntOrNull() ?: 1,
                                avgWeightKg = rationWeight.toDoubleOrNull() ?: 400.0,
                                dailyMilkLiters = rationMilk.toDoubleOrNull() ?: 10.0
                            )
                            Card(
                                shape = RoundedCornerShape(26.dp),
                                colors = CardDefaults.cardColors(containerColor = AiObsidian),
                                border = BorderStroke(1.2.dp, AiMintGlow.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Daily Balanced Ration", style = MaterialTheme.typography.titleLarge, color = AiOnObsidian, fontWeight = FontWeight.Bold)
                                    RationRow("Green Fodder (Napier / Lucerne)", "${"%.1f".format(plan.greenFodderKgPerDay)} kg / day", AiMintGlow)
                                    RationRow("Dry Fodder (Straw / Hay)", "${"%.1f".format(plan.dryFodderKgPerDay)} kg / day", AiSolarGold)
                                    RationRow("Concentrate / Pellet Mix", "${"%.1f".format(plan.concentrateKgPerDay)} kg / day", Color(0xFF38BDF8))
                                    RationRow("Mineral Mixture + Salt", "${plan.mineralMixGramsPerDay} g / day", AiOnObsidian)
                                    RationRow("Clean Drinking Water", "${plan.cleanWaterLitersPerDay} Liters / day", Color(0xFF38BDF8))
                                    Text(plan.scheduleTip, style = MaterialTheme.typography.bodySmall, color = AiOnObsidianMuted)
                                    val speech = "Daily feed ration: ${"%.1f".format(plan.greenFodderKgPerDay)} kg green fodder, ${"%.1f".format(plan.dryFodderKgPerDay)} kg dry fodder, ${"%.1f".format(plan.concentrateKgPerDay)} kg concentrate mix, ${plan.mineralMixGramsPerDay} grams mineral mix, and ${plan.cleanWaterLitersPerDay} liters clean water."
                                    ReadAloudButton(
                                        isSpeaking = speakingId == "livestock_ration",
                                        language = language,
                                        onClick = { onToggleSpeak("livestock_ration", speech) },
                                        compact = true
                                    )
                                }
                            }
                        }
                    }

                    // TAB 2: AI VET SYMPTOM HELPER
                    2 -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.LocalHospital, contentDescription = null, tint = TerracottaRed, modifier = Modifier.size(22.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("AI Livestock First-Aid Guide", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("CATTLE", "BUFFALO", "GOAT", "POULTRY").forEach { type ->
                                            FilterChip(
                                                selected = vetAnimalType == type,
                                                onClick = { vetAnimalType = type },
                                                label = { Text(type.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall) },
                                                shape = RoundedCornerShape(50)
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = symptomInput,
                                        onValueChange = { symptomInput = it },
                                        label = { Text("Describe symptoms (e.g. sudden milk drop, swollen udder, fever)") },
                                        minLines = 3,
                                        modifier = Modifier.fillMaxWidth().testTag("livestock_symptom_input"),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    Button(
                                        onClick = { onAskVetAi(vetAnimalType, symptomInput) },
                                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("livestock_ask_ai_button"),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AiObsidian, contentColor = AiMintGlow)
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Get Immediate AI Care Guidance", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        when (livestockAiState) {
                            AiTextState.Idle -> Unit
                            AiTextState.Loading -> item {
                                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = AiObsidian)) {
                                    Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(color = AiMintGlow, modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text("Checking veterinary first-aid guidance...", color = AiOnObsidian)
                                    }
                                }
                            }
                            is AiTextState.Streaming, is AiTextState.Success -> {
                                val text = when (livestockAiState) {
                                    is AiTextState.Streaming -> livestockAiState.text
                                    is AiTextState.Success -> livestockAiState.text
                                    else -> ""
                                }
                                item {
                                    Card(
                                        shape = RoundedCornerShape(24.dp),
                                        colors = CardDefaults.cardColors(containerColor = AiObsidian),
                                        border = BorderStroke(1.2.dp, AiMintGlow.copy(alpha = 0.5f))
                                    ) {
                                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            AiSparkleBadge(label = "AI LIVESTOCK CARE")
                                            Text(text = text, style = MaterialTheme.typography.bodyMedium, color = AiOnObsidian)
                                            ReadAloudButton(
                                                isSpeaking = speakingId == "livestock_ai",
                                                language = language,
                                                onClick = { onToggleSpeak("livestock_ai", text) },
                                                compact = true
                                            )
                                        }
                                    }
                                }
                            }
                            is AiTextState.Error -> item {
                                AiErrorActionCard(
                                    title = "Vet AI Unavailable",
                                    message = livestockAiState.message,
                                    retryLabel = "Retry AI Guidance",
                                    onRetry = if (symptomInput.isNotBlank()) {
                                        { onAskVetAi(vetAnimalType, symptomInput) }
                                    } else {
                                        null
                                    }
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
private fun RationRow(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = AiOnObsidianMuted)
        Text(value, style = MaterialTheme.typography.titleSmall, color = color, fontWeight = FontWeight.Bold)
    }
}
