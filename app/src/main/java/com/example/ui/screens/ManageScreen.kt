package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AreaWithDetails
import com.example.data.DirectorateEntity
import com.example.data.DirectorateSummary
import com.example.data.MutationError
import com.example.data.StationEntity
import com.example.data.StationSummary
import com.example.ui.ManageFormMode
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.DropdownSelectorField
import com.example.ui.components.GoldHairlineDivider
import com.example.ui.components.SovereignHeroBanner
import com.example.ui.components.toMessageRes
import com.example.ui.theme.RoyalGold
import kotlinx.coroutines.launch

private val StationTypeSuggestions = listOf("قسم شرطة / مخفر", "مخفر", "ناحية", "مركز")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ManageScreen(
    mode: ManageFormMode,
    directorates: List<DirectorateEntity>,
    stations: List<StationEntity>,
    manualAreas: List<AreaWithDetails>,
    manualStations: List<StationSummary>,
    manualDirectorates: List<DirectorateSummary>,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onModeChange: (ManageFormMode) -> Unit,
    onAddArea: suspend (stationId: Long?, name: String) -> MutationError?,
    onUpdateArea: suspend (id: Long, stationId: Long, name: String) -> MutationError?,
    onDeleteArea: (Long) -> Unit,
    onAddStation: suspend (directorateId: Long?, newDirectorateName: String?, name: String, type: String) -> MutationError?,
    onUpdateStation: suspend (id: Long, directorateId: Long, name: String, type: String) -> MutationError?,
    onDeleteStation: (Long) -> Unit,
    onAddDirectorate: suspend (name: String) -> MutationError?,
    onUpdateDirectorate: suspend (id: Long, name: String) -> MutationError?,
    onDeleteDirectorate: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()

    // Shared form selection states
    var selectedDirId by remember { mutableStateOf(directorates.firstOrNull()?.id) }
    val filteredStations = remember(selectedDirId, stations) {
        stations.filter { it.directorateId == selectedDirId }
    }
    var selectedStationId by remember { mutableStateOf(filteredStations.firstOrNull()?.id) }

    LaunchedEffect(directorates) {
        if (selectedDirId == null || directorates.none { it.id == selectedDirId }) {
            selectedDirId = directorates.firstOrNull()?.id
        }
    }
    LaunchedEffect(selectedDirId, stations) {
        if (selectedStationId == null || filteredStations.none { it.id == selectedStationId }) {
            selectedStationId = filteredStations.firstOrNull()?.id
        }
    }

    // Form input fields
    var areaNameInput by remember { mutableStateOf("") }
    var stationNameInput by remember { mutableStateOf("") }
    var stationTypeInput by remember { mutableStateOf("قسم شرطة / مخفر") }
    var createNewDirInline by remember { mutableStateOf(false) }
    var inlineDirNameInput by remember { mutableStateOf("") }
    var directorateNameInput by remember { mutableStateOf("") }
    var formErrorRes by remember { mutableStateOf<Int?>(null) }

    // Edit & Delete dialogs
    var editingArea by remember { mutableStateOf<AreaWithDetails?>(null) }
    var editingStation by remember { mutableStateOf<StationSummary?>(null) }
    var editingDirectorate by remember { mutableStateOf<DirectorateSummary?>(null) }

    var deletingArea by remember { mutableStateOf<AreaWithDetails?>(null) }
    var deletingStation by remember { mutableStateOf<StationSummary?>(null) }
    var deletingDirectorate by remember { mutableStateOf<DirectorateSummary?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        SovereignHeroBanner(
            title = stringResource(R.string.manage_header),
            subtitle = stringResource(R.string.manage_subtitle),
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme
        )
        GoldHairlineDivider()

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Segmented mode selector
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ManageSegmentButton(
                            label = stringResource(R.string.manage_tab_area),
                            selected = mode == ManageFormMode.AREA,
                            onClick = {
                                formErrorRes = null
                                onModeChange(ManageFormMode.AREA)
                            },
                            testTag = "manage_mode_area",
                            modifier = Modifier.weight(1f)
                        )
                        ManageSegmentButton(
                            label = stringResource(R.string.manage_tab_station),
                            selected = mode == ManageFormMode.STATION,
                            onClick = {
                                formErrorRes = null
                                onModeChange(ManageFormMode.STATION)
                            },
                            testTag = "manage_mode_station",
                            modifier = Modifier.weight(1f)
                        )
                        ManageSegmentButton(
                            label = stringResource(R.string.manage_tab_directorate),
                            selected = mode == ManageFormMode.DIRECTORATE,
                            onClick = {
                                formErrorRes = null
                                onModeChange(ManageFormMode.DIRECTORATE)
                            },
                            testTag = "manage_mode_directorate",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Form card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (mode) {
                            ManageFormMode.AREA -> {
                                DropdownSelectorField(
                                    label = stringResource(R.string.field_select_directorate),
                                    selectedText = directorates.find { it.id == selectedDirId }?.name.orEmpty(),
                                    items = directorates,
                                    itemLabel = { it.name },
                                    onSelect = {
                                        selectedDirId = it.id
                                        formErrorRes = null
                                    },
                                    testTag = "area_form_directorate_dropdown"
                                )

                                DropdownSelectorField(
                                    label = stringResource(R.string.field_select_station),
                                    selectedText = filteredStations.find { it.id == selectedStationId }?.name.orEmpty(),
                                    items = filteredStations,
                                    itemLabel = { it.name },
                                    onSelect = {
                                        selectedStationId = it.id
                                        formErrorRes = null
                                    },
                                    enabled = filteredStations.isNotEmpty(),
                                    supportingText = if (filteredStations.isEmpty()) {
                                        stringResource(R.string.directorate_empty_stations)
                                    } else null,
                                    testTag = "area_form_station_dropdown"
                                )

                                OutlinedTextField(
                                    value = areaNameInput,
                                    onValueChange = {
                                        areaNameInput = it
                                        formErrorRes = null
                                    },
                                    label = { Text(stringResource(R.string.field_area_name)) },
                                    placeholder = { Text(stringResource(R.string.field_area_hint)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = RoyalGold,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("area_name_input")
                                )

                                formErrorRes?.let { err ->
                                    Text(
                                        text = stringResource(err),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }

                                Button(
                                    onClick = {
                                        scope.launch {
                                            val err = onAddArea(selectedStationId, areaNameInput)
                                            if (err == null) {
                                                areaNameInput = ""
                                                formErrorRes = null
                                            } else {
                                                formErrorRes = err.toMessageRes()
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("submit_add_area_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.action_add), style = MaterialTheme.typography.titleSmall)
                                }
                            }

                            ManageFormMode.STATION -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            createNewDirInline = !createNewDirInline
                                            formErrorRes = null
                                        }
                                ) {
                                    Checkbox(
                                        checked = createNewDirInline,
                                        onCheckedChange = {
                                            createNewDirInline = it
                                            formErrorRes = null
                                        },
                                        modifier = Modifier.testTag("toggle_inline_directorate_checkbox")
                                    )
                                    Text(
                                        text = stringResource(R.string.field_create_new_directorate),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                AnimatedVisibility(visible = !createNewDirInline) {
                                    DropdownSelectorField(
                                        label = stringResource(R.string.field_select_directorate),
                                        selectedText = directorates.find { it.id == selectedDirId }?.name.orEmpty(),
                                        items = directorates,
                                        itemLabel = { it.name },
                                        onSelect = {
                                            selectedDirId = it.id
                                            formErrorRes = null
                                        },
                                        testTag = "station_form_directorate_dropdown"
                                    )
                                }

                                AnimatedVisibility(visible = createNewDirInline) {
                                    OutlinedTextField(
                                        value = inlineDirNameInput,
                                        onValueChange = {
                                            inlineDirNameInput = it
                                            formErrorRes = null
                                        },
                                        label = { Text(stringResource(R.string.field_directorate_name)) },
                                        placeholder = { Text(stringResource(R.string.field_directorate_hint)) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = RoyalGold,
                                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("inline_directorate_name_input")
                                    )
                                }

                                OutlinedTextField(
                                    value = stationNameInput,
                                    onValueChange = {
                                        stationNameInput = it
                                        formErrorRes = null
                                    },
                                    label = { Text(stringResource(R.string.field_station_name)) },
                                    placeholder = { Text(stringResource(R.string.field_station_hint)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = RoyalGold,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("station_name_input")
                                )

                                Text(
                                    text = stringResource(R.string.field_station_type),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StationTypeSuggestions.forEach { typeLabel ->
                                        FilterChip(
                                            selected = stationTypeInput == typeLabel,
                                            onClick = { stationTypeInput = typeLabel },
                                            label = { Text(typeLabel) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        )
                                    }
                                }

                                formErrorRes?.let { err ->
                                    Text(
                                        text = stringResource(err),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }

                                Button(
                                    onClick = {
                                        scope.launch {
                                            val err = onAddStation(
                                                if (createNewDirInline) null else selectedDirId,
                                                if (createNewDirInline) inlineDirNameInput else null,
                                                stationNameInput,
                                                stationTypeInput
                                            )
                                            if (err == null) {
                                                stationNameInput = ""
                                                inlineDirNameInput = ""
                                                createNewDirInline = false
                                                formErrorRes = null
                                            } else {
                                                formErrorRes = err.toMessageRes()
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("submit_add_station_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.action_add), style = MaterialTheme.typography.titleSmall)
                                }
                            }

                            ManageFormMode.DIRECTORATE -> {
                                OutlinedTextField(
                                    value = directorateNameInput,
                                    onValueChange = {
                                        directorateNameInput = it
                                        formErrorRes = null
                                    },
                                    label = { Text(stringResource(R.string.field_directorate_name)) },
                                    placeholder = { Text(stringResource(R.string.field_directorate_hint)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = RoyalGold,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("directorate_name_input")
                                )

                                formErrorRes?.let { err ->
                                    Text(
                                        text = stringResource(err),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }

                                Button(
                                    onClick = {
                                        scope.launch {
                                            val err = onAddDirectorate(directorateNameInput)
                                            if (err == null) {
                                                directorateNameInput = ""
                                                formErrorRes = null
                                            } else {
                                                formErrorRes = err.toMessageRes()
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("submit_add_directorate_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.action_add), style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        }
                    }
                }
            }

            // Manually added records management section
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.manage_added_list_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            val totalManual = manualAreas.size + manualStations.size + manualDirectorates.size
            if (totalManual == 0) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = stringResource(R.string.manage_added_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(manualAreas, key = { "area_${it.areaId}" }) { area ->
                    ManualEntryRow(
                        icon = Icons.Rounded.LocationOn,
                        title = area.areaName,
                        subtitle = "${area.stationName} • ${area.directorateName}",
                        badge = stringResource(R.string.manage_tab_area),
                        onEdit = { editingArea = area },
                        onDelete = { deletingArea = area }
                    )
                }
                items(manualStations, key = { "st_${it.id}" }) { st ->
                    ManualEntryRow(
                        iconRes = R.drawable.ic_shield,
                        title = st.name,
                        subtitle = "${st.directorateName} • ${stringResource(R.string.label_areas_count, st.areaCount)}",
                        badge = stringResource(R.string.manage_tab_station),
                        onEdit = { editingStation = st },
                        onDelete = { deletingStation = st }
                    )
                }
                items(manualDirectorates, key = { "dir_${it.id}" }) { dir ->
                    ManualEntryRow(
                        iconRes = R.drawable.ic_account_balance,
                        title = dir.name,
                        subtitle = "${stringResource(R.string.label_stations_count, dir.stationCount)} • ${stringResource(R.string.label_areas_count, dir.areaCount)}",
                        badge = stringResource(R.string.manage_tab_directorate),
                        onEdit = { editingDirectorate = dir },
                        onDelete = { deletingDirectorate = dir }
                    )
                }
            }
        }
    }

    // Edit Dialogs
    editingArea?.let { area ->
        var updatedName by remember(area.areaId) { mutableStateOf(area.areaName) }
        var errRes by remember(area.areaId) { mutableStateOf<Int?>(null) }
        SimpleEditDialog(
            title = stringResource(R.string.action_edit),
            label = stringResource(R.string.field_area_name),
            value = updatedName,
            onValueChange = { updatedName = it; errRes = null },
            errorText = errRes?.let { stringResource(it) },
            onSave = {
                scope.launch {
                    val err = onUpdateArea(area.areaId, area.stationId, updatedName)
                    if (err == null) editingArea = null else errRes = err.toMessageRes()
                }
            },
            onDismiss = { editingArea = null }
        )
    }

    editingStation?.let { st ->
        var updatedName by remember(st.id) { mutableStateOf(st.name) }
        var errRes by remember(st.id) { mutableStateOf<Int?>(null) }
        SimpleEditDialog(
            title = stringResource(R.string.action_edit),
            label = stringResource(R.string.field_station_name),
            value = updatedName,
            onValueChange = { updatedName = it; errRes = null },
            errorText = errRes?.let { stringResource(it) },
            onSave = {
                scope.launch {
                    val err = onUpdateStation(st.id, st.directorateId, updatedName, st.type)
                    if (err == null) editingStation = null else errRes = err.toMessageRes()
                }
            },
            onDismiss = { editingStation = null }
        )
    }

    editingDirectorate?.let { dir ->
        var updatedName by remember(dir.id) { mutableStateOf(dir.name) }
        var errRes by remember(dir.id) { mutableStateOf<Int?>(null) }
        SimpleEditDialog(
            title = stringResource(R.string.action_edit),
            label = stringResource(R.string.field_directorate_name),
            value = updatedName,
            onValueChange = { updatedName = it; errRes = null },
            errorText = errRes?.let { stringResource(it) },
            onSave = {
                scope.launch {
                    val err = onUpdateDirectorate(dir.id, updatedName)
                    if (err == null) editingDirectorate = null else errRes = err.toMessageRes()
                }
            },
            onDismiss = { editingDirectorate = null }
        )
    }

    // Delete Confirmations
    deletingArea?.let { area ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.action_delete),
            message = stringResource(R.string.delete_confirm_area, area.areaName, area.stationName),
            onConfirm = { onDeleteArea(area.areaId); deletingArea = null },
            onDismiss = { deletingArea = null }
        )
    }
    deletingStation?.let { st ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.action_delete),
            message = stringResource(R.string.delete_confirm_station, st.name, st.areaCount),
            onConfirm = { onDeleteStation(st.id); deletingStation = null },
            onDismiss = { deletingStation = null }
        )
    }
    deletingDirectorate?.let { dir ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.action_delete),
            message = stringResource(R.string.delete_confirm_directorate, dir.name, dir.stationCount, dir.areaCount),
            onConfirm = { onDeleteDirectorate(dir.id); deletingDirectorate = null },
            onDismiss = { deletingDirectorate = null }
        )
    }
}

@Composable
private fun ManageSegmentButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ManualEntryRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    iconRes: Int? = null,
    title: String,
    subtitle: String,
    badge: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                    .clip(RoundedCornerShape(11.dp))
                    .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = badge,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                } else if (iconRes != null) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = badge,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.action_edit),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete_outline),
                    contentDescription = stringResource(R.string.action_delete),
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun SimpleEditDialog(
    title: String,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    errorText: String?,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    label = { Text(label) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    isError = errorText != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_dialog_input")
                )
                if (errorText != null) {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                modifier = Modifier.testTag("edit_dialog_save_button")
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
