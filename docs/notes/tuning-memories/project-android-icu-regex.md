---
name: project-android-icu-regex
description: "Android's ICU regex rejects literal } and ] that the host JVM accepts — escape them, unit tests won't catch it"
metadata: 
  node_type: memory
  type: project
  originSessionId: 369b62b0-fd39-43d1-8d53-f56482c8f6b6
---

Android's runtime regex engine (ICU-backed) is STRICTER than the host JVM's `java.util.regex`: it throws `PatternSyntaxException` on an **unescaped literal `}` or `]`** that isn't closing a `{n,m}` quantifier or a `[...]` class. The host JVM treats those as literals and compiles fine.

**Consequence:** a `Regex("""…}}""")` or `Regex("""…]]""")` passes all `:androidApp:testDebugUnitTest` (those run on the host JVM) and then **crashes on-device at class-init** (`ExceptionInInitializerError` → `PatternSyntaxException`). S28 hit this: `\{\{…(city|town)}}` and `[^\]]*]]` crashed the harness on first launch.

**Fix:** escape every literal `}` and `]` in device-run regexes — `\}\}`, `\]\]`. (`}`/`]` *inside* a `[...]` char class like `[^{}]` are fine.)

**Why:** unit tests give false confidence here — the JVM regex engine ≠ the Android one. When a regex is built once at class-load and only crashes on the device, suspect this first. Related: [[project-emulator-litertlm-constraints]] (other "passes host, fails device" gotchas).
