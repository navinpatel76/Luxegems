# LuxeGems

**Where Every Gem Tells a Story**

Premium jewelry catalog Android app — browse rings, necklaces, bridal sets, and more. Built with Kotlin, Jetpack Compose, and Firebase.

<p align="center">
  <img src="docs/screenshots/home.png" alt="LuxeGems Home Screen" width="280" />
</p>

## Screenshots

| Home | Categories | Product Detail |
|:---:|:---:|:---:|
| <img src="docs/screenshots/home.png" width="220" alt="Home screen" /> | <img src="docs/screenshots/categories.png" width="220" alt="Categories screen" /> | <img src="docs/screenshots/product-detail.png" width="220" alt="Product detail screen" /> |

| Wishlist | My Enquiries | Account |
|:---:|:---:|:---:|
| <img src="docs/screenshots/wishlist.png" width="220" alt="Wishlist screen" /> | <img src="docs/screenshots/enquiries.png" width="220" alt="My Enquiries screen" /> | <img src="docs/screenshots/account.png" width="220" alt="Account screen" /> |

## Features

- **Home** — hero banners, quick category shortcuts, popular categories, and best sellers
- **Categories** — grid of jewelry categories with live product counts
- **Product detail** — image gallery, metal variants, pricing, ratings, wishlist, and enquiry
- **Search & filters** — search products; filter by metal, stone, price, and sort options
- **Wishlist** — save favorites, quantity, promo code, and enquire about the full wishlist
- **Enquiries** — submit and track product enquiries with call-back support
- **Account** — wishlist, enquiry history, recently viewed, store locator, contact, and about
- **Offline-first** — Room cache with Firestore sync for catalog data
- **Secure** — Firestore rules, App Check, enquiry rate limiting, and input sanitization

## Tech stack

| Layer | Technology |
|-------|------------|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM, Clean Architecture |
| DI | Hilt |
| Local DB | Room |
| Backend | Firebase Firestore, Remote Config, Crashlytics, App Check |
| Images | Coil |
| Maps | Google Maps SDK (Store Locator) |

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

1. Create a Firebase project at [console.firebase.google.com](https://console.firebase.google.com)
2. Register an Android app with package name `com.navin.luxegems`
3. Download `google-services.json`
4. Place it at `app/google-services.json` (see `app/google-services.json.example`)

```bash
cp app/google-services.json.example app/google-services.json
# Replace placeholder values with your real Firebase config
```

### 3. Google Maps (Store Locator)

Replace `YOUR_GOOGLE_MAPS_API_KEY` in `app/src/main/res/values/strings.xml` with a Maps SDK for Android key.

### 4. Deploy Firebase security rules

```bash
npm install -g firebase-tools
firebase login
cp .firebaserc.example .firebaserc   # set your project ID
firebase deploy --only firestore:rules,storage
```

| File | Purpose |
|------|---------|
| `firestore.rules` | Read-only catalog; create-only enquiries with validation |
| `storage.rules` | Read-only product, category, and banner assets |

### 5. Enable Firebase App Check

1. Firebase Console → **App Check** → register your Android app
2. **Debug builds:** Debug provider — register the debug token from Logcat
3. **Release builds:** Play Integrity provider
4. **Enforce** App Check for Cloud Firestore and Cloud Storage

### 6. Populate Firestore

Create these collections:

- `products`
- `categories`
- `banners`

The app writes enquiries to `enquiries` (create-only via security rules).

### 7. Remote Config

Default values are in `app/src/main/res/xml/remote_config_defaults.xml`. Publish matching keys in Firebase Remote Config for store info, map coordinates, and catalog settings.

## Build

```bash
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
```

Release builds use R8 minification (`proguard-rules.pro`).

## Security

| Layer | Implementation |
|-------|----------------|
| Firestore rules | Read-only catalog; validated enquiry creates only |
| Storage rules | Read-only media paths |
| App Check | Play Integrity (release) / Debug token (debug) |
| Rate limiting | Max 3 enquiries/hour/device |
| Input sanitization | HTML strip, dangerous char removal |
| Secrets | `google-services.json`, keystores, `luxegems-upload/` gitignored |

See [SECURITY.md](SECURITY.md) for what must never be committed.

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

## Bulk catalog upload (local only)

The `luxegems-upload/` folder is **gitignored** and must stay on your machine only. It contains Firebase Admin credentials and product data — never add it to a public repository.

## Signing release builds

Create a keystore and add `keystore.properties` (see `keystore.properties.example`):

```properties
storeFile=../release.keystore
storePassword=your-store-password
keyAlias=your-key-alias
keyPassword=your-key-password
```

Never commit keystore files or passwords.

## License

Proprietary — LuxeGems
