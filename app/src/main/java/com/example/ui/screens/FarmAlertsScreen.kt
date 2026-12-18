package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.CropPlan
import com.example.data.LivestockRecord
import com.example.data.SchemeReminder
import com.example.data.WeatherAdvisoryData
import com.example.notifications.FarmAlertScheduler
import com.example.notifications.FarmAlertSettings
import com.example.notifications.FarmNotificationHelper
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.SectionHeadingRow
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.TerracottaRed
import com.example.ui.theme.WarmAmberDark
import kotlinx.coroutines.launch

private data class AlertTimePreset(val hour: Int, val minute: Int, val label: String)

private val ALERT_TIME_PRESETS = listOf(
    AlertTimePreset(6, 0, "6:00 AM"),
    AlertTimePreset(7, 0, "7:00 AM"),
    AlertTimePreset(8, 0, "8:00 AM"),
    AlertTimePreset(17, 30, "5:30 PM")
)

@Composable
fun FarmAlertsScreen(
    settings: FarmAlertSettings,
    schemeReminders: List<SchemeReminder>,
    cropPlans: List<CropPlan>,
    livestockRecords: List<LivestockRecord>,
    weather: WeatherAdvisoryData?,
    language: AppLanguage,
    onUpdateSettings: ((FarmAlertSettings) -> FarmAlertSettings) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    BackHandler { onBackToHome() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var hasPermission by remember {
        mutableStateOf(FarmNotificationHelper.hasNotificationPermission(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        scope.launch {
            if (granted) {
                FarmAlertScheduler.syncSchedule(context, settings)
                snackbarHostState.showSnackbar("Notification permission granted & daily schedule synced.")
            } else {
                snackbarHostState.showSnackbar("Permission denied. Enable notifications in system settings to receive alerts.")
            }
        }
    }

    val activeSchemes = remember(schemeReminders) { schemeReminders.filter { !it.isCompleted } }
    val pendingStagesCount = remember(cropPlans) {
        cropPlans.sumOf { (6 - it.completedStages.size).coerceAtLeast(0) }
    }
    val dueLivestock = remember(livestockRecords) {
        val cutoff = System.currentTimeMillis() + 7L * 24L * 60L * 60L * 1000L
        livestockRecords.filter { it.nextVaccineDueEpochMs <= cutoff }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    AgriSubScreenHeader(
                        title = "Morning Farm Alerts",
                        subtitle = "WorkManager schedule for schemes, spray & vaccines",
                        icon = Icons.Default.NotificationsActive,
                        language = language,
                        onBackToHome = onBackToHome,
                        onCycleLanguage = onCycleLanguage
                    )
                }

                // Android 13+ Permission Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (hasPermission) EmeraldContainer.copy(alpha = 0.7f) else AmberContainer
                        ),
                        border = BorderStroke(
                            1.2.dp,
                            if (hasPermission) EmeraldPrimary.copy(alpha = 0.5f) else WarmAmberDark.copy(alpha = 0.5f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (hasPermission) Icons.Default.CheckCircle else Icons.Default.NotificationsOff,
                                contentDescription = "Notification permission status",
                                tint = if (hasPermission) ForestGreen else WarmAmberDark,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (hasPermission) "Notifications Ready" else "Allow Farm Notifications",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (hasPermission) {
                                        "Daily digest runs automatically via WorkManager at ${settings.formattedTimeLabel}."
                                    } else {
                                        "Grant permission so Agro Buddy can alert you for scheme deadlines, vaccines & spray windows."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                    colors = ButtonDefaults.buttonColors(containerColor = WarmAmberDark),
                                    modifier = Modifier.testTag("grant_notifications_button")
                                ) {
                                    Text("Allow")
                                }
                            }
                        }
                    }
                }

                // Master Toggle & Schedule Time
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Daily Morning Advisory Alerts",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (settings.morningAlertsEnabled) {
                                            "Active • Scheduled daily around ${settings.formattedTimeLabel}"
                                        } else {
                                            "Paused • Background alerts turned off"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = settings.morningAlertsEnabled,
                                    onCheckedChange = { enabled ->
                                        onUpdateSettings { it.copy(morningAlertsEnabled = enabled) }
                                    },
                                    colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary),
                                    modifier = Modifier.testTag("morning_alerts_master_switch")
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Preferred Alert Time",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ALERT_TIME_PRESETS) { preset ->
                                    val selected = settings.alertHour == preset.hour && settings.alertMinute == preset.minute
                                    Surface(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                onUpdateSettings {
                                                    it.copy(
                                                        alertHour = preset.hour,
                                                        alertMinute = preset.minute,
                                                        morningAlertsEnabled = true
                                                    )
                                                }
                                            },
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) EmeraldPrimary else MaterialTheme.colorScheme.outline
                                        )
                                    ) {
                                        Text(
                                            text = preset.label,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Alert Categories
                item {
                    SectionHeadingRow(
                        icon = Icons.Default.NotificationsActive,
                        title = "What Gets Notified",
                        tint = EmeraldPrimary
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AlertCategoryRow(
                            icon = Icons.Default.AccountBalance,
                            title = "Kisan Scheme Release & Cutoffs",
                            subtitle = "${activeSchemes.size} active reminder(s) saved",
                            tint = WarmAmberDark,
                            checked = settings.notifySchemes,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(notifySchemes = v) } }
                        )
                        AlertCategoryRow(
                            icon = Icons.Default.CalendarMonth,
                            title = "Crop Calendar Stage Tasks",
                            subtitle = "${cropPlans.size} crop(s) • $pendingStagesCount stage tasks open",
                            tint = EmeraldPrimary,
                            checked = settings.notifyCropTasks,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(notifyCropTasks = v) } }
                        )
                        AlertCategoryRow(
                            icon = Icons.Default.Pets,
                            title = "Livestock & Dairy Vaccines",
                            subtitle = "${dueLivestock.size} animal group(s) due within 7 days",
                            tint = TerracottaRed,
                            checked = settings.notifyLivestock,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(notifyLivestock = v) } }
                        )
                        AlertCategoryRow(
                            icon = Icons.Default.WaterDrop,
                            title = "Morning Spray & Weather Window",
                            subtitle = weather?.bestSprayWindow ?: "Early morning calm-wind spray tip",
                            tint = SkyBlue,
                            checked = settings.notifySprayWindow,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(notifySprayWindow = v) } }
                        )
                    }
                }

                // Live Preview Digest & Test Notification Action
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = SkyContainer.copy(alpha = 0.55f)),
                        border = BorderStroke(1.2.dp, SkyBlue.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Preview Morning Digest",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0C4A6E)
                            )

                            val previewLines = buildList {
                                if (settings.notifySchemes) {
                                    val first = activeSchemes.firstOrNull()
                                    if (first != null) {
                                        add("Scheme (${activeSchemes.size}): ${first.schemeName} — ${first.releaseWindowLabel}")
                                    } else {
                                        add("Schemes: No pending deadlines yet (add in Kisan Schemes).")
                                    }
                                }
                                if (settings.notifyCropTasks) {
                                    val plan = cropPlans.firstOrNull()
                                    if (plan != null) {
                                        add("Crop Calendar: ${plan.cropName} (${plan.plotName}) • $pendingStagesCount tasks")
                                    } else {
                                        add("Crop Calendar: Add a crop plot to get stage alerts.")
                                    }
                                }
                                if (settings.notifyLivestock && dueLivestock.isNotEmpty()) {
                                    add("Livestock Due: ${dueLivestock.first().tagName} (${dueLivestock.first().animalType})")
                                }
                                if (settings.notifySprayWindow) {
                                    add("Spray Window: ${weather?.bestSprayWindow ?: "6:00–9:30 AM"} (${weather?.advisoryHeadline ?: "Calm wind check"})")
                                }
                            }

                            previewLines.forEach { line ->
                                Text(
                                    text = "• $line",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (!FarmNotificationHelper.hasNotificationPermission(context)) {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                            return@Button
                                        }
                                        val sent = FarmNotificationHelper.postDigestNotification(
                                            context = context,
                                            channelId = FarmNotificationHelper.CHANNEL_SCHEMES,
                                            notificationId = 7102,
                                            title = "Agro Buddy Morning Alert",
                                            summaryLine = previewLines.firstOrNull()
                                                ?: "Your daily farm & Kisan scheme check-in is active.",
                                            expandedLines = previewLines.ifEmpty {
                                                listOf("All daily farm alerts are configured and active.")
                                            }
                                        )
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                if (sent) "Sample notification sent to your status bar!"
                                                else "Could not post notification—check permission."
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("send_test_notification_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Send,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Send Test Alert")
                                }

                                OutlinedButton(
                                    onClick = {
                                        FarmAlertScheduler.syncSchedule(context, settings)
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                if (settings.morningAlertsEnabled) {
                                                    "Daily alert synced for ${settings.formattedTimeLabel}."
                                                } else {
                                                    "Daily background alerts paused."
                                                }
                                            )
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Sync Now")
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
private fun AlertCategoryRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedTrackColor = tint)
            )
        }
    }
}
