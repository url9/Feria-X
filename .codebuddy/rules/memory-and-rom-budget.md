---
description: Hard 32 MB available RAM / 64 MB ROM budgets, measurement and enforcement. Applies to every change.
alwaysApply: true
paths: app/**,tools/**
---

# Memory and ROM budget rules

Feria targets devices more constrained than `listeneer-K9Nano` (461 MB total,
~100 MB available). The design point is **32 MB available RAM** and **64 MB
total ROM** — figures that include the OS, radios, and other apps, not just
Feria.

## Hard ceilings

| Resource | Extreme profile (default) | Standard profile | Enforcement |
|---|---|---|---|
| APK size | <= 512 KB, target <= 256 KB | same | `tools/verify.sh` on `app/build/outputs/apk/release/*.apk` |
| DEX count | 1 | 1 | APK entry check |
| Native `.so` | 0 | 0 | APK entry check |
| Bundled assets / raw resources | 0 | 0 | APK entry check |
| Process PSS steady state | <= 8 MB | <= 20 MB | `adb shell dumpsys meminfo` on reference device |
| Process PSS peak (page load) | <= 12 MB | <= 28 MB | same, under 32 MB-available simulation |
| Java heap (`dalvik.vm.heapsize` equivalent) | <= 6 MB | <= 16 MB | `Runtime.maxMemory()` check |
| Persistent private data | <= 1 MB | <= 1 MB | `CacheJanitor` + bounded history file |
| WebView / disk cache | <= 2 MB (tier 2), 512 KB (tier 0) | <= 4 MB | `CacheJanitor.sweep()` at startup |
| Live WebView instances | 1 | 1 | architecture rule |
| Live tabs | 1 | 1 | architecture rule |

If an API 36 device has only 32 MB available, it **must** run the extreme
profile; API level never grants permission to exceed the extreme ceilings.

## Where the bytes go

- **ROM**: APK is DEX + AndroidManifest + tiny binary resources. No `src/main/res`
  drawables, no XML layouts, no `assets/`. Even the error page is a short HTML
  string built in code. Signing uses a debug/self-signed key during local
  builds; no key is committed.
- **RAM**: one `Activity`, one `WebView`, a 4-widget toolbar, and a bounded
  `HistoryStore`. The old WebKit engine on API 4–18 typically needs 3–5 MB for
  a simple page; Chromium WebView on API 19+ needs more, so the browser must
  keep the document small, disable DOM storage / app cache on tiers 0–1, and
  reload (not hide) the WebView on `onDestroy` rather than caching multiple
  documents.
- **Disk**: history and bookmarks share one flat text file with at most 40
  entries (bounded ~8 KB). Cache eviction is oldest-first over `getCacheDir()`
  with a byte budget, executed synchronously on startup before the WebView is
  created so a cold start never writes beyond quota.

## Design rules

1. **No background work.** No `Service`, `AlarmManager`, `JobScheduler`, or
   `WorkManager`. All I/O happens on the UI thread in short bounded chunks or
   inside WebView callbacks; no thread pool to keep alive.
2. **No unbounded caches.** Every list, map, and file has a named constant
   limit in `feria.base.Budgets`. Never add a field that grows with browsing
   history or page count.
3. **No bitmap handling in Java.** Feria never decodes images itself; the
   WebView owns image memory. Do not introduce `Bitmap`, `BitmapFactory`, or
   `Drawable` decoding for thumbnails/favicons.
4. **Release on destroy.** `BrowserActivity.onDestroy()` calls
   `webView.stopLoading()`, `webView.destroy()`, and clears all view
   references. Leaking the Activity through an inner-class callback is a
   critical bug.
5. **Refuse to auto-load heavy resources.** On the extreme profile, JavaScript
   is off, plugins are off, and downloads are refused; the user opts in
   explicitly on a page-by-page basis.
6. **Measure before relaxing a budget.** Any increase to a ceiling requires a
   before/after `dumpsys meminfo` and `stat -c %s` APK measurement recorded in
   the commit message and `docs/BUDGETS.md`. Never relax a ceiling silently.

## Verification

`tools/verify.sh` checks the APK size and the absence of `.so` / `assets/` /
extra DEX, and prints the constant budget table for review. Device PSS
measurement instructions are in `docs/BUDGETS.md`.
