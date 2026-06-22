package com.navin.luxegems.data.remote.firebase

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.navin.luxegems.data.remote.model.AppConfig
import com.navin.luxegems.domain.model.StoreInfo
import com.navin.luxegems.util.LuxeLog
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteConfigSource @Inject constructor(
    private val remoteConfig: FirebaseRemoteConfig,
) {

    suspend fun fetchAndActivate(): Result<Unit> = runCatching {
        remoteConfig.fetchAndActivate().await()
        Unit
    }.onFailure { error ->
        LuxeLog.w(TAG, "Remote Config fetch failed", error)
    }

    fun fetchStoreInfo(): StoreInfo = StoreInfo(
        storeName = remoteConfig.getString(KEY_STORE_NAME).ifBlank { "LuxeGems" },
        tagline = remoteConfig.getString(KEY_STORE_TAGLINE),
        address = remoteConfig.getString(KEY_STORE_ADDRESS),
        phoneNumber = remoteConfig.getString(KEY_STORE_PHONE),
        whatsappNumber = remoteConfig.getString(KEY_STORE_WHATSAPP),
        email = remoteConfig.getString(KEY_STORE_EMAIL),
        storeHours = remoteConfig.getString(KEY_STORE_HOURS),
        mapLat = remoteConfig.getDouble(KEY_STORE_MAP_LAT),
        mapLng = remoteConfig.getDouble(KEY_STORE_MAP_LNG),
        instagramUrl = remoteConfig.getString(KEY_STORE_INSTAGRAM),
        facebookUrl = remoteConfig.getString(KEY_STORE_FACEBOOK),
        youtubeUrl = remoteConfig.getString(KEY_STORE_YOUTUBE),
        certifications = parseCertifications(remoteConfig.getString(KEY_STORE_CERTIFICATIONS)),
        story = remoteConfig.getString(KEY_STORE_STORY).ifBlank {
            DEFAULT_STORE_STORY
        },
    )

    fun fetchAppConfig(): AppConfig = AppConfig(
        maintenanceMode = remoteConfig.getBoolean(KEY_MAINTENANCE_MODE),
        maintenanceMessage = remoteConfig.getString(KEY_MAINTENANCE_MESSAGE),
        minVersionCode = remoteConfig.getLong(KEY_MIN_APP_VERSION).toInt().coerceAtLeast(1),
        minVersionName = remoteConfig.getString(KEY_MIN_APP_VERSION_NAME).ifBlank { "1.0" },
        catalogSyncIntervalHours = remoteConfig.getLong(KEY_CATALOG_SYNC_INTERVAL_HOURS)
            .coerceAtLeast(1L),
        showPrices = remoteConfig.getBoolean(KEY_SHOW_PRICES),
        currencySymbol = remoteConfig.getString(KEY_CURRENCY_SYMBOL).ifBlank { "₹" },
        featuredCategoryId = remoteConfig.getString(KEY_FEATURED_CATEGORY_ID).ifBlank { "rings" },
    )

    private fun parseCertifications(raw: String): List<String> =
        raw.split("|", ",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

    companion object {
        private const val TAG = "RemoteConfigSource"

        private const val KEY_STORE_NAME = "store_name"
        private const val KEY_STORE_TAGLINE = "store_tagline"
        private const val KEY_STORE_PHONE = "store_phone"
        private const val KEY_STORE_WHATSAPP = "store_whatsapp"
        private const val KEY_STORE_EMAIL = "store_email"
        private const val KEY_STORE_ADDRESS = "store_address"
        private const val KEY_STORE_HOURS = "store_hours"
        private const val KEY_STORE_MAP_LAT = "store_map_lat"
        private const val KEY_STORE_MAP_LNG = "store_map_lng"
        private const val KEY_STORE_INSTAGRAM = "store_instagram"
        private const val KEY_STORE_FACEBOOK = "store_facebook"
        private const val KEY_STORE_YOUTUBE = "store_youtube"
        private const val KEY_STORE_CERTIFICATIONS = "store_certifications"
        private const val KEY_STORE_STORY = "store_story"

        private const val DEFAULT_STORE_STORY =
            "Since 1998, LuxeGems has curated exceptional fine jewelry for discerning collectors. " +
                "Our master craftsmen blend traditional techniques with contemporary design, " +
                "creating pieces that become treasured heirlooms."

        private const val KEY_MAINTENANCE_MODE = "maintenance_mode"
        private const val KEY_MAINTENANCE_MESSAGE = "maintenance_message"
        private const val KEY_MIN_APP_VERSION = "min_app_version"
        private const val KEY_MIN_APP_VERSION_NAME = "min_app_version_name"
        private const val KEY_CATALOG_SYNC_INTERVAL_HOURS = "catalog_sync_interval_hours"
        private const val KEY_SHOW_PRICES = "show_prices"
        private const val KEY_CURRENCY_SYMBOL = "currency_symbol"
        private const val KEY_FEATURED_CATEGORY_ID = "featured_category_id"
    }
}
