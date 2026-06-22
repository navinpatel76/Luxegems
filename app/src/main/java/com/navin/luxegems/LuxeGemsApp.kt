package com.navin.luxegems

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.navin.luxegems.data.sync.CatalogSyncInitializer
import com.navin.luxegems.util.LuxeLog
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class LuxeGemsApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var catalogSyncInitializer: CatalogSyncInitializer

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        initializeFirebase()
    }

    private fun initializeFirebase() {
        FirebaseApp.initializeApp(this)
        setupRemoteConfig()

        if (isPlaceholderFirebaseConfig()) {
            LuxeLog.w(TAG, "Placeholder google-services.json — Crashlytics & App Check disabled")
            disableCrashlytics()
            catalogSyncInitializer.initialize()
            return
        }

        setupCrashlytics()
        if (!BuildConfig.DEBUG) {
            setupAppCheck()
        } else {
            LuxeLog.i(
                TAG,
                "Debug build: App Check skipped. Firestore works when rules allow read. " +
                    "If you enabled App Check enforcement, turn it off or register a debug token.",
            )
        }
        catalogSyncInitializer.initialize()
    }

    /** True when the bundled placeholder Firebase config is still in use. */
    private fun isPlaceholderFirebaseConfig(): Boolean {
        return try {
            val appId = getString(R.string.google_app_id)
            appId.contains("000000000000") || appId.contains("placeholder", ignoreCase = true)
        } catch (_: Exception) {
            BuildConfig.DEBUG
        }
    }

    private fun setupCrashlytics() {
        FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = !BuildConfig.DEBUG
    }

    private fun disableCrashlytics() {
        FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = false
    }

    private fun setupRemoteConfig() {
        val remoteConfig = FirebaseRemoteConfig.getInstance()
        remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)
        remoteConfig.setConfigSettingsAsync(
            FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(if (BuildConfig.DEBUG) 0 else 3600)
                .build(),
        )
        remoteConfig.fetchAndActivate().addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                LuxeLog.w(TAG, "Remote Config fetch failed", task.exception)
            }
        }
    }

    private fun setupAppCheck() {
        FirebaseAppCheckSetup.install()
    }

    companion object {
        private const val TAG = "LuxeGemsApp"
    }
}
