package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.isAppCheckRelatedError
import com.example.ai.readAppCheckDiagnostics
import com.example.ai.saveCustomAppCheckDebugToken
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.TerracottaRed
import com.example.ui.theme.WarmAmberDark

@Composable
fun AiErrorActionCard(
    title: String,
    message: String,
    retryLabel: String = "Retry",
    onRetry: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isAppCheckIssue = remember(message) { isAppCheckRelatedError(message) }
    var diagnostics by remember(message) { mutableStateOf(readAppCheckDiagnostics(context)) }
    var statusNote by remember { mutableStateOf<String?>(null) }
    var showTokenInput by remember { mutableStateOf(false) }
    var tokenInput by remember { mutableStateOf("") }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai_error_action_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = DangerContainer),
        border = BorderStroke(1.dp, TerracottaRed.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isAppCheckIssue) Icons.Default.Shield else Icons.Default.ErrorOutline,
                    contentDescription = title,
                    tint = TerracottaRed,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isAppCheckIssue) "Device Verification Required (App Check)" else title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF7F1D1D),
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF7F1D1D)
            )

            if (isAppCheckIssue) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, WarmAmberDark.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (diagnostics.isDebugBuild) {
                            Text(
                                text = if (diagnostics.hasRecaptchaKey) {
                                    "Device attestation did not complete:"
                                } else {
                                    "Why this happens on a phone:"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen
                            )
                            Text(
                                text = if (diagnostics.hasRecaptchaKey) {
                                    "Make sure your phone has internet access and Google Play Services updated. If this device blocks reCAPTCHA attestation, you can allowlist its debug token below:"
                                } else {
                                    "Exported debug APKs generate a unique App Check debug token on each phone. Allowlist this phone's token once in Firebase Console to enable all AI scanners."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            val tokenText = diagnostics.debugToken
                            if (!tokenText.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = AmberContainer.copy(alpha = 0.65f)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "This Phone's App Check Debug Token:",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = OnAmberContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                        SelectionContainer {
                                            Text(
                                                text = tokenText,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = FontFamily.Monospace
                                                ),
                                                color = OnAmberContainer
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                clipboard?.setPrimaryClip(
                                                    ClipData.newPlainText("Firebase App Check Debug Token", tokenText)
                                                )
                                                statusNote = "Copied debug token! Add it in Firebase Console → App Check → Manage debug tokens."
                                            },
                                            modifier = Modifier.testTag("copy_appcheck_token_button"),
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.dp, WarmAmberDark)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "Copy debug token",
                                                tint = WarmAmberDark,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Copy Debug Token", color = WarmAmberDark)
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "Quick 3-Step Fix:\n" +
                                    "1. Open Firebase Console → project ${diagnostics.projectId} → App Check → Apps.\n" +
                                    "2. Tap ⋮ next to ${diagnostics.packageName} → Manage debug tokens → Add debug token.\n" +
                                    "3. Paste the token above, Save, and tap $retryLabel below.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val url = "https://console.firebase.google.com/project/${diagnostics.projectId}/appcheck/apps"
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                        }.onFailure {
                                            statusNote = "Open Firebase Console ($url) in your browser."
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = "Open Firebase Console",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Console", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { showTokenInput = !showTokenInput },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("toggle_paste_debug_token_button"),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Key,
                                        contentDescription = "Paste token",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Paste Token", maxLines = 1)
                                }
                            }

                            if (showTokenInput) {
                                OutlinedTextField(
                                    value = tokenInput,
                                    onValueChange = { tokenInput = it },
                                    label = { Text("Registered Firebase Debug Token") },
                                    placeholder = { Text("Paste UUID from Firebase Console") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("paste_debug_token_input"),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                Button(
                                    onClick = {
                                        saveCustomAppCheckDebugToken(context, tokenInput)
                                            .onSuccess {
                                                diagnostics = readAppCheckDiagnostics(context)
                                                tokenInput = ""
                                                showTokenInput = false
                                                statusNote = "Debug token saved! Tap $retryLabel (if it still rejects, reopen Agro Buddy once)."
                                            }
                                            .onFailure { err ->
                                                statusNote = err.localizedMessage ?: "Invalid debug token."
                                            }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                                ) {
                                    Text("Save & Apply Debug Token")
                                }
                            }
                        } else {
                            Text(
                                text = if (diagnostics.hasRecaptchaKey) {
                                    "Release App Check verification failed for ${diagnostics.packageName}. Ensure reCAPTCHA Enterprise / SHA-256 key is registered in Firebase Console project ${diagnostics.projectId}."
                                } else {
                                    "This Release build has no recaptcha_site_key configured in strings.xml. Add your Firebase App Check reCAPTCHA Enterprise site key or test with a registered debug build."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        statusNote?.let { note ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = EmeraldContainer
                            ) {
                                Text(
                                    text = note,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnEmeraldContainer,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onRetry != null) {
                    Button(
                        onClick = onRetry,
                        modifier = Modifier.height(48.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(retryLabel)
                    }
                }
                if (secondaryActionLabel != null && onSecondaryAction != null) {
                    OutlinedButton(
                        onClick = onSecondaryAction,
                        modifier = Modifier.height(48.dp),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(secondaryActionLabel)
                    }
                }
            }
        }
    }
}
