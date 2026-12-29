---
description: Android API 4 to API 36 compatibility, Dalvik verifier boundary and tier matrix. Apply to all Java sources.
alwaysApply: true
paths: app/src/**,tools/api4_stubs/**
---

# API 4–36 compatibility rules

## The real problem: API 4 is not API 21

Android 1.6 (API 4) uses **Dalvik 1.0**, not ART. Three consequences dominate
every design decision:

1. **Eager whole-class verification.** When a class is loaded, Dalvik verifies
   *every* method in it, including branches guarded by
   `if (Build.VERSION.SDK_INT >= 21)`. A direct reference to a post-API-4
   method in that class can throw `VerifyError` / `NoSuchMethodError` at class
   load on API 4 even when the guarded branch never runs. Guards alone are
   **not** sufficient.
2. **No desugaring runtime.** Java 7+ bytecode constructs and Java 7+ core
   library methods are unavailable; `invokedynamic` and `java.util.Objects`
   do not exist on API 4.
3. **Old WebView engine.** API 4–18 use the Android WebKit WebView; Chromium
   WebView starts at API 19. Modern WebSettings toggles simply do not exist
   below their introduction level.

## The two-layer source split (mandatory)

| Layer | Directory | Package | Compile classpath | Allowed references |
|---|---|---|---|---|
| Base | `app/src/base/java` | `feria.base.*` | API-4 stub set (`tools/api4_stubs/`) | Java 6 core + Android API 4 only |
| Capability | `app/src/capability/java` | `feria.capability.*` | `compileSdk` `android.jar` | API <= 36, never called statically from base |

`tools/verify.sh` compiles `app/src/base/java` with `javac -cp <api4-stubs.jar>`
using `--release 8` (Java 8 ct.sym supplies the core library; the static scan
forbids post-API-4 Java APIs). **A base source that references any API above
API 4 fails the build.**

Bridge contract between layers:

- Base discovers capability classes only through string literals passed to
  `Class.forName("feria.capability.<Name>")`, plus `getMethod(...)` /
  `invoke(...)`.
- A capability class must never be imported, extended, or used as a type in
  `feria.base`.
- Capability methods take only primitives or `String` and return `void`,
  `boolean`, `int`, or `String`, so no post-API-4 Android type crosses the
  boundary.
- Every reflection call is wrapped in `try/catch (Throwable)` — old Dalvik can
  throw `VerifyError`, `NoClassDefFoundError`, or `NoSuchMethodError` for
  reasons modern ART never produces. Failure degrades to the base behavior;
  it never crashes the browser.

## Tier matrix (runtime capability selection)

The tier is computed once at startup in `feria.base.TierDetector` from
`Build.VERSION.SDK_INT`, `Runtime.getRuntime().maxMemory()`, and (reflectively)
`ActivityManager.getMemoryClass()` / `MemoryInfo.availMem`.

| Tier | Condition | Profile | JS default | Cache budget | WebView features |
|---|---|---|---|---|---|
| 0 | API 4–15 or `memoryClass < 32` | extreme | off | 512 KB | API 4 WebSettings only; no hardware accel; no app cache |
| 1 | API 16–23 or `memoryClass < 64` | extreme | off | 1 MB | + DOM storage / app cache via reflection (API 7+) |
| 2 | API 24–28 or available < 128 MB | extreme | on (opt-in) | 2 MB | + Chromium WebView settings, mixed-content block (API 21+) |
| 3 | API 29–36 and `memoryClass >= 96` and available >= 128 MB | standard | on | 4 MB | + modern cookie / safe-browsing / download handling |

Memory availability wins over API level: an API 36 device with 32 MB available
runs the **extreme** profile, never the standard profile.

## Manifest rules

- `minSdkVersion 4`, `targetSdkVersion 36`, `compileSdk 36`.
- Only `android.permission.INTERNET` is declared. No runtime permission request
  is needed for it (normal protection level on every API).
- `android:largeHeap="false"` is mandatory.
- `android:hardwareAccelerated="false"` at application level; enabling GPU
  acceleration on capable devices is a runtime capability decision, never a
  manifest requirement for API 4.
- `android:allowBackup="false"` — prevents restoring a stale database/cache
  onto a low-ROM device.
- No `<provider>`, no `<service>`, no `<receiver>`.

## Required verification

`bash tools/verify.sh` must pass with zero findings before any commit touching
Java sources or stubs. When adding an API-4 stub, copy the exact signature from
the Android 1.6 SDK; never invent a method to make base code compile.
