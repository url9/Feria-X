# Feria — Project Memory

Feria is an ultra-lightweight Android browser designed for **Android API 4
(1.6 Donut) through API 36 (Android 16)** on devices whose *available* RAM may
be as low as **32 MB** and whose total ROM may be as small as **64 MB**.

This file is the root project instruction loaded into every session. Scoped
rules live in [`rules/`](./rules/) and are auto-discovered recursively. Read the
rule matching the files you touch before writing code.

## Non-negotiable invariants

1. **The original `Initial commit` (`417bc5f`) is immutable.** Never amend,
   rebase, squash, or reset it away. All work adds commits on top of it.
2. **Every commit message follows Conventional Commits** (`feat:`, `fix:`,
   `docs:`, `refactor:`, `test:`, `chore:`, `build:`, `ci:`, `perf:`, `style:`,
   `revert:`). No exceptions.
3. **Repository language is English.** Docs, comments, commit messages,
   identifiers, and release notes are English. Translate non-English user input
   before writing it to tracked files. Chat replies may follow the user's
   language. Localization string tables (data) are exempt.
4. **Zero third-party dependencies.** No AndroidX, no support library, no
   Kotlin stdlib, no Material, no Maven artifacts, no native `.so`, no bundled
   fonts or web assets. Plain Java + `android.jar` only.
5. **API 4 is a compile-time floor for `feria.base`.** Code in `src/base/java`
   must compile against the API-4 stub set in `tools/api4_stubs/`. Anything
   above API 4 lives in `feria.capability` and is reached **only by reflection**
   with a string class name; base classes must never statically reference it.
   See `rules/api-compatibility.md`.
6. **Hard resource budgets, verified by `tools/verify.sh`:**
   - APK <= 512 KB (target <= 256 KB), single DEX, zero native libraries.
   - Extreme profile (available RAM <= 64 MB): steady PSS <= 8 MB, peak <= 12 MB.
   - Standard profile (memoryClass >= 96 and available >= 128 MB): steady PSS
     <= 20 MB, peak <= 28 MB.
   - Persistent app data <= 1 MB; WebView/disk cache <= 2 MB (extreme) /
     4 MB (standard).
   See `rules/memory-and-rom-budget.md`.
7. **Single browser process, single WebView, no long-lived services.** No
   background service, no work manager, no job scheduler, no multi-tab pool.
   The OS WebView is the only rendering engine; no engine is bundled.
8. **Security by default.** Only `http:` and `https:` URLs may be navigated;
   `file:`, `content:`, `data:`, `javascript:` are rejected from user input.
   HTTPS is preferred; JS is off by default on the extreme profile; no
   telemetry, no third-party SDKs, no credential storage. See
   `rules/browser-engine-policy.md`.
9. **Comments explain WHY, not WHAT.** On legacy-API or memory workarounds,
   document the exact API level and the failure mode avoided.
10. **Single responsibility.** A method longer than 50 lines must be split.
11. **SemVer + release discipline** per `rules/release-and-ci.md`: annotated
    `vX.Y.Z` tags, release title equals the tag, `## [vX.Y.Z] - YYYY-MM-DD`
    changelog heading, fetch before local changes, push promptly after commit.
12. **Secrets never enter git.** See `rules/credential-security.md`.
13. **Fixed author identity** (declared in `.codebuddy/` only, never in
    reader-facing docs): `url9 <358958101+url9@users.noreply.github.com>`.

## Required commands before declaring work done

```bash
bash tools/verify.sh
bash tools/build.sh
```

`tools/verify.sh` runs the API-4 floor compile, the forbidden-pattern scan, the
pure-Java unit test runner, and the ROM/budget assertions. `tools/build.sh`
additionally compiles `feria.capability` against API 36, dexes with
`d8 --min-api 4`, and packages a single-DEX signed APK. There is **no CI** by
design: verification is local, as in `bot-fleet`.

## Rule index

- `rules/engineering-standards.md` — always applied: commits, Java style,
  structure, forbidden patterns.
- `rules/api-compatibility.md` — API 4–36 compatibility, Dalvik verifier,
  reflection boundary, tier matrix.
- `rules/memory-and-rom-budget.md` — 32 MB RAM / 64 MB ROM budgets and how to
  measure them.
- `rules/browser-engine-policy.md` — WebView lifecycle, navigation, cache,
  security and privacy policy.
- `rules/build-environment.md` — JDK / Android SDK / Gradle setup and build
  commands.
- `rules/release-and-ci.md` — SemVer, CHANGELOG, tags, releases, author identity.
- `rules/credential-security.md` — token handling and secret scanning.
