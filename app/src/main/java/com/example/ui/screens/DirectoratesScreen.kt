package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AreaWithDetails
import com.example.data.DirectorateSummary
import com.example.data.MutationError
import com.example.data.StationSummary
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.GoldHairlineDivider
import com.example.ui.components.ResultLocationCard
import com.example.ui.components.SovereignHeroBanner
import com.example.ui.components.toMessageRes
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.RoyalGold
import kotlinx.coroutines.launch

@Composable
fun DirectoratesScreen(
    directorates: List<DirectorateSummary>,
    selectedDirectorateId: Long?,
    selectedStationId: Long?,
    stationsInDirectorate: List<StationSummary>,
    areasInStation: List<AreaWithDetails>,
    stationSearchQuery: String,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSelectDirectorate: (Long) -> Unit,
    onSelectStation: (Long) -> Unit,
    onBack: () -> Boolean,
    onStationSearchChange: (String) -> Unit,
    onUpdateArea: suspend (id: Long, stationId: Long, newName: String) -> MutationError?,
    onDeleteDirectorate: (Long) -> Unit,
    onDeleteStation: (Long) -> Unit,
    onDeleteArea: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val selectedDirectorate = directorates.find { it.id == selectedDirectorateId }
    val selectedStation = stationsInDirectorate.find { it.id == selectedStationId }

    var editingArea by remember { mutableStateOf<AreaWithDetails?>(null) }
    var pendingDeleteDirectorate by remember { mutableStateOf<DirectorateSummary?>(null) }
    var pendingDeleteStation by remember { mutableStateOf<StationSummary?>(null) }
    var pendingDeleteArea by remember { mutableStateOf<AreaWithDetails?>(null) }

    // Support system back gesture inside secondary levels
    BackHandler(enabled = selectedDirectorateId != null || selectedStationId != null) {
        onBack()
    }

    val headerTitle = when {
        selectedStation != null -> selectedStation.name
        selectedDirectorate != null -> selectedDirectorate.name
        else -> stringResource(R.string.directorates_header)
    }

    val headerSubtitle = when {
        selectedStation != null -> selectedStation.directorateName
        selectedDirectorate != null ->
            "${stringResource(R.string.label_stations_count, selectedDirectorate.stationCount)} • ${stringResource(R.string.label_areas_count, selectedDirectorate.areaCount)}"
        else -> stringResource(R.string.directorates_subtitle)
    }

    Column(modifier = modifier.fillMaxSize()) {
        SovereignHeroBanner(
            title = headerTitle,
            subtitle = headerSubtitle,
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme
        ) {
            if (selectedDirectorate != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .clickable { onBack() }
                        .testTag("browse_back_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = ChampagneGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedStation != null) selectedDirectorate.name else stringResource(R.string.directorates_header),
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampagneGold
                        )
                    }
                }
            }
        }
        GoldHairlineDivider()

        when {
            selectedStation != null -> {
                // Level 3: Areas inside selected Station with instant search
                Column(modifier = Modifier.fillMaxSize()) {
                    OutlinedTextField(
                        value = stationSearchQuery,
                        onValueChange = onStationSearchChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.station_search_placeholder),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.nav_search),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        },
                        trailingIcon = {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = stationSearchQuery.isNotEmpty(),
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                IconButton(
                                    onClick = { onStationSearchChange("") },
                                    modifier = Modifier.testTag("clear_station_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.search_clear),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("station_search_input")
                    )

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.label_areas_count, areasInStation.size),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = stringResource(R.string.double_tap_edit_hint),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (areasInStation.isEmpty()) {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = if (stationSearchQuery.isBlank()) {
                                            stringResource(R.string.station_empty_areas)
                                        } else {
                                            stringResource(R.string.search_empty_title)
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(24.dp)
                                    )
                                }
                            }
                        } else {
                            items(areasInStation, key = { it.areaId }) { area ->
                                ResultLocationCard(
                                    item = area,
                                    showActions = false,
                                    onDoubleClick = { editingArea = area }
                                )
                            }
                        }
                    }
                }
            }

            selectedDirectorate != null -> {
                // Level 2: Stations inside selected Directorate
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (stationsInDirectorate.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Text(
                                    text = stringResource(R.string.directorate_empty_stations),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(24.dp)
                                )
                            }
                        }
                    } else {
                        items(stationsInDirectorate, key = { it.id }) { station ->
                            StationCard(
                                station = station,
                                onClick = { onSelectStation(station.id) },
                                onDelete = if (station.isManual) {
                                    { pendingDeleteStation = station }
                                } else null
                            )
                        }
                    }
                }
            }

            else -> {
                // Level 1: All Directorates
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(directorates, key = { it.id }) { directorate ->
                        DirectorateCard(
                            directorate = directorate,
                            onClick = { onSelectDirectorate(directorate.id) },
                            onDelete = if (directorate.isManual) {
                                { pendingDeleteDirectorate = directorate }
                            } else null
                        )
                    }
                }
            }
        }
    }

    pendingDeleteDirectorate?.let { dir ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.action_delete),
            message = stringResource(
                R.string.delete_confirm_directorate,
                dir.name,
                dir.stationCount,
                dir.areaCount
            ),
            onConfirm = {
                onDeleteDirectorate(dir.id)
                pendingDeleteDirectorate = null
            },
            onDismiss = { pendingDeleteDirectorate = null }
        )
    }

    pendingDeleteStation?.let { st ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.action_delete),
            message = stringResource(
                R.string.delete_confirm_station,
                st.name,
                st.areaCount
            ),
            onConfirm = {
                onDeleteStation(st.id)
                pendingDeleteStation = null
            },
            onDismiss = { pendingDeleteStation = null }
        )
    }

    editingArea?.let { area ->
        var updatedName by remember(area.areaId) { mutableStateOf(area.areaName) }
        var errRes by remember(area.areaId) { mutableStateOf<Int?>(null) }
        AlertDialog(
            onDismissRequest = { editingArea = null },
            title = {
                Text(
                    text = stringResource(R.string.action_edit),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = updatedName,
                        onValueChange = {
                            updatedName = it
                            errRes = null
                        },
                        label = { Text(stringResource(R.string.field_area_name)) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        isError = errRes != null,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("double_tap_edit_input")
                    )
                    errRes?.let { res ->
                        Text(
                            text = stringResource(res),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (area.isAreaManual) {
                        TextButton(
                            onClick = {
                                editingArea = null
                                pendingDeleteArea = area
                            },
                            modifier = Modifier.testTag("double_tap_delete_button")
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_delete_outline),
                                contentDescription = stringResource(R.string.action_delete),
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_delete),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            val err = onUpdateArea(area.areaId, area.stationId, updatedName)
                            if (err == null) editingArea = null else errRes = err.toMessageRes()
                        }
                    },
                    modifier = Modifier.testTag("double_tap_save_button")
                ) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { editingArea = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    pendingDeleteArea?.let { area ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.action_delete),
            message = stringResource(
                R.string.delete_confirm_area,
                area.areaName,
                area.stationName
            ),
            onConfirm = {
                onDeleteArea(area.areaId)
                pendingDeleteArea = null
            },
            onDismiss = { pendingDeleteArea = null }
        )
    }
}

@Composable
private fun DirectorateCard(
    directorate: DirectorateSummary,
    onClick: () -> Unit,
    onDelete: (() -> Unit)?
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("directorate_card_${directorate.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.35f)),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_account_balance),
                        contentDescription = directorate.name,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = directorate.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f, fill = false),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (directorate.isManual) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = stringResource(R.string.label_manual_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CountPill(text = stringResource(R.string.label_stations_count, directorate.stationCount), isGold = true)
                    CountPill(text = stringResource(R.string.label_areas_count, directorate.areaCount), isGold = false)
                }
            }
            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_directorate_${directorate.id}")
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_delete_outline),
                        contentDescription = stringResource(R.string.action_delete),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun StationCard(
    station: StationSummary,
    onClick: () -> Unit,
    onDelete: (() -> Unit)?
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("station_card_${station.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_shield),
                        contentDescription = station.name,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = station.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CountPill(text = station.type, isGold = false)
                    CountPill(text = stringResource(R.string.label_areas_count, station.areaCount), isGold = true)
                    if (station.isManual) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = stringResource(R.string.label_manual_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_station_${station.id}")
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_delete_outline),
                        contentDescription = stringResource(R.string.action_delete),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun CountPill(
    text: String,
    isGold: Boolean
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isGold) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        }
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (isGold) {
                MaterialTheme.colorScheme.onSecondaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
