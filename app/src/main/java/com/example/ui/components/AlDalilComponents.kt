package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.ui.EditableField
import com.example.ui.FieldMutationError
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SovereignNavy
import kotlinx.coroutines.launch

fun MutationError.toMessageRes(): Int = when (this) {
    MutationError.REQUIRED_FIELD -> R.string.error_required_field
    MutationError.SELECT_DIRECTORATE -> R.string.error_select_directorate
    MutationError.SELECT_STATION -> R.string.error_select_station
    MutationError.DUPLICATE_DIRECTORATE -> R.string.error_duplicate_directorate
    MutationError.DUPLICATE_STATION -> R.string.error_duplicate_station
    MutationError.DUPLICATE_AREA -> R.string.error_duplicate_area
}

@Composable
fun SovereignHeroBanner(
    title: String,
    subtitle: String,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
    bottomOverlapSpace: Boolean = false,
    content: @Composable (() -> Unit)? = null
) {
    val bannerBrush = remember {
        Brush.linearGradient(
            colors = listOf(MidnightNavy, SovereignNavy, ElevatedNavy)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(bannerBrush)
            .drawBehind {
                // Subtle architectural geometric gold crest arcs
                val arcColor = RoyalGold.copy(alpha = 0.08f)
                val accentLine = RoyalGold.copy(alpha = 0.14f)
                drawCircle(
                    color = arcColor,
                    radius = size.maxDimension * 0.42f,
                    center = Offset(size.width * 0.12f, size.height * 0.18f),
                    style = Stroke(width = 2.5f)
                )
                drawCircle(
                    color = accentLine,
                    radius = size.maxDimension * 0.28f,
                    center = Offset(size.width * 0.12f, size.height * 0.18f),
                    style = Stroke(width = 1.5f)
                )
                drawCircle(
                    color = arcColor,
                    radius = size.maxDimension * 0.36f,
                    center = Offset(size.width * 0.92f, size.height * 0.9f),
                    style = Stroke(width = 2f)
                )
            }
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = if (bottomOverlapSpace) 38.dp else 20.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.45f)),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(R.drawable.ic_scales_logo),
                                contentDescription = stringResource(R.string.app_name),
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = ChampagneGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.80f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("toggle_theme_button")
                ) {
                    Icon(
                        painter = painterResource(
                            if (isDarkTheme) R.drawable.ic_light_mode else R.drawable.ic_dark_mode
                        ),
                        contentDescription = stringResource(R.string.action_toggle_theme),
                        tint = ChampagneGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            if (content != null) {
                Spacer(modifier = Modifier.height(16.dp))
                content()
            }
        }
    }
}

@Composable
fun GoldHairlineDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        RoyalGold.copy(alpha = 0.65f),
                        ChampagneGold,
                        RoyalGold.copy(alpha = 0.65f),
                        Color.Transparent
                    )
                )
            )
    )
}

@Composable
fun StatBadgeTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGold,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ResultLocationCard(
    item: AreaWithDetails,
    occurrencesCount: Int = 1,
    showActions: Boolean = true,
    onDoubleClick: (() -> Unit)? = null,
    onCopy: () -> Unit = {},
    onShare: () -> Unit = {},
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onDoubleClick != null) {
                    Modifier.combinedClickable(
                        onClick = {},
                        onDoubleClick = onDoubleClick
                    )
                } else {
                    Modifier
                }
            )
            .testTag("area_result_card_${item.areaId}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (occurrencesCount > 1) {
                RoyalGold.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top subtle gold accent line for multi-match or manual items
            if (occurrencesCount > 1 || item.isAreaManual) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(
                            if (occurrencesCount > 1) {
                                Brush.horizontalGradient(listOf(RoyalGold, ChampagneGold, RoyalGold))
                            } else {
                                Brush.horizontalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.tertiary,
                                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
                                    )
                                )
                            }
                        )
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {
                // Header: Area name + optional badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = stringResource(R.string.label_area),
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.label_area),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = item.areaName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (occurrencesCount > 1) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(0.75.dp, RoyalGold.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = stringResource(R.string.label_repeated_badge, occurrencesCount),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (item.isAreaManual) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = stringResource(R.string.label_manual_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Detailed hierarchy panel
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HierarchyInfoRow(
                            iconRes = R.drawable.ic_shield,
                            label = stringResource(R.string.label_station),
                            value = item.stationName,
                            iconTint = MaterialTheme.colorScheme.primary
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        HierarchyInfoRow(
                            iconRes = R.drawable.ic_account_balance,
                            label = stringResource(R.string.label_directorate),
                            value = item.directorateName,
                            iconTint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                if (showActions) {
                    Spacer(modifier = Modifier.height(10.dp))

                    // Action row with 48.dp touch targets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onCopy,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("copy_area_${item.areaId}")
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_content_copy),
                                    contentDescription = stringResource(R.string.action_copy),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_copy),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Button(
                                onClick = onShare,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("share_area_${item.areaId}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = stringResource(R.string.action_share),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_share),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        if (onEdit != null || onDelete != null) {
                            Row {
                                if (onEdit != null) {
                                    IconButton(
                                        onClick = onEdit,
                                        modifier = Modifier.testTag("edit_area_${item.areaId}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = stringResource(R.string.action_edit),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                if (onDelete != null) {
                                    IconButton(
                                        onClick = onDelete,
                                        modifier = Modifier.testTag("delete_area_${item.areaId}")
                                    ) {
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
                    }
                }
            }
        }
    }
}

@Composable
private fun HierarchyInfoRow(
    iconRes: Int,
    label: String,
    value: String,
    iconTint: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> DropdownSelectorField(
    label: String,
    selectedText: String,
    items: List<T>,
    itemLabel: (T) -> String,
    onSelect: (T) -> Unit,
    isError: Boolean = false,
    supportingText: String? = null,
    enabled: Boolean = true,
    testTag: String,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded && enabled && items.isNotEmpty(),
        onExpandedChange = {
            if (enabled && items.isNotEmpty()) {
                expanded = !expanded
            }
        },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedText,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            isError = isError,
            label = { Text(label) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded && enabled)
            },
            supportingText = if (supportingText != null) {
                { Text(supportingText) }
            } else null,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = enabled)
                .fillMaxWidth()
                .testTag(testTag)
        )

        ExposedDropdownMenu(
            expanded = expanded && enabled && items.isNotEmpty(),
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { entry ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = itemLabel(entry),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    onClick = {
                        onSelect(entry)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_warning_amber),
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(26.dp)
                )
            }
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag("confirm_delete_button")
            ) {
                Text(stringResource(R.string.action_confirm_delete))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_delete_button")
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
fun EditAreaHierarchyDialog(
    area: AreaWithDetails,
    onSave: suspend (newAreaName: String, newStationName: String, newDirectorateName: String) -> FieldMutationError?,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var areaName by remember(area.areaId) { mutableStateOf(area.areaName) }
    var stationName by remember(area.areaId) { mutableStateOf(area.stationName) }
    var directorateName by remember(area.areaId) { mutableStateOf(area.directorateName) }
    var fieldError by remember(area.areaId) { mutableStateOf<FieldMutationError?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_edit_location_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = areaName,
                    onValueChange = {
                        areaName = it
                        if (fieldError?.field == EditableField.AREA) fieldError = null
                    },
                    label = { Text(stringResource(R.string.field_area_name)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    isError = fieldError?.field == EditableField.AREA,
                    supportingText = if (fieldError?.field == EditableField.AREA) {
                        { Text(stringResource(fieldError!!.error.toMessageRes())) }
                    } else null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_hierarchy_area_input")
                )

                OutlinedTextField(
                    value = stationName,
                    onValueChange = {
                        stationName = it
                        if (fieldError?.field == EditableField.STATION) fieldError = null
                    },
                    label = { Text(stringResource(R.string.field_station_name)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    isError = fieldError?.field == EditableField.STATION,
                    supportingText = if (fieldError?.field == EditableField.STATION) {
                        { Text(stringResource(fieldError!!.error.toMessageRes())) }
                    } else null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_hierarchy_station_input")
                )

                OutlinedTextField(
                    value = directorateName,
                    onValueChange = {
                        directorateName = it
                        if (fieldError?.field == EditableField.DIRECTORATE) fieldError = null
                    },
                    label = { Text(stringResource(R.string.field_directorate_name)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    isError = fieldError?.field == EditableField.DIRECTORATE,
                    supportingText = if (fieldError?.field == EditableField.DIRECTORATE) {
                        { Text(stringResource(fieldError!!.error.toMessageRes())) }
                    } else null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_hierarchy_directorate_input")
                )

                if (area.isAreaManual && onDelete != null) {
                    TextButton(
                        onClick = onDelete,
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
                        val err = onSave(areaName, stationName, directorateName)
                        if (err == null) onDismiss() else fieldError = err
                    }
                },
                modifier = Modifier.testTag("double_tap_save_button")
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

@Composable
fun EditStationDialog(
    station: StationSummary,
    onSave: suspend (newStationName: String, newDirectorateName: String) -> FieldMutationError?,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var stationName by remember(station.id) { mutableStateOf(station.name) }
    var directorateName by remember(station.id) { mutableStateOf(station.directorateName) }
    var fieldError by remember(station.id) { mutableStateOf<FieldMutationError?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_edit_station_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = stationName,
                    onValueChange = {
                        stationName = it
                        if (fieldError?.field == EditableField.STATION) fieldError = null
                    },
                    label = { Text(stringResource(R.string.field_station_name)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    isError = fieldError?.field == EditableField.STATION,
                    supportingText = if (fieldError?.field == EditableField.STATION) {
                        { Text(stringResource(fieldError!!.error.toMessageRes())) }
                    } else null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_station_name_input")
                )

                OutlinedTextField(
                    value = directorateName,
                    onValueChange = {
                        directorateName = it
                        if (fieldError?.field == EditableField.DIRECTORATE) fieldError = null
                    },
                    label = { Text(stringResource(R.string.field_directorate_name)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    isError = fieldError?.field == EditableField.DIRECTORATE,
                    supportingText = if (fieldError?.field == EditableField.DIRECTORATE) {
                        { Text(stringResource(fieldError!!.error.toMessageRes())) }
                    } else null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_station_directorate_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    scope.launch {
                        val err = onSave(stationName, directorateName)
                        if (err == null) onDismiss() else fieldError = err
                    }
                },
                modifier = Modifier.testTag("edit_station_save_button")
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

@Composable
fun EditDirectorateDialog(
    directorate: DirectorateSummary,
    onSave: suspend (newDirectorateName: String) -> MutationError?,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var directorateName by remember(directorate.id) { mutableStateOf(directorate.name) }
    var errRes by remember(directorate.id) { mutableStateOf<Int?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_edit_directorate_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            OutlinedTextField(
                value = directorateName,
                onValueChange = {
                    directorateName = it
                    errRes = null
                },
                label = { Text(stringResource(R.string.field_directorate_name)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                isError = errRes != null,
                supportingText = if (errRes != null) {
                    { Text(stringResource(errRes!!)) }
                } else null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalGold,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_directorate_name_input")
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    scope.launch {
                        val err = onSave(directorateName)
                        if (err == null) onDismiss() else errRes = err.toMessageRes()
                    }
                },
                modifier = Modifier.testTag("edit_directorate_save_button")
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
