package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MythosCatalog
import com.example.model.MythosEntry
import com.example.model.SanityState
import com.example.ui.components.CategoryBadge
import com.example.ui.components.DreadRatingRow
import com.example.ui.components.MythosArtworkImage
import com.example.ui.components.SanityTollBadge
import com.example.ui.components.accentColor
import com.example.ui.effects.GlitchableText
import com.example.ui.effects.SanityMeterPill
import com.example.ui.theme.AbyssalVoid
import com.example.ui.theme.BasaltElevated
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.CosmicAmethyst
import com.example.ui.theme.EldritchTeal
import com.example.ui.theme.HairlineSlate
import com.example.ui.theme.MadnessCrimson
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.accentColor
import com.example.ui.viewmodel.MythosUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EntryDetailScreen(
    entryId: String,
    uiState: MythosUiState,
    onBack: () -> Unit,
    onRelatedEntryClick: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onUnsealClassified: (String) -> Unit,
    onOpenSanitySheet: () -> Unit,
    onRecordOpened: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val entry = remember(entryId) { MythosCatalog.getById(entryId) } ?: return
    val relatedEntries = remember(entry) { MythosCatalog.getRelated(entry) }
    val isBookmarked = entry.id in uiState.bookmarkedIds
    val isDiscovered = entry.id in uiState.discoveredIds
    val isClassifiedUnlocked = entry.id in uiState.classifiedUnlockedIds
    var showArtworkViewer by remember(entryId) { mutableStateOf(false) }

    // Trigger sanity drain & discovery once per screen visit to this entryId
    LaunchedEffect(entryId) {
        onRecordOpened(entryId)
    }

    val useCorruptedFlavor = uiState.sanityState.ordinal >= SanityState.FRACTURED.ordinal
    val sanityAccent = uiState.sanityState.accentColor()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AbyssalVoid),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp)
                .navigationBarsPadding()
                .testTag("entry_detail_scroll"),
            contentPadding = PaddingValues(bottom = 40.dp),
        ) {
            // Full-bleed High-Resolution Artwork Header
            item(key = "artwork_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 12.2f)
                        .clickable { showArtworkViewer = true }
                        .testTag("detail_artwork_hero"),
                ) {
                    MythosArtworkImage(
                        artworkRes = entry.artworkRes,
                        contentDescription = entry.artworkCaption,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.0f to AbyssalVoid.copy(alpha = 0.65f),
                                        0.32f to Color.Transparent,
                                        0.68f to AbyssalVoid.copy(alpha = 0.68f),
                                        1.0f to AbyssalVoid,
                                    ),
                                ),
                            ),
                    )

                    // Top Floating Navigation & Sanity Controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = AbyssalVoid.copy(alpha = 0.68f),
                            border = BorderStroke(1.dp, HairlineSlate),
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("detail_back_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SanityMeterPill(
                                sanityScore = uiState.sanityScore,
                                sanityState = uiState.sanityState,
                                onClick = onOpenSanitySheet,
                            )
                            Surface(
                                shape = CircleShape,
                                color = AbyssalVoid.copy(alpha = 0.68f),
                                border = BorderStroke(1.dp, HairlineSlate),
                            ) {
                                IconButton(
                                    onClick = { onToggleBookmark(entry.id) },
                                    modifier = Modifier.testTag("detail_bookmark_button"),
                                ) {
                                    Icon(
                                        imageVector = if (isBookmarked) {
                                            Icons.Filled.Bookmark
                                        } else {
                                            Icons.Outlined.BookmarkBorder
                                        },
                                        contentDescription = stringResource(R.string.cd_bookmark),
                                        tint = if (isBookmarked) TarnishedGold else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Title & Inspect Artwork Button
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CategoryBadge(category = entry.category)
                                SanityTollBadge(
                                    sanityCost = entry.sanityCost,
                                    isDiscovered = isDiscovered,
                                )
                            }
                            Surface(
                                onClick = { showArtworkViewer = true },
                                shape = RoundedCornerShape(999.dp),
                                color = AbyssalVoid.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, EldritchTeal.copy(alpha = 0.55f)),
                                modifier = Modifier.testTag("inspect_artwork_button"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ZoomIn,
                                        contentDescription = stringResource(R.string.cd_inspect_artwork),
                                        tint = EldritchTeal,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = stringResource(R.string.detail_inspect_art),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EldritchTeal,
                                    )
                                }
                            }
                        }

                        GlitchableText(
                            text = entry.name,
                            sanityState = uiState.sanityState,
                            glitchIntensity = uiState.glitchIntensity,
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Text(
                            text = entry.epithet,
                            style = MaterialTheme.typography.titleSmall,
                            color = TarnishedGold,
                        )
                    }
                }
            }

            // Artwork Caption Strip
            item(key = "artwork_caption") {
                Text(
                    text = entry.artworkCaption,
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }

            // Sanity-Reactive Quote Box
            item(key = "quote_box") {
                val displayedQuote = if (useCorruptedFlavor) entry.corruptedQuote else entry.quote
                val quoteBorder = if (useCorruptedFlavor) {
                    sanityAccent.copy(alpha = 0.65f)
                } else {
                    TarnishedGold.copy(alpha = 0.4f)
                }
                val quoteBg = if (useCorruptedFlavor) {
                    sanityAccent.copy(alpha = 0.10f)
                } else {
                    BasaltSurface
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = quoteBg,
                    border = BorderStroke(1.dp, quoteBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        GlitchableText(
                            text = displayedQuote,
                            sanityState = uiState.sanityState,
                            glitchIntensity = uiState.glitchIntensity,
                            style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                            color = if (useCorruptedFlavor) sanityAccent else MaterialTheme.colorScheme.onSurface,
                        )
                        if (useCorruptedFlavor) {
                            Text(
                                text = "· Perceptual distortion detected (${uiState.sanityState.label}) ·",
                                style = MaterialTheme.typography.labelSmall,
                                color = sanityAccent.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }

            // Physical Description Section
            item(key = "description_section") {
                DossierSection(
                    title = stringResource(R.string.detail_description_heading),
                    sanityState = uiState.sanityState,
                    glitchIntensity = uiState.glitchIntensity,
                ) {
                    Text(
                        text = entry.physicalDescription,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
                    )
                }
            }

            // Detailed Lore Section (with optional whispered marginalia at low sanity)
            item(key = "lore_section") {
                DossierSection(
                    title = stringResource(R.string.detail_lore_heading),
                    sanityState = uiState.sanityState,
                    glitchIntensity = uiState.glitchIntensity,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        entry.detailedLore.forEachIndexed { index, paragraph ->
                            Text(
                                text = paragraph,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f),
                            )
                            if (index == 0 && useCorruptedFlavor) {
                                Text(
                                    text = "— ${uiState.sanityState.whisperedNote}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                    color = sanityAccent.copy(alpha = 0.85f),
                                    modifier = Modifier.padding(start = 12.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Interactive Restricted Miskatonic Addendum (-5 SAN to unseal!)
            item(key = "classified_section") {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (isClassifiedUnlocked) {
                        MadnessCrimson.copy(alpha = 0.10f)
                    } else {
                        BasaltElevated
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isClassifiedUnlocked) MadnessCrimson.copy(alpha = 0.55f) else CosmicAmethyst.copy(alpha = 0.45f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = if (isClassifiedUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (isClassifiedUnlocked) MadnessCrimson else CosmicAmethyst,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.detail_classified_heading),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isClassifiedUnlocked) MadnessCrimson else CosmicAmethyst,
                            )
                        }

                        AnimatedContent(
                            targetState = isClassifiedUnlocked,
                            label = "classified_reveal",
                        ) { unlocked ->
                            if (unlocked) {
                                GlitchableText(
                                    text = entry.classifiedExcerpt,
                                    sanityState = uiState.sanityState,
                                    glitchIntensity = uiState.glitchIntensity,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = stringResource(R.string.detail_classified_locked_warning),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Button(
                                        onClick = { onUnsealClassified(entry.id) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CosmicAmethyst,
                                            contentColor = AbyssalVoid,
                                        ),
                                        modifier = Modifier.testTag("unseal_classified_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LockOpen,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(R.string.detail_classified_locked_cta),
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Archival Facts & Traits
            item(key = "dossier_facts") {
                DossierSection(
                    title = stringResource(R.string.detail_dossier_facts_heading),
                    sanityState = uiState.sanityState,
                    glitchIntensity = uiState.glitchIntensity,
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = BasaltSurface,
                        border = BorderStroke(1.dp, HairlineSlate),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ArchivalFactRow(
                                label = stringResource(R.string.detail_first_appearance),
                                value = entry.firstAppearance,
                            )
                            HorizontalDivider(color = HairlineSlate.copy(alpha = 0.55f))
                            ArchivalFactRow(
                                label = stringResource(R.string.detail_author),
                                value = entry.author,
                            )
                            HorizontalDivider(color = HairlineSlate.copy(alpha = 0.55f))
                            ArchivalFactRow(
                                label = stringResource(R.string.detail_realm),
                                value = entry.realmOrOrigin,
                            )
                            HorizontalDivider(color = HairlineSlate.copy(alpha = 0.55f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.detail_dread_tier),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                DreadRatingRow(dreadRating = entry.dreadRating)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        entry.traits.forEach { trait ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = BasaltElevated,
                                border = BorderStroke(1.dp, TarnishedGold.copy(alpha = 0.35f)),
                            ) {
                                Text(
                                    text = trait,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TarnishedGold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Connected Mythos Web
            if (relatedEntries.isNotEmpty()) {
                item(key = "related_entries") {
                    DossierSection(
                        title = stringResource(R.string.detail_related_heading),
                        sanityState = uiState.sanityState,
                        glitchIntensity = uiState.glitchIntensity,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            relatedEntries.forEach { related ->
                                RelatedMythosLinkRow(
                                    entry = related,
                                    onClick = { onRelatedEntryClick(related.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showArtworkViewer) {
        ArtworkViewerDialog(
            entry = entry,
            onDismiss = { showArtworkViewer = false },
        )
    }
}

@Composable
private fun DossierSection(
    title: String,
    sanityState: SanityState,
    glitchIntensity: com.example.model.GlitchIntensity,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "✦",
                style = MaterialTheme.typography.titleSmall,
                color = TarnishedGold,
            )
            GlitchableText(
                text = title,
                sanityState = sanityState,
                glitchIntensity = glitchIntensity,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        content()
    }
}

@Composable
private fun ArchivalFactRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(120.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun RelatedMythosLinkRow(
    entry: MythosEntry,
    onClick: () -> Unit,
) {
    val accent = entry.category.accentColor()
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = BasaltSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("related_link_${entry.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MythosArtworkImage(
                artworkRes = entry.artworkRes,
                contentDescription = entry.name,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${entry.category.shortLabel} · ${entry.epithet}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "-${entry.sanityCost}",
                style = MaterialTheme.typography.labelMedium,
                color = accent,
            )
        }
    }
}
