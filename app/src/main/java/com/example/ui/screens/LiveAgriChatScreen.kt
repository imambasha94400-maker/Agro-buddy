package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.ReadAloudButton
import com.example.ui.theme.AiCyanGlow
import com.example.ui.theme.AiMintGlow
import com.example.ui.theme.AiObsidian
import com.example.ui.theme.AiOnObsidian
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.WarmAmber

enum class ChatSourceBadge {
    DIRECT_AI,
    OFFLINE_LIBRARY,
    GOOGLE_SEARCH
}

data class AgriChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val source: ChatSourceBadge = ChatSourceBadge.DIRECT_AI,
    val originalQuery: String = "",
    val suggestGoogleSearch: Boolean = false
)

@Composable
fun LiveAgriChatScreen(
    messages: List<AgriChatMessage>,
    streamingText: String?,
    isBusy: Boolean,
    regionName: String,
    language: AppLanguage,
    speakingId: String?,
    onSendMessage: (String) -> Unit,
    onSearchGoogleForQuery: (String) -> Unit,
    onClearChat: () -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val keyboard = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()

    val quickPrompts = remember {
        listOf(
            "Which crops grow best in Kharif season?",
            "How to control chilli leaf curl organically?",
            "Ideal soil pH for tomato and brinjal",
            "How to prepare Jeevamrut for 1 acre?",
            "Difference between fungal and bacterial wilt",
            "Today's latest MSP updates for paddy"
        )
    }

    LaunchedEffect(messages.size, streamingText) {
        val total = messages.size + if (streamingText != null) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem((total - 1).coerceAtLeast(0))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        AgriSubScreenHeader(
            title = "Live Agri Chat",
            subtitle = "Direct chat without Google Search • Search web only when needed",
            icon = Icons.Default.Forum,
            language = language,
            onBackToHome = onBackToHome,
            onCycleLanguage = onCycleLanguage
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = AiObsidian,
                        border = BorderStroke(1.dp, AiMintGlow.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Direct Mode • Google Search Off",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AiMintGlow,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Region: $regionName. Tap \"Search Google\" on any reply only when you need live web info.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AiOnObsidian.copy(alpha = 0.85f)
                                )
                            }
                            if (messages.isNotEmpty()) {
                                IconButton(
                                    onClick = onClearChat,
                                    modifier = Modifier.testTag("clear_live_chat_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteSweep,
                                        contentDescription = "Clear chat",
                                        tint = AiCyanGlow
                                    )
                                }
                            }
                        }
                    }
                }

                if (messages.isEmpty() && streamingText == null) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Try asking about crops, diseases, soil, seeds, or seasons:",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            quickPrompts.forEachIndexed { idx, prompt ->
                                Surface(
                                    onClick = { onSendMessage(prompt) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("chat_starter_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = EmeraldPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = prompt,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    ChatBubble(
                        message = msg,
                        language = language,
                        isSpeaking = speakingId == "chat_${msg.id}",
                        onToggleSpeak = { onToggleSpeak("chat_${msg.id}", msg.text) },
                        onSearchGoogle = {
                            val q = msg.originalQuery.ifBlank { msg.text.take(120) }
                            onSearchGoogleForQuery(q)
                        }
                    )
                }

                if (streamingText != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth(0.92f)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        color = EmeraldPrimary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (streamingText.isBlank()) "Thinking without Google Search..." else "Direct AI replying...",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (streamingText.isNotBlank()) {
                                    Text(
                                        text = streamingText,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick chip strip + Composer bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (messages.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(quickPrompts.take(4)) { chipPrompt ->
                            AssistChip(
                                onClick = { if (!isBusy) onSendMessage(chipPrompt) },
                                label = { Text(chipPrompt, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                shape = RoundedCornerShape(50),
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = EmeraldContainer.copy(alpha = 0.55f),
                                    labelColor = OnEmeraldContainer
                                )
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Ask any agriculture or plant question...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                val trimmed = inputText.trim()
                                if (trimmed.isNotEmpty() && !isBusy) {
                                    inputText = ""
                                    keyboard?.hide()
                                    onSendMessage(trimmed)
                                }
                            }
                        ),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("live_chat_input")
                    )
                    IconButton(
                        onClick = {
                            val trimmed = inputText.trim()
                            if (trimmed.isNotEmpty() && !isBusy) {
                                inputText = ""
                                keyboard?.hide()
                                onSendMessage(trimmed)
                            }
                        },
                        enabled = inputText.isNotBlank() && !isBusy,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .testTag("live_chat_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send message"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: AgriChatMessage,
    language: AppLanguage,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onSearchGoogle: () -> Unit
) {
    val alignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        if (message.isUser) {
            Surface(
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                color = ForestGreen,
                modifier = Modifier.widthIn(max = 320.dp)
            ) {
                Text(
                    text = message.text,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        } else {
            val (badgeLabel, badgeBg, badgeFg, badgeIcon) = when (message.source) {
                ChatSourceBadge.DIRECT_AI -> QuadChat(
                    "Direct AI • No Google",
                    EmeraldContainer,
                    OnEmeraldContainer,
                    Icons.Default.AutoAwesome
                )
                ChatSourceBadge.OFFLINE_LIBRARY -> QuadChat(
                    "Offline Agro Library",
                    AmberContainer,
                    OnAmberContainer,
                    Icons.Default.MenuBook
                )
                ChatSourceBadge.GOOGLE_SEARCH -> QuadChat(
                    "Google Web Grounded",
                    SkyContainer,
                    SkyBlue,
                    Icons.Default.TravelExplore
                )
            }

            Surface(
                shape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (message.suggestGoogleSearch) WarmAmber.copy(alpha = 0.7f)
                    else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth(0.94f)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = badgeIcon,
                                contentDescription = null,
                                tint = badgeFg,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeFg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ReadAloudButton(
                            isSpeaking = isSpeaking,
                            language = language,
                            onClick = onToggleSpeak,
                            compact = true
                        )
                        OutlinedButton(
                            onClick = onSearchGoogle,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(
                                1.dp,
                                if (message.suggestGoogleSearch) SkyBlue else MaterialTheme.colorScheme.outline
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("chat_search_google_btn_${message.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.TravelExplore,
                                contentDescription = "Search Google for more info",
                                tint = SkyBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (message.suggestGoogleSearch) "Search Google Now" else "Search Google",
                                style = MaterialTheme.typography.labelMedium,
                                color = SkyBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class QuadChat<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
