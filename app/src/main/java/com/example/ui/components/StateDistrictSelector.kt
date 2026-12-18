package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AgriDistrict
import com.example.ui.theme.AiMintGlow
import com.example.ui.theme.AiObsidian
import com.example.ui.theme.AiOnObsidian
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SoftOffWhite

/**
 * Reusable State + District picker highlighting all 26 Andhra Pradesh districts
 * alongside other major Indian agricultural states, with instant district search.
 */
@Composable
fun StateDistrictSelector(
    districts: List<AgriDistrict>,
    selectedDistrict: AgriDistrict,
    onSelectDistrict: (AgriDistrict) -> Unit,
    modifier: Modifier = Modifier
) {
    val states = remember(districts) {
        districts.map { it.state }.distinct()
    }
    var activeState by remember(selectedDistrict.state) {
        mutableStateOf(selectedDistrict.state)
    }
    var filterText by remember { mutableStateOf("") }

    val districtsInState = remember(districts, activeState, filterText) {
        val stateMatches = districts.filter { it.state == activeState }
        if (filterText.isBlank()) {
            stateMatches
        } else {
            stateMatches.filter { it.name.contains(filterText, ignoreCase = true) }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    text = "Region • State & District",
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
                    text = "${districts.count { it.state == activeState }} Districts",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = AiMintGlow,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(states) { stateName ->
                val count = districts.count { it.state == stateName }
                val isSelectedState = stateName == activeState
                FilterChip(
                    selected = isSelectedState,
                    onClick = {
                        activeState = stateName
                        filterText = ""
                        val firstInState = districts.firstOrNull { it.state == stateName }
                        if (firstInState != null && selectedDistrict.state != stateName) {
                            onSelectDistrict(firstInState)
                        }
                    },
                    label = {
                        Text(
                            text = if (count > 2) "$stateName ($count)" else stateName,
                            fontWeight = if (isSelectedState) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    modifier = Modifier.testTag("state_chip_${stateName.lowercase().replace(" ", "_")}"),
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AiObsidian,
                        selectedLabelColor = AiOnObsidian
                    )
                )
            }
        }

        if (districts.count { it.state == activeState } > 5) {
            OutlinedTextField(
                value = filterText,
                onValueChange = { filterText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("district_filter_input"),
                placeholder = {
                    Text(
                        text = "Search $activeState districts (Guntur, Kurnool, Tirupati)...",
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Filter districts",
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
        }

        if (districtsInState.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmeraldContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f))
            ) {
                Text(
                    text = "No districts matched \"$filterText\" in $activeState.",
                    modifier = Modifier.padding(10.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = OnEmeraldContainer
                )
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(districtsInState, key = { it.id }) { district ->
                    val selected = district.id == selectedDistrict.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectDistrict(district) },
                        label = { Text(district.name) },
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
}
