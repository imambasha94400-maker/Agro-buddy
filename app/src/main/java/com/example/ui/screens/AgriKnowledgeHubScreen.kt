package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AgriQaItem
import com.example.data.AppLanguage
import com.example.data.CropInfo
import com.example.data.DiseaseReference
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.ReadAloudButton
import com.example.ui.theme.AiMintGlow
import com.example.ui.theme.AiObsidian
import com.example.ui.theme.AiOnObsidian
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

enum class KnowledgeHubTab(val label: String) {
    QA("Agri Q&A"),
    DISEASES("Plant Diseases")
}

@Composable
fun AgriKnowledgeHubScreen(
    qaItems: List<AgriQaItem>,
    diseases: List<DiseaseReference>,
    crops: List<CropInfo>,
    initialTab: KnowledgeHubTab = KnowledgeHubTab.QA,
    language: AppLanguage,
    speakingId: String?,
    onAskInLiveChat: (String) -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedQaCategory by remember { mutableStateOf("All") }
    var selectedPathogenType by remember { mutableStateOf("All") }
    var expandedQaId by remember { mutableStateOf<String?>(null) }
    var expandedDiseaseId by remember { mutableStateOf<String?>(null) }

    val cropById = remember(crops) { crops.associateBy { it.id } }

    val qaCategories = remember(qaItems) {
        listOf("All") + qaItems.map { it.category }.distinct()
    }
    val pathogenTypes = remember(diseases) {
        listOf("All") + diseases.map { it.pathogenType }.distinct().sorted()
    }

    val filteredQa = remember(qaItems, selectedQaCategory, searchQuery) {
        val q = searchQuery.trim()
        qaItems.filter { item ->
            val catOk = selectedQaCategory == "All" || item.category == selectedQaCategory
            val qOk = q.isEmpty() ||
                item.question.contains(q, ignoreCase = true) ||
                item.answer.contains(q, ignoreCase = true) ||
                item.category.contains(q, ignoreCase = true) ||
                item.keywords.contains(q, ignoreCase = true)
            catOk && qOk
        }
    }

    val filteredDiseases = remember(diseases, selectedPathogenType, searchQuery, cropById) {
        val q = searchQuery.trim()
        diseases.filter { d ->
            val typeOk = selectedPathogenType == "All" || d.pathogenType == selectedPathogenType
            val cropName = cropById[d.cropId]?.nameEn.orEmpty()
            val qOk = q.isEmpty() ||
                d.nameEn.contains(q, ignoreCase = true) ||
                d.nameHi.contains(q, ignoreCase = true) ||
                d.nameTe.contains(q, ignoreCase = true) ||
                d.pathogenType.contains(q, ignoreCase = true) ||
                d.symptoms.contains(q, ignoreCase = true) ||
                cropName.contains(q, ignoreCase = true)
            typeOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = if (activeTab == KnowledgeHubTab.QA) "Agriculture Q&A" else "Plant Disease Library",
            subtitle = "${qaItems.size} questions • ${diseases.size} crop & plant diseases (all types)",
            icon = if (activeTab == KnowledgeHubTab.QA) Icons.Default.HelpOutline else Icons.Default.BugReport,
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Tab Switcher
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KnowledgeHubTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            val count = if (tab == KnowledgeHubTab.QA) qaItems.size else diseases.size
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { activeTab = tab }
                                    .testTag("knowledge_tab_${tab.name.lowercase()}"),
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) AiObsidian else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, if (selected) AiMintGlow else MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) AiOnObsidian else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$count entries",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) AiMintGlow else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Search bar
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                if (activeTab == KnowledgeHubTab.QA) "Search any farming or plant question..."
                                else "Search diseases (fungal, bacterial, viral, wilt, blight)..."
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = EmeraldPrimary) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = EmeraldPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("knowledge_search_input")
                    )
                }

                if (activeTab == KnowledgeHubTab.QA) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(qaCategories) { cat ->
                                FilterChip(
                                    selected = cat == selectedQaCategory,
                                    onClick = { selectedQaCategory = cat },
                                    label = { Text(cat) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    items(filteredQa, key = { it.id }) { qa ->
                        val expanded = expandedQaId == qa.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { expandedQaId = if (expanded) null else qa.id }
                                .testTag("qa_card_${qa.id}"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, if (expanded) EmeraldPrimary else MaterialTheme.colorScheme.outline)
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
                                    Surface(shape = RoundedCornerShape(50), color = EmeraldContainer) {
                                        Text(
                                            text = qa.category,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnEmeraldContainer,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Icon(
                                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = if (expanded) "Collapse" else "Expand",
                                        tint = ForestGreen
                                    )
                                }
                                Text(
                                    text = qa.question,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                AnimatedVisibility(visible = expanded) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(
                                            text = qa.answer,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            ReadAloudButton(
                                                isSpeaking = speakingId == "qa_${qa.id}",
                                                language = language,
                                                onClick = { onToggleSpeak("qa_${qa.id}", "${qa.question} ${qa.answer}") },
                                                compact = true
                                            )
                                            OutlinedButton(
                                                onClick = { onAskInLiveChat(qa.question) },
                                                shape = RoundedCornerShape(50),
                                                border = BorderStroke(1.dp, EmeraldPrimary),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Icon(Icons.Default.Forum, null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Follow-up in Chat", color = EmeraldPrimary, style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(pathogenTypes) { type ->
                                FilterChip(
                                    selected = type == selectedPathogenType,
                                    onClick = { selectedPathogenType = type },
                                    label = { Text(type) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TerracottaRed,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    items(filteredDiseases, key = { it.id }) { disease ->
                        val expanded = expandedDiseaseId == disease.id
                        val cropName = cropById[disease.cropId]?.localizedName(language) ?: disease.cropId
                        val (typeBg, typeFg) = when (disease.pathogenType) {
                            "Fungal" -> AmberContainer to OnAmberContainer
                            "Bacterial" -> DangerContainer to TerracottaRed
                            "Viral" -> Color(0xFFF3E5F5) to Color(0xFF6A1B9A)
                            "Insect / Pest" -> SkyContainer to SkyBlue
                            "Nematode" -> Color(0xFFEFEBE9) to Color(0xFF5D4037)
                            else -> EmeraldContainer to OnEmeraldContainer
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { expandedDiseaseId = if (expanded) null else disease.id }
                                .testTag("disease_lib_card_${disease.id}"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, if (expanded) TerracottaRed.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline)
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
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(shape = RoundedCornerShape(50), color = typeBg) {
                                            Text(
                                                text = disease.pathogenType,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = typeFg,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Surface(shape = RoundedCornerShape(50), color = EmeraldContainer) {
                                            Text(
                                                text = cropName,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OnEmeraldContainer,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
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
                                    text = disease.localizedName(language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = disease.symptoms,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = if (expanded) 10 else 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                AnimatedVisibility(visible = expanded) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        DiseaseDetailStrip(Icons.Default.Eco, "Organic Remedy", disease.organicRemedy, ForestGreen, EmeraldContainer)
                                        DiseaseDetailStrip(Icons.Default.Science, "Chemical Treatment", disease.chemicalTreatment, SkyBlue, SkyContainer)
                                        if (disease.preventionSteps.isNotEmpty()) {
                                            DiseaseDetailStrip(
                                                Icons.Default.Shield,
                                                "Prevention Steps",
                                                disease.preventionSteps.joinToString("\n• ", prefix = "• "),
                                                OnAmberContainer,
                                                AmberContainer
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            ReadAloudButton(
                                                isSpeaking = speakingId == "dis_${disease.id}",
                                                language = language,
                                                onClick = {
                                                    val speech = "${disease.localizedName(language)}. Type: ${disease.pathogenType}. Symptoms: ${disease.symptoms}. Organic remedy: ${disease.organicRemedy}. Chemical treatment: ${disease.chemicalTreatment}."
                                                    onToggleSpeak("dis_${disease.id}", speech)
                                                },
                                                compact = true
                                            )
                                            OutlinedButton(
                                                onClick = { onAskInLiveChat("How to manage ${disease.nameEn} in $cropName?") },
                                                shape = RoundedCornerShape(50),
                                                border = BorderStroke(1.dp, EmeraldPrimary),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Icon(Icons.Default.Forum, null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Ask in Chat", color = EmeraldPrimary, style = MaterialTheme.typography.labelMedium)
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
private fun DiseaseDetailStrip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    body: String,
    fg: Color,
    bg: Color
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelMedium, color = fg, fontWeight = FontWeight.Bold)
                Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
