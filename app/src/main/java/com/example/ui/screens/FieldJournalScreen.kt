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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Terrain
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.JournalEntry
import com.example.ui.CloudUiState
import com.example.ui.components.AgriSubScreenHeader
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
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.TerracottaRed
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun FieldJournalScreen(
    journalState: CloudUiState<List<JournalEntry>>,
    actionMessage: String?,
    language: AppLanguage,
    onAddFieldNote: (plotName: String, cropName: String, title: String, summary: String, treatment: String?) -> Unit,
    onUpdateRecoveryStatus: (entryId: String, newStatus: String) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onDismissMessage: () -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    var showAddNote by remember { mutableStateOf(false) }
    var filterKind by remember { mutableStateOf("ALL") }
    var plotName by remember { mutableStateOf("Main Plot") }
    var cropName by remember { mutableStateOf("Chilli") }
    var title by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var treatment by remember { mutableStateOf("") }

    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = "Diagnosis & Field Journal",
            subtitle = "Track saved Crop Doctor scans, soil reports & treatment recovery",
            icon = Icons.Default.Book,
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
                if (!actionMessage.isNullOrBlank()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onDismissMessage),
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

                // Header Banner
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
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Plot Health History", style = MaterialTheme.typography.titleLarge, color = AiOnObsidian, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Save scans directly from AI Crop Doctor or Soil Analyzer, or log a manual observation.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AiOnObsidianMuted
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Button(
                                onClick = { showAddNote = !showAddNote },
                                modifier = Modifier.testTag("journal_add_note_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AiMintGlow, contentColor = AiObsidian)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add field note", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (showAddNote) "Close" else "Add Note", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (showAddNote) {
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Log Field Observation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = plotName,
                                        onValueChange = { plotName = it },
                                        label = { Text("Plot Name") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    OutlinedTextField(
                                        value = cropName,
                                        onValueChange = { cropName = it },
                                        label = { Text("Crop") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                }
                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = { Text("Headline (e.g. Neem Oil Spray #2)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("journal_title_input"),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                OutlinedTextField(
                                    value = summary,
                                    onValueChange = { summary = it },
                                    label = { Text("Observation / Symptoms") },
                                    minLines = 2,
                                    modifier = Modifier.fillMaxWidth().testTag("journal_summary_input"),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                OutlinedTextField(
                                    value = treatment,
                                    onValueChange = { treatment = it },
                                    label = { Text("Treatment Applied (optional)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                Button(
                                    onClick = {
                                        if (title.isNotBlank() && summary.isNotBlank()) {
                                            onAddFieldNote(plotName, cropName, title, summary, treatment)
                                            title = ""
                                            summary = ""
                                            treatment = ""
                                            showAddNote = false
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("journal_save_note_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                ) {
                                    Text("Save to Field Journal", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Kind Filter Row
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ALL" to "All", "DIAGNOSIS" to "AI Scans", "SOIL_TEST" to "Soil Tests", "FIELD_NOTE" to "Notes").forEach { (key, label) ->
                            FilterChip(
                                selected = filterKind == key,
                                onClick = { filterKind = key },
                                label = { Text(label) },
                                shape = RoundedCornerShape(50)
                            )
                        }
                    }
                }

                when (journalState) {
                    CloudUiState.Loading -> {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = EmeraldPrimary)
                            }
                        }
                    }
                    is CloudUiState.Error -> {
                        item {
                            Surface(shape = RoundedCornerShape(16.dp), color = DangerContainer) {
                                Text(journalState.message, modifier = Modifier.padding(14.dp), color = Color(0xFF7F1D1D))
                            }
                        }
                    }
                    is CloudUiState.Success -> {
                        val visible = journalState.data.filter { filterKind == "ALL" || it.entryKind == filterKind }
                        if (visible.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Text(
                                        text = "No journal logs yet. Save any AI Crop Doctor scan, Soil Analyzer report, or tap 'Add Note' to begin tracking field recovery.",
                                        modifier = Modifier.padding(18.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            item {
                                SectionHeadingRow(
                                    icon = Icons.Default.Book,
                                    title = "Saved Records (${visible.size})",
                                    tint = EmeraldPrimary
                                )
                            }
                            items(visible, key = { it.id }) { entry ->
                                val (kindIcon, kindBg, kindFg) = when (entry.entryKind) {
                                    "DIAGNOSIS" -> Triple(Icons.Default.Biotech, AmberContainer, OnAmberContainer)
                                    "SOIL_TEST" -> Triple(Icons.Default.Terrain, SkyContainer, SkyBlue)
                                    else -> Triple(Icons.Default.EditNote, EmeraldContainer, OnEmeraldContainer)
                                }

                                Card(
                                    shape = RoundedCornerShape(22.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(shape = RoundedCornerShape(12.dp), color = kindBg, modifier = Modifier.size(40.dp)) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(kindIcon, contentDescription = entry.entryKind, tint = kindFg, modifier = Modifier.size(22.dp))
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(entry.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                val dateStr = if (entry.createdAtEpochMs > 0L) {
                                                    dateFmt.format(java.util.Date(entry.createdAtEpochMs))
                                                } else "Just now"
                                                Text(
                                                    text = "${entry.plotName} • ${entry.cropName} • $dateStr",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            IconButton(onClick = { onDeleteEntry(entry.id) }) {
                                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete record", tint = TerracottaRed)
                                            }
                                        }

                                        Text(entry.summary, style = MaterialTheme.typography.bodyMedium)

                                        if (!entry.treatmentPlan.isNullOrBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = EmeraldContainer.copy(alpha = 0.45f)
                                            ) {
                                                Text(
                                                    text = entry.treatmentPlan,
                                                    modifier = Modifier.padding(10.dp),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = OnEmeraldContainer
                                                )
                                            }
                                        }

                                        // 1-Tap Recovery Status Progression
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            listOf("MONITORING" to "Monitoring", "TREATING" to "Treating", "RECOVERED" to "Recovered ✓").forEach { (statusKey, label) ->
                                                val selected = entry.recoveryStatus == statusKey
                                                FilterChip(
                                                    selected = selected,
                                                    onClick = { onUpdateRecoveryStatus(entry.id, statusKey) },
                                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                                    shape = RoundedCornerShape(50),
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = if (statusKey == "RECOVERED") EmeraldPrimary else AmberContainer,
                                                        selectedLabelColor = if (statusKey == "RECOVERED") Color.White else OnAmberContainer
                                                    )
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
