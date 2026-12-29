---
description: Credential security — absolute rules for tokens, signing keys and secret scanning. Applies to every session.
alwaysApply: true
---

# Credential Security — Absolute Rules

Non-negotiable. A violation is a critical incident.

1. **NEVER commit tokens, signing keys, or secrets to git** (including
   history). `.jks`, `.keystore`, `*token*`, `.env`, `*.key`, `*.pem` are
   gitignored BEFORE creation. Before every commit, run a full-history +
   worktree secret scan with redacted output (0 hits).
2. **NEVER put a token in a chat message, log, command echo, error, report,
   comment, or tracked doc** — not even base64/decodable. Always `[REDACTED]`.
   Inject credentials only via a temporary chmod-600 credential file deleted
   after use, never inline in command strings or remote URLs.
3. **NEVER embed credentials in `git remote` URLs.** The remote URL is always
   clean (`https://github.com/url9/Feria.git`); pass credentials per command
   via `git -c credential.helper="store --file=$CRED" ...` and `rm -f "$CRED"`.
4. **Never hand-transcribe base64/large secrets.** Generate and verify in code.
5. **LICENSE changes require explicit owner approval.** The initial commit is
   immutable.
6. **Signing keystores live outside the repository** (`$HOME/.feria/`, mode
   600) and are created locally by `tools/build.sh`, never uploaded.
7. **No credential or token ever enters the APK** as a string constant, asset,
   or BuildConfig field. `tools/verify.sh` scans Java sources for credential
   patterns.
