package com.navin.luxegems

import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.navin.luxegems.util.LuxeLog

internal object FirebaseAppCheckSetup {
    fun install() {
        Firebase.appCheck.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance(),
        )
        Firebase.appCheck.addAppCheckListener { token ->
            LuxeLog.i(
                TAG,
                "App Check ready. If Firestore returns PERMISSION_DENIED, register this " +
                    "debug token in Firebase Console → App Check → Manage debug tokens: " +
                    token.token.take(12) + "…",
            )
        }
        LuxeLog.i(
            TAG,
            "Debug App Check enabled. Also check Logcat for tag FirebaseAppCheck — " +
                "copy the debug secret into Firebase Console → App Check → Manage debug tokens.",
        )
    }

    private const val TAG = "FirebaseAppCheck"
}
