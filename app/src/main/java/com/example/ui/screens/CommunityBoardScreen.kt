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
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Storefront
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
import com.example.data.AgriDistrict
import com.example.data.AppLanguage
import com.example.data.CommunityPost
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
fun CommunityBoardScreen(
    currentUserId: String,
    selectedDistrict: AgriDistrict,
    districtFilter: String?,
    postsState: CloudUiState<List<CommunityPost>>,
    actionMessage: String?,
    language: AppLanguage,
    onSetDistrictFilter: (String?) -> Unit,
    onCreatePost: (postType: String, district: String, state: String, title: String, details: String, priceOrRate: String?, locationNote: String?) -> Unit,
    onClosePost: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onDismissMessage: () -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    var showCreateForm by remember { mutableStateOf(false) }
    var selectedTypeTab by remember { mutableStateOf("ALL") }
    var newPostType by remember { mutableStateOf("EQUIPMENT_RENTAL") }
    var titleText by remember { mutableStateOf("") }
    var detailsText by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var locationNoteText by remember { mutableStateOf("") }

    val dateFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = "Equipment & Mandi Board",
            subtitle = "Real-time district rentals, mandi rate updates & pest outbreak alerts",
            icon = Icons.Default.Groups,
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
                                Text("Farmer Share Network", style = MaterialTheme.typography.titleLarge, color = AiOnObsidian, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Post tractor/drone rentals, today's local mandi rates, or warn nearby growers about pests.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AiOnObsidianMuted
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Button(
                                onClick = { showCreateForm = !showCreateForm },
                                modifier = Modifier.testTag("community_new_post_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AiMintGlow, contentColor = AiObsidian)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Create post", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (showCreateForm) "Close" else "Post", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Create Post Form
                if (showCreateForm) {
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
                                Text("Publish to ${selectedDistrict.name}, ${selectedDistrict.state}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(
                                        "EQUIPMENT_RENTAL" to "Equipment",
                                        "MANDI_RATE" to "Mandi Rate",
                                        "PEST_ALERT" to "Pest Alert"
                                    ).forEach { (key, label) ->
                                        FilterChip(
                                            selected = newPostType == key,
                                            onClick = { newPostType = key },
                                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                            shape = RoundedCornerShape(50)
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = titleText,
                                    onValueChange = { titleText = it },
                                    label = {
                                        Text(
                                            when (newPostType) {
                                                "EQUIPMENT_RENTAL" -> "Equipment (e.g. 50HP Tractor + Rotavator)"
                                                "MANDI_RATE" -> "Crop & Mandi (e.g. Teja Chilli at Guntur)"
                                                else -> "Pest / Disease Alert Headline"
                                            }
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("community_title_input"),
                                    shape = RoundedCornerShape(16.dp)
                                )

                                OutlinedTextField(
                                    value = detailsText,
                                    onValueChange = { detailsText = it },
                                    label = { Text("Details & availability") },
                                    minLines = 2,
                                    modifier = Modifier.fillMaxWidth().testTag("community_details_input"),
                                    shape = RoundedCornerShape(16.dp)
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = priceText,
                                        onValueChange = { priceText = it },
                                        label = { Text(if (newPostType == "PEST_ALERT") "Severity (optional)" else "Rate / Price (optional)") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    OutlinedTextField(
                                        value = locationNoteText,
                                        onValueChange = { locationNoteText = it },
                                        label = { Text("Mandal / Village") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (titleText.trim().length >= 3 && detailsText.trim().length >= 3) {
                                            onCreatePost(
                                                newPostType,
                                                selectedDistrict.name,
                                                selectedDistrict.state,
                                                titleText,
                                                detailsText,
                                                priceText,
                                                locationNoteText
                                            )
                                            titleText = ""
                                            detailsText = ""
                                            priceText = ""
                                            locationNoteText = ""
                                            showCreateForm = false
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("community_publish_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                ) {
                                    Text("Publish to Board", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Scope & Category Filters
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = districtFilter == null,
                                onClick = { onSetDistrictFilter(null) },
                                label = { Text("All Districts") },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldContainer,
                                    selectedLabelColor = OnEmeraldContainer
                                )
                            )
                            FilterChip(
                                selected = districtFilter == selectedDistrict.name,
                                onClick = { onSetDistrictFilter(selectedDistrict.name) },
                                label = { Text("Only ${selectedDistrict.name}") },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldContainer,
                                    selectedLabelColor = OnEmeraldContainer
                                )
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "ALL" to "All",
                                "EQUIPMENT_RENTAL" to "Rentals",
                                "MANDI_RATE" to "Mandi",
                                "PEST_ALERT" to "Pest Alerts"
                            ).forEach { (key, label) ->
                                FilterChip(
                                    selected = selectedTypeTab == key,
                                    onClick = { selectedTypeTab = key },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    shape = RoundedCornerShape(50)
                                )
                            }
                        }
                    }
                }

                when (postsState) {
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
                                Text(postsState.message, modifier = Modifier.padding(14.dp), color = Color(0xFF7F1D1D))
                            }
                        }
                    }
                    is CloudUiState.Success -> {
                        val visible = postsState.data.filter { selectedTypeTab == "ALL" || it.postType == selectedTypeTab }
                        if (visible.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Text(
                                        text = "No active posts in this view yet. Be the first farmer in ${selectedDistrict.name} to share equipment availability, today's mandi rate, or a pest alert!",
                                        modifier = Modifier.padding(18.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            item {
                                SectionHeadingRow(
                                    icon = Icons.Default.Groups,
                                    title = "Live Farmer Posts (${visible.size})",
                                    tint = EmeraldPrimary
                                )
                            }
                            items(visible, key = { it.id }) { post ->
                                val isMine = post.userId == currentUserId
                                val (icon, badgeLabel, badgeBg, badgeFg) = when (post.postType) {
                                    "EQUIPMENT_RENTAL" -> CommunityPostBadge(Icons.Default.Agriculture, "Equipment Rental", SkyContainer, SkyBlue)
                                    "MANDI_RATE" -> CommunityPostBadge(Icons.Default.Storefront, "Local Mandi Rate", EmeraldContainer, OnEmeraldContainer)
                                    else -> CommunityPostBadge(Icons.Default.BugReport, "Pest Outbreak Alert", DangerContainer, Color(0xFF7F1D1D))
                                }

                                Card(
                                    shape = RoundedCornerShape(22.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Surface(shape = RoundedCornerShape(50), color = badgeBg) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Icon(icon, contentDescription = null, tint = badgeFg, modifier = Modifier.size(14.dp))
                                                    Text(badgeLabel, style = MaterialTheme.typography.labelSmall, color = badgeFg, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            if (!post.priceOrRate.isNullOrBlank()) {
                                                Surface(shape = RoundedCornerShape(50), color = AmberContainer) {
                                                    Text(
                                                        text = post.priceOrRate,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = OnAmberContainer,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }

                                        Text(post.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(post.details, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            val where = listOfNotNull(post.locationNote, post.district, post.state).joinToString(", ")
                                            val whenText = if (post.createdAtEpochMs > 0L) {
                                                dateFmt.format(java.util.Date(post.createdAtEpochMs))
                                            } else "Just now"
                                            Text(
                                                text = "$where • by ${post.authorName} • $whenText",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        if (isMine) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                OutlinedButton(
                                                    onClick = { onClosePost(post.id) },
                                                    shape = RoundedCornerShape(14.dp)
                                                ) {
                                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Mark Resolved / Closed", style = MaterialTheme.typography.labelMedium)
                                                }
                                                IconButton(onClick = { onDeletePost(post.id) }) {
                                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete my post", tint = TerracottaRed)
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

private data class CommunityPostBadge<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
