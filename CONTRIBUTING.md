# Contributing to Feria

## Before you start

Read [`.codebuddy/CODEBUDDY.md`](./.codebuddy/CODEBUDDY.md) and the scoped rules
in [`.codebuddy/rules/`](./.codebuddy/rules/). They are authoritative for
coding style, API compatibility, resource budgets, and release workflow.

## Development workflow

1. Fetch before editing: `git fetch origin`.
2. Set the local author identity from `.codebuddy/rules/release-and-ci.md`.
3. Make one logical change per commit using Conventional Commits
   (`feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `chore:`, `build:`, `perf:`,
   `style:`, `revert:`).
4. Run `bash tools/verify.sh` and `bash tools/build.sh`. Both must pass.
5. Push promptly; do not leave commits unpushed.
6. Do not amend, rebase, squash, or reset the immutable `Initial commit`.

## Non-negotiable review checklist

- Base sources compile against `tools/api4_stubs/` only.
- No third-party library, AndroidX, Kotlin, native `.so`, or bundled asset.
- No method over 50 lines; no unbounded collections in `feria.base`.
- APK <= 512 KB, single DEX, extreme profile steady PSS <= 8 MB / peak <= 12 MB.
- No background service, receiver, provider, or extra permission.
- All repository prose is English; comments explain WHY, not WHAT.
- No token, key, password, or local absolute path in tracked files.

## Reporting issues

Use the issue templates in `.github/ISSUE_TEMPLATE/`. For device-specific
memory or API failures, include the Android version, `memoryClass`, available
RAM, and `dumpsys meminfo feria.browser` output.

Security vulnerabilities must be reported privately as described in
[SECURITY.md](./SECURITY.md).
