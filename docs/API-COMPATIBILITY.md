# API 4 - API 36 Compatibility

## Supported range

- **minSdkVersion 4** (Android 1.6 Donut)
- **targetSdkVersion 36** (Android 16)
- **compileSdk 36** for the capability layer only

## Structural constraints on API 4

1. **Dalvik 1.0 eager verification.** A class loaded on API 4 is verified in
   full. Guarding a post-API-4 method call with `Build.VERSION.SDK_INT` does
   not prevent `VerifyError` / `NoSuchMethodError` at load time. Therefore
   `feria.base` is compiled against `tools/api4_stubs/` only, and `SDK_INT`
   guards are used only inside the capability layer for safety across API 7-36.
2. **Java 6 semantics.** No lambdas, method references, diamond operator,
   try-with-resources, multi-catch, `java.util.Objects`, `java.nio`, or
   `java.time`. `tools/check_sources.py` enforces this on all Java sources.
3. **Build.VERSION.SDK_INT** was introduced in API 4, so it is available at the
   floor and is the only direct Android version probe in base.
4. **ActivityManager.getMemoryClass()** arrived in API 5; `MemoryInfo` details
   varied across versions. Both are read reflectively with fail-closed fallback
   to zero, which selects the extreme profile.
5. **WebView engine split.** API 4-18 use Android WebKit WebView; API 19+
   use Chromium WebView. Settings such as `setDomStorageEnabled` (API 7),
   `setAllowContentAccess` (API 11), `setMediaPlaybackRequiresUserGesture`
   (API 17), and `setMixedContentMode` (API 21) live in `feria.capability` and
   are only loaded on tiers where their API level is present.
6. **Removed APIs.** `WebSettings.setAppCacheEnabled` was removed from the
   API 36 `android.jar`; app cache is disabled by default and is not called.
   `Activity.onBackPressed` is deprecated on API 33+ but still present and is
   the API-4-compatible way to intercept the back key.

## Adding a new capability

1. Put the API-4-safe portion in `feria.base`. If it needs any symbol newer
   than API 4, move that portion to `feria.capability`.
2. Add only the exact API-4 signature to `tools/api4_stubs/` if base needs a
   new Android class or method; verify against Android 1.6 documentation.
3. Dispatch from base via `Class.forName` string + `Method.invoke`, catch
   `Throwable`, and degrade gracefully.
4. Add a tier test in `app/src/test/java/feria/base/TierTest.java` and run
   `bash tools/verify.sh`.
