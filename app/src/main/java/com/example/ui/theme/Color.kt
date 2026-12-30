package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.model.SanityState

// Abyssal Obsidian Surfaces
val AbyssalVoid = Color(0xFF060B0D)
val ObsidianDepth = Color(0xFF0C1417)
val BasaltSurface = Color(0xFF131E22)
val BasaltElevated = Color(0xFF1A282D)
val BasaltHighlight = Color(0xFF23353C)
val HairlineSlate = Color(0xFF2A3D44)

// Bioluminescent Verdigris Primary
val EldritchTeal = Color(0xFF5EEAD4)
val VerdigrisDeep = Color(0xFF14423E)
val VerdigrisOnPrimary = Color(0xFF04221F)
val SeafoamGlow = Color(0xFF8FF5E5)

// Miskatonic Tarnished Gold Secondary
val TarnishedGold = Color(0xFFD6B36A)
val AntiqueBrassDark = Color(0xFF3E3016)
val AntiqueBrassOn = Color(0xFF241A06)

// Eldritch Amethyst & Madness Crimson
val CosmicAmethyst = Color(0xFFB39DDB)
val AmethystContainer = Color(0xFF2C1E42)
val MadnessCrimson = Color(0xFFE55365)
val CrimsonContainer = Color(0xFF42151D)
val AmberWarning = Color(0xFFEAB354)

// Parchment & Bone Typography
val ParchmentBone = Color(0xFFEDE6D6)
val MutedSage = Color(0xFFA4B3AE)
val SubtleAsh = Color(0xFF758580)

fun SanityState.accentColor(): Color = when (this) {
    SanityState.LUCID -> EldritchTeal
    SanityState.UNSETTLED -> TarnishedGold
    SanityState.FRACTURED -> AmberWarning
    SanityState.DERANGED -> CosmicAmethyst
    SanityState.ABYSSAL -> MadnessCrimson
}

fun SanityState.containerColor(): Color = when (this) {
    SanityState.LUCID -> VerdigrisDeep
    SanityState.UNSETTLED -> AntiqueBrassDark
    SanityState.FRACTURED -> Color(0xFF3F2B11)
    SanityState.DERANGED -> AmethystContainer
    SanityState.ABYSSAL -> CrimsonContainer
}
