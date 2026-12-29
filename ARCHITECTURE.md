# Feria Architecture

## 1. System shape

Feria is one process, one `Activity`, one `WebView`, and one flat history file.
There is no multi-tab model, no service, no provider, no receiver, and no
bundled browser engine. The device's system WebView is the rendering engine,
which is the only way to fit a 64 MB ROM / 32 MB available RAM target while
covering API 4 through API 36.

```
BrowserActivity (feria.base)
  |-- Toolbar: Back, EditText, Go, JS toggle (programmatic views)
  |-- 2 px progress View (width driven by WebChromeClient.onProgressChanged)
  |-- status TextView (title / loading / errors)
  |-- WebView (single instance)
        |-- BaseSettings       (API 4 methods only)
        |-- CapabilityBridge   (Class.forName string dispatch)
        |     `-- feria.capability.SettingsBridge (API 7-36)
        |-- BrowserClient      (URL policy + errors + history)
        `-- BrowserChrome      (progress + title)
  |-- HistoryStore (fixed 40-entry array + one flat file)
  |-- CacheJanitor (oldest-first sweep before WebView creation)
  `-- Tier / TierDetector (startup profile selection)
```

## 2. Why two source layers

Android 1.6 (API 4) runs Dalvik 1.0, which verifies an entire class when it is
loaded, including branches behind `if (Build.VERSION.SDK_INT >= 21)`. A direct
call to a newer method in a base class can therefore throw `VerifyError` on
API 4 even though the branch is never entered.

Feria turns this into a compile-time invariant:

- `app/src/base/java` is compiled **only** against `tools/api4_stubs/`, a small
  hand-audited set of Android 1.6 class signatures covering the exact methods
  base code uses. Any reference to a post-API-4 method is a build error.
- `app/src/capability/java` is compiled against `platforms/android-36/android.jar`
  and contains all post-API-4 calls.
- `CapabilityBridge` uses `Class.forName("feria.capability.SettingsBridge")` and
  `Method.invoke` with primitive/String-only arguments. Base never imports a
  capability class.
- Capability calls are wrapped in `catch (Throwable)` because old Dalvik can
  throw `VerifyError`, `NoClassDefFoundError`, or `NoSuchMethodError`; a failed
  optional capability degrades to base behavior.

`d8 --min-api 4` combines both layers into a single `classes.dex`.

## 3. Tier selection

`TierDetector` reads `Build.VERSION.SDK_INT`, `Runtime.maxMemory()`, and
reflectively `ActivityManager.getMemoryClass()` and `MemoryInfo.availMem`.
If a reading fails it returns 0, which forces the extreme profile (fail closed).

| Level | API / memory condition | Profile | Cache | JS |
|---|---|---|---|---|
| 0 | API 4-15 or memoryClass < 32 | extreme | 512 KB | off |
| 1 | API 16-23 or memoryClass < 64 | extreme | 1 MB | off |
| 2 | API 24-28 or availMem < 128 MB | extreme | 2 MB | opt-in |
| 3 | API 29-36, memoryClass >= 96, availMem >= 128 MB | standard | 4 MB | opt-in |

An API 36 device with 32 MB available hits level 2 / extreme profile: the
standard profile is gated on memory, not just API level.

## 4. Memory accounting (extreme profile)

| Consumer | Budget / mitigation |
|---|---|
| Java heap | `memoryClass` on API 4 is 16 MB; fixed-size arrays, no collections, no bitmaps |
| Activity + views | 5 widgets, programmatic construction, no XML/Inflater |
| WebView engine | single instance, `destroy()` on `onDestroy`, JS off, DOM storage off |
| Disk/WebView cache | `CacheJanitor` oldest-first sweep before WebView creation |
| History | 40 fixed entries, single <= 512 KB flat file, 1 KB I/O buffers |
| Background | no Service, no thread pool, no Handler, no alarm |

The WebView is inherently the dominant consumer. On API 4-18 the old WebKit
engine typically needs 3-5 MB for a simple document; on API 19+ Chromium WebView
needs more, which is why even modern devices with 32 MB available keep JS off,
DOM storage off, and a single document. If a page still exceeds the 12 MB peak
budget, the OS low-memory killer can reclaim the process; Feria never promises
that arbitrary modern web apps fit in 32 MB.

## 5. ROM accounting

The APK contains only `AndroidManifest.xml`, `resources.arsc` (minimal),
`classes.dex`, and the signature block. No `res/` drawables, no layouts, no
`assets/`, no `lib/`, no Kotlin stdlib, no AndroidX. `tools/check_sources.py`
asserts the APK is <= 512 KB with exactly one DEX and zero native libraries.

## 6. Navigation and security model

`UrlPolicy` is the single gate for both address-bar input and WebView link
clicks. Only `http:` and `https:` with a non-empty host are allowed; CRLF and
control characters are rejected; `about:feria` is an internal static page
loaded via `loadDataWithBaseURL` with a non-network base URL. Error pages are
generated in code with HTML escaping. No permissive `onReceivedSslError`
handler exists, so certificate errors fail closed.

## 7. Lifecycle

1. `onCreate`: tier detection -> history load -> cache sweep -> programmatic
   views -> `BaseSettings` -> capability settings -> WebView clients -> restore
   last allowed URL or `about:feria`.
2. `onPause`: `stopLoading()` + `history.save()`.
3. `onDestroy`: `stopLoading()` -> detach clients -> `destroy()` -> null
   references -> `history.save()`.
4. Back key: `goBack()` if possible, otherwise `finish()`.

`BrowserClient` and `BrowserChrome` hold only the owning Activity; they are
released with the WebView on destroy.
