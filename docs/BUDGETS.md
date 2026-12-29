# Resource Budgets

This document is the measurement companion to
[`.codebuddy/rules/memory-and-rom-budget.md`](../.codebuddy/rules/memory-and-rom-budget.md).
All numbers are hard ceilings in `feria.base.Budgets` and are checked by
`tools/verify.sh` / `tools/build.sh`.

## ROM / APK

| Item | Ceiling | Where asserted |
|---|---|---|
| APK total size | 512 KB (target <= 256 KB) | `tools/check_sources.py` |
| DEX files | exactly 1 (`classes.dex`) | `tools/check_sources.py` |
| Native libraries (`lib/*.so`) | 0 | `tools/check_sources.py` |
| Bundled assets (`assets/*`) | 0 | `tools/check_sources.py` |
| History / state file | 512 KB, 40 entries | `HistoryStore`, `Budgets.MAX_DATA_BYTES` |
| WebView cache | 512 KB / 1 MB / 2 MB / 4 MB by tier | `CacheJanitor.sweep` |

## RAM / PSS

| Profile | Steady PSS | Peak PSS | Trigger |
|---|---|---|---|
| Extreme | <= 8 MB | <= 12 MB | default; any device with availMem < 128 MB or memoryClass < 96 |
| Standard | <= 20 MB | <= 28 MB | API >= 29, memoryClass >= 96, availMem >= 128 MB |

## On-device measurement

```sh
adb install -r dist/Feria-v0.1.0.apk
adb shell am start -n feria.browser/feria.base.BrowserActivity

# Steady state (process name is feria.browser on API 4-36)
adb shell dumpsys meminfo feria.browser | grep -E 'TOTAL|PSS|Dalvik|Native'

# Peak while loading a page, repeated during navigation
adb shell dumpsys meminfo feria.browser | grep 'TOTAL'

# Disk footprint
adb shell du -sh /data/data/feria.browser/cache /data/data/feria.browser/files
```

The 32 MB-available condition can be reproduced on a modern test device by
setting a tight heap limit (`adb shell setprop dalvik.vm.heapgrowthlimit 16m`)
and loading a text-heavy page; Feria must still select the extreme profile and
keep peak PSS <= 12 MB for a simple document.

## Raising a ceiling

Any increase requires a before/after `dumpsys meminfo` and APK byte count in
the commit message plus an update to this file and `Budgets.java`. Silent
relaxation is not allowed.
