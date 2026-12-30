package com.example.model

import androidx.annotation.DrawableRes

enum class MythosCategory(
    val displayName: String,
    val shortLabel: String,
    val tagline: String,
    val arcaneSymbol: String,
) {
    GREAT_OLD_ONES(
        displayName = "Great Old Ones",
        shortLabel = "Old Ones",
        tagline = "Ancient slumbering titans bound beneath sea and stone",
        arcaneSymbol = "✶",
    ),
    OUTER_GODS(
        displayName = "Outer Gods",
        shortLabel = "Outer Gods",
        tagline = "Cosmic principles beyond space, time, and mortal reason",
        arcaneSymbol = "❖",
    ),
    CREATURES(
        displayName = "Creatures & Beings",
        shortLabel = "Creatures",
        tagline = "Servitor races, alien visitors, and abyssal horrors",
        arcaneSymbol = "◈",
    ),
    CHARACTERS(
        displayName = "Characters & Scholars",
        shortLabel = "Characters",
        tagline = "Dreamers, librarians, and those who read too deeply",
        arcaneSymbol = "✦",
    ),
    LOCATIONS(
        displayName = "Forbidden Locations",
        shortLabel = "Locations",
        tagline = "Sunken cities, haunted ports, and cyclopean wastes",
        arcaneSymbol = "◬",
    ),
}

enum class SanityState(
    val label: String,
    val rangeLabel: String,
    val clinicalNote: String,
    val whisperedNote: String,
) {
    LUCID(
        label = "Lucid",
        rangeLabel = "80–100",
        clinicalNote = "Rational faculties intact. Scholarly detachment holds against arcane exposure.",
        whisperedNote = "The archive sleeps quietly—for now.",
    ),
    UNSETTLED(
        label = "Unsettled",
        rangeLabel = "60–79",
        clinicalNote = "Heightened unease, irregular pulse, and vivid geometric dreams reported.",
        whisperedNote = "You swear a sentence shifted when you blinked.",
    ),
    FRACTURED(
        label = "Fractured",
        rangeLabel = "40–59",
        clinicalNote = "Perceptual drift and peripheral visual interference detected during study.",
        whisperedNote = "Non-Euclidean angles linger behind your eyelids.",
    ),
    DERANGED(
        label = "Deranged",
        rangeLabel = "20–39",
        clinicalNote = "Severe cognitive destabilization. Auditory murmurs and glyph hallucinations active.",
        whisperedNote = "The ink moves on the page. They know your name.",
    ),
    ABYSSAL(
        label = "Abyssal Madness",
        rangeLabel = "0–19",
        clinicalNote = "Critical threshold breached. Immediate restorative warding strongly advised.",
        whisperedNote = "Iä! The threshold dissolves. Nothing mortal remains.",
    );

    companion object {
        fun fromScore(score: Int): SanityState = when {
            score >= 80 -> LUCID
            score >= 60 -> UNSETTLED
            score >= 40 -> FRACTURED
            score >= 20 -> DERANGED
            else -> ABYSSAL
        }
    }
}

enum class GlitchIntensity(val label: String, val description: String) {
    FULL("Full", "Chromatic drift, scanlines, and eldritch glyph whispers"),
    SUBTLE("Subtle", "Soft atmospheric vignette and gentle flavor text shifts"),
    REDUCED("Reduced", "Calm accessibility mode with no flicker or jitter"),
}

enum class ArchiveSortOrder(val label: String) {
    DREAD("Dread"),
    NAME("A–Z"),
    CATEGORY("Domain"),
}

data class MythosEntry(
    val id: String,
    val name: String,
    val epithet: String,
    val category: MythosCategory,
    val dreadRating: Int, // 1..5
    val sanityCost: Int,  // Sanity points lost on first encounter
    val firstAppearance: String,
    val author: String,
    val realmOrOrigin: String,
    @DrawableRes val artworkRes: Int,
    val artworkCaption: String,
    val summary: String,
    val physicalDescription: String,
    val detailedLore: List<String>,
    val quote: String,
    val corruptedQuote: String,
    val classifiedExcerpt: String,
    val traits: List<String>,
    val relatedIds: List<String>,
)

data class SanityExposureEvent(
    val entryId: String,
    val entryName: String,
    val delta: Int,
    val reason: String,
    val timestampLabel: String,
)

data class RestorationRitual(
    val id: String,
    val title: String,
    val subtitle: String,
    val restoreAmount: Int, // 100 means full restore
    val flavorResult: String,
)

data class SanityDeltaBannerState(
    val delta: Int,
    val title: String,
    val subtitle: String,
    val eventId: Long,
)
