#!/usr/bin/env sh
# Direct Android SDK toolchain build: one DEX, zero third-party dependencies.
set -eu

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
BUILD="$ROOT/tools/.build"
DIST="$ROOT/dist"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/opt/android-sdk}}"
BT_VERSION="${BUILD_TOOLS_VERSION:-36.0.0}"
BT="$SDK/build-tools/$BT_VERSION"
ANDROID_JAR="$SDK/platforms/android-36/android.jar"
VERSION="$(sed -n 's/.*VERSION = "\([0-9.]*\)".*/\1/p' "$ROOT/app/src/base/java/feria/base/BrowserActivity.java" | head -1)"

if [ ! -f "$ANDROID_JAR" ] || [ ! -x "$BT/d8" ]; then
    echo "Android SDK platform 36 and build-tools $BT_VERSION are required (ANDROID_HOME=$SDK)" >&2
    exit 1
fi

bash "$ROOT/tools/verify.sh"

mkdir -p "$BUILD/capability" "$BUILD/dex" "$DIST"

# The capability layer compiles against API 36 but is never loaded below tier 1.
find "$ROOT/app/src/capability/java" -name '*.java' > "$BUILD/capability-sources.txt"
javac --release 8 -Xlint:all,-deprecation -cp "$ANDROID_JAR" \
    -d "$BUILD/capability" @"$BUILD/capability-sources.txt"

jar cf "$BUILD/all.jar" -C "$BUILD/classes" . -C "$BUILD/capability" .
# --lib tells D8 the Android framework types so it does not try to desugar
# against stub-only base classes; no desugaring runtime is added to the DEX.
"$BT/d8" --min-api 4 --lib "$ANDROID_JAR" --output "$BUILD/dex" "$BUILD/all.jar"

"$BT/aapt2" link -o "$BUILD/unaligned.apk" \
    -I "$ANDROID_JAR" \
    --manifest "$ROOT/app/src/main/AndroidManifest.xml" \
    --min-sdk-version 4 --target-sdk-version 36 \
    --version-code 1 --version-name "$VERSION"
zip -q -j "$BUILD/unaligned.apk" "$BUILD/dex/classes.dex"
"$BT/zipalign" -f -p 4 "$BUILD/unaligned.apk" "$BUILD/aligned.apk"

# Keystore and passphrase live outside the repository, created on first build.
KEY_DIR="$HOME/.feria"
KEYSTORE="$KEY_DIR/feria-release.jks"
PASSFILE="$KEY_DIR/feria.pass"
mkdir -p "$KEY_DIR"
chmod 700 "$KEY_DIR"
if [ ! -f "$KEYSTORE" ]; then
    umask 077
    PASS="$(head -c 24 /dev/urandom | base64 | tr -d '\n')"
    printf '%s\n' "$PASS" > "$PASSFILE"
    chmod 600 "$PASSFILE"
    keytool -genkeypair -noprompt -keystore "$KEYSTORE" \
        -storepass "$PASS" -keypass "$PASS" -alias feria \
        -keyalg RSA -keysize 2048 -validity 10000 \
        -dname "CN=Feria Local Build, OU=Local, O=Feria, L=Local, ST=Local, C=ZZ"
    chmod 600 "$KEYSTORE"
fi
FERIA_KS_PASS="$(cat "$PASSFILE")"
export FERIA_KS_PASS
"$BT/apksigner" sign --ks "$KEYSTORE" \
    --ks-pass env:FERIA_KS_PASS --key-pass env:FERIA_KS_PASS \
    --out "$DIST/Feria-v$VERSION.apk" "$BUILD/aligned.apk"

python3 "$ROOT/tools/check_sources.py" "$DIST/Feria-v$VERSION.apk"
echo "Built $DIST/Feria-v$VERSION.apk"
