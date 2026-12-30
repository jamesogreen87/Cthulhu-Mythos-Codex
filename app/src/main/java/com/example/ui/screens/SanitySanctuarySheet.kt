package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MythosCatalog
import com.example.model.GlitchIntensity
import com.example.model.RestorationRitual
import com.example.ui.effects.GlitchableText
import com.example.ui.theme.BasaltElevated
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.EldritchTeal
import com.example.ui.theme.HairlineSlate
import com.example.ui.theme.ObsidianDepth
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.accentColor
import com.example.ui.viewmodel.MythosUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SanitySanctuarySheet(
    uiState: MythosUiState,
    onPerformRitual: (RestorationRitual) -> Unit,
    onSelectGlitchIntensity: (GlitchIntensity) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = uiState.sanityState.accentColor()
    val animatedRatio by animateFloatAsState(
        targetValue = (uiState.sanityScore / 100f).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 240f),
        label = "sanity_arc_ratio",
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianDepth,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("sanity_sanctuary_sheet"),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlitchableText(
                    text = stringResource(R.string.sanity_sheet_title),
                    sanityState = uiState.sanityState,
                    glitchIntensity = uiState.glitchIntensity,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_sanity_sheet_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_close),
                    )
                }
            }

            // Radial Sanity Arc Gauge
            Surface(
                shape = MaterialTheme.shapes.large,
                color = BasaltSurface,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier.size(164.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.size(164.dp)) {
                            val strokeWidth = 13.dp.toPx()
                            val inset = strokeWidth / 2f
                            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                            val topLeft = Offset(inset, inset)
                            drawArc(
                                color = Color.White.copy(alpha = 0.09f),
                                startAngle = 140f,
                                sweepAngle = 260f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = accent,
                                startAngle = 140f,
                                sweepAngle = 260f * animatedRatio,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${uiState.sanityScore}%",
                                style = MaterialTheme.typography.displayMedium,
                                color = accent,
                            )
                            Text(
                                text = uiState.sanityState.label.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    Text(
                        text = uiState.sanityState.clinicalNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "“${uiState.sanityState.whisperedNote}”",
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = accent,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Visual Distortion / Glitch Intensity Setting
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.sanity_glitch_intensity),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GlitchIntensity.entries.forEach { mode ->
                        val selected = uiState.glitchIntensity == mode
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectGlitchIntensity(mode) },
                            label = {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EldritchTeal.copy(alpha = 0.22f),
                                selectedLabelColor = EldritchTeal,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("glitch_mode_${mode.name.lowercase()}"),
                        )
                    }
                }
                Text(
                    text = uiState.glitchIntensity.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Restoration Rituals
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.sanity_rituals_heading),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                MythosCatalog.restorationRituals.forEach { ritual ->
                    RitualActionCard(
                        ritual = ritual,
                        enabled = uiState.sanityScore < 100,
                        onClick = { onPerformRitual(ritual) },
                    )
                }
            }

            // Recent Exposure Log Preview
            if (uiState.exposureLog.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.sanity_exposure_log_heading),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    uiState.exposureLog.take(4).forEach { event ->
                        ExposureEventRow(event = event)
                    }
                }
            }
        }
    }
}

@Composable
private fun RitualActionCard(
    ritual: RestorationRitual,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val icon = when (ritual.id) {
        "elder_sign_ward" -> Icons.Filled.Shield
        "miskatonic_daylight" -> Icons.Filled.WbSunny
        else -> Icons.Filled.AutoFixHigh
    }
    val badgeText = if (ritual.restoreAmount >= 100) "FULL" else "+${ritual.restoreAmount} SAN"

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        color = if (enabled) BasaltElevated else BasaltSurface.copy(alpha = 0.55f),
        border = BorderStroke(
            1.dp,
            if (enabled) EldritchTeal.copy(alpha = 0.35f) else HairlineSlate.copy(alpha = 0.4f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ritual_card_${ritual.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EldritchTeal.copy(alpha = if (enabled) 0.16f else 0.06f),
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (enabled) EldritchTeal else HairlineSlate,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ritual.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (enabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
                Text(
                    text = ritual.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = TarnishedGold.copy(alpha = if (enabled) 0.16f else 0.07f),
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (enabled) TarnishedGold else HairlineSlate,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                )
            }
        }
    }
}
