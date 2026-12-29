---
description: JDK, Android SDK and direct toolchain build commands. Apply to tools/** and manifest.
alwaysApply: false
paths: tools/**,app/src/main/AndroidManifest.xml
---

# Build environment rules

## Why no Gradle / AGP

Android Gradle Plugin bundles generated resources, additional DEX/line-number
tables and build-script dependencies that work against a 64 MB ROM / 32 MB RAM
target, and modern AGP versions no longer guarantee a usable API 4 floor.
Feria therefore builds **directly with Android SDK tools**: `aapt2`, `javac`,
`d8`, `zipalign`, and `apksigner`. There is exactly one compile step per source
layer, one DEX, and no third-party build dependency.

## Toolchain

- **JDK 17+** for `javac`, `d8`, and `apksigner`.
- **Android SDK** via `ANDROID_HOME` or `ANDROID_SDK_ROOT` containing:
  - `platforms/android-36/android.jar` (capability layer compile classpath)
  - `build-tools/36.0.0/{aapt2,d8,zipalign,apksigner}` (or newer)
  - `platform-tools/adb` (for on-device PSS checks)
- No Gradle wrapper, no Maven artifacts, no Kotlin compiler.

## Commands

```bash
bash tools/verify.sh   # API-4 floor compile, static scan, unit tests, budget constants
bash tools/build.sh    # verify + compile + dex + package + align + sign + APK size check
```

`tools/verify.sh` needs only `javac` and `java` and compiles the API-4 stub jar
into `tools/.build/` (gitignored). `tools/build.sh` additionally requires the
Android SDK. Both must pass before any commit.

## Signing

- `tools/build.sh` creates a local self-signed keystore on first run at
  `$HOME/.feria/feria-release.jks` (mode 600), **outside** the repository.
- Never commit a `.jks`, `.keystore`, password, or signing config containing a
  real secret. Debug-key signing is acceptable for local verification.

## No CI

Like `bot-fleet`, Feria has **no GitHub Actions workflow**. All verification
runs locally; `.github/` contains only issue and PR templates. Never add CI
that downloads third-party artifacts or caches credentials.
