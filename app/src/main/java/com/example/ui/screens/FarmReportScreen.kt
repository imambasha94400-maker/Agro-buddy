package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.CropPlan
import com.example.data.JournalEntry
import com.example.data.KhataEntry
import com.example.data.SchemeReminder
import com.example.export.FarmReportExporter
import com.example.export.FarmReportInput
import com.example.notifications.FarmAlertSettings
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

private val REPORT_PURPOSES = listOf(
    "KCC Bank Loan",
    "Agri-Officer Review",
    "Subsidy / Insurance",
    "Personal Record"
)

@Composable
fun FarmReportScreen(
    settings: FarmAlertSettings,
    districtName: String,
    khataEntries: List<KhataEntry>,
    cropPlans: List<CropPlan>,
    schemeReminders: List<SchemeReminder>,
    journalEntries: List<JournalEntry>,
    language: AppLanguage,
    onUpdateProfileSettings: ((FarmAlertSettings) -> FarmAlertSettings) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    BackHandler { onBackToHome() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val inrFmt = remember { NumberFormat.getIntegerInstance(Locale("en", "IN")) }

    var farmerName by remember(settings.farmerName) { mutableStateOf(settings.farmerName) }
    var villageOrMandal by remember(settings.villageOrMandal) { mutableStateOf(settings.villageOrMandal) }
    var landAcres by remember(settings.farmAcresLabel) { mutableStateOf(settings.farmAcresLabel) }
    var purpose by remember { mutableStateOf(REPORT_PURPOSES.first()) }

    var includeKhata by remember { mutableStateOf(true) }
    var includeCropPlans by remember { mutableStateOf(true) }
    var includeSchemeReminders by remember { mutableStateOf(true) }
    var includeJournal by remember { mutableStateOf(true) }
    var isExportingPdf by remember { mutableStateOf(false) }

    val reportInput = remember(
        farmerName,
        villageOrMandal,
        districtName,
        landAcres,
        purpose,
        includeKhata,
        includeCropPlans,
        includeSchemeReminders,
        includeJournal,
        khataEntries,
        cropPlans,
        schemeReminders,
        journalEntries
    ) {
        FarmReportInput(
            farmerName = farmerName,
            villageOrMandal = villageOrMandal,
            districtName = districtName,
            landAcres = landAcres,
            purposeLabel = purpose,
            includeKhata = includeKhata,
            includeCropPlans = includeCropPlans,
            includeSchemeReminders = includeSchemeReminders,
            includeJournal = includeJournal,
            khataEntries = khataEntries,
            cropPlans = cropPlans,
            schemeReminders = schemeReminders,
            journalEntries = journalEntries
        )
    }

    val totalIncome = remember(khataEntries) {
        khataEntries.filter { it.entryType == "INCOME" }.sumOf { it.amountInr }
    }
    val totalExpense = remember(khataEntries) {
        khataEntries.filter { it.entryType == "EXPENSE" }.sumOf { it.amountInr }
    }
    val netBalance = totalIncome - totalExpense
    val previewSummaryText = remember(reportInput) {
        FarmReportExporter.buildPlainTextSummary(reportInput)
    }

    fun persistProfileFields() {
        onUpdateProfileSettings {
            it.copy(
                farmerName = farmerName.trim(),
                villageOrMandal = villageOrMandal.trim(),
                farmAcresLabel = landAcres.trim().ifBlank { "2.5" }
            )
        }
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
                        title = "Farm Report Exporter",
                        subtitle = "1-tap KCC loan, agri-officer & WhatsApp summary",
                        icon = Icons.Default.Description,
                        language = language,
                        onBackToHome = onBackToHome,
                        onCycleLanguage = onCycleLanguage
                    )
                }

                // Farmer & Land Profile Inputs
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
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Farmer & Holding Details",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedTextField(
                                value = farmerName,
                                onValueChange = { farmerName = it },
                                label = { Text("Farmer Name") },
                                placeholder = { Text("e.g., Ramesh Reddy") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("report_farmer_name_input"),
                                singleLine = true
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = villageOrMandal,
                                    onValueChange = { villageOrMandal = it },
                                    label = { Text("Village / Mandal") },
                                    placeholder = { Text("e.g., Tenali") },
                                    modifier = Modifier.weight(1.4f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = landAcres,
                                    onValueChange = { landAcres = it },
                                    label = { Text("Acres") },
                                    placeholder = { Text("2.5") },
                                    modifier = Modifier.weight(0.8f),
                                    singleLine = true
                                )
                            }

                            Text(
                                text = "Report Purpose",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(REPORT_PURPOSES) { item ->
                                    val selected = purpose == item
                                    Surface(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(50))
                                            .clickable { purpose = item },
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) EmeraldPrimary else MaterialTheme.colorScheme.outline
                                        )
                                    ) {
                                        Text(
                                            text = item,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Live Financial & Record Snapshot
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SnapshotStatCard(
                            label = "Khata Income",
                            value = "₹${inrFmt.format(totalIncome.toLong())}",
                            container = EmeraldContainer,
                            content = OnEmeraldContainer,
                            modifier = Modifier.weight(1f)
                        )
                        SnapshotStatCard(
                            label = "Khata Expense",
                            value = "₹${inrFmt.format(totalExpense.toLong())}",
                            container = AmberContainer,
                            content = WarmAmberDark,
                            modifier = Modifier.weight(1f)
                        )
                        SnapshotStatCard(
                            label = "Net Balance",
                            value = "₹${inrFmt.format(netBalance.toLong())}",
                            container = SkyContainer,
                            content = if (netBalance >= 0) ForestGreen else TerracottaRed,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Section Selection
                item {
                    SectionHeadingRow(
                        icon = Icons.Default.Description,
                        title = "Include in Exported Report",
                        tint = ForestGreen
                    )
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            ReportCheckRow(
                                label = "Farm Khata Ledger (${khataEntries.size} entries)",
                                checked = includeKhata,
                                onCheckedChange = { includeKhata = it }
                            )
                            ReportCheckRow(
                                label = "Active Crop Calendar Plots (${cropPlans.size})",
                                checked = includeCropPlans,
                                onCheckedChange = { includeCropPlans = it }
                            )
                            ReportCheckRow(
                                label = "Kisan Scheme Reminders (${schemeReminders.count { !it.isCompleted }} active)",
                                checked = includeSchemeReminders,
                                onCheckedChange = { includeSchemeReminders = it }
                            )
                            ReportCheckRow(
                                label = "Field Journal, Scans & Soil Tests (${journalEntries.size})",
                                checked = includeJournal,
                                onCheckedChange = { includeJournal = it }
                            )
                        }
                    }
                }

                // Action Buttons: Share PDF + Share WhatsApp Text
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (isExportingPdf) return@Button
                                persistProfileFields()
                                isExportingPdf = true
                                scope.launch {
                                    try {
                                        val pdfFile = withContext(Dispatchers.IO) {
                                            FarmReportExporter.generatePdfFile(context, reportInput)
                                        }
                                        FarmReportExporter.sharePdf(
                                            context = context,
                                            pdfFile = pdfFile,
                                            title = "Agro Buddy Farm Report ($purpose)"
                                        )
                                    } catch (e: Exception) {
                                        snackbarHostState.showSnackbar(
                                            e.localizedMessage ?: "Could not generate PDF report."
                                        )
                                    } finally {
                                        isExportingPdf = false
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_pdf_report_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isExportingPdf) "Creating..." else "Share PDF")
                        }

                        OutlinedButton(
                            onClick = {
                                persistProfileFields()
                                FarmReportExporter.shareText(
                                    context = context,
                                    summaryText = previewSummaryText,
                                    title = "Agro Buddy Farm Summary ($purpose)"
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("share_text_report_button"),
                            border = BorderStroke(1.2.dp, SkyBlue)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = SkyBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share Text", color = SkyBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Live Formatted Text Preview
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Report Preview",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen
                            )
                            Text(
                                text = previewSummaryText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SnapshotStatCard(
    label: String,
    value: String,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = container
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = content.copy(alpha = 0.85f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = content
            )
        }
    }
}

@Composable
private fun ReportCheckRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = EmeraldPrimary)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
