# Feria

Feria is an ultra-lightweight Android browser built for **Android API 4
(1.6 Donut) through API 36 (Android 16)**, including devices with only
**32 MB of available RAM** and **64 MB of total ROM**.

It is not a stripped-down Chromium and it does not bundle an engine. Feria is a
single Activity around the host OS WebView, with a compile-time API-4 floor on
its base layer and a reflective capability layer for modern Android.

## Design point

`listeneer-K9Nano` targeted 461 MB total RAM (~100 MB available), API 22, and
shipped a 404 KB APK. Feria is deliberately more extreme:

| Constraint | listeneer-K9Nano | Feria |
|---|---|---|
| Available RAM | ~100 MB | **32 MB** |
| Total ROM | 1.21 GB internal | **64 MB** |
| API range | minSdk 22 | **API 4-36** |
| Runtime | Java, zero deps | Java, zero deps, two-layer API floor |
| APK | 404 KB | **<= 512 KB (target <= 256 KB)** |
| Steady PSS | 13.4 MB | **<= 8 MB (extreme profile)** |
| Peak PSS | ~19 MB | **<= 12 MB (extreme profile)** |
| Native libraries | 0 | **0** |
| Tabs / WebViews | 1 | **1** |
| Background services | 0 | **0** |

## Resource ceilings

| Resource | Extreme profile | Standard profile |
|---|---|---|
| APK size | <= 512 KB | <= 512 KB |
| DEX / native `.so` | 1 / 0 | 1 / 0 |
| Steady PSS | <= 8 MB | <= 20 MB |
| Peak PSS | <= 12 MB | <= 28 MB |
| Persistent data | <= 512 KB | <= 512 KB |
| Disk cache | 512 KB - 2 MB | <= 4 MB |
| History entries | 40 | 40 |

The standard profile is enabled **only** when API >= 29, `memoryClass >= 96`
and available RAM >= 128 MB. An API 36 phone with 32 MB free still runs the
extreme profile: memory availability always wins over API level.

## How API 4 and API 36 coexist

- `app/src/base/java` (`feria.base.*`) compiles against the hand-audited
  Android 1.6 stub set in `tools/api4_stubs/`. Referencing any method added
  after API 4 fails `tools/verify.sh`, even inside a guarded branch - this is
  required because Dalvik 1.0 verifies whole classes eagerly.
- `app/src/capability/java` (`feria.capability.*`) compiles against API 36 and
  is reached only via `Class.forName` string dispatch from base on tier 1+.
- `d8 --min-api 4` produces a single `classes.dex`.

See [`docs/API-COMPATIBILITY.md`](./docs/API-COMPATIBILITY.md) and
[`ARCHITECTURE.md`](./ARCHITECTURE.md).

## Build and verify

Requires JDK 17+ and Android SDK platform 36 + build-tools 36.0.0
(`ANDROID_HOME` or `ANDROID_SDK_ROOT`).

```bash
bash tools/verify.sh   # API-4 floor compile, unit tests, static invariants
bash tools/build.sh    # verify + compile + dex + package + sign + budget check
```

The output is `dist/Feria-v0.1.0.apk`. The release keystore is generated on
first build under `$HOME/.feria/` and is never committed. There is no CI; all
verification is local.

## Usage

- Type an `http://` or `https://` address and press **Go** (bare hosts default
  to `https://` on tiers 2-3 and `http://` on legacy tiers).
- **`<`** goes back in history, or exits when there is no history.
- **JS:off / JS:on** toggles JavaScript on tiers 2-3 only; on the low-RAM
  profile JavaScript stays off to protect the 32 MB budget.
- `about:feria` shows the runtime tier, profile and cache ceiling.
- `file:`, `content:`, `data:`, `javascript:` and other schemes are rejected.

## Privacy and security

Only `android.permission.INTERNET` is declared. No telemetry, analytics, crash
reporter, update checker, background service, location, storage, or cookie
tracking. All settings default to the least-privilege and lowest-memory option;
mixed content and file access are disabled. See [`SECURITY.md`](./SECURITY.md).

## Repository conventions

Project rules live in [`.codebuddy/`](./.codebuddy/), following the same
structure as `crx2xpi`, `To-Do`, and `bot-fleet`, adapted to Feria's API floor
and resource budgets. Release notes and versioning follow
[`CHANGELOG.md`](./CHANGELOG.md) and
[`.codebuddy/rules/release-and-ci.md`](./.codebuddy/rules/release-and-ci.md).

## License

Apache-2.0. See [LICENSE](./LICENSE) and [NOTICE](./NOTICE).
