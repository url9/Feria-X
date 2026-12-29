---
description: Core engineering standards for Feria — commits, Java style, structure, forbidden patterns. Applies to every session.
alwaysApply: true
---

# Engineering standards (always applied)

## Git / commits

- Messages follow **Conventional Commits** and must be compatible with
  commitlint. Allowed types: `feat`, `fix`, `docs`, `refactor`, `test`, `chore`,
  `build`, `ci`, `perf`, `style`, `revert`.
- The original `Initial commit` (`417bc5f`) is immutable — never amend, rebase,
  squash, or reset it away.
- One logical change per commit; do not mix refactors with features.
- Author identity is fixed (see `rules/release-and-ci.md`).

## Java language floor

- Target **Java 6 source semantics** even though the build toolchain uses
  JDK 17+: no lambdas, no method references, no `default` interface methods,
  no diamond operator, no try-with-resources, no multi-catch, no underscores in
  numeric literals, no `java.util.Objects`, no `java.nio`, no `java.time`.
  Rationale: Android 1.6 ships Dalvik 1.0 and an API 4 core library; the
  bytecode must be verifiable there without D8 desugaring shims.
- No `androidx.*`, `android.support.*`, Kotlin, or any third-party package.
- Prefer `String`, primitive arrays and small fixed-size ring buffers over
  collections whose cost grows with data size. Avoid boxing in hot paths.
- Explicitly initialize fields; do not rely on finalizers or `System.gc()`.

## Function design

- One function, one responsibility. Keep methods under **50 lines**; split
  multi-step setup (UI construction, settings configuration, cache sweep) into
  named helpers with a header comment listing the steps.
- No anonymous inner class larger than 30 lines — it captures the outer
  `Activity` and keeps the whole activity alive longer.

## Comments explain WHY

- Every comment must justify a non-obvious constraint, API gate, or workaround.
- Document the exact API level and the failure mode avoided, e.g.
  `// API 11+: setAllowContentAccess; never call directly from base (Dalvik verifier).`
- Meaningless narration (`i++ // increment i`) is forbidden.

## Formatting

- `.editorconfig` is authoritative: 4-space indent, LF endings, 100-column soft
  limit, UTF-8, final newline.
- Class names `UpperCamelCase`, methods/fields `lowerCamelCase`, constants
  `UPPER_SNAKE_CASE`, packages lowercase `feria.<layer>`.

## Forbidden

- Committing build outputs (`app/build/`, `*.apk`, `*.dex`, `.gradle/`).
- Committing tokens, signing keys, or local absolute paths (see
  `rules/credential-security.md`).
- Adding a `Service`, `ContentProvider`, `BroadcastReceiver`, or `JobScheduler`
  to the manifest: they keep the process resident and break the 32 MB budget.
- Adding `<uses-permission>` beyond `android.permission.INTERNET` without an
  explicit budget and privacy review.
