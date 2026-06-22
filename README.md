# LuxeGems

Premium jewelry catalog Android app built with Kotlin, Jetpack Compose, Hilt, Room, and Firebase.

## Requirements

- Android Studio Ladybug (2024.2+) or newer
- JDK 17
- Android SDK 36
- Firebase project with Firestore, Storage, Remote Config, Crashlytics, and App Check

## Setup

### 1. Clone and open

```bash
git clone <repository-url>
cd Luxegems
```

Open the project in Android Studio and sync Gradle.

### 2. Firebase configuration

1. Create a Firebase project at [https://console.firebase.google.com](https://console.firebase.google.com)
2. Register an Android app with package name `com.navin.luxegems`
3. Download `google-services.json`
4. Copy it to `app/google-services.json` (see `app/google-services.json.example` for structure)

```bash
cp app/google-services.json.example app/google-services.json
# Edit app/google-services.json with your real Firebase values
```

### 3. Google Maps (Store Locator)

Replace `YOUR_GOOGLE_MAPS_API_KEY` in `app/src/main/res/values/strings.xml` with a Maps SDK for Android key.

### 4. Deploy Firebase security rules

Install the Firebase CLI, then deploy rules from the project root:

```bash
npm install -g firebase-tools
firebase login
firebase use your-firebase-project-id
firebase deploy --only firestore:rules,storage
```

Rules files:

- `firestore.rules` — read-only catalog; create-only enquiries with field validation
- `storage.rules` — read-only product/category/banner assets

### 5. Enable Firebase App Check

App Check protects open-write enquiry endpoints.

1. Firebase Console → **App Check** → register your Android app
2. **Debug builds:** use the Debug provider; copy the debug token from Logcat and register it in the console
3. **Release builds:** enable **Play Integrity** provider
4. **Enforce** App Check for **Cloud Firestore** and **Cloud Storage**

The app installs App Check in `LuxeGemsApp`:

- Debug → `DebugAppCheckProviderFactory`
- Release → `PlayIntegrityAppCheckProviderFactory`

### 6. Populate Firestore

Create collections matching the app data layer:

- `products`
- `categories`
- `banners`

Enquiries are written by the app to `enquiries` (create-only via security rules).

### 7. Remote Config

Default values live in `app/src/main/res/xml/remote_config_defaults.xml`. Publish matching keys in Firebase Remote Config for store info, map coordinates, and catalog settings.

## Build

```bash
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
```

Release builds enable R8 minification (`proguard-rules.pro`) and disable debug logging via `BuildConfig.ENABLE_LOGGING`.

## Security features

| Layer | Implementation |
|-------|----------------|
| Firestore rules | Read-only catalog; validated enquiry creates only |
| Storage rules | Read-only media paths |
| App Check | Play Integrity (release) / Debug token (debug) |
| Rate limiting | Max 3 enquiries/hour/device (`EnquiryRateLimiter`) |
| Input sanitization | HTML strip, dangerous char removal (`EnquiryValidator`) |
| ProGuard/R8 | Domain models, Firebase, Room, Hilt kept for release |
| Secrets | `google-services.json`, keystores, `luxegems-upload/` gitignored — see [SECURITY.md](SECURITY.md) |

## Publish to GitHub (public repo)

This repo is set up so **private data stays local**:

- `luxegems-upload/` is **not** uploaded (Firebase Admin key, CSV, store data)
- `app/google-services.json` is **not** uploaded — use `app/google-services.json.example`
- Copy `.firebaserc.example` → `.firebaserc` and set your Firebase project ID locally

```bash
git init
git add .
git status   # verify no secrets listed
git commit -m "Initial commit: LuxeGems Android app"
gh repo create LuxeGems --public --source=. --push
```

Read [SECURITY.md](SECURITY.md) before the first push.

## Bulk catalog upload (local only)

The `luxegems-upload/` folder is **gitignored** and kept on your machine only. It contains Firebase Admin credentials and product data. Do not add it to a public repository.

To use it locally: keep the folder outside git, add `serviceAccountKey.json` from Firebase Console, and run upload scripts from that directory only on your computer.

## Project structure

```
app/src/main/java/com/navin/luxegems/
├── data/          # Room, Firestore, repositories
├── domain/        # Models, use cases
├── presentation/  # Compose screens + ViewModels
├── navigation/    # Nav graph
├── di/            # Hilt modules
└── util/          # EnquiryValidator, EnquiryRateLimiter, LuxeLog
```

## Signing release builds

Create a keystore and add `keystore.properties` (gitignored):

```properties
storeFile=../release.keystore
storePassword=your-store-password
keyAlias=your-key-alias
keyPassword=your-key-password
```

Never commit keystore files or passwords.

## License

Proprietary — LuxeGems
