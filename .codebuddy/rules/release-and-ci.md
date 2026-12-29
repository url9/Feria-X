---
description: Semantic versioning, CHANGELOG, tags, releases, author identity and immutable initial commit. Apply to version files and releases.
alwaysApply: false
paths: CHANGELOG.md,app/build.gradle,README.md
---

# Versioning & Release

Non-negotiable for every feature, fix, and refactor in this repository.
Adapted from `bot-fleet` to Feria's single-APK Android form.

## Semantic Versioning (SemVer 2.0.0)

Format `MAJOR.MINOR.PATCH`, with optional `-alpha.N` / `-rc.N` suffix:

- **MAJOR** — incompatible change to the public contract (supported API floor,
  manifest permissions, user data format, or start-page policy).
- **MINOR** — backward-compatible feature (new tier capability, new navigation
  feature, new setting).
- **PATCH** — backward-compatible fix, documentation, or budget tightening.
- Initial development starts at `v0.1.0`; `v1.0.0` is the first stable release.

`versionName` in `app/build.gradle` is `X.Y.Z` (no `v` prefix); `versionCode`
is a strictly increasing integer. The APK attachment is named
`Feria-vX.Y.Z.apk`.

## Author identity (authoritative)

Commits, annotated tags, and releases are authored by:

```
name:  url9
email: 358958101+url9@users.noreply.github.com
```

Set local git config before committing. This identity belongs in `.codebuddy/`
only — **never** in reader-facing docs (README, ARCHITECTURE, CHANGELOG, etc.).

The initial commit (`417bc5f`) is immutable: never amend, rebase, squash, or
reset it away; all work adds commits on top.

## Workflow — every change

1. **Fetch first.** Before editing, `git fetch origin` (credentials via a temp
   chmod-600 helper, never inline). Rebase mentally onto `origin/main`; never
   lose remote work.
2. **Verify locally.** `bash tools/verify.sh` and
   `gradle --no-daemon :app:assembleRelease` must pass.
3. **Commit** with Conventional Commits and the fixed author identity.
4. **Push promptly** after committing. Do not leave local commits unpushed.
5. **Tag** the release commit with an annotated tag `vX.Y.Z`.
6. **Create release** via GitHub API / `gh release create`:
   - **Release title MUST equal the tag** (e.g. `v0.1.0`), no extra words.
   - Release notes follow `CHANGELOG.md` style with one unified heading:
     `## [vX.Y.Z] - YYYY-MM-DD`.
   - Notes body is grouped `Added` / `Changed` / `Fixed` / `Removed`, written
     in English, concise, with no tokens, local paths, or author identity.
   - Attach `Feria-vX.Y.Z.apk` when a release APK is built.
7. **Push tag**: `git push origin vX.Y.Z`.
8. **Verify**: tag exists on remote; release title == tag; notes heading
   matches; CHANGELOG entry matches the release notes.

## Commit + push vs release gate

Once work is implemented and verified, **commit + push are done directly
without asking**. Publishing a GitHub release (tag + release object) is a
separate gate: ask for confirmation before doing it unless the user explicitly
requested a release/publish, in which case that request is itself confirmation.

## CHANGELOG format

Follow [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and
[SemVer](https://semver.org/spec/v2.0.0.html). `CHANGELOG.md` starts with
`## [Unreleased]`, then descending `## [vX.Y.Z] - YYYY-MM-DD` sections with
`### Added` / `### Changed` / `### Fixed` / `### Removed`. Release notes are
copied verbatim from the matching section so the two never diverge.

## Credentials during fetch/push/release

Use a temporary chmod-600 credential helper (`git -c
credential.helper="store --file=$CRED" ...`) and delete it after use. GitHub
API calls use `Authorization: Bearer $TOKEN` with the token read from the
helper file at runtime — never echoed. See `rules/credential-security.md`.
