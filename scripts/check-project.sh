#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
WATCH_PACKAGE="$(python3 -c 'import json,sys; print(json.load(open(sys.argv[1]))["package"])' "$ROOT_DIR/watch/src/manifest.json")"
ANDROID_PACKAGE="$(awk '/applicationId/ { gsub(/"/, "", $2); print $2; exit }' "$ROOT_DIR/android/app/build.gradle")"

if [[ -z "$WATCH_PACKAGE" || "$WATCH_PACKAGE" != "$ANDROID_PACKAGE" ]]; then
  echo "Package mismatch: watch=$WATCH_PACKAGE android=$ANDROID_PACKAGE" >&2
  exit 1
fi

bash -n "$ROOT_DIR/scripts/fetch-xiaomi-sdk.sh"
python3 -m json.tool "$ROOT_DIR/watch/src/manifest.json" >/dev/null
python3 -m json.tool "$ROOT_DIR/watch/package.json" >/dev/null

if find "$ROOT_DIR" -type f \( -name '*.jks' -o -name '*.keystore' -o -name '*.p12' -o -name 'private.pem' -o -name '.env' \) -not -path '*/.git/*' | grep -q .; then
  echo "Potential signing material or local secret file found in the working tree." >&2
  exit 1
fi

echo "Project checks passed. Android/Vela package: $WATCH_PACKAGE"
