#!/usr/bin/env bash
# Release signer check: fails unless every signer of APK is the release certificate, whose SHA-256 digest
# .github/release-signing-certificate.sha256 holds (DIGEST_FILE replaces it when given). Android installs an update
# only when its signers match the installed copy's, so an APK signed with a replaced RELEASE_KEYSTORE_BASE64 secret
# installs over no earlier release (docs/runbooks/release-key.md, #524).
#
# Runs $APKSIGNER when set, else the apksigner of the newest build-tools under $ANDROID_HOME (a GitHub-hosted runner's
# SDK).
#
# Usage: release-signer-check.sh APK [DIGEST_FILE]
#
# Exit status: 0 when every signer is the release certificate, 1 when one is not or apksigner does not verify the APK,
# 2 for bad arguments, no apksigner, or a digest file that does not hold one lowercase SHA-256 digest.
set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

if [ "$#" -lt 1 ] || [ "$#" -gt 2 ]; then
  echo "usage: release-signer-check.sh APK [DIGEST_FILE]" >&2
  exit 2
fi
apk="$1"
digest_file="${2:-$ROOT/.github/release-signing-certificate.sha256}"

if ! expected="$(cat "$digest_file" 2>/dev/null)" || ! [[ "$expected" =~ ^[0-9a-f]{64}$ ]]; then
  echo "::error::$digest_file must hold one lowercase SHA-256 certificate digest (64 hex digits)"
  exit 2
fi

apksigner="${APKSIGNER:-}"
if [ -z "$apksigner" ]; then
  apksigner="$(printf '%s\n' "${ANDROID_HOME:-}"/build-tools/*/apksigner | sort -V | tail -n 1)"
fi
if ! [ -x "$apksigner" ]; then
  echo "::error::No apksigner: set APKSIGNER, or ANDROID_HOME to an SDK with build-tools"
  exit 2
fi

# apksigner prints why an APK does not verify on stderr.
if ! printed="$("$apksigner" verify --print-certs "$apk" 2>&1)"; then
  echo "::error::apksigner does not verify $apk:"
  echo "$printed"
  exit 1
fi

# One line per signer. build-tools 34 and earlier print "Signer #1 certificate SHA-256 digest: <hex>"; 37 prints
# "V2 Signer: certificate ..." or, for a rotation that targets Android 13, "V3.1 Signer: (minSdkVersion=33, ...)
# certificate ...". A source stamp is not a signer: Android does not compare it when it installs an update.
mapfile -t signers < <(
  sed -nE '/^Source Stamp /d; s/^.*Signer.* certificate SHA-256 digest: ([0-9a-f]+)$/\1/p' <<< "$printed"
)
if [ "${#signers[@]}" -eq 0 ]; then
  echo "::error::apksigner names no signer certificate for $apk:"
  echo "$printed"
  exit 1
fi

for signer in "${signers[@]}"; do
  if [ "$signer" != "$expected" ]; then
    echo "::error::$apk is signed by certificate $signer, not the release certificate $expected, so it installs" \
      "over no earlier release. Check the RELEASE_KEYSTORE_BASE64 secret; docs/runbooks/release-key.md says what to do."
    exit 1
  fi
done

echo "$apk is signed by the release certificate $expected alone."
