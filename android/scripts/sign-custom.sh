#!/usr/bin/env bash
# Sign an already-built private release with the same key as the first APK.
set -euo pipefail
cd "$(dirname "$0")/../app/build/outputs/apk/release"
tools="${ANDROID_HOME:?Set ANDROID_HOME}/build-tools/37.0.0"
keys="${OC_SIGNING_DIR:-$HOME/.local/share/opencode-mobile-build/signing}"
certificate=a8ffa71dc65f3632e2e399dd745acec498f61bca3774c75054a26ba53c1d3dcd
apk=opencode-android.apk
work=$(mktemp -d .sign.XXXXXXXX)
trap 'rm -rf "$work"' EXIT

"$tools/zipalign" -P 16 4 app-release-unsigned.apk "$work/aligned.apk"
"$tools/apksigner" sign --ks "$keys/opencode-mobile.p12" --ks-type PKCS12 \
    --ks-key-alias opencode-mobile --ks-pass "file:$keys/store.pass" \
    --v4-signing-enabled false --out "$work/$apk" "$work/aligned.apk"
"$tools/zipalign" -c -P 16 4 "$work/$apk"
"$tools/apksigner" verify --verbose --print-certs "$work/$apk" | tee "$work/certs"
actual=$(sed -n 's/^.*: certificate SHA-256 digest: //p' "$work/certs" | sort -u)
if [[ "$actual" != "$certificate" ]] || ! grep -Fxq 'Number of signers: 1' "$work/certs"; then
    echo 'Unexpected signer. This APK would not update the installed app.' >&2
    exit 1
fi
mv "$work/$apk" "$apk"
shasum -a 256 "$apk" | tee "$apk.sha256"
