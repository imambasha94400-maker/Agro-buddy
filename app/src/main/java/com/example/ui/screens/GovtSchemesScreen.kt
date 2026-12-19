package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AlarmAdd
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.AgriDistrict
import com.example.data.AgriKnowledgeEngine
import com.example.data.AppLanguage
import com.example.data.GovtScheme
import com.example.data.SchemeReminder
import com.example.ui.CloudUiState
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.ReadAloudButton
import com.example.ui.components.SectionHeadingRow
import com.example.ui.theme.AiMintGlow
import com.example.ui.theme.AiObsidian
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
import com.example.ui.theme.TerracottaRed
import com.example.ui.theme.WarmAmberDark
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val DAY_MS = 86_400_000L

@Composable
fun GovtSchemesScreen(
    selectedDistrict: AgriDistrict,
    remindersState: CloudUiState<List<SchemeReminder>>,
    actionMessage: String?,
    language: AppLanguage,
    speakingId: String?,
    onAddSchemeReminder: (
        schemeId: String,
        schemeName: String,
        reminderType: String,
        remindAtEpochMs: Long,
        releaseWindowLabel: String,
        note: String?
    ) -> Unit,
    onToggleReminderDone: (reminderId: String, completed: Boolean) -> Unit,
    onDeleteReminder: (reminderId: String) -> Unit,
    onDismissMessage: () -> Unit,
    onAskLiveAiForScheme: (String) -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("All") }
    var hasLandRecord by remember { mutableStateOf(true) }
    var hasAadhaarBank by remember { mutableStateOf(true) }
    var isSmallFarmer by remember { mutableStateOf(true) }
    var expandedSchemeId by remember { mutableStateOf<String?>(null) }

    // Reminder Picker Dialog State
    var reminderTargetScheme by remember { mutableStateOf<GovtScheme?>(null) }
    var selectedReminderType by remember { mutableStateOf("INSTALLMENT_RELEASE") }
    var remindInDays by remember { mutableIntStateOf(7) }
    var reminderNote by remember { mutableStateOf("") }

    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    val categories = listOf("All", "Direct Benefit", "Insurance", "Irrigation Subsidy", "Credit", "Soil & Inputs")
    val schemes = remember(selectedDistrict.state, selectedCategory) {
        AgriKnowledgeEngine.allGovtSchemes.filter { scheme ->
            val stateMatches = scheme.stateScope == "All India" || scheme.stateScope.equals(selectedDistrict.state, ignoreCase = true)
            val catMatches = selectedCategory == "All" || scheme.category == selectedCategory
            stateMatches && catMatches
        }
    }

    val reminders = (remindersState as? CloudUiState.Success)?.data.orEmpty()
    val pendingRemindersCount = reminders.count { !it.isCompleted }
    val readinessScore = listOf(hasLandRecord, hasAadhaarBank, isSmallFarmer).count { it }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = "Kisan Government Schemes & Reminders",
            subtitle = "Release timings, subsidies & reminders for ${selectedDistrict.state}",
            icon = Icons.Default.AccountBalance,
            language = language,
            onBackToHome = onBackToHome,
            onCycleLanguage = onCycleLanguage
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                actionMessage?.let { msg ->
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = EmeraldContainer,
                            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(msg, style = MaterialTheme.typography.bodySmall, color = OnEmeraldContainer, modifier = Modifier.weight(1f))
                                TextButton(onClick = onDismissMessage) {
                                    Text("OK", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // 1. My Kisan Scheme Release Reminders Tracker
                item {
                    SectionHeadingRow(
                        icon = Icons.Default.NotificationsActive,
                        title = "My Scheme Release Reminders ($pendingRemindersCount active)",
                        tint = WarmAmberDark
                    )
                }

                item {
                    if (reminders.isEmpty()) {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = AmberContainer.copy(alpha = 0.55f)),
                            border = BorderStroke(1.dp, WarmAmberDark.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.AlarmAdd, contentDescription = null, tint = WarmAmberDark, modifier = Modifier.size(26.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "No Kisan scheme reminders saved yet. Tap 'Set Reminder' on any scheme below to track installment release dates, PMFBY cutoffs, or eKYC checks.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnAmberContainer
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            reminders.forEach { reminder ->
                                val (typeLabel, badgeBg, badgeFg) = reminderTypeBadge(reminder.reminderType)
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (reminder.isCompleted) {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        }
                                    ),
                                    border = BorderStroke(1.dp, badgeFg.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = reminder.isCompleted,
                                            onCheckedChange = { onToggleReminderDone(reminder.id, it) },
                                            colors = CheckboxDefaults.colors(checkedColor = EmeraldPrimary)
                                        )
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(shape = RoundedCornerShape(50), color = badgeBg) {
                                                    Text(
                                                        text = typeLabel,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = badgeFg,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                Text(
                                                    text = "Due: ${dateFmt.format(Date(reminder.remindAtEpochMs))}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ForestGreen,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                            Text(
                                                text = reminder.schemeName,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                textDecoration = if (reminder.isCompleted) TextDecoration.LineThrough else null
                                            )
                                            Text(
                                                text = reminder.releaseWindowLabel,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            if (!reminder.note.isNullOrBlank()) {
                                                Text(
                                                    text = "Note: ${reminder.note}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = WarmAmberDark
                                                )
                                            }
                                        }
                                        IconButton(onClick = { onDeleteReminder(reminder.id) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete reminder", tint = TerracottaRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Interactive Farmer Eligibility Readiness Card
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = AiObsidian),
                        border = BorderStroke(1.2.dp, AiMintGlow.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Quick Eligibility Checker", style = MaterialTheme.typography.titleMedium, color = AiOnObsidian, fontWeight = FontWeight.Bold)
                                Surface(shape = RoundedCornerShape(50), color = AiMintGlow.copy(alpha = 0.2f)) {
                                    Text(
                                        text = "$readinessScore / 3 Ready",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AiMintGlow,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            EligibilityCheckItem("Land record / Pattadar passbook or lease", hasLandRecord) { hasLandRecord = it }
                            EligibilityCheckItem("Aadhaar linked to bank account (eKYC)", hasAadhaarBank) { hasAadhaarBank = it }
                            EligibilityCheckItem("Small / marginal farmer (under 5 acres)", isSmallFarmer) { isSmallFarmer = it }
                        }
                    }
                }

                // Category Filter Row
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldContainer,
                                    selectedLabelColor = OnEmeraldContainer
                                )
                            )
                        }
                    }
                }

                item {
                    SectionHeadingRow(
                        icon = Icons.Default.Verified,
                        title = "Kisan Schemes & Release Timings (${schemes.size})",
                        tint = EmeraldPrimary
                    )
                }

                items(schemes, key = { it.id }) { scheme ->
                    val expanded = expandedSchemeId == scheme.id
                    val likelyEligible = hasAadhaarBank && (hasLandRecord || scheme.id in listOf("pmfby", "soil_health_card", "enam"))
                    val hasActiveReminder = reminders.any { it.schemeId == scheme.id && !it.isCompleted }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { expandedSchemeId = if (expanded) null else scheme.id }
                            .testTag("scheme_card_${scheme.id}"),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (likelyEligible) EmeraldPrimary.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        item {
                                            Surface(shape = RoundedCornerShape(50), color = EmeraldContainer) {
                                                Text(
                                                    text = scheme.stateScope,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = OnEmeraldContainer,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        item {
                                            Surface(shape = RoundedCornerShape(50), color = AmberContainer) {
                                                Text(
                                                    text = scheme.category,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = OnAmberContainer,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        if (hasActiveReminder) {
                                            item {
                                                Surface(shape = RoundedCornerShape(50), color = SkyContainer) {
                                                    Text(
                                                        text = "Reminder Active",
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = SkyBlue,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Text(scheme.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = scheme.benefitHighlight,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EmeraldPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Icon(
                                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (expanded) "Collapse" else "Expand",
                                    tint = ForestGreen
                                )
                            }

                            // Release Time & Next Window Strip (always visible!)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SkyContainer.copy(alpha = 0.55f)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Schedule, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Release Time: ${scheme.nextReleaseTiming}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFF0C4A6E),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Cycle: ${scheme.releaseSchedule}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Text(scheme.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            // Quick Set Reminder Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        reminderTargetScheme = scheme
                                        selectedReminderType = when (scheme.category) {
                                            "Insurance" -> "APPLICATION_CUTOFF"
                                            "Credit" -> "RENEWAL_ALERT"
                                            else -> "INSTALLMENT_RELEASE"
                                        }
                                        remindInDays = 7
                                        reminderNote = ""
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = WarmAmberDark),
                                    modifier = Modifier.weight(1f).testTag("set_scheme_reminder_${scheme.id}")
                                ) {
                                    Icon(Icons.Default.AlarmAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Set Release Reminder", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                }
                                val speech = "${scheme.name}. Benefit: ${scheme.benefitHighlight}. Release time: ${scheme.nextReleaseTiming}. Cycle: ${scheme.releaseSchedule}. ${scheme.summary}"
                                ReadAloudButton(
                                    isSpeaking = speakingId == "scheme_${scheme.id}",
                                    language = language,
                                    onClick = { onToggleSpeak("scheme_${scheme.id}", speech) },
                                    compact = true
                                )
                            }

                            if (expanded) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = EmeraldContainer.copy(alpha = 0.45f)
                                ) {
                                    Text(
                                        text = "Apply Window: ${scheme.applicationWindow}",
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnEmeraldContainer,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Eligibility:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen)
                                    scheme.eligibilityCriteria.forEach { item ->
                                        Row(verticalAlignment = Alignment.Top) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.padding(top = 2.dp).size(15.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(item, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }

                                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Required Documents:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        Text(scheme.requiredDocuments.joinToString(" • "), style = MaterialTheme.typography.bodySmall)
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(scheme.portalUrl)))
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Official Portal", style = MaterialTheme.typography.labelMedium)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            onAskLiveAiForScheme("Latest release date, installment status and deadline for ${scheme.name} in ${selectedDistrict.name}, ${selectedDistrict.state}")
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Default.TravelExplore, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Check Latest Release", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Reminder Creation Dialog with Reminder Type & Timing
    reminderTargetScheme?.let { target ->
        val reminderTypes = listOf(
            "INSTALLMENT_RELEASE" to "Installment Release",
            "APPLICATION_CUTOFF" to "Application Cutoff",
            "EKYC_CHECK" to "eKYC / Bank Check",
            "RENEWAL_ALERT" to "Annual Renewal"
        )
        val dayChoices = listOf(3, 7, 15, 30)

        AlertDialog(
            onDismissRequest = { reminderTargetScheme = null },
            title = { Text("Set Kisan Scheme Reminder", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(target.name, style = MaterialTheme.typography.titleSmall, color = ForestGreen, fontWeight = FontWeight.Bold)
                    Text("Window: ${target.nextReleaseTiming}", style = MaterialTheme.typography.bodySmall)

                    Text("1. Choose Reminder Type", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(reminderTypes) { (code, label) ->
                            FilterChip(
                                selected = selectedReminderType == code,
                                onClick = { selectedReminderType = code },
                                label = { Text(label) }
                            )
                        }
                    }

                    Text("2. Remind Me After", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(dayChoices) { days ->
                            FilterChip(
                                selected = remindInDays == days,
                                onClick = { remindInDays = days },
                                label = { Text("$days Days") }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = reminderNote,
                        onValueChange = { reminderNote = it },
                        label = { Text("Optional Note (e.g. Visit CSC / RSK)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddSchemeReminder(
                            target.id,
                            target.name,
                            selectedReminderType,
                            System.currentTimeMillis() + remindInDays * DAY_MS,
                            target.nextReleaseTiming,
                            reminderNote.ifBlank { null }
                        )
                        reminderTargetScheme = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Save Reminder")
                }
            },
            dismissButton = {
                TextButton(onClick = { reminderTargetScheme = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun reminderTypeBadge(type: String): Triple<String, Color, Color> = when (type) {
    "INSTALLMENT_RELEASE" -> Triple("Installment Release", EmeraldContainer, OnEmeraldContainer)
    "APPLICATION_CUTOFF" -> Triple("Application Cutoff", AmberContainer, OnAmberContainer)
    "EKYC_CHECK" -> Triple("eKYC / Bank Check", SkyContainer, SkyBlue)
    else -> Triple("Renewal Alert", Color(0xFFEDE9FE), Color(0xFF5B21B6))
}

@Composable
private fun EligibilityCheckItem(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = AiMintGlow,
                checkmarkColor = AiObsidian,
                uncheckedColor = AiOnObsidianMuted
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (checked) AiOnObsidian else AiOnObsidianMuted
        )
    }
}
