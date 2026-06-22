# Security — LuxeGems (public repository)

This repository is intended to be **public**. Do not commit secrets.

## Never commit

| File / folder | Why |
|---------------|-----|
| `app/google-services.json` | Firebase API keys & project IDs |
| `luxegems-upload/` | Firebase Admin SDK key, product CSV, store data |
| `serviceAccountKey.json` | Full admin access to your Firebase project |
| `local.properties` | Local SDK paths; may contain machine-specific data |
| `*.jks` / `keystore.properties` | Release signing keys |
| `.env` | Environment secrets |

All of the above are listed in `.gitignore`.

## Before pushing to GitHub

```bash
# Confirm secrets are ignored
git check-ignore -v app/google-services.json luxegems-upload/serviceAccountKey.json
git status
```

If `google-services.json` or `serviceAccountKey.json` appear in `git status`, **do not push**.

## If a secret was ever committed

1. **Rotate immediately** in [Firebase Console](https://console.firebase.google.com) → Project Settings → Service accounts → generate new private key; delete the old key.
2. Regenerate the Firebase Android API key if `google-services.json` was exposed.
3. Remove the file from git history (e.g. `git filter-repo`) or make the repository private until rotated.

## App security (already in project)

- Firestore rules: read-only catalog; validated enquiry creates only (`firestore.rules`)
- Storage rules: read-only assets (`storage.rules`)
- App Check recommended for production Firestore
- Enquiry rate limiting and input sanitization in the app
- Release builds use R8/ProGuard

## Reporting issues

If you find a security vulnerability, contact the maintainer privately. Do not open a public issue with exploit details.
