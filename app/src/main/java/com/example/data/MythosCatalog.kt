package com.example.data

import com.example.model.MythosCategory
import com.example.model.MythosEntry
import com.example.model.RestorationRitual

object MythosCatalog {
    val entries: List<MythosEntry> = (
        mythosDeitiesEntries +
            mythosBeingsEntries +
            mythosCharactersAndLocationsEntries
        )

    private val entriesById: Map<String, MythosEntry> = entries.associateBy { it.id }

    fun getById(id: String): MythosEntry? = entriesById[id]

    fun getByCategory(category: MythosCategory): List<MythosEntry> =
        entries.filter { it.category == category }

    fun getRelated(entry: MythosEntry): List<MythosEntry> =
        entry.relatedIds.mapNotNull { entriesById[it] }

    val featuredIds: List<String> = listOf(
        "cthulhu",
        "azathoth",
        "nyarlathotep",
        "hastur",
        "rlyeh",
        "mountains_of_madness",
    )

    val restorationRituals: List<RestorationRitual> = listOf(
        RestorationRitual(
            id = "elder_sign_ward",
            title = "Trace the Elder Sign",
            subtitle = "Inscribe the ancient five-pointed protective seal to steady your pulse",
            restoreAmount = 20,
            flavorResult = "The green-gold seal flares gently. The whispers recede from the margins.",
        ),
        RestorationRitual(
            id = "miskatonic_daylight",
            title = "Step Into Miskatonic Sunlight",
            subtitle = "Close the heavy leather volumes and walk beneath the elm-lined quad",
            restoreAmount = 35,
            flavorResult = "Crisp New England air clears the salt-mist and geometric vertigo from your mind.",
        ),
        RestorationRitual(
            id = "arkham_sanatorium_rest",
            title = "Complete Psychiatric Rest",
            subtitle = "Seal the restricted archive and restore full scholarly composure (100%)",
            restoreAmount = 100,
            flavorResult = "Full lucidity restored. The cosmos sleeps quietly behind its veil once more.",
        ),
    )
}
