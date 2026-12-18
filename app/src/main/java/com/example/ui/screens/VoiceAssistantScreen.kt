package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.VoiceChatTurn
import com.example.ui.AiTextState
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.AiSparkleBadge
import com.example.ui.components.ReadAloudButton
import com.example.ui.theme.AiCyanGlow
import com.example.ui.theme.AiMintGlow
import com.example.ui.theme.AiObsidian
import com.example.ui.theme.AiObsidianElevated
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

@Composable
fun VoiceAssistantScreen(
    districtName: String,
    weatherSummary: String,
    voiceTurns: List<VoiceChatTurn>,
    voiceAiState: AiTextState,
    language: AppLanguage,
    speakingId: String?,
    onAskVoiceQuestion: (question: String, autoSpeakAnswer: Boolean) -> Unit,
    onClearConversation: () -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    var typedInput by remember { mutableStateOf("") }
    var autoSpeak by remember { mutableStateOf(true) }
    var micFeedback by remember { mutableStateOf<String?>(null) }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()?.trim().orEmpty()
            if (spoken.isNotBlank()) {
                micFeedback = null
                onAskVoiceQuestion(spoken, autoSpeak)
            } else {
                micFeedback = "Did not catch speech. Tap the mic and speak clearly, or type below."
            }
        }
    }

    val launchVoicePrompt: () -> Unit = {
        try {
            val promptText = when (language) {
                AppLanguage.HINDI -> "अपनी खेती का सवाल बोलें..."
                AppLanguage.TELUGU -> "మీ వ్యవసాయ ప్రశ్న అడగండి..."
                AppLanguage.ENGLISH -> "Ask Agro Buddy about crops, pests, fertilizer or weather..."
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.localeTag)
                putExtra(RecognizerIntent.EXTRA_PROMPT, promptText)
            }
            micFeedback = null
            speechLauncher.launch(intent)
        } catch (_: Exception) {
            micFeedback = "Voice input service is unavailable on this device. You can type or tap a quick farming question below."
        }
    }

    val quickPrompts = remember(language) {
        when (language) {
            AppLanguage.HINDI -> listOf(
                "मिर्च की पत्तियां क्यों मुड़ रही हैं?",
                "2 एकड़ धान के लिए यूरिया की मात्रा बताएं",
                "आज छिड़काव करना सुरक्षित है क्या?",
                "कपास में सफेद मक्खी का जैविक उपाय"
            )
            AppLanguage.TELUGU -> listOf(
                "మిరప ఆకులు ఎందుకు ముడుచుకుంటున్నాయి?",
                "2 ఎకరాల వరికి యూరియా ఎంత వేయాలి?",
                "ఈరోజు మందు పిచికారీ చేయవచ్చా?",
                "పత్తిలో తెల్లదోమకు సేంద్రీయ నివారణ"
            )
            AppLanguage.ENGLISH -> listOf(
                "Why are my chilli leaves curling?",
                "How much Urea for 2 acres of paddy?",
                "Is today safe for spraying?",
                "Organic control for cotton whitefly"
            )
        }
    }

    val isThinking = voiceAiState is AiTextState.Loading || voiceAiState is AiTextState.Streaming
    val pulseTransition = rememberInfiniteTransition(label = "voice_mic_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isThinking) 1.12f else 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isThinking) 650 else 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = "Voice Field Assistant",
            subtitle = "Hands-free AI agronomist in English, हिंदी & తెలుగు",
            icon = Icons.Default.RecordVoiceOver,
            language = language,
            onBackToHome = onBackToHome,
            onCycleLanguage = onCycleLanguage
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .navigationBarsPadding()
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Botanical Obsidian Voice Orb Hero Card
                    item {
                        Card(
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = AiObsidian),
                            border = BorderStroke(1.2.dp, AiMintGlow.copy(alpha = 0.45f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AiSparkleBadge(label = "VOICE AI • ${language.displayName.uppercase()}")
                                    if (voiceTurns.isNotEmpty()) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = AiObsidianElevated,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable(onClick = onClearConversation)
                                                .testTag("voice_clear_chat_button")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteSweep,
                                                    contentDescription = "Clear conversation",
                                                    tint = AiOnObsidianMuted,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Clear",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = AiOnObsidianMuted
                                                )
                                            }
                                        }
                                    }
                                }

                                // Large Tap-to-Speak Pulsing Mic Orb
                                Box(
                                    modifier = Modifier
                                        .padding(vertical = 6.dp)
                                        .size(104.dp)
                                        .scale(pulseScale)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    AiMintGlow.copy(alpha = 0.35f),
                                                    AiCyanGlow.copy(alpha = 0.12f),
                                                    Color.Transparent
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        modifier = Modifier
                                            .size(76.dp)
                                            .clip(CircleShape)
                                            .clickable(enabled = !isThinking, onClick = launchVoicePrompt)
                                            .testTag("voice_mic_orb_button"),
                                        shape = CircleShape,
                                        color = if (isThinking) AiObsidianElevated else AiMintGlow,
                                        border = BorderStroke(2.dp, AiMintGlow)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (isThinking) {
                                                CircularProgressIndicator(
                                                    color = AiMintGlow,
                                                    modifier = Modifier.size(30.dp),
                                                    strokeWidth = 3.dp
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Default.Mic,
                                                    contentDescription = "Tap to speak your farming question",
                                                    tint = AiObsidian,
                                                    modifier = Modifier.size(36.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = if (isThinking) "Agro Buddy is preparing your advice..." else "Tap the Mic & Ask Anything",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AiOnObsidian,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Context: $districtName • $weatherSummary",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AiOnObsidianMuted,
                                    textAlign = TextAlign.Center
                                )

                                // Auto Read Aloud Switch
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = AiObsidianElevated
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (autoSpeak) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                                contentDescription = "Auto read aloud",
                                                tint = AiMintGlow,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Auto Read Answers Aloud",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = AiOnObsidian
                                            )
                                        }
                                        Switch(
                                            checked = autoSpeak,
                                            onCheckedChange = { autoSpeak = it },
                                            modifier = Modifier.testTag("voice_auto_speak_switch"),
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = AiObsidian,
                                                checkedTrackColor = AiMintGlow
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Mic unavailable / helpful hint banner
                    micFeedback?.let { msg ->
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = AmberContainer
                            ) {
                                Text(
                                    text = msg,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnAmberContainer
                                )
                            }
                        }
                    }

                    // Quick Voice Prompt Chips
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Quick Field Questions (Tap to Ask)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(quickPrompts) { prompt ->
                                    FilterChip(
                                        selected = false,
                                        enabled = !isThinking,
                                        onClick = { onAskVoiceQuestion(prompt, autoSpeak) },
                                        label = { Text(prompt) },
                                        shape = RoundedCornerShape(50),
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            labelColor = ForestGreen
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Conversation History Turns
                    items(voiceTurns, key = { it.id }) { turn ->
                        VoiceTurnBubble(
                            turn = turn,
                            language = language,
                            isSpeaking = speakingId == turn.id,
                            onToggleSpeak = { onToggleSpeak(turn.id, turn.text) }
                        )
                    }

                    // Live Streaming Reply Preview
                    if (voiceAiState is AiTextState.Streaming && voiceAiState.text.isNotBlank()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = EmeraldContainer.copy(alpha = 0.65f)),
                                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = EmeraldPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Agro Buddy is speaking...",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ForestGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = voiceAiState.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    if (voiceAiState is AiTextState.Error) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = DangerContainer
                            ) {
                                Text(
                                    text = voiceAiState.message,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TerracottaRed
                                )
                            }
                        }
                    }
                }

                // Bottom Type-or-Speak Bar
                Surface(
                    tonalElevation = 3.dp,
                    shadowElevation = 6.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = typedInput,
                            onValueChange = { typedInput = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("voice_text_input"),
                            placeholder = { Text("Type or tap mic to ask...") },
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldPrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (typedInput.isNotBlank() && !isThinking) {
                                        val q = typedInput.trim()
                                        typedInput = ""
                                        onAskVoiceQuestion(q, autoSpeak)
                                    }
                                }
                            )
                        )
                        IconButton(
                            onClick = {
                                if (typedInput.isNotBlank() && !isThinking) {
                                    val q = typedInput.trim()
                                    typedInput = ""
                                    onAskVoiceQuestion(q, autoSpeak)
                                } else if (!isThinking) {
                                    launchVoicePrompt()
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(EmeraldPrimary)
                                .testTag("voice_send_or_mic_button")
                        ) {
                            Icon(
                                imageVector = if (typedInput.isNotBlank()) Icons.AutoMirrored.Filled.Send else Icons.Default.Mic,
                                contentDescription = if (typedInput.isNotBlank()) "Send question" else "Speak question",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceTurnBubble(
    turn: VoiceChatTurn,
    language: AppLanguage,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (turn.isUser) Arrangement.End else Arrangement.Start
    ) {
        Card(
            modifier = Modifier.widthIn(max = 320.dp),
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (turn.isUser) 20.dp else 6.dp,
                bottomEnd = if (turn.isUser) 6.dp else 20.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (turn.isUser) ForestGreen else MaterialTheme.colorScheme.surface
            ),
            border = if (turn.isUser) null else BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (turn.isUser) "You • ${turn.timestampLabel}" else "Agro Buddy AI • ${turn.timestampLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (turn.isUser) AiMintGlow else EmeraldPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = turn.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (turn.isUser) Color.White else MaterialTheme.colorScheme.onSurface
                )
                if (!turn.isUser) {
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
}
