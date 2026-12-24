package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AreaWithDetails
import com.example.data.SearchResultItem
import com.example.ui.FieldMutationError
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EditAreaHierarchyDialog
import com.example.ui.components.GoldHairlineDivider
import com.example.ui.components.ResultLocationCard
import com.example.ui.components.SovereignHeroBanner
import com.example.ui.theme.RoyalGold

@Composable
fun SearchScreen(
    searchQuery: String,
    searchResults: List<SearchResultItem>,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onUpdateHierarchy: suspend (
        area: AreaWithDetails,
        newAreaName: String,
        newStationName: String,
        newDirectorateName: String
    ) -> FieldMutationError?,
    onDeleteArea: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var editingArea by remember { mutableStateOf<AreaWithDetails?>(null) }
    var pendingDeleteArea by remember { mutableStateOf<AreaWithDetails?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        SovereignHeroBanner(
            title = stringResource(R.string.app_name),
            subtitle = stringResource(R.string.app_subtitle),
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme,
            bottomOverlapSpace = false
        )
        GoldHairlineDivider()

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .imePadding()
        ) {
            val estimatedSearchBarHeight = 76.dp
            val centeredTopPadding = ((maxHeight - estimatedSearchBarHeight) / 2f).coerceAtLeast(24.dp)
            val topPadding by animateDpAsState(
                targetValue = if (searchQuery.isBlank()) centeredTopPadding else 16.dp,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "search_bar_top_padding"
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = topPadding)
            ) {
                // Kept at index 0 so typing never recreates the field or drops keyboard focus
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 7.dp,
                        border = BorderStroke(
                            width = 1.5.dp,
                            color = if (searchQuery.isNotBlank()) RoyalGold else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.search_placeholder),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = stringResource(R.string.nav_search),
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier
                                        .padding(start = 6.dp)
                                        .size(28.dp)
                                )
                            },
                            trailingIcon = {
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = searchQuery.isNotEmpty(),
                                    enter = fadeIn(),
                                    exit = fadeOut()
                                ) {
                                    IconButton(
                                        onClick = { onSearchQueryChange("") },
                                        modifier = Modifier.testTag("clear_search_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.search_clear),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 68.dp)
                                .padding(vertical = 4.dp)
                                .testTag("search_input_field")
                        )
                    }
                }

                AnimatedVisibility(
                    visible = searchQuery.isNotBlank(),
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.weight(1f)
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            val countText = when (searchResults.size) {
                                1 -> stringResource(R.string.search_results_single)
                                else -> stringResource(R.string.search_results_count, searchResults.size)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = countText,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (searchResults.isNotEmpty()) {
                                    Text(
                                        text = stringResource(R.string.double_tap_edit_hint),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (searchResults.isEmpty()) {
                            item {
                                EmptySearchState()
                            }
                        } else {
                            items(searchResults, key = { it.details.areaId }) { result ->
                                ResultLocationCard(
                                    item = result.details,
                                    occurrencesCount = result.occurrencesCount,
                                    showActions = false,
                                    onDoubleClick = { editingArea = result.details }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    editingArea?.let { area ->
        EditAreaHierarchyDialog(
            area = area,
            onSave = { newAreaName, newStationName, newDirectorateName ->
                onUpdateHierarchy(area, newAreaName, newStationName, newDirectorateName)
            },
            onDelete = if (area.isAreaManual) {
                {
                    editingArea = null
                    pendingDeleteArea = area
                }
            } else null,
            onDismiss = { editingArea = null }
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
private fun EmptySearchState() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 36.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_search_off),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.search_empty_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.search_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
