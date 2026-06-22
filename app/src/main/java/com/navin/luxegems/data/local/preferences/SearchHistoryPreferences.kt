package com.navin.luxegems.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.searchHistoryDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "search_history_preferences",
)

@Singleton
class SearchHistoryPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val dataStore = context.searchHistoryDataStore
    private val json = Json { ignoreUnknownKeys = true }

    fun observeRecentSearches(): Flow<List<String>> =
        dataStore.data.map { prefs ->
            val raw = prefs[KEY_RECENT_SEARCHES].orEmpty()
            if (raw.isBlank()) {
                emptyList()
            } else {
                runCatching { json.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())
            }
        }

    suspend fun addSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        dataStore.edit { prefs ->
            val current = runCatching {
                json.decodeFromString<List<String>>(prefs[KEY_RECENT_SEARCHES].orEmpty())
            }.getOrDefault(emptyList())
            val updated = listOf(trimmed) + current.filterNot {
                it.equals(trimmed, ignoreCase = true)
            }
            prefs[KEY_RECENT_SEARCHES] = json.encodeToString(updated.take(MAX_ITEMS))
        }
    }

    suspend fun removeSearch(query: String) {
        dataStore.edit { prefs ->
            val current = runCatching {
                json.decodeFromString<List<String>>(prefs[KEY_RECENT_SEARCHES].orEmpty())
            }.getOrDefault(emptyList())
            prefs[KEY_RECENT_SEARCHES] = json.encodeToString(
                current.filterNot { it.equals(query, ignoreCase = true) },
            )
        }
    }

    companion object {
        private val KEY_RECENT_SEARCHES = stringPreferencesKey("recent_searches")
        private const val MAX_ITEMS = 8
    }
}
