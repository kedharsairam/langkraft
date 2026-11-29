#!/usr/bin/env bash
# Produce the verification assets attached to a GitHub release.
# Usage: pipeline/make_release_assets.sh [path/to/app-release.apk]
set -euo pipefail

APK="${1:-app/build/outputs/apk/release/app-release.apk}"
[ -f "$APK" ] || { echo "missing APK: $APK" >&2; exit 1; }

OUT="$(dirname "$APK")"
BASENAME="$(basename "$APK")"

( cd "$OUT" && sha256sum "$BASENAME" ) > "$OUT/SHA256SUMS.txt"

AAPT_SIGNER="unknown"
AAPT=$(find "${ANDROID_HOME:-$ANDROID_SDK_ROOT}/build-tools" -name apksigner -type f 2>/dev/null | sort -V | tail -1 || true)
if [ -n "$AAPT" ] && "$AAPT" verify --print-certs "$APK" >/dev/null 2>&1; then
    AAPT_SIGNER=$("$AAPT" verify --print-certs "$APK" 2>/dev/null \
        | grep -m1 'Signer #1 certificate SHA-256 digest' | sed 's/.*digest: //')
fi

cat > "$OUT/RELEASE-VERIFY.txt" <<EOF
LangKraft release verification

APK: $BASENAME
SHA-256: $(awk '{print $1}' "$OUT/SHA256SUMS.txt")
Signer certificate SHA-256: $AAPT_SIGNER

Verify before installing:
  sha256sum -c SHA256SUMS.txt
  apksigner verify --print-certs $BASENAME
EOF

echo "Wrote $OUT/SHA256SUMS.txt and $OUT/RELEASE-VERIFY.txt"
cat "$OUT/RELEASE-VERIFY.txt"
