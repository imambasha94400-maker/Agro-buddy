package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AgriDistrict
import com.example.ui.theme.AiMintGlow
import com.example.ui.theme.AiObsidian
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SoftOffWhite

/**
 * All-India State/UT + District Weather Finder supporting all 28 States,
 * 8 Union Territories, and 793 districts with instant global search.
 */
@Composable
fun StateDistrictSelector(
    districts: List<AgriDistrict>,
    selectedDistrict: AgriDistrict,
    onSelectDistrict: (AgriDistrict) -> Unit,
    modifier: Modifier = Modifier
) {
    val states = remember(districts) {
        districts.map { it.state }.distinct().sorted()
    }
    var activeState by remember(selectedDistrict.state) {
        mutableStateOf(selectedDistrict.state)
    }
    var filterText by remember { mutableStateOf("") }
    var showStateDialog by remember { mutableStateOf(false) }

    val matchingDistricts = remember(districts, activeState, filterText) {
        val q = filterText.trim()
        if (q.isNotEmpty()) {
            districts.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.state.contains(q, ignoreCase = true)
            }.take(40)
        } else {
            districts.filter { it.state == activeState }
        }
    }

    val stateCount = remember(districts, activeState) {
        districts.count { it.state == activeState }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationCity,
                    contentDescription = "Select State",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "All-India Weather Finder",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = AiObsidian
            ) {
                Text(
                    text = "${states.size} States/UTs • ${districts.size}",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = AiMintGlow,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // State / UT Picker Button
        OutlinedButton(
            onClick = { showStateDialog = true },
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("state_picker_button")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "State / UT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$activeState ($stateCount districts)",
                        style = MaterialTheme.typography.titleSmall,
                        color = ForestGreen,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Choose state",
                    tint = EmeraldPrimary
                )
            }
        }

        // Global District Search Bar (searches across ALL 793 districts instantly)
        OutlinedTextField(
            value = filterText,
            onValueChange = { filterText = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("district_filter_input"),
            placeholder = {
                Text(
                    text = "Search any district in India (Jaipur, Wayanad, Guntur, Leh)...",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search districts",
                    tint = ForestGreen,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = {
                if (filterText.isNotEmpty()) {
                    IconButton(onClick = { filterText = "" }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear filter",
                            tint = ForestGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SoftOffWhite,
                unfocusedContainerColor = SoftOffWhite,
                focusedBorderColor = EmeraldPrimary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            )
        )

        if (matchingDistricts.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmeraldContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f))
            ) {
                Text(
                    text = "No districts matched \"$filterText\". Try a different spelling.",
                    modifier = Modifier.padding(10.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = OnEmeraldContainer
                )
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(matchingDistricts, key = { it.id }) { district ->
                    val selected = district.id == selectedDistrict.id
                    val chipText = if (filterText.isNotBlank()) {
                        "${district.name}, ${district.state.take(3).uppercase()}"
                    } else {
                        district.name
                    }
                    FilterChip(
                        selected = selected,
                        onClick = {
                            activeState = district.state
                            onSelectDistrict(district)
                        },
                        label = { Text(chipText) },
                        modifier = Modifier.testTag("district_chip_${district.id}"),
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }
    }

    if (showStateDialog) {
        var stateSearch by remember { mutableStateOf("") }
        val filteredStates = remember(states, stateSearch) {
            if (stateSearch.isBlank()) states
            else states.filter { it.contains(stateSearch, ignoreCase = true) }
        }
        AlertDialog(
            onDismissRequest = { showStateDialog = false },
            title = { Text("Select State / Union Territory") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stateSearch,
                        onValueChange = { stateSearch = it },
                        placeholder = { Text("Filter states...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                    ) {
                        items(filteredStates) { st ->
                            val isSelected = st == activeState
                            val count = districts.count { it.state == st }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        activeState = st
                                        filterText = ""
                                        showStateDialog = false
                                        districts.firstOrNull { it.state == st }?.let { onSelectDistrict(it) }
                                    }
                                    .padding(vertical = 12.dp, horizontal = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$st ($count)",
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                if (isSelected) {
                                    Icon(Icons.Default.Check, null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                                }
                            }
                            HorizontalDivider()
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStateDialog = false }) { Text("Close") }
            }
        )
    }
}
