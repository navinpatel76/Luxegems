plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

android {
    namespace = "com.navin.luxegems"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.navin.luxegems"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            buildConfigField("boolean", "ENABLE_LOGGING", "true")
            configure<com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension> {
                mappingFileUploadEnabled = false
            }
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            buildConfigField("boolean", "ENABLE_LOGGING", "false")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

// Room schema export for migrations
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

// Pin androidx.core + androidx.activity + Kotlin stdlib to avoid binary mismatches
configurations.configureEach {
    resolutionStrategy.eachDependency {
        when {
            requested.group == "org.jetbrains.kotlin" -> {
                useVersion(libs.versions.kotlin.get())
                because("Align Kotlin runtime with compiler ${libs.versions.kotlin.get()}")
            }
            requested.group == "androidx.core" && requested.name in setOf("core", "core-ktx") -> {
                useVersion(libs.versions.coreKtx.get())
                because("Pin core to AGP 8.13.2 / compileSdk 36 compatible version")
            }
            requested.group == "androidx.activity" -> {
                useVersion("1.9.3")
                because("Align activity with Compose BOM 2024.12.01")
            }
            requested.group == "io.coil-kt.coil3" -> {
                useVersion(libs.versions.coil.get())
                because("Pin Coil to Compose BOM 2024.12.01 compatible version")
            }
        }
    }
}

dependencies {
    // ── Kotlin BOM (must be first — prevents transitive kotlin-stdlib 2.4.x) ──
    implementation(platform(libs.kotlin.bom))

    // ── Core ──────────────────────────────────────────────────────────────
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.splashscreen)

    // ── Compose (enforcedPlatform keeps Activity + Compose versions in sync) ──
    implementation(enforcedPlatform(libs.androidx.compose.bom))
    androidTestImplementation(enforcedPlatform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.navigation.compose)

    // ── Lifecycle & Coroutines ────────────────────────────────────────────
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    // ── Hilt ──────────────────────────────────────────────────────────────
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.hilt.work)
    ksp(libs.androidx.hilt.compiler)

    // ── Room ──────────────────────────────────────────────────────────────
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // ── DataStore & WorkManager ───────────────────────────────────────────
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.work.runtime.ktx)

    // ── Kotlin Serialization ──────────────────────────────────────────────
    implementation(libs.kotlinx.serialization.json)

    // ── Firebase (BoM-managed versions; no Ads/AdMob) ─────────────────────
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.storage)
    implementation(libs.firebase.config)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.appcheck)
    implementation(libs.firebase.appcheck.playintegrity)
    debugImplementation(libs.firebase.appcheck.debug)

    // ── Coil 3 ────────────────────────────────────────────────────────────
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // ── Accompanist ───────────────────────────────────────────────────────
    implementation(libs.accompanist.pager)
    implementation(libs.accompanist.pager.indicators)
    implementation(libs.accompanist.swiperefresh)
    implementation(libs.accompanist.permissions)
    implementation(libs.accompanist.systemuicontroller)

    // ── Lottie ────────────────────────────────────────────────────────────
    implementation(libs.lottie.compose)

    // ── Google Maps ───────────────────────────────────────────────────────
    implementation(libs.maps.compose)
    implementation(libs.play.services.maps)

    // ── Debug / Test ──────────────────────────────────────────────────────
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.compiler)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
