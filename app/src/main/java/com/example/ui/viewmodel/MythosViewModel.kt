package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MythosCatalog
import com.example.data.SanityPreferencesRepository
import com.example.model.ArchiveSortOrder
import com.example.model.GlitchIntensity
import com.example.model.MythosCategory
import com.example.model.MythosEntry
import com.example.model.RestorationRitual
import com.example.model.SanityDeltaBannerState
import com.example.model.SanityExposureEvent
import com.example.model.SanityState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MythosUiState(
    val allEntries: List<MythosEntry> = MythosCatalog.entries,
    val filteredArchiveEntries: List<MythosEntry> = MythosCatalog.entries,
    val featuredEntries: List<MythosEntry> = MythosCatalog.featuredIds.mapNotNull { MythosCatalog.getById(it) },
    val bookmarkedEntries: List<MythosEntry> = emptyList(),
    val sanityScore: Int = 100,
    val sanityState: SanityState = SanityState.LUCID,
    val glitchIntensity: GlitchIntensity = GlitchIntensity.FULL,
    val discoveredIds: Set<String> = emptySet(),
    val bookmarkedIds: Set<String> = emptySet(),
    val classifiedUnlockedIds: Set<String> = emptySet(),
    val exposureLog: List<SanityExposureEvent> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: MythosCategory? = null,
    val sortOrder: ArchiveSortOrder = ArchiveSortOrder.DREAD,
    val sanityBanner: SanityDeltaBannerState? = null,
    val isSanitySheetOpen: Boolean = false,
)

class MythosViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SanityPreferencesRepository(application.applicationContext)

    private val searchQueryFlow = MutableStateFlow("")
    private val selectedCategoryFlow = MutableStateFlow<MythosCategory?>(null)
    private val sortOrderFlow = MutableStateFlow(ArchiveSortOrder.DREAD)
    private val sanityBannerFlow = MutableStateFlow<SanityDeltaBannerState?>(null)
    private val isSanitySheetOpenFlow = MutableStateFlow(false)

    private var bannerDismissJob: Job? = null

    private val filterFlow = combine(
        searchQueryFlow,
        selectedCategoryFlow,
        sortOrderFlow,
    ) { query, category, sort ->
        Triple(query, category, sort)
    }

    val uiState: StateFlow<MythosUiState> = combine(
        repository.stateFlow,
        filterFlow,
        sanityBannerFlow,
        isSanitySheetOpenFlow,
    ) { persisted, (query, category, sort), banner, sheetOpen ->
        val filtered = filterAndSortEntries(
            entries = MythosCatalog.entries,
            query = query,
            category = category,
            sortOrder = sort,
        )
        val bookmarked = MythosCatalog.entries.filter { it.id in persisted.bookmarkedIds }

        MythosUiState(
            allEntries = MythosCatalog.entries,
            filteredArchiveEntries = filtered,
            featuredEntries = MythosCatalog.featuredIds.mapNotNull { MythosCatalog.getById(it) },
            bookmarkedEntries = bookmarked,
            sanityScore = persisted.sanityScore,
            sanityState = SanityState.fromScore(persisted.sanityScore),
            glitchIntensity = persisted.glitchIntensity,
            discoveredIds = persisted.discoveredIds,
            bookmarkedIds = persisted.bookmarkedIds,
            classifiedUnlockedIds = persisted.classifiedUnlockedIds,
            exposureLog = persisted.exposureLog,
            searchQuery = query,
            selectedCategory = category,
            sortOrder = sort,
            sanityBanner = banner,
            isSanitySheetOpen = sheetOpen,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MythosUiState(),
    )

    fun onSearchQueryChange(query: String) {
        searchQueryFlow.value = query
    }

    fun onCategorySelected(category: MythosCategory?) {
        selectedCategoryFlow.value = category
    }

    fun onSortOrderSelected(order: ArchiveSortOrder) {
        sortOrderFlow.value = order
    }

    fun openSanitySheet() {
        isSanitySheetOpenFlow.value = true
    }

    fun closeSanitySheet() {
        isSanitySheetOpenFlow.value = false
    }

    fun onEntryOpened(entryId: String) {
        val entry = MythosCatalog.getById(entryId) ?: return
        val current = uiState.value
        val alreadyDiscovered = entryId in current.discoveredIds

        // First viewing incurs full sanity cost; re-reading dread >= 4 entries still inflicts -2 creeping toll.
        val drain = when {
            !alreadyDiscovered -> entry.sanityCost
            entry.dreadRating >= 4 && current.sanityScore > 0 -> 2
            else -> 0
        }

        val newSanity = (current.sanityScore - drain).coerceIn(0, 100)
        val newState = SanityState.fromScore(newSanity)

        val event = if (drain > 0) {
            SanityExposureEvent(
                entryId = entry.id,
                entryName = entry.name,
                delta = -drain,
                reason = if (!alreadyDiscovered) "First encounter with forbidden dossier" else "Lingering cosmic dread on re-study",
                timestampLabel = currentTimeLabel(),
            )
        } else {
            null
        }

        viewModelScope.launch {
            repository.recordDiscoveryAndDrain(
                entryId = entry.id,
                newSanity = newSanity,
                event = event,
            )
        }

        if (drain > 0) {
            val subtitle = when {
                newSanity == 0 -> "Abyssal threshold reached. Perform a restoration ritual."
                newState != current.sanityState -> "Mind shifted to ${newState.label} · ${newState.whisperedNote}"
                !alreadyDiscovered -> "Dossier unveiled · ${entry.category.shortLabel} Dread ${entry.dreadRating}/5"
                else -> "The forbidden ink still lingers in your thoughts."
            }
            showBanner(
                delta = -drain,
                title = entry.name,
                subtitle = subtitle,
            )
        }
    }

    fun onUnsealClassifiedExcerpt(entryId: String) {
        val entry = MythosCatalog.getById(entryId) ?: return
        val current = uiState.value
        if (entryId in current.classifiedUnlockedIds) return

        val drain = 5
        val newSanity = (current.sanityScore - drain).coerceIn(0, 100)
        val event = SanityExposureEvent(
            entryId = entry.id,
            entryName = "${entry.name} (Sealed)",
            delta = -drain,
            reason = "Unsealed restricted Miskatonic addendum",
            timestampLabel = currentTimeLabel(),
        )

        viewModelScope.launch {
            repository.unlockClassifiedAndDrain(
                entryId = entry.id,
                newSanity = newSanity,
                event = event,
            )
        }

        showBanner(
            delta = -drain,
            title = "Restricted Addendum Unsealed",
            subtitle = "Some testimony was locked away for a reason.",
        )
    }

    fun onToggleBookmark(entryId: String) {
        viewModelScope.launch {
            repository.toggleBookmark(entryId)
        }
    }

    fun onPerformRitual(ritual: RestorationRitual) {
        val current = uiState.value
        val target = if (ritual.restoreAmount >= 100) {
            100
        } else {
            (current.sanityScore + ritual.restoreAmount).coerceAtMost(100)
        }
        val actualGain = (target - current.sanityScore).coerceAtLeast(0)
        val event = SanityExposureEvent(
            entryId = ritual.id,
            entryName = ritual.title,
            delta = actualGain,
            reason = "Sanity restoration ritual performed",
            timestampLabel = currentTimeLabel(),
        )

        viewModelScope.launch {
            repository.updateSanityWithEvent(
                newSanity = target,
                event = event,
            )
        }

        showBanner(
            delta = if (actualGain > 0) actualGain else 0,
            title = ritual.title,
            subtitle = if (actualGain > 0) ritual.flavorResult else "Your mind is already completely lucid.",
        )
    }

    fun onSetGlitchIntensity(intensity: GlitchIntensity) {
        viewModelScope.launch {
            repository.setGlitchIntensity(intensity)
        }
    }

    fun pickRandomEncounterId(): String {
        val current = uiState.value
        val undiscovered = current.allEntries.filter { it.id !in current.discoveredIds }
        val pool = undiscovered.ifEmpty { current.allEntries }
        return pool.random().id
    }

    private fun showBanner(delta: Int, title: String, subtitle: String) {
        bannerDismissJob?.cancel()
        sanityBannerFlow.value = SanityDeltaBannerState(
            delta = delta,
            title = title,
            subtitle = subtitle,
            eventId = System.currentTimeMillis(),
        )
        bannerDismissJob = viewModelScope.launch {
            delay(3_400L)
            sanityBannerFlow.value = null
        }
    }

    private fun filterAndSortEntries(
        entries: List<MythosEntry>,
        query: String,
        category: MythosCategory?,
        sortOrder: ArchiveSortOrder,
    ): List<MythosEntry> {
        val trimmed = query.trim().lowercase(Locale.US)
        val filtered = entries.filter { entry ->
            val matchesCat = category == null || entry.category == category
            val matchesQuery = trimmed.isEmpty() ||
                entry.name.lowercase(Locale.US).contains(trimmed) ||
                entry.epithet.lowercase(Locale.US).contains(trimmed) ||
                entry.summary.lowercase(Locale.US).contains(trimmed) ||
                entry.firstAppearance.lowercase(Locale.US).contains(trimmed) ||
                entry.realmOrOrigin.lowercase(Locale.US).contains(trimmed) ||
                entry.traits.any { it.lowercase(Locale.US).contains(trimmed) }
            matchesCat && matchesQuery
        }

        return when (sortOrder) {
            ArchiveSortOrder.DREAD -> filtered.sortedWith(
                compareByDescending<MythosEntry> { it.dreadRating }
                    .thenByDescending { it.sanityCost }
                    .thenBy { it.name },
            )
            ArchiveSortOrder.NAME -> filtered.sortedBy { it.name }
            ArchiveSortOrder.CATEGORY -> filtered.sortedWith(
                compareBy<MythosEntry> { it.category.ordinal }
                    .thenByDescending { it.dreadRating }
                    .thenBy { it.name },
            )
        }
    }

    private fun currentTimeLabel(): String {
        val formatter = SimpleDateFormat("HH:mm", Locale.US)
        return formatter.format(Date())
    }
}
