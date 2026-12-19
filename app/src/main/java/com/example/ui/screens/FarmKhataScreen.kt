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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.CropInfo
import com.example.data.KhataEntry
import com.example.ui.CloudUiState
import com.example.ui.components.AgriSubScreenHeader
import com.example.ui.components.ReadAloudButton
import com.example.ui.components.SectionHeadingRow
import com.example.ui.theme.AiMintGlow
import com.example.ui.theme.AiObsidian
import com.example.ui.theme.AiOnObsidian
import com.example.ui.theme.AiOnObsidianMuted
import com.example.ui.theme.AiSolarGold
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.TerracottaRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun FarmKhataScreen(
    crops: List<CropInfo>,
    khataState: CloudUiState<List<KhataEntry>>,
    actionMessage: String?,
    language: AppLanguage,
    speakingId: String?,
    onAddEntry: (entryType: String, category: String, cropName: String, amountInr: Double, note: String?) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onDismissMessage: () -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onCycleLanguage: () -> Unit,
    onBackToHome: () -> Unit
) {
    var showForm by remember { mutableStateOf(false) }
    var filterTab by remember { mutableStateOf("ALL") } // ALL | EXPENSE | INCOME
    var entryType by remember { mutableStateOf("EXPENSE") }
    var selectedCategory by remember { mutableStateOf("Seeds") }
    var selectedCropName by remember { mutableStateOf(crops.firstOrNull()?.nameEn ?: "Paddy") }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }

    val expenseCategories = listOf("Seeds", "Fertilizer", "Pesticide", "Labor", "Diesel / Tractor", "Irrigation", "Transport")
    val incomeCategories = listOf("Mandi Sale", "Direct Buyer", "Government Subsidy", "Dairy / Allied")
    val activeCategories = if (entryType == "INCOME") incomeCategories else expenseCategories
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AgriSubScreenHeader(
            title = "Farm Khata Ledger",
            subtitle = "Track real farm expenses & harvest sales for true season profit",
            icon = Icons.Default.AccountBalanceWallet,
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

                // Profit & Loss Summary Card
                val allEntries = (khataState as? CloudUiState.Success)?.data.orEmpty()
                val totalIncome = allEntries.filter { it.entryType == "INCOME" }.sumOf { it.amountInr }
                val totalExpense = allEntries.filter { it.entryType == "EXPENSE" }.sumOf { it.amountInr }
                val netProfit = totalIncome - totalExpense

                item {
                    Card(
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = AiObsidian),
                        border = BorderStroke(1.2.dp, AiMintGlow.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Season Net Balance", style = MaterialTheme.typography.labelMedium, color = AiOnObsidianMuted)
                                    Text(
                                        text = "${if (netProfit >= 0) "+" else "-"}₹${kotlin.math.abs(netProfit).roundToInt()}",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = if (netProfit >= 0) AiMintGlow else Color(0xFFF87171),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Button(
                                    onClick = { showForm = !showForm },
                                    modifier = Modifier.testTag("khata_add_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = AiMintGlow, contentColor = AiObsidian)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Add entry", modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (showForm) "Close" else "Log Entry", fontWeight = FontWeight.Bold)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(0xFF13291E)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Total Harvest Sales", style = MaterialTheme.typography.labelSmall, color = AiOnObsidianMuted)
                                        Text("₹${totalIncome.roundToInt()}", style = MaterialTheme.typography.titleLarge, color = AiMintGlow, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(0xFF281718)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Total Farm Spend", style = MaterialTheme.typography.labelSmall, color = AiOnObsidianMuted)
                                        Text("₹${totalExpense.roundToInt()}", style = MaterialTheme.typography.titleLarge, color = AiSolarGold, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            val summarySpeech = "Your Farm Khata shows total sales of ${totalIncome.roundToInt()} rupees and total expenses of ${totalExpense.roundToInt()} rupees. Net balance is ${netProfit.roundToInt()} rupees."
                            ReadAloudButton(
                                isSpeaking = speakingId == "khata_summary",
                                language = language,
                                onClick = { onToggleSpeak("khata_summary", summarySpeech) },
                                compact = true
                            )
                        }
                    }
                }

                // Add Ledger Entry Form
                if (showForm) {
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("Add Farm Khata Entry", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen)

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    FilterChip(
                                        selected = entryType == "EXPENSE",
                                        onClick = {
                                            entryType = "EXPENSE"
                                            selectedCategory = expenseCategories.first()
                                        },
                                        label = { Text("Expense (-₹)") },
                                        modifier = Modifier.testTag("khata_type_expense")
                                    )
                                    FilterChip(
                                        selected = entryType == "INCOME",
                                        onClick = {
                                            entryType = "INCOME"
                                            selectedCategory = incomeCategories.first()
                                        },
                                        label = { Text("Harvest Income (+₹)") },
                                        modifier = Modifier.testTag("khata_type_income")
                                    )
                                }

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(activeCategories) { cat ->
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

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(crops.take(8), key = { it.id }) { crop ->
                                        FilterChip(
                                            selected = selectedCropName == crop.nameEn,
                                            onClick = { selectedCropName = crop.nameEn },
                                            label = { Text("${crop.emoji} ${crop.nameEn}") },
                                            shape = RoundedCornerShape(50)
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = amountText,
                                    onValueChange = { amountText = it },
                                    label = { Text("Amount in ₹") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("khata_amount_input"),
                                    shape = RoundedCornerShape(16.dp)
                                )

                                OutlinedTextField(
                                    value = noteText,
                                    onValueChange = { noteText = it },
                                    label = { Text("Optional note (e.g. 4 bags Urea / Guntur Mandi)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp)
                                )

                                Button(
                                    onClick = {
                                        val amt = amountText.toDoubleOrNull()
                                        if (amt != null && amt > 0.0) {
                                            onAddEntry(entryType, selectedCategory, selectedCropName, amt, noteText)
                                            amountText = ""
                                            noteText = ""
                                            showForm = false
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("khata_save_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                ) {
                                    Text("Save to Farm Khata", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Category Expense Breakdown
                val expenseByCategory = allEntries
                    .filter { it.entryType == "EXPENSE" }
                    .groupBy { it.category }
                    .mapValues { (_, list) -> list.sumOf { it.amountInr } }
                    .entries
                    .sortedByDescending { it.value }
                    .take(4)

                if (expenseByCategory.isNotEmpty() && totalExpense > 0) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Top Spending Breakdown", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen)
                                expenseByCategory.forEach { (cat, amt) ->
                                    val frac = (amt / totalExpense).toFloat().coerceIn(0f, 1f)
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(cat, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                            Text("₹${amt.roundToInt()} (${(frac * 100).roundToInt()}%)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        }
                                        LinearProgressIndicator(
                                            progress = { frac },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(7.dp)
                                                .clip(RoundedCornerShape(50)),
                                            color = EmeraldPrimary,
                                            trackColor = EmeraldContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Filter Chips
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ALL" to "All", "EXPENSE" to "Expenses", "INCOME" to "Income").forEach { (key, label) ->
                            FilterChip(
                                selected = filterTab == key,
                                onClick = { filterTab = key },
                                label = { Text(label) },
                                shape = RoundedCornerShape(50)
                            )
                        }
                    }
                }

                // Ledger Entries List
                when (khataState) {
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
                                Text(khataState.message, modifier = Modifier.padding(14.dp), color = Color(0xFF7F1D1D))
                            }
                        }
                    }
                    is CloudUiState.Success -> {
                        val visible = allEntries.filter { filterTab == "ALL" || it.entryType == filterTab }
                        if (visible.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Text(
                                        text = "No transactions recorded yet. Tap 'Log Entry' to add seed, labor, fertilizer costs or harvest sales.",
                                        modifier = Modifier.padding(18.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            item {
                                SectionHeadingRow(
                                    icon = Icons.Default.AccountBalanceWallet,
                                    title = "Transactions (${visible.size})",
                                    tint = EmeraldPrimary
                                )
                            }
                            items(visible, key = { it.id }) { entry ->
                                val isIncome = entry.entryType == "INCOME"
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isIncome) EmeraldContainer else DangerContainer,
                                            modifier = Modifier.size(42.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (isIncome) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                                    contentDescription = entry.entryType,
                                                    tint = if (isIncome) EmeraldPrimary else TerracottaRed,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${entry.category} • ${entry.cropName}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            val dateLabel = if (entry.entryDateEpochMs > 0) dateFmt.format(Date(entry.entryDateEpochMs)) else ""
                                            Text(
                                                text = listOfNotNull(dateLabel.takeIf { it.isNotBlank() }, entry.note).joinToString(" • "),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = "${if (isIncome) "+" else "-"}₹${entry.amountInr.roundToInt()}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isIncome) EmeraldPrimary else TerracottaRed,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IconButton(onClick = { onDeleteEntry(entry.id) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete entry", tint = MaterialTheme.colorScheme.onSurfaceVariant)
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
