package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.GlitchIntensity
import com.example.model.MythosCategory
import com.example.model.MythosEntry
import com.example.model.SanityState
import com.example.ui.effects.GlitchableText
import com.example.ui.theme.AbyssalVoid
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BasaltElevated
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.CosmicAmethyst
import com.example.ui.theme.EldritchTeal
import com.example.ui.theme.HairlineSlate
import com.example.ui.theme.MadnessCrimson
import com.example.ui.theme.TarnishedGold

@Composable
fun MythosArtworkImage(
    @DrawableRes artworkRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(artworkRes)
    } else {
        null
    }

    AsyncImage(
        model = artworkRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun MythosCategory.accentColor(): Color = when (this) {
    MythosCategory.GREAT_OLD_ONES -> EldritchTeal
    MythosCategory.OUTER_GODS -> CosmicAmethyst
    MythosCategory.CREATURES -> AmberWarning
    MythosCategory.CHARACTERS -> TarnishedGold
    MythosCategory.LOCATIONS -> Color(0xFF7DD3FC)
}

@DrawableRes
fun MythosCategory.coverArtworkRes(): Int = when (this) {
    MythosCategory.GREAT_OLD_ONES -> R.drawable.img_cthulhu_rlyeh_1798658370014
    MythosCategory.OUTER_GODS -> R.drawable.img_outer_gods_cosmos_1798658368461
    MythosCategory.CREATURES -> R.drawable.img_eldritch_creatures_1798658372093
    MythosCategory.CHARACTERS -> R.drawable.img_arkham_scholars_1798658372542
    MythosCategory.LOCATIONS -> R.drawable.img_forbidden_locations_1798658371684
}

@Composable
fun CategoryBadge(
    category: MythosCategory,
    modifier: Modifier = Modifier,
) {
    val accent = category.accentColor()
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Text(
                text = category.arcaneSymbol,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
            )
            Text(
                text = category.shortLabel.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun DreadRatingRow(
    dreadRating: Int,
    modifier: Modifier = Modifier,
) {
    val activeColor = when {
        dreadRating >= 5 -> MadnessCrimson
        dreadRating == 4 -> CosmicAmethyst
        dreadRating == 3 -> AmberWarning
        else -> TarnishedGold
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier,
    ) {
        for (i in 1..5) {
            Text(
                text = if (i <= dreadRating) "◆" else "◇",
                style = MaterialTheme.typography.labelSmall,
                color = if (i <= dreadRating) activeColor else HairlineSlate,
            )
        }
    }
}

@Composable
fun SanityTollBadge(
    sanityCost: Int,
    isDiscovered: Boolean,
    modifier: Modifier = Modifier,
) {
    val badgeColor = when {
        sanityCost >= 14 -> MadnessCrimson
        sanityCost >= 10 -> CosmicAmethyst
        sanityCost >= 6 -> AmberWarning
        else -> EldritchTeal
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = badgeColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.38f)),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Icon(
                imageVector = if (isDiscovered) Icons.Filled.RemoveRedEye else Icons.Outlined.VisibilityOff,
                contentDescription = null,
                tint = badgeColor,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = stringResource(R.string.sanity_cost_format, sanityCost),
                style = MaterialTheme.typography.labelSmall,
                color = badgeColor,
            )
        }
    }
}

@Composable
fun MythosEntryCard(
    entry: MythosEntry,
    isDiscovered: Boolean,
    isBookmarked: Boolean,
    sanityState: SanityState,
    glitchIntensity: GlitchIntensity,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = BasaltSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDiscovered) {
                entry.category.accentColor().copy(alpha = 0.30f)
            } else {
                HairlineSlate.copy(alpha = 0.7f)
            },
        ),
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("entry_card_${entry.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // High-res thumbnail with subtle gradient edge
            Box(
                modifier = Modifier
                    .width(98.dp)
                    .aspectRatio(4f / 4.4f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BasaltElevated),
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
                                    AbyssalVoid.copy(alpha = 0.65f),
                                ),
                            ),
                        ),
                )
                DreadRatingRow(
                    dreadRating = entry.dreadRating,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CategoryBadge(category = entry.category)
                    SanityTollBadge(
                        sanityCost = entry.sanityCost,
                        isDiscovered = isDiscovered,
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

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

            // Accessible 48dp IconButton for bookmark toggle
            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.testTag("bookmark_button_${entry.id}"),
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = stringResource(R.string.cd_bookmark),
                    tint = if (isBookmarked) TarnishedGold else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
