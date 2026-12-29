# Security Policy

## Supported versions

Security fixes are applied to the latest `vX.Y.Z` release and `main`. Because
Feria targets API 4 through API 36, a fix must not raise the API-4 floor or
break the resource budgets.

## Threat model

Feria runs a system WebView on untrusted web content. Its defense is
minimization:

- Only `android.permission.INTERNET` is declared; no location, storage,
  contacts, camera, microphone, or phone-state access.
- `UrlPolicy` restricts navigation to `http:` and `https:` with a host;
  `file:`, `content:`, `data:`, `javascript:` and CRLF are rejected.
- File access, content access, plugins, geolocation, DOM storage, and cookies
  are disabled by default; JavaScript is off on tiers 0-1 and opt-in on 2-3.
- Mixed content is never allowed (`MIXED_CONTENT_NEVER_ALLOW` on API 21+).
- Certificate errors fail closed: no `onReceivedSslError` handler calls
  `proceed()`.
- No telemetry, analytics, crash reporting, or third-party SDK.

## Reporting a vulnerability

Please report privately through GitHub Security Advisories for `url9/Feria`
rather than opening a public issue. Include the affected version, Android API
level, reproduction steps, and impact. Do not include live credentials.

## Credentials in development

Tokens and signing keys never enter the repository. See
[`.codebuddy/rules/credential-security.md`](./.codebuddy/rules/credential-security.md).
