package com.navin.luxegems.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.catalogSyncDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "catalog_sync_preferences",
)

@Singleton
class CatalogSyncPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val dataStore = context.catalogSyncDataStore

    suspend fun getLastProductSyncMillis(): Long =
        dataStore.data.map { prefs -> prefs[KEY_LAST_PRODUCT_SYNC] ?: 0L }.first()

    suspend fun getLastCategorySyncMillis(): Long =
        dataStore.data.map { prefs -> prefs[KEY_LAST_CATEGORY_SYNC] ?: 0L }.first()

    suspend fun getLastBannerSyncMillis(): Long =
        dataStore.data.map { prefs -> prefs[KEY_LAST_BANNER_SYNC] ?: 0L }.first()

    suspend fun setLastProductSyncMillis(timestamp: Long) {
        dataStore.edit { prefs -> prefs[KEY_LAST_PRODUCT_SYNC] = timestamp }
    }

    suspend fun setLastCategorySyncMillis(timestamp: Long) {
        dataStore.edit { prefs -> prefs[KEY_LAST_CATEGORY_SYNC] = timestamp }
    }

    suspend fun setLastBannerSyncMillis(timestamp: Long) {
        dataStore.edit { prefs -> prefs[KEY_LAST_BANNER_SYNC] = timestamp }
    }

    fun observeLastProductSyncMillis(): Flow<Long> =
        dataStore.data.map { prefs -> prefs[KEY_LAST_PRODUCT_SYNC] ?: 0L }

    companion object {
        private val KEY_LAST_PRODUCT_SYNC = longPreferencesKey("last_product_sync")
        private val KEY_LAST_CATEGORY_SYNC = longPreferencesKey("last_category_sync")
        private val KEY_LAST_BANNER_SYNC = longPreferencesKey("last_banner_sync")
    }
}
