package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.GlitchIntensity
import com.example.model.SanityExposureEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.mythosDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mythos_codex_prefs",
)

data class PersistedMythosState(
    val sanityScore: Int = 100,
    val discoveredIds: Set<String> = emptySet(),
    val bookmarkedIds: Set<String> = emptySet(),
    val classifiedUnlockedIds: Set<String> = emptySet(),
    val glitchIntensity: GlitchIntensity = GlitchIntensity.FULL,
    val exposureLog: List<SanityExposureEvent> = emptyList(),
)

class SanityPreferencesRepository(private val context: Context) {

    private object Keys {
        val SANITY_SCORE = intPreferencesKey("sanity_score")
        val DISCOVERED_IDS = stringSetPreferencesKey("discovered_ids")
        val BOOKMARKED_IDS = stringSetPreferencesKey("bookmarked_ids")
        val CLASSIFIED_IDS = stringSetPreferencesKey("classified_unlocked_ids")
        val GLITCH_INTENSITY = stringPreferencesKey("glitch_intensity")
        val EXPOSURE_LOG = stringPreferencesKey("exposure_log_serialized")
    }

    val stateFlow: Flow<PersistedMythosState> = context.mythosDataStore.data.map { prefs ->
        val glitchName = prefs[Keys.GLITCH_INTENSITY] ?: GlitchIntensity.FULL.name
        val glitch = GlitchIntensity.entries.firstOrNull { it.name == glitchName }
            ?: GlitchIntensity.FULL
        PersistedMythosState(
            sanityScore = (prefs[Keys.SANITY_SCORE] ?: 100).coerceIn(0, 100),
            discoveredIds = prefs[Keys.DISCOVERED_IDS] ?: emptySet(),
            bookmarkedIds = prefs[Keys.BOOKMARKED_IDS] ?: emptySet(),
            classifiedUnlockedIds = prefs[Keys.CLASSIFIED_IDS] ?: emptySet(),
            glitchIntensity = glitch,
            exposureLog = decodeExposureLog(prefs[Keys.EXPOSURE_LOG].orEmpty()),
        )
    }

    suspend fun recordDiscoveryAndDrain(
        entryId: String,
        newSanity: Int,
        event: SanityExposureEvent?,
    ) {
        context.mythosDataStore.edit { prefs ->
            prefs[Keys.SANITY_SCORE] = newSanity.coerceIn(0, 100)
            val currentDiscovered = prefs[Keys.DISCOVERED_IDS] ?: emptySet()
            prefs[Keys.DISCOVERED_IDS] = currentDiscovered + entryId
            if (event != null) {
                val existing = decodeExposureLog(prefs[Keys.EXPOSURE_LOG].orEmpty())
                val updated = (listOf(event) + existing).take(25)
                prefs[Keys.EXPOSURE_LOG] = encodeExposureLog(updated)
            }
        }
    }

    suspend fun unlockClassifiedAndDrain(
        entryId: String,
        newSanity: Int,
        event: SanityExposureEvent,
    ) {
        context.mythosDataStore.edit { prefs ->
            prefs[Keys.SANITY_SCORE] = newSanity.coerceIn(0, 100)
            val currentUnlocked = prefs[Keys.CLASSIFIED_IDS] ?: emptySet()
            prefs[Keys.CLASSIFIED_IDS] = currentUnlocked + entryId
            val existing = decodeExposureLog(prefs[Keys.EXPOSURE_LOG].orEmpty())
            val updated = (listOf(event) + existing).take(25)
            prefs[Keys.EXPOSURE_LOG] = encodeExposureLog(updated)
        }
    }

    suspend fun updateSanityWithEvent(
        newSanity: Int,
        event: SanityExposureEvent,
    ) {
        context.mythosDataStore.edit { prefs ->
            prefs[Keys.SANITY_SCORE] = newSanity.coerceIn(0, 100)
            val existing = decodeExposureLog(prefs[Keys.EXPOSURE_LOG].orEmpty())
            val updated = (listOf(event) + existing).take(25)
            prefs[Keys.EXPOSURE_LOG] = encodeExposureLog(updated)
        }
    }

    suspend fun toggleBookmark(entryId: String) {
        context.mythosDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_IDS] ?: emptySet()
            prefs[Keys.BOOKMARKED_IDS] = if (entryId in current) {
                current - entryId
            } else {
                current + entryId
            }
        }
    }

    suspend fun setGlitchIntensity(intensity: GlitchIntensity) {
        context.mythosDataStore.edit { prefs ->
            prefs[Keys.GLITCH_INTENSITY] = intensity.name
        }
    }

    private fun encodeExposureLog(events: List<SanityExposureEvent>): String =
        events.joinToString("\n") { e ->
            listOf(
                e.entryId.sanitizeField(),
                e.entryName.sanitizeField(),
                e.delta.toString(),
                e.reason.sanitizeField(),
                e.timestampLabel.sanitizeField(),
            ).joinToString("|")
        }

    private fun decodeExposureLog(raw: String): List<SanityExposureEvent> {
        if (raw.isBlank()) return emptyList()
        return raw.lineSequence().mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 5) return@mapNotNull null
            val delta = parts[2].toIntOrNull() ?: return@mapNotNull null
            SanityExposureEvent(
                entryId = parts[0],
                entryName = parts[1],
                delta = delta,
                reason = parts[3],
                timestampLabel = parts[4],
            )
        }.toList()
    }

    private fun String.sanitizeField(): String = replace("|", "/").replace("\n", " ")
}
