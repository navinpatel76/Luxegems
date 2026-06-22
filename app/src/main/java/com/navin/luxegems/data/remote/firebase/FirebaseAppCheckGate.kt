package com.navin.luxegems.data.remote.firebase

import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.navin.luxegems.BuildConfig
import com.navin.luxegems.util.LuxeLog
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Ensures Firestore requests run after App Check has a token (release / enforced projects).
 * Debug builds skip App Check installation, so this is a no-op there.
 */
@Singleton
class FirebaseAppCheckGate @Inject constructor() {

    suspend fun awaitTokenIfNeeded() {
        if (BuildConfig.DEBUG) return
        runCatching {
            Firebase.appCheck.getAppCheckToken(false).await()
        }.onFailure { error ->
            LuxeLog.w(
                TAG,
                "App Check token unavailable — Firestore may return PERMISSION_DENIED " +
                    "if App Check enforcement is enabled in Firebase Console.",
                error,
            )
        }
    }

    companion object {
        private const val TAG = "FirebaseAppCheckGate"
    }
}
