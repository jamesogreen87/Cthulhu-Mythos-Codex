package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MythosCatalog
import com.example.model.MythosCategory
import com.example.model.SanityExposureEvent
import com.example.ui.components.MythosEntryCard
import com.example.ui.components.accentColor
import com.example.ui.effects.GlitchableText
import com.example.ui.theme.AbyssalVoid
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.EldritchTeal
import com.example.ui.theme.HairlineSlate
import com.example.ui.theme.MadnessCrimson
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.accentColor
import com.example.ui.viewmodel.MythosUiState

@Composable
fun GrimoireScreen(
    uiState: MythosUiState,
    onEntryClick: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenSanitySheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalEntries = uiState.allEntries.size.coerceAtLeast(1)
    val unveiledCount = uiState.discoveredIds.size
    val masteryRatio = (unveiledCount.toFloat() / totalEntries.toFloat()).coerceIn(0f, 1f)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp)
                .testTag("grimoire_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Mastery & Progress Card
            item(key = "mastery_card") {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = BasaltSurface,
                    border = BorderStroke(1.dp, TarnishedGold.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GlitchableText(
                                text = stringResource(R.string.grimoire_discovery_progress),
                                sanityState = uiState.sanityState,
                                glitchIntensity = uiState.glitchIntensity,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "$unveiledCount / $totalEntries",
                                style = MaterialTheme.typography.titleMedium,
                                color = TarnishedGold,
                            )
                        }

                        LinearProgressIndicator(
                            progress = { masteryRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            color = TarnishedGold,
                            trackColor = Color.White.copy(alpha = 0.1f),
                            strokeCap = StrokeCap.Round,
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MythosCategory.entries.forEach { category ->
                                val catEntries = MythosCatalog.getByCategory(category)
                                val catUnveiled = catEntries.count { it.id in uiState.discoveredIds }
                                val catRatio = if (catEntries.isEmpty()) 0f else catUnveiled.toFloat() / catEntries.size
                                val accent = category.accentColor()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        text = "${category.arcaneSymbol} ${category.shortLabel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(96.dp),
                                    )
                                    LinearProgressIndicator(
                                        progress = { catRatio },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(99.dp)),
                                        color = accent,
                                        trackColor = Color.White.copy(alpha = 0.08f),
                                        strokeCap = StrokeCap.Round,
                                    )
                                    Text(
                                        text = "$catUnveiled/${catEntries.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent,
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = onOpenSanitySheet,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = uiState.sanityState.accentColor(),
                                contentColor = AbyssalVoid,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("grimoire_sanity_ward_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Psychology,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${stringResource(R.string.grimoire_restore_mind_cta)} (${uiState.sanityScore}% SAN)",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            // Bookmarked Dossiers Section
            item(key = "bookmarks_header") {
                GlitchableText(
                    text = stringResource(R.string.grimoire_bookmarks_heading),
                    sanityState = uiState.sanityState,
                    glitchIntensity = uiState.glitchIntensity,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            if (uiState.bookmarkedEntries.isEmpty()) {
                item(key = "bookmarks_empty") {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = BasaltSurface,
                        border = BorderStroke(1.dp, HairlineSlate),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.BookmarkBorder,
                                contentDescription = null,
                                tint = TarnishedGold.copy(alpha = 0.7f),
                                modifier = Modifier.size(36.dp),
                            )
                            Text(
                                text = stringResource(R.string.grimoire_bookmarks_empty_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = stringResource(R.string.grimoire_bookmarks_empty_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(uiState.bookmarkedEntries, key = { "bm_${it.id}" }) { entry ->
                    MythosEntryCard(
                        entry = entry,
                        isDiscovered = entry.id in uiState.discoveredIds,
                        isBookmarked = true,
                        sanityState = uiState.sanityState,
                        glitchIntensity = uiState.glitchIntensity,
                        onClick = { onEntryClick(entry.id) },
                        onToggleBookmark = { onToggleBookmark(entry.id) },
                    )
                }
            }

            // Recent Exposure Log
            item(key = "exposure_header") {
                GlitchableText(
                    text = stringResource(R.string.sanity_exposure_log_heading),
                    sanityState = uiState.sanityState,
                    glitchIntensity = uiState.glitchIntensity,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            if (uiState.exposureLog.isEmpty()) {
                item(key = "exposure_empty") {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = BasaltSurface,
                        border = BorderStroke(1.dp, HairlineSlate),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(R.string.sanity_no_exposures),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp),
                        )
                    }
                }
            } else {
                items(uiState.exposureLog.take(10)) { event ->
                    ExposureEventRow(event = event)
                }
            }
        }
    }
}

@Composable
fun ExposureEventRow(
    event: SanityExposureEvent,
    modifier: Modifier = Modifier,
) {
    val isLoss = event.delta < 0
    val deltaColor = when {
        event.delta < 0 -> MadnessCrimson
        event.delta > 0 -> EldritchTeal
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val deltaLabel = when {
        event.delta < 0 -> "${event.delta} SAN"
        event.delta > 0 -> "+${event.delta} SAN"
        else -> "0 SAN"
    }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = BasaltSurface,
        border = BorderStroke(1.dp, HairlineSlate.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = event.entryName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${event.timestampLabel} · ${event.reason}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = deltaLabel,
                style = MaterialTheme.typography.labelLarge,
                color = deltaColor,
            )
        }
    }
}
