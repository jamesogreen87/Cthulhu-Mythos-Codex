package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MythosCatalog
import com.example.model.MythosCategory
import com.example.model.MythosEntry
import com.example.model.SanityState
import com.example.ui.components.CategoryBadge
import com.example.ui.components.DreadRatingRow
import com.example.ui.components.MythosArtworkImage
import com.example.ui.components.SanityTollBadge
import com.example.ui.components.accentColor
import com.example.ui.components.coverArtworkRes
import com.example.ui.effects.GlitchableText
import com.example.ui.theme.AbyssalVoid
import com.example.ui.theme.BasaltElevated
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.EldritchTeal
import com.example.ui.theme.HairlineSlate
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.accentColor
import com.example.ui.theme.containerColor
import com.example.ui.viewmodel.MythosUiState

@Composable
fun CodexHomeScreen(
    uiState: MythosUiState,
    onEntryClick: (String) -> Unit,
    onCategoryClick: (MythosCategory) -> Unit,
    onRandomEncounter: () -> Unit,
    onOpenSanitySheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val featuredHero = remember(uiState.featuredEntries) {
        uiState.featuredEntries.firstOrNull() ?: MythosCatalog.entries.first()
    }
    val apexEntities = remember(uiState.allEntries) {
        uiState.allEntries.filter { it.dreadRating >= 4 }.sortedByDescending { it.sanityCost }
    }
    val subtitleRes = when (uiState.sanityState) {
        SanityState.LUCID -> R.string.codex_subtitle_lucid
        SanityState.UNSETTLED -> R.string.codex_subtitle_unsettled
        SanityState.FRACTURED -> R.string.codex_subtitle_fractured
        SanityState.DERANGED -> R.string.codex_subtitle_deranged
        SanityState.ABYSSAL -> R.string.codex_subtitle_abyssal
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp)
                .testTag("codex_home_list"),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Atmospheric Archival Header Banner
            item(key = "header_subtitle") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    GlitchableText(
                        text = stringResource(subtitleRes),
                        sanityState = uiState.sanityState,
                        glitchIntensity = uiState.glitchIntensity,
                        style = MaterialTheme.typography.labelMedium,
                        color = uiState.sanityState.accentColor(),
                    )
                }
            }

            // Featured Hero Dossier Card
            item(key = "featured_hero") {
                FeaturedHeroDossierCard(
                    entry = featuredHero,
                    isDiscovered = featuredHero.id in uiState.discoveredIds,
                    sanityState = uiState.sanityState,
                    glitchIntensity = uiState.glitchIntensity,
                    onClick = { onEntryClick(featuredHero.id) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            // Interactive Sanity Status & Mind Composure Card
            item(key = "sanity_status_card") {
                SanityStatusCard(
                    sanityScore = uiState.sanityScore,
                    sanityState = uiState.sanityState,
                    discoveredCount = uiState.discoveredIds.size,
                    totalCount = uiState.allEntries.size,
                    onClick = onOpenSanitySheet,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            // Explore 5 Mythos Domains
            item(key = "domains_section") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeading(
                        title = stringResource(R.string.explore_domains_heading),
                        sanityState = uiState.sanityState,
                        glitchIntensity = uiState.glitchIntensity,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(MythosCategory.entries, key = { it.name }) { category ->
                            val entriesInCategory = MythosCatalog.getByCategory(category)
                            val unveiled = entriesInCategory.count { it.id in uiState.discoveredIds }
                            DomainPortalCard(
                                category = category,
                                totalCount = entriesInCategory.size,
                                unveiledCount = unveiled,
                                onClick = { onCategoryClick(category) },
                            )
                        }
                    }
                }
            }

            // Summon Random Encounter Banner
            item(key = "random_encounter") {
                RandomEncounterCard(
                    onClick = onRandomEncounter,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            // Apex Cosmic Entities Gallery
            item(key = "apex_entities") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeading(
                        title = stringResource(R.string.highest_dread_heading),
                        sanityState = uiState.sanityState,
                        glitchIntensity = uiState.glitchIntensity,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(apexEntities, key = { it.id }) { entry ->
                            ApexEntityGalleryCard(
                                entry = entry,
                                isDiscovered = entry.id in uiState.discoveredIds,
                                sanityState = uiState.sanityState,
                                glitchIntensity = uiState.glitchIntensity,
                                onClick = { onEntryClick(entry.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(
    title: String,
    sanityState: SanityState,
    glitchIntensity: com.example.model.GlitchIntensity,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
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
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun FeaturedHeroDossierCard(
    entry: MythosEntry,
    isDiscovered: Boolean,
    sanityState: SanityState,
    glitchIntensity: com.example.model.GlitchIntensity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = BasaltSurface,
        border = BorderStroke(1.dp, TarnishedGold.copy(alpha = 0.42f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("featured_hero_card"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10.8f),
        ) {
            MythosArtworkImage(
                artworkRes = entry.artworkRes,
                contentDescription = entry.name,
                modifier = Modifier.fillMaxSize(),
            )
            // Dramatic dark gradient scrim for crisp serif contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to AbyssalVoid.copy(alpha = 0.35f),
                                0.42f to AbyssalVoid.copy(alpha = 0.25f),
                                0.72f to AbyssalVoid.copy(alpha = 0.84f),
                                1.0f to AbyssalVoid.copy(alpha = 0.96f),
                            ),
                        ),
                    ),
            )

            // Top badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AbyssalVoid.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, TarnishedGold.copy(alpha = 0.55f)),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = TarnishedGold,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = stringResource(R.string.featured_dossier_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = TarnishedGold,
                        )
                    }
                }
                SanityTollBadge(
                    sanityCost = entry.sanityCost,
                    isDiscovered = isDiscovered,
                )
            }

            // Bottom editorial caption
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CategoryBadge(category = entry.category)
                    DreadRatingRow(dreadRating = entry.dreadRating)
                }
                Spacer(modifier = Modifier.height(2.dp))
                GlitchableText(
                    text = entry.name,
                    sanityState = sanityState,
                    glitchIntensity = glitchIntensity,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = entry.epithet,
                    style = MaterialTheme.typography.bodySmall,
                    color = TarnishedGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (sanityState.ordinal >= SanityState.DERANGED.ordinal) {
                        entry.corruptedQuote
                    } else {
                        entry.quote
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SanityStatusCard(
    sanityScore: Int,
    sanityState: SanityState,
    discoveredCount: Int,
    totalCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = sanityState.accentColor()
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = sanityState.containerColor().copy(alpha = 0.34f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_sanity_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Psychology,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Mind State · ${sanityState.label}",
                        style = MaterialTheme.typography.titleMedium,
                        color = accent,
                    )
                }
                Text(
                    text = "$sanityScore / 100",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            LinearProgressIndicator(
                progress = { (sanityScore / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = accent,
                trackColor = Color.White.copy(alpha = 0.10f),
                strokeCap = StrokeCap.Round,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = sanityState.whisperedNote,
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "$discoveredCount/$totalCount unveiled",
                    style = MaterialTheme.typography.labelSmall,
                    color = TarnishedGold,
                )
            }
        }
    }
}

@Composable
private fun DomainPortalCard(
    category: MythosCategory,
    totalCount: Int,
    unveiledCount: Int,
    onClick: () -> Unit,
) {
    val accent = category.accentColor()
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = BasaltSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .width(178.dp)
            .testTag("domain_card_${category.name.lowercase()}"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(98.dp),
            ) {
                MythosArtworkImage(
                    artworkRes = category.coverArtworkRes(),
                    contentDescription = category.displayName,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    AbyssalVoid.copy(alpha = 0.85f),
                                ),
                            ),
                        ),
                )
                Text(
                    text = category.arcaneSymbol,
                    style = MaterialTheme.typography.headlineSmall,
                    color = accent,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                )
                Text(
                    text = "$unveiledCount / $totalCount unveiled",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = category.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = category.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun RandomEncounterCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = BasaltElevated,
        border = BorderStroke(1.dp, EldritchTeal.copy(alpha = 0.32f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EldritchTeal.copy(alpha = 0.14f),
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Casino,
                            contentDescription = null,
                            tint = EldritchTeal,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.random_encounter_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.random_encounter_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EldritchTeal,
                    contentColor = AbyssalVoid,
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier.testTag("random_encounter_button"),
            ) {
                Text(
                    text = "Draw",
                    style = MaterialTheme.typography.labelLarge,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = stringResource(R.string.cd_random_dossier),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun ApexEntityGalleryCard(
    entry: MythosEntry,
    isDiscovered: Boolean,
    sanityState: SanityState,
    glitchIntensity: com.example.model.GlitchIntensity,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = BasaltSurface,
        border = BorderStroke(1.dp, HairlineSlate),
        modifier = Modifier
            .width(230.dp)
            .testTag("apex_card_${entry.id}"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f),
            ) {
                MythosArtworkImage(
                    artworkRes = entry.artworkRes,
                    contentDescription = entry.name,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    AbyssalVoid.copy(alpha = 0.85f),
                                ),
                            ),
                        ),
                )
                SanityTollBadge(
                    sanityCost = entry.sanityCost,
                    isDiscovered = isDiscovered,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                )
                DreadRatingRow(
                    dreadRating = entry.dreadRating,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                )
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                GlitchableText(
                    text = entry.name,
                    sanityState = sanityState,
                    glitchIntensity = glitchIntensity,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = entry.epithet,
                    style = MaterialTheme.typography.bodySmall,
                    color = TarnishedGold.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = entry.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
