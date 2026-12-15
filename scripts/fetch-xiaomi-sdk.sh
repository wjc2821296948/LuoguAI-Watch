#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
DEST_DIR="$ROOT_DIR/android/app/libs"
DEST_FILE="$DEST_DIR/xms-wearable-lib_1.4_release.aar"
ARCHIVE_URL="https://cdn.cnbj3-fusion.fds.api.mi-img.com/quickapp-vela/interconnect_dev_test_demo.zip"
EXPECTED_SHA256="8e3d74eebda558e2bef45e32f0965c5b77ef939a06cdc55136929f9427a95ca7"
ARCHIVE_MEMBER="interconnect_dev_test_demo/XMS Wearable Demo/xms-wearable-sdk/app/libs/xms-wearable-lib_1.4_release.aar"

if [[ -s "$DEST_FILE" ]]; then
  echo "Xiaomi Wearable SDK already present: $DEST_FILE"
  exit 0
fi

mkdir -p "$DEST_DIR"
TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT

echo "Downloading the official Xiaomi interconnect demo archive..."
curl --fail --location --retry 2 --connect-timeout 15 --max-time 180 \
  "$ARCHIVE_URL" -o "$TMP_DIR/interconnect-demo.zip"

echo "$EXPECTED_SHA256  $TMP_DIR/interconnect-demo.zip" | sha256sum --check
unzip -p "$TMP_DIR/interconnect-demo.zip" "$ARCHIVE_MEMBER" > "$DEST_FILE"

if [[ ! -s "$DEST_FILE" ]]; then
  echo "The expected Xiaomi SDK AAR was not found in the official archive." >&2
  rm -f "$DEST_FILE"
  exit 1
fi

echo "Extracted Xiaomi Wearable SDK to $DEST_FILE"
