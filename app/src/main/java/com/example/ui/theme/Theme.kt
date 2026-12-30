package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MythosDarkColorScheme = darkColorScheme(
    primary = EldritchTeal,
    onPrimary = VerdigrisOnPrimary,
    primaryContainer = VerdigrisDeep,
    onPrimaryContainer = SeafoamGlow,
    secondary = TarnishedGold,
    onSecondary = AntiqueBrassOn,
    secondaryContainer = AntiqueBrassDark,
    onSecondaryContainer = TarnishedGold,
    tertiary = CosmicAmethyst,
    onTertiary = AbyssalVoid,
    tertiaryContainer = AmethystContainer,
    onTertiaryContainer = CosmicAmethyst,
    error = MadnessCrimson,
    onError = ParchmentBone,
    errorContainer = CrimsonContainer,
    onErrorContainer = Color(0xFFFFB4BC),
    background = AbyssalVoid,
    onBackground = ParchmentBone,
    surface = ObsidianDepth,
    onSurface = ParchmentBone,
    surfaceVariant = BasaltSurface,
    onSurfaceVariant = MutedSage,
    surfaceContainerLowest = AbyssalVoid,
    surfaceContainerLow = ObsidianDepth,
    surfaceContainer = BasaltSurface,
    surfaceContainerHigh = BasaltElevated,
    surfaceContainerHighest = BasaltHighlight,
    outline = HairlineSlate,
    outlineVariant = Color(0xFF1D2C32),
)

private val MythosShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MythosCodexTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = MythosDarkColorScheme,
        typography = MythosTypography,
        shapes = MythosShapes,
        content = content,
    )
}
