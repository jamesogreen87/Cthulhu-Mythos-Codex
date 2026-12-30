package com.example.ui.effects

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GlitchIntensity
import com.example.model.SanityDeltaBannerState
import com.example.model.SanityState
import com.example.ui.theme.CosmicAmethyst
import com.example.ui.theme.EldritchTeal
import com.example.ui.theme.MadnessCrimson
import com.example.ui.theme.accentColor
import com.example.ui.theme.containerColor
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private val ELDRITCH_GLYPHS = charArrayOf('ψ', 'Ω', '∆', 'Ξ', 'Φ', '†', '‡', '§', 'Ϟ', '⌘', '✶', '◈')

/**
 * Full-screen non-blocking atmospheric overlay reacting to the investigator's current SanityState.
 * Renders subtle peripheral vignettes, periodic horizontal reality-tears, and faint eldritch
 * geometry when sanity erodes. Respects GlitchIntensity for comfort/accessibility.
 */
@Composable
fun SanityGlitchOverlay(
    sanityScore: Int,
    sanityState: SanityState,
    glitchIntensity: GlitchIntensity,
    modifier: Modifier = Modifier,
) {
    if (sanityState == SanityState.LUCID || glitchIntensity == GlitchIntensity.REDUCED) {
        return
    }

    val isFull = glitchIntensity == GlitchIntensity.FULL
    val severity = ((80 - sanityScore).coerceAtLeast(0) / 80f).coerceIn(0f, 1f)
    val accentColor = sanityState.accentColor()

    val infiniteTransition = rememberInfiniteTransition(label = "sanity_atmosphere")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (sanityState == SanityState.ABYSSAL) 1600 else 3200,
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "vignette_pulse",
    )
    val driftAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sigil_drift",
    )

    // Periodic micro-glitch burst state for Fractured / Deranged / Abyssal
    var glitchBurstSeed by remember { mutableIntStateOf(0) }
    var glitchBurstActive by remember { mutableStateOf(false) }

    LaunchedEffect(sanityState, glitchIntensity) {
        if (!isFull || sanityState == SanityState.UNSETTLED) {
            glitchBurstActive = false
            return@LaunchedEffect
        }
        val minPause = when (sanityState) {
            SanityState.FRACTURED -> 4200L
            SanityState.DERANGED -> 2400L
            SanityState.ABYSSAL -> 1300L
            else -> 6000L
        }
        val maxPause = minPause + 2600L
        while (true) {
            delay(Random.nextLong(minPause, maxPause))
            glitchBurstSeed = Random.nextInt()
            glitchBurstActive = true
            delay(Random.nextLong(90L, 190L))
            glitchBurstActive = false
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2f, h / 2f)
        val radius = maxOf(w, h) * 0.78f

        // 1. Breathing peripheral abyssal vignette
        val baseEdgeAlpha = (0.14f + severity * 0.34f) * (if (isFull) 1f else 0.65f)
        val pulsingEdgeAlpha = (baseEdgeAlpha + pulse * 0.09f * severity).coerceIn(0f, 0.62f)
        val tintEdge = when (sanityState) {
            SanityState.ABYSSAL -> MadnessCrimson.copy(alpha = pulsingEdgeAlpha * 0.52f)
            SanityState.DERANGED -> CosmicAmethyst.copy(alpha = pulsingEdgeAlpha * 0.42f)
            else -> Color(0xFF04090B).copy(alpha = pulsingEdgeAlpha)
        }

        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.56f to Color.Transparent,
                    0.85f to tintEdge.copy(alpha = tintEdge.alpha * 0.55f),
                    1.0f to tintEdge,
                ),
                center = center,
                radius = radius,
            ),
        )

        // 2. Subtle rotating non-Euclidean sigil watermark at Deranged / Abyssal
        if (sanityState == SanityState.DERANGED || sanityState == SanityState.ABYSSAL) {
            val sigilAlpha = (if (sanityState == SanityState.ABYSSAL) 0.075f else 0.04f) *
                (if (isFull) 1f else 0.6f)
            val sigilRadius = minOf(w, h) * 0.36f
            val points = 5
            val path = Path()
            for (i in 0 until points) {
                val starIndex = (i * 2) % points
                val rad = (driftAngle + starIndex * (360f / points)) * (PI / 180.0)
                val x = center.x + (cos(rad) * sigilRadius).toFloat()
                val y = center.y + (sin(rad) * sigilRadius).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(
                path = path,
                color = accentColor.copy(alpha = sigilAlpha),
                style = Stroke(width = 1.5.dp.toPx()),
            )
            drawCircle(
                color = accentColor.copy(alpha = sigilAlpha * 0.8f),
                radius = sigilRadius,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        // 3. Brief horizontal reality-tear scanlines during glitch bursts
        if (glitchBurstActive && isFull) {
            val rng = Random(glitchBurstSeed)
            val sliceCount = when (sanityState) {
                SanityState.FRACTURED -> 3
                SanityState.DERANGED -> 6
                SanityState.ABYSSAL -> 9
                else -> 0
            }
            repeat(sliceCount) {
                val yPos = rng.nextFloat() * h
                val sliceHeight = (1.5f + rng.nextFloat() * 4.5f).dp.toPx()
                val xOffset = (rng.nextFloat() - 0.5f) * 36.dp.toPx()
                val sliceColor = if (rng.nextBoolean()) {
                    EldritchTeal.copy(alpha = 0.16f + severity * 0.14f)
                } else {
                    MadnessCrimson.copy(alpha = 0.18f + severity * 0.16f)
                }
                drawRect(
                    color = sliceColor,
                    topLeft = Offset(xOffset, yPos),
                    size = Size(w, sliceHeight),
                )
            }
        }
    }
}

/**
 * Renders text that remains razor-sharp when Lucid or in Reduced Motion mode,
 * and progressively exhibits subtle chromatic aberration and momentary glyph flickers
 * as sanity falls below 60%.
 */
@Composable
fun GlitchableText(
    text: String,
    sanityState: SanityState,
    glitchIntensity: GlitchIntensity,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineMedium,
    color: Color = MaterialTheme.colorScheme.onSurface,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    val shouldGlitch = glitchIntensity == GlitchIntensity.FULL &&
        (sanityState == SanityState.FRACTURED ||
            sanityState == SanityState.DERANGED ||
            sanityState == SanityState.ABYSSAL)

    var displayedText by remember(text) { mutableStateOf(text) }
    var jitterX by remember { mutableIntStateOf(0) }
    var chromaticActive by remember { mutableStateOf(false) }

    LaunchedEffect(text, sanityState, glitchIntensity) {
        displayedText = text
        jitterX = 0
        chromaticActive = false
        if (!shouldGlitch) return@LaunchedEffect

        val minWait = when (sanityState) {
            SanityState.FRACTURED -> 4500L
            SanityState.DERANGED -> 2600L
            SanityState.ABYSSAL -> 1400L
            else -> 6000L
        }
        while (true) {
            delay(Random.nextLong(minWait, minWait + 3200L))
            chromaticActive = true
            jitterX = if (Random.nextBoolean()) 3 else -3
            if (sanityState == SanityState.DERANGED || sanityState == SanityState.ABYSSAL) {
                displayedText = corruptRandomGlyphs(
                    original = text,
                    corruptCount = if (sanityState == SanityState.ABYSSAL) 3 else 1,
                )
            }
            delay(Random.nextLong(95L, 180L))
            displayedText = text
            jitterX = 0
            chromaticActive = false
        }
    }

    Box(modifier = modifier) {
        if (chromaticActive || (glitchIntensity != GlitchIntensity.REDUCED && sanityState == SanityState.ABYSSAL)) {
            val ghostOffset = if (chromaticActive) 3 else 1
            Text(
                text = displayedText,
                style = style,
                color = MadnessCrimson.copy(alpha = if (chromaticActive) 0.45f else 0.22f),
                maxLines = maxLines,
                overflow = overflow,
                modifier = Modifier.offset { IntOffset(-ghostOffset, 0) },
            )
            Text(
                text = displayedText,
                style = style,
                color = EldritchTeal.copy(alpha = if (chromaticActive) 0.42f else 0.20f),
                maxLines = maxLines,
                overflow = overflow,
                modifier = Modifier.offset { IntOffset(ghostOffset, 0) },
            )
        }
        Text(
            text = displayedText,
            style = style,
            color = color,
            maxLines = maxLines,
            overflow = overflow,
            modifier = Modifier.offset { IntOffset(jitterX, 0) },
        )
    }
}

private fun corruptRandomGlyphs(original: String, corruptCount: Int): String {
    if (original.length < 4) return original
    val chars = original.toCharArray()
    val letterIndices = chars.indices.filter { chars[it].isLetter() }
    if (letterIndices.isEmpty()) return original
    repeat(corruptCount.coerceAtMost(letterIndices.size)) {
        val idx = letterIndices[Random.nextInt(letterIndices.size)]
        chars[idx] = ELDRITCH_GLYPHS[Random.nextInt(ELDRITCH_GLYPHS.size)]
    }
    return String(chars)
}

/**
 * Interactive top-bar Sanity Meter pill. Always maintains >= 48.dp touch target height.
 */
@Composable
fun SanityMeterPill(
    sanityScore: Int,
    sanityState: SanityState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent by animateColorAsState(
        targetValue = sanityState.accentColor(),
        animationSpec = tween(450),
        label = "sanity_pill_accent",
    )
    val container by animateColorAsState(
        targetValue = sanityState.containerColor().copy(alpha = 0.72f),
        animationSpec = tween(450),
        label = "sanity_pill_container",
    )
    val progress by animateFloatAsState(
        targetValue = (sanityScore / 100f).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 280f),
        label = "sanity_progress",
    )

    val cdLabel = stringResource(R.string.cd_open_sanity_sheet) +
        ": $sanityScore of 100, ${sanityState.label}"

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = container,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("sanity_meter_pill")
            .semantics { contentDescription = cdLabel },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Icon(
                imageVector = when (sanityState) {
                    SanityState.ABYSSAL -> Icons.Filled.Warning
                    SanityState.DERANGED -> Icons.Filled.RemoveRedEye
                    else -> Icons.Filled.Psychology
                },
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = stringResource(R.string.sanity_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent.copy(alpha = 0.9f),
                    )
                    Text(
                        text = "$sanityScore%",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                // Mini Sanity progress bar
                Box(
                    modifier = Modifier
                        .width(56.dp)
                        .height(4.dp),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.14f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f),
                        )
                        drawRoundRect(
                            color = accent,
                            size = Size(size.width * progress, size.height),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Floating sanity feedback banner shown briefly when viewing terrifying dossiers or performing rituals.
 */
@Composable
fun SanityDeltaBanner(
    banner: SanityDeltaBannerState?,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = banner != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(tween(220)),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(tween(260)),
        modifier = modifier,
    ) {
        if (banner != null) {
            val isLoss = banner.delta < 0
            val accent = if (isLoss) MadnessCrimson else EldritchTeal
            val bg = if (isLoss) Color(0xEE2A0E14) else Color(0xEE0B2926)
            val deltaText = if (isLoss) "${banner.delta} SAN" else "+${banner.delta} SAN"

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = bg,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
                tonalElevation = 8.dp,
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("sanity_delta_banner"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Icon(
                        imageVector = if (isLoss) Icons.Filled.RemoveRedEye else Icons.Filled.Shield,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = banner.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = banner.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = accent.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                    ) {
                        Text(
                            text = deltaText,
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }
}
