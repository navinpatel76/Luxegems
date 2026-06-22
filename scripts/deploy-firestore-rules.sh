#!/usr/bin/env bash
# Deploy Firestore security rules to luxegems-85e90.
# Requires luxegems-upload/serviceAccountKey.json (Firebase Admin SDK key).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
export GOOGLE_APPLICATION_CREDENTIALS="${ROOT}/luxegems-upload/serviceAccountKey.json"
if [[ ! -f "$GOOGLE_APPLICATION_CREDENTIALS" ]]; then
  echo "Missing serviceAccountKey.json — download from Firebase Console → Project Settings → Service accounts"
  exit 1
fi
cd "$ROOT"
if command -v firebase >/dev/null 2>&1; then
  firebase deploy --only firestore:rules --project luxegems-85e90
else
  npx --yes firebase-tools deploy --only firestore:rules --project luxegems-85e90
fi
echo "Done. Rules allow public read on products, categories, and banners."
