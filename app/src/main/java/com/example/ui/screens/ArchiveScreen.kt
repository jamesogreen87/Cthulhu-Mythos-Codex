package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ArchiveSortOrder
import com.example.model.MythosCategory
import com.example.ui.components.MythosEntryCard
import com.example.ui.components.accentColor
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.EldritchTeal
import com.example.ui.theme.HairlineSlate
import com.example.ui.theme.TarnishedGold
import com.example.ui.viewmodel.MythosUiState

@Composable
fun ArchiveScreen(
    uiState: MythosUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (MythosCategory?) -> Unit,
    onSortOrderSelected: (ArchiveSortOrder) -> Unit,
    onEntryClick: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp),
        ) {
            // Search input
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = stringResource(R.string.archive_search_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = EldritchTeal,
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.testTag("clear_search_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cd_clear_search),
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BasaltSurface,
                    unfocusedContainerColor = BasaltSurface,
                    focusedBorderColor = EldritchTeal,
                    unfocusedBorderColor = HairlineSlate,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("archive_search_input"),
            )

            // Category Filter Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "all_filter") {
                    FilterChip(
                        selected = uiState.selectedCategory == null,
                        onClick = { onCategorySelected(null) },
                        label = {
                            Text(
                                text = "${stringResource(R.string.archive_filter_all)} (${uiState.allEntries.size})",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EldritchTeal.copy(alpha = 0.20f),
                            selectedLabelColor = EldritchTeal,
                        ),
                        modifier = Modifier.testTag("filter_chip_all"),
                    )
                }
                items(MythosCategory.entries, key = { it.name }) { category ->
                    val selected = uiState.selectedCategory == category
                    val accent = category.accentColor()
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onCategorySelected(if (selected) null else category)
                        },
                        label = {
                            Text(
                                text = "${category.arcaneSymbol} ${category.shortLabel}",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.20f),
                            selectedLabelColor = accent,
                        ),
                        modifier = Modifier.testTag("filter_chip_${category.name.lowercase()}"),
                    )
                }
            }

            // Sort row & record count
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${uiState.filteredArchiveEntries.size} dossiers",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ArchiveSortOrder.entries.forEach { order ->
                        val active = uiState.sortOrder == order
                        FilterChip(
                            selected = active,
                            onClick = { onSortOrderSelected(order) },
                            label = {
                                Text(
                                    text = order.label,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TarnishedGold.copy(alpha = 0.20f),
                                selectedLabelColor = TarnishedGold,
                            ),
                            modifier = Modifier.testTag("sort_chip_${order.name.lowercase()}"),
                        )
                    }
                }
            }

            // Results list or empty state
            if (uiState.filteredArchiveEntries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = TarnishedGold.copy(alpha = 0.65f),
                            modifier = Modifier.size(48.dp),
                        )
                        Text(
                            text = stringResource(R.string.archive_empty_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = stringResource(R.string.archive_empty_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("archive_entries_list"),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 32.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(uiState.filteredArchiveEntries, key = { it.id }) { entry ->
                        MythosEntryCard(
                            entry = entry,
                            isDiscovered = entry.id in uiState.discoveredIds,
                            isBookmarked = entry.id in uiState.bookmarkedIds,
                            sanityState = uiState.sanityState,
                            glitchIntensity = uiState.glitchIntensity,
                            onClick = { onEntryClick(entry.id) },
                            onToggleBookmark = { onToggleBookmark(entry.id) },
                        )
                    }
                }
            }
        }
    }
}
