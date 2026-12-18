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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.GroundedSearchAnswer
import com.example.data.AppLanguage
import com.example.ui.AppStrings
import com.example.ui.LiveSearchUiState
import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.filled.AutoAwesome
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.AiSparkleBadge
import com.example.ui.components.ReadAloudButton
import com.example.ui.components.SectionHeadingRow
import com.example.ui.theme.AiCyanGlow
import com.example.ui.theme.AiGlassBorder
import com.example.ui.theme.AiMintGlow
import com.example.ui.theme.AiObsidian
import com.example.ui.theme.AiObsidianElevated
import com.example.ui.theme.AiObsidianSurface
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
import com.example.ui.theme.SoftOffWhite
import com.example.ui.theme.TerracottaRed
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberDark
import com.example.util.MapsLauncher

@Composable
fun AgriSearchScreen(
    searchInput: String,
    searchState: LiveSearchUiState,
    recentSearches: List<String>,
    regionName: String,
    language: AppLanguage,
    speakingId: String?,
    onInputChange: (String) -> Unit,
    onSubmitSearch: (String?) -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var launchFeedback by remember { mutableStateOf<String?>(null) }

    val quickSuggestions = remember(regionName) {
        listOf(
            "Latest MSP prices for paddy and cotton in India",
            "PM-KISAN installment date and farmer eligibility",
            "Drip irrigation government subsidy scheme in $regionName",
            "Current monsoon and rainfall forecast near $regionName",
            "Best organic treatment for chilli thrips and leaf curl",
            "Today's vegetable and grain mandi trends India"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = AppStrings.moduleGoogleSearch(language),
            subtitle = "Real-time answers powered by Google Search & live web sources",
            icon = Icons.Default.TravelExplore,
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
                // Obsidian AI Studio Real-Time Search Card
                item {
                    Card(
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = AiObsidian),
                        border = BorderStroke(
                            width = 1.4.dp,
                            brush = Brush.linearGradient(
                                listOf(AiCyanGlow.copy(alpha = 0.7f), AiMintGlow.copy(alpha = 0.7f), AiSolarGold.copy(alpha = 0.45f))
                            )
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AiSparkleBadge(label = "GOOGLE LIVE AI", accentColor = AiCyanGlow)
                                Text(
                                    text = regionName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AiOnObsidianMuted
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Ask Anything in Real Time",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = AiOnObsidian,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Live Google Search grounding with verified web citations",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AiOnObsidianMuted
                                )
                            }

                            OutlinedTextField(
                                value = searchInput,
                                onValueChange = onInputChange,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("live_google_search_input"),
                                placeholder = {
                                    Text(
                                        text = "e.g., Today's AP cotton MSP, PM-KISAN status, pest alert...",
                                        color = AiOnObsidianMuted
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "Search",
                                        tint = AiMintGlow
                                    )
                                },
                                trailingIcon = {
                                    if (searchInput.isNotEmpty()) {
                                        IconButton(onClick = { onInputChange("") }) {
                                            Icon(
                                                imageVector = Icons.Default.Clear,
                                                contentDescription = "Clear search",
                                                tint = AiOnObsidianMuted
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        keyboardController?.hide()
                                        onSubmitSearch(null)
                                    }
                                ),
                                shape = RoundedCornerShape(20.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = AiObsidianSurface,
                                    unfocusedContainerColor = AiObsidianElevated,
                                    focusedBorderColor = AiCyanGlow,
                                    unfocusedBorderColor = AiGlassBorder,
                                    focusedTextColor = AiOnObsidian,
                                    unfocusedTextColor = AiOnObsidian,
                                    cursorColor = AiMintGlow
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        keyboardController?.hide()
                                        onSubmitSearch(null)
                                    },
                                    enabled = searchInput.isNotBlank() && searchState !is LiveSearchUiState.Loading,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("live_search_submit_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AiMintGlow,
                                        contentColor = AiObsidian
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TravelExplore,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ask AI Live", maxLines = 1, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        val q = searchInput.ifBlank { "agriculture news India" }
                                        val opened = MapsLauncher.openGoogleWebSearch(context, q)
                                        launchFeedback = if (opened) null else "No browser available to open Google Search."
                                    },
                                    modifier = Modifier
                                        .height(50.dp)
                                        .testTag("open_google_web_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.2.dp, AiCyanGlow.copy(alpha = 0.65f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AiCyanGlow)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = "Open Google.com",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Google")
                                }
                            }

                            launchFeedback?.let { msg ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = AmberContainer
                                ) {
                                    Text(
                                        text = msg,
                                        modifier = Modifier.padding(10.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnAmberContainer
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Answer States
                when (searchState) {
                    LiveSearchUiState.Idle -> Unit

                    is LiveSearchUiState.Loading -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = AiObsidian),
                                border = BorderStroke(1.2.dp, AiCyanGlow.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        color = AiCyanGlow,
                                        modifier = Modifier.size(30.dp),
                                        strokeWidth = 3.dp
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = "Synthesizing live Google answer...",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = AiOnObsidian,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "\"${searchState.query}\"",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AiOnObsidianMuted,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is LiveSearchUiState.Streaming -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.5.dp, EmeraldPrimary.copy(alpha = 0.45f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(
                                            color = EmeraldPrimary,
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Live Google Grounded Answer...",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = EmeraldPrimary
                                        )
                                    }
                                    Text(
                                        text = searchState.partialText,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }
                    }

                    is LiveSearchUiState.Error -> {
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
                                            contentDescription = "Search error",
                                            tint = TerracottaRed,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Live Search Interrupted",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color(0xFF7F1D1D),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = searchState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF7F1D1D)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = { onSubmitSearch(searchState.query) },
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Retry")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                MapsLauncher.openGoogleWebSearch(context, searchState.query)
                                            },
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text("Open Google.com")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is LiveSearchUiState.Success -> {
                        item {
                            GroundedAnswerCard(
                                answer = searchState.result,
                                language = language,
                                isSpeaking = speakingId == "live_search_answer",
                                onToggleSpeak = {
                                    onToggleSpeak("live_search_answer", searchState.result.answerText)
                                },
                                onOpenUrl = { url ->
                                    MapsLauncher.openUrlSafely(context, url)
                                },
                                onOpenGoogleQuery = { query ->
                                    MapsLauncher.openGoogleWebSearch(context, query)
                                }
                            )
                        }
                    }
                }

                // Quick Farming Questions (One-Tap Real-Time Search)
                item {
                    SectionHeadingRow(
                        icon = Icons.Default.TravelExplore,
                        title = "Popular Real-Time Farming Searches",
                        tint = ForestGreen
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        quickSuggestions.forEachIndexed { idx, suggestion ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        keyboardController?.hide()
                                        onSubmitSearch(suggestion)
                                    }
                                    .testTag("quick_search_chip_$idx"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = EmeraldPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = suggestion,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Recent Session Searches
                if (recentSearches.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionHeadingRow(
                                icon = Icons.Default.History,
                                title = "Recent Searches",
                                tint = WarmAmberDark
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(recentSearches) { pastQuery ->
                                    AssistChip(
                                        onClick = { onSubmitSearch(pastQuery) },
                                        label = {
                                            Text(
                                                text = pastQuery,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        shape = RoundedCornerShape(50),
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = AmberContainer,
                                            labelColor = OnAmberContainer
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

@Composable
private fun GroundedAnswerCard(
    answer: GroundedSearchAnswer,
    language: AppLanguage,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenGoogleQuery: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_search_result_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, EmeraldPrimary.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SkyContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Google Search Grounded",
                            tint = SkyBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Grounded with Google Search",
                            style = MaterialTheme.typography.labelMedium,
                            color = SkyBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = answer.answerText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            ReadAloudButton(
                isSpeaking = isSpeaking,
                language = language,
                onClick = onToggleSpeak,
                compact = true
            )

            // Google Search Queries Executed (Attribution Chips)
            if (answer.searchQueriesUsed.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Google Search Queries Used:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(answer.searchQueriesUsed) { gQuery ->
                            AssistChip(
                                onClick = { onOpenGoogleQuery(gQuery) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = SkyBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(gQuery) },
                                shape = RoundedCornerShape(50),
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = SkyContainer.copy(alpha = 0.6f)
                                )
                            )
                        }
                    }
                }
            }

            // Live Web Citations
            if (answer.citations.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Verified Web Sources (${answer.citations.size}):",
                        style = MaterialTheme.typography.labelLarge,
                        color = ForestGreen
                    )
                    answer.citations.take(6).forEach { citation ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenUrl(citation.uri) },
                            shape = RoundedCornerShape(14.dp),
                            color = EmeraldContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = null,
                                    tint = ForestGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = citation.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnEmeraldContainer,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "Open source website",
                                    tint = ForestGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Always offer direct Google Search continuation button
            OutlinedButton(
                onClick = { onOpenGoogleQuery(answer.query) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, WarmAmber)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    tint = WarmAmberDark,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Explore Full Results on Google Search",
                    color = WarmAmberDark
                )
            }
        }
    }
}
