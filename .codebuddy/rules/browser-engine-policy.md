---
description: WebView lifecycle, navigation policy, cache handling, security and privacy rules. Apply to browser engine code.
alwaysApply: false
paths: app/src/base/java/feria/base/**,app/src/capability/java/feria/capability/**
---

# Browser engine policy

Feria is a **single-document, single-WebView browser**. The host OS supplies
the rendering engine; Feria contributes navigation, policy, and lifecycle only.

## Navigation contract

- Only `http:` and `https:` are accepted from the address bar. Reject
  `javascript:`, `data:`, `file:`, `content:`, `about:` (except the internal
  `about:feria` page), and any scheme with an empty host.
- Bare input is normalized to `https://` on tiers 2–3 and `http://` on tiers 0–1
  (older TLS stacks on API 4–18 frequently lack modern CA roots / TLS 1.2).
- WebView-initiated redirects pass through `UrlPolicy.isAllowed()` in
  `shouldOverrideUrlLoading`; an external-scheme link is blocked, not handed to
  another app (no implicit intent leak, no `ActivityNotFoundException`).
- The internal error page is produced by `loadDataWithBaseURL` with a fixed
  base URL that is never a real site, so page script cannot reach site origin.

## WebView settings policy

| Setting | Tier 0 | Tier 1 | Tier 2 | Tier 3 |
|---|---|---|---|---|
| JavaScript | off | off | off by default (user toggle) | on |
| DOM storage (API 7+) | n/a | off | off | on |
| App cache (API 7–33) | n/a | off | off | on, <= 4 MB |
| File access | off | off | off | off |
| Content access (API 11+) | n/a | off | off | off |
| Plugins / Flash | off | off | off | off |
| Geolocation | off | off | off | off |
| Hardware acceleration | off | off | off | off by default |
| Mixed content (API 21+) | n/a | n/a | never allow | never allow |
| Safe browsing (API 26+) | n/a | n/a | n/a | on if available |

Every setting above API 4 is applied through `feria.capability.*` by reflection
from `BaseSettings` only; see `rules/api-compatibility.md`.

## Lifecycle

1. `onCreate`: detect tier -> create programmatic views -> configure settings
   -> install `WebViewClient` / `WebChromeClient` -> apply cache sweep ->
   load start URL or restore last URL (if allowed by `UrlPolicy`).
2. `onPause`: `webView.stopLoading()` so a slow page cannot keep the process
   alive or consume CPU while backgrounded.
3. `onDestroy`: `webView.stopLoading()`, `webView.destroy()`, detach from
   parent, null all references. Never call `webView.removeAllViews()` without
   `destroy()` — the native WebView leak outlives the Activity.
4. Back key: `webView.goBack()` when `canGoBack()`, otherwise finish. No
   double-back-to-exit timer (it holds a `Handler` and a `Runnable`).

## Privacy and security

- Manifest declares **only** `android.permission.INTERNET`. No location,
  contacts, storage, camera, microphone, or phone-state permission.
- No cookies are written by Feria itself; WebView cookie storage is disabled
  on tiers 0–1 via capability reflection and bounded on tiers 2–3.
- No telemetry, analytics, crash reporter, update checker, or startup network
  request. The only network traffic is the URL the user explicitly opens.
- HTTPS is preferred over HTTP; the start page is `https://example.org` on
  tiers 2–3 and `about:feria` on tiers 0–1 (zero cold-start network traffic on
  the most constrained devices).
- TLS problems must fail closed: never install a permissive
  `WebViewClient.onReceivedSslError` handler that calls `proceed()`.

## Cache janitor

`CacheJanitor.sweep(File dir, long budgetBytes)` deletes files oldest-first
until `dir` is within budget. It runs once before WebView creation on tiers
0–2 and never spawns a background thread. On tier 3 it may run on `onPause`.
Cache is never shared with other apps and never written to external storage.
