# Changelog

All notable changes to this project are documented here. Format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and this project
adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

Each release's heading uses the unified form `## [vX.Y.Z] - YYYY-MM-DD`, and
the GitHub release title equals the tag (`vX.Y.Z`).

## [Unreleased]

## [v0.1.0] - 2026-12-29

### Added
- Initial Feria browser baseline for Android API 4 through API 36, engineered
  for 32 MB available RAM and 64 MB total ROM.
- Two-layer source split: `feria.base` compiled against hand-audited API-4
  stubs, `feria.capability` compiled against API 36 and reached only by
  reflective string dispatch on tier 1+.
- Startup tier and memory-profile detector with fail-closed extreme profile;
  available memory wins over API level.
- Single-Activity, single-WebView programmatic UI with URL bar, back, Go,
  JavaScript opt-in toggle, thin progress indicator and status line.
- `UrlPolicy` allowing only http/https with host validation, CRLF rejection,
  HTML-escaped internal error/about pages, and `about:feria` diagnostics.
- Bounded 40-entry flat-file history (`HistoryStore`) and oldest-first disk
  cache eviction (`CacheJanitor`) run before WebView creation.
- Direct Android SDK toolchain (`aapt2` + `javac` + `d8 --min-api 4` +
  `zipalign` + `apksigner`) with `tools/verify.sh` and `tools/build.sh`,
  dependency-free unit tests and APK budget assertions.
- Feria-specific `.codebuddy/` project rules, architecture and budget docs,
  GitHub issue/PR templates, and Apache-2.0 license/NOTICE.
