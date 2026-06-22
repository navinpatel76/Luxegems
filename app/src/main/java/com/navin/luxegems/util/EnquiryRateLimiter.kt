package com.navin.luxegems.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.navin.luxegems.domain.usecase.store.GetStoreInfoUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.enquiryRateLimitDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "enquiry_rate_limit_preferences",
)

@Singleton
class EnquiryRateLimiter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getStoreInfoUseCase: GetStoreInfoUseCase,
) {

    private val dataStore = context.enquiryRateLimitDataStore
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ensureCanSubmit(): Result<Unit> {
        val now = System.currentTimeMillis()
        val recentTimestamps = getRecentTimestamps(now)
        if (recentTimestamps.size >= MAX_ENQUIRIES_PER_HOUR) {
            val phone = runCatching {
                getStoreInfoUseCase().map { it?.phoneNumber.orEmpty() }.first()
            }.getOrDefault("")
            val phoneDisplay = phone.ifBlank { "our store" }
            return Result.failure(
                RateLimitException(
                    "Too many enquiries. Please call us directly: $phoneDisplay",
                ),
            )
        }
        return Result.success(Unit)
    }

    suspend fun recordSubmission() {
        val now = System.currentTimeMillis()
        dataStore.edit { prefs ->
            val current = readTimestamps(prefs[KEY_SUBMISSION_TIMESTAMPS].orEmpty())
            val updated = (current + now)
                .filter { now - it <= ONE_HOUR_MS }
                .takeLast(MAX_ENQUIRIES_PER_HOUR)
            prefs[KEY_SUBMISSION_TIMESTAMPS] = json.encodeToString(updated)
        }
    }

    private suspend fun getRecentTimestamps(now: Long): List<Long> {
        val raw = dataStore.data.map { prefs -> prefs[KEY_SUBMISSION_TIMESTAMPS].orEmpty() }.first()
        return readTimestamps(raw).filter { now - it <= ONE_HOUR_MS }
    }

    private fun readTimestamps(raw: String): List<Long> {
        if (raw.isBlank()) return emptyList()
        return runCatching { json.decodeFromString<List<Long>>(raw) }.getOrDefault(emptyList())
    }

    class RateLimitException(message: String) : Exception(message)

    companion object {
        const val MAX_ENQUIRIES_PER_HOUR = 3
        private const val ONE_HOUR_MS = 60 * 60 * 1000L
        private val KEY_SUBMISSION_TIMESTAMPS = stringPreferencesKey("submission_timestamps")
    }
}
