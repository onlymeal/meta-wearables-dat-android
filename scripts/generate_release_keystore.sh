#!/usr/bin/env bash
#
# Copyright (c) Meta Platforms, Inc. and affiliates.
# All rights reserved.
#
# This source code is licensed under the license found in the
# LICENSE file in the root directory of this source tree.
#
# Generates a release signing keystore with keytool, then prints:
#   1. The keystore contents base64-encoded (for storing as a CI secret,
#      e.g. an Android release signing GitHub Actions secret).
#   2. The certificate's SHA-256 fingerprint (needed when registering an
#      app in the Meta Wearables Developer Center).
#
# The generated keystore is NEVER committed to the repository — it is a
# private signing key and must be kept out of version control.
#
# Usage:
#   scripts/generate_release_keystore.sh [output-dir]
#
# Environment variables (all optional, sensible defaults are generated):
#   KEYSTORE_FILE      Output keystore file name (default: release.keystore)
#   KEY_ALIAS           Key alias (default: release)
#   KEYSTORE_PASSWORD   Store + key password (default: randomly generated)
#   VALIDITY_DAYS       Certificate validity in days (default: 10000, ~27 years)
#   DNAME               Certificate distinguished name
#                        (default: "CN=Release,OU=Engineering,O=Meta Platforms, Inc.,L=Menlo Park,ST=California,C=US")

set -euo pipefail

OUT_DIR="${1:-.}"
mkdir -p "$OUT_DIR"

KEYSTORE_FILE="${KEYSTORE_FILE:-release.keystore}"
KEY_ALIAS="${KEY_ALIAS:-release}"
KEYSTORE_PASSWORD="${KEYSTORE_PASSWORD:-$(openssl rand -base64 24 | tr -d '/+=' | cut -c1-24)}"
VALIDITY_DAYS="${VALIDITY_DAYS:-10000}"
DNAME="${DNAME:-CN=Release,OU=Engineering,O=Meta Platforms\, Inc.,L=Menlo Park,ST=California,C=US}"

KEYSTORE_PATH="$OUT_DIR/$KEYSTORE_FILE"

if [[ -f "$KEYSTORE_PATH" ]]; then
  echo "Error: $KEYSTORE_PATH already exists. Remove it or choose a different output dir." >&2
  exit 1
fi

keytool -genkeypair -v \
  -keystore "$KEYSTORE_PATH" \
  -alias "$KEY_ALIAS" \
  -keyalg RSA \
  -keysize 2048 \
  -validity "$VALIDITY_DAYS" \
  -storepass "$KEYSTORE_PASSWORD" \
  -keypass "$KEYSTORE_PASSWORD" \
  -dname "$DNAME"

echo
echo "=== Keystore info ==="
echo "Path:      $KEYSTORE_PATH"
echo "Alias:     $KEY_ALIAS"
echo "Password:  $KEYSTORE_PASSWORD"
echo

echo "=== Base64-encoded keystore (store as a CI secret) ==="
base64 -w0 "$KEYSTORE_PATH"
echo
echo

echo "=== Certificate SHA-256 fingerprint ==="
keytool -list -v -keystore "$KEYSTORE_PATH" -alias "$KEY_ALIAS" -storepass "$KEYSTORE_PASSWORD" \
  | grep "SHA256:"
