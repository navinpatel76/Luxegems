# ─────────────────────────────────────────────────────────────────────────────
# LuxeGems ProGuard / R8 rules
# ─────────────────────────────────────────────────────────────────────────────

# Keep line numbers for readable Crashlytics stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ── Domain models (Firestore mapping) ─────────────────────────────────────────
-keep class com.navin.luxegems.domain.model.** { *; }
-keep class com.navin.luxegems.data.remote.model.** { *; }
-keep class com.navin.luxegems.data.remote.dto.** { *; }
-keepclassmembers class com.navin.luxegems.data.remote.model.** {
    <init>(...);
    <fields>;
}
-keepclassmembers class com.navin.luxegems.data.remote.dto.** {
    <init>(...);
    <fields>;
}

# ── Enums ─────────────────────────────────────────────────────────────────────
-keepclassmembers enum com.navin.luxegems.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ── Kotlin ───────────────────────────────────────────────────────────────────
-dontwarn kotlin.**
-keep class kotlin.Metadata { *; }
-keepclassmembers class **$WhenMappings { *; }

# ── Kotlin Serialization ─────────────────────────────────────────────────────
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class **$$serializer { *; }

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.navin.luxegems.**$$serializer { *; }
-keepclassmembers class com.navin.luxegems.** {
    *** Companion;
}
-keepclasseswithmembers class com.navin.luxegems.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# ── Hilt / Dagger ─────────────────────────────────────────────────────────────
-dontwarn com.google.errorprone.annotations.**
-keep class dagger.hilt.** { *; }
-keep class dagger.** { *; }
-keep class javax.inject.** { *; }
-keepclasseswithmembers class * {
    @dagger.hilt.android.AndroidEntryPoint *;
}
-keepclasseswithmembers class * {
    @dagger.* <methods>;
}
-keepclasseswithmembers class * {
    @javax.inject.* <fields>;
}
-keepclasseswithmembers class * {
    @javax.inject.* <init>(...);
}

-keep @dagger.hilt.android.lifecycle.HiltViewModel class * extends androidx.lifecycle.ViewModel

-keepclassmembers class * {
    @com.google.dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper <init>(...);
}

# ── Room ───────────────────────────────────────────────────────────────────────
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers @androidx.room.Entity class * { *; }
-dontwarn androidx.room.paging.**

-keepclassmembers class * {
    @androidx.room.* <methods>;
}

# ── Firebase ───────────────────────────────────────────────────────────────────
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

-keepclassmembers class com.navin.luxegems.** {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}

-keep class com.google.firebase.appcheck.** { *; }

# ── Coil ─────────────────────────────────────────────────────────────────────
-keep class coil.** { *; }
-keep class coil3.** { *; }
-dontwarn coil3.**

-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**

# ── Lottie ─────────────────────────────────────────────────────────────────────
-keep class com.airbnb.lottie.** { *; }
-dontwarn com.airbnb.lottie.**

# ── Accompanist ────────────────────────────────────────────────────────────────
-keep class com.google.accompanist.** { *; }
-dontwarn com.google.accompanist.**

# ── Coroutines ─────────────────────────────────────────────────────────────────
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# ── Parcelable / Serializable ────────────────────────────────────────────────
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# ── Native methods ─────────────────────────────────────────────────────────────
-keepclasseswithmembernames class * {
    native <methods>;
}

# ── WorkManager + Hilt ───────────────────────────────────────────────────────
-keep class * extends androidx.work.Worker
-keep class * extends androidx.work.ListenableWorker
-keep class * extends androidx.hilt.work.HiltWorker
