#!/usr/bin/env bash
# Deploy Firestore security rules to your Firebase project.
# Requires luxegems-upload/serviceAccountKey.json (Firebase Admin SDK key, local only).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PROJECT_ID="${FIREBASE_PROJECT_ID:-your-firebase-project-id}"
export GOOGLE_APPLICATION_CREDENTIALS="${ROOT}/luxegems-upload/serviceAccountKey.json"
if [[ ! -f "$GOOGLE_APPLICATION_CREDENTIALS" ]]; then
  echo "Missing serviceAccountKey.json — download from Firebase Console → Project Settings → Service accounts"
  exit 1
fi
cd "$ROOT"
if command -v firebase >/dev/null 2>&1; then
  firebase deploy --only firestore:rules --project "$PROJECT_ID"
else
  npx --yes firebase-tools deploy --only firestore:rules --project "$PROJECT_ID"
fi
echo "Done. Rules allow public read on products, categories, and banners."
