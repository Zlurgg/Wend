# Session 104 — the port that compiled, and the route that died

**2026-08-31. 449 tests green (was 444). The batch did not run.**

S104's job was to play a game — nobody had since S100. It never got there. The S103 map port,
committed as *"compile-verified only; no device ran this session"*, turned out to be hiding **two
fatal crashes**, and finding both consumed the session. What it bought is a build that survives its
own first screen, which is the precondition for every batch after this one.

The one thing that *did* get answered is the leak-by-fame probe's first question, and it kills the
cheapest of the four options.

---

## 0. The correction that unblocked the session before it started

CLAUDE.md's S103 block said **"No device, no batch"**, and the S104 kickoff said the batch runs *"on
device"*. Both read as *this is gated on hardware*. Only an emulator was attached.

Checked rather than assumed, across all 30 records of the last three batches:

```
session-100/clue-only     ('Google sdk_gphone16k_arm64', 'CPU')  10
session-102/clue-only     ('Google sdk_gphone16k_arm64', 'CPU')  10
session-102/clue-only-rail('Google sdk_gphone16k_arm64', 'CPU')  10
```

**The emulator IS the platform of record**, on the CPU backend, and has been since at least S100.
"No device, no batch" was a statement about S103's own session, not a hardware requirement, and it had
hardened into something that reads like one. Nothing was blocked. *(The user confirmed: the emulator
is slower and changes nothing else — the model was proven on real hardware earlier.)*

**⇒ a status line written about one session becomes a constraint when it is read in the next.**

---

## 1. Crash one: the renderer that was never in the APK

First launch, first map composition:

```
java.lang.UnsatisfiedLinkError: dlopen failed: library "libmaplibre-native-c.so" not found:
    needed by .../lib/arm64/libjniMaplibreNativeC.so
  at org.maplibre.nativeffi.internal.javacpp.MaplibreNativeC.<clinit>
  at uk.co.zlurgg.game.MapGuessSurfaceKt.GuessMap(MapGuessSurface.kt:116)
```

The APK held `libjniMaplibreNativeC.so` (1.2 MB) and **not** the thing it links against. Tracing it:

- the `maplibre-native-ffi-android` AAR ships **only the JNI shim** — `jni/arm64-v8a/libjniMaplibreNativeC.so`, nothing else;
- its Gradle module metadata declares `kotlin-stdlib` and `org.bytedeco:javacpp` and nothing that could supply the renderer;
- Maven Central's `org/maplibre/nativeffi/` listing has separate **`-runtime-opengl-*`**, **`-runtime-vulkan-*`** and **`-runtime-metal-*`** artifacts.

**0.15.0 did not just move the ornaments — it split the render backend out of the library.** The
library's own getting-started page says so directly: *"Alongside the library, add a runtime for one
render backend."* The 13 MB `libmaplibre-native-c.so` lives there.

```kotlin
runtimeOnly(libs.maplibre.runtime.opengl)   // maplibre-compose-runtime-opengl-android:0.15.0
```

**OpenGL, not the docs' Vulkan example** — minSdk 24, the bench is an emulator, and MapLibre's Android
renderer has always been GL. Track-B can re-argue it on Adreno.

**Why S103 could not have caught this by compiling.** The dependency is `runtimeOnly` *by nature*:
nothing references it from Kotlin, because its entire job is to put an `.so` in the APK. There is no
call site for a compiler to fail to resolve.

---

## 2. The scale bar, and the unit the game speaks

With the map alive, the user made a call on the S103 note that the library's scale bar follows the
device locale while the game speaks km:

> *use the library's scale bar and then do some work on changing our units to be device local as well
> so they match*

So S62b's decision is reversed, and reversed the *other way* from how it was made: rather than draw a
second bar in a second unit, **make the game speak the device's unit**.

**The rule is the library's rule, deliberately.** "So they match" is only true if we compute the same
answer it does, so `Units.kt` mirrors `ScaleBarMeasure.android.kt` and `ScaleBarMeasures.kt`: ICU
`LocaleData.getMeasurementSystem` on API 28+, the library's own region lists below it (minSdk is 24).
**`UK` maps to miles, not km** — the case intuition gets wrong, and the one a GB device would show.
Those library symbols are `internal`, so this is a copy that can drift; `UnitsTest` pins it, and the
JVM tests exercise the **region-list fallback specifically**, because `Build.VERSION.SDK_INT` reads 0
under `isReturnDefaultValues` — which is the branch real API 24–27 devices take.

**Only the two player-facing strings changed.** Before touching either, the question *does the reader
depend on this?* was checked against a real record rather than reasoned about:

```
read_ladder.py:454   # `text` holds the band + km the player was shown.
                     km = band[2] if len(band) > 2 else "?"
S99 record           text: 'pin(7.1973,149.8681) FROZEN 12000km'
```

The recorded string is built separately from the chat line, so the two are cleanly separable.
**Records, logs, scoring, the bands and `MAX_FRAME_EDGE_KM` stay km** — a locale-varying record would
make the instrument depend on a device setting, which is the denominator-moves-silently rule in its
most literal available form.

**And the attribution collapses to its ⓘ** (user). `ExpandingAttributionButton`'s no-arg overload
remembers `expanded = true`, which is what put a full-width pill across the MapLibre logo; the
`(expanded, onClick)` overload starts it closed. **Still compliant** — OSM/OpenMapTiles require
attribution to be *present and reachable*, not permanently expanded, and tap-to-open is what MapLibre
and Mapbox both ship. The logo stays as the always-visible credit.

Verified on screen: the bar reads **`2,000 mi` / `5,000 km`** on the en-US emulator (miles primary,
metric as the library's automatic secondary), ⓘ collapsed, logo intact.

---

## 3. Crash two: a memory cap that counts a model it never allocated

Then the user dragged the divider to enlarge the map pane:

```
java.lang.OutOfMemoryError: Physical memory usage is too high:
    physicalBytes (838M) > maxPhysicalBytes (768M)
  at org.bytedeco.javacpp.Pointer.deallocator
  at ...openglSurfaceDescriptor
  at MlnFfiMapSession.retargetBorrowedTexture(MlnFfiMapSession.kt:606)
```

**This is not our memory. It is JavaCPP's accounting of it.** From `Pointer.java`:

```java
maxBytes = m;                                        // default: Runtime.maxMemory()
m = maxBytes > 0 ? maxBytes + 3 * maxMemory : 0;     // default maxPhysicalBytes
```

The emulator's `dalvik.vm.heapgrowthlimit` is **192m**, so `192 + 3×192 = 768 MB` — exactly the
number in the trace. And JavaCPP's cap is on the **whole process's** physical memory.

That heuristic assumes a process's native memory is essentially JavaCPP's own allocations. **In this
app it is not**: the Bonsai GGUF is **572 MB** resident, allocated by llama.cpp, and JavaCPP never
touched a byte of it. The model alone is ~75% of a cap it is not accounted in. The first texture
retarget — which is precisely what a pane resize triggers — tips the total to 838 MB, and JavaCPP
throws on its own render thread, killing the app on a device with **3.9 GB available**.

`maxPhysicalBytes > 0` is what gates the check (`Pointer.java:786/821`), so **0 disables it**.
`maxBytes` stays: that one bounds JavaCPP's *own* tracked allocations and is a real limit. Android's
low-memory killer is the honest backstop for the rest. Set in `Application.onCreate`, before anything
can class-load `Pointer`, whose static initialiser reads the property exactly once.

**The user's detail is what made it diagnosable in one pass**: *"user action was pulling the map down
to increase size"*. Without it, `retargetBorrowedTexture` is a line in a stack; with it, the repro is
named and the allocation path is obvious. The user then re-tested by hand and confirmed it no longer
repeats — which is the verification that counts, since a scripted swipe of mine failed to hit the
divider at all and would have "passed" without exercising anything.

---

## 4. The shape of both crashes, which is one shape

S103's own standing rule reads: **a dependency bump that only breaks compilation is the easy kind.**
S104 is its corollary, and the corollary is the expensive half:

> **The parts of a dependency bump that break NOTHING at compile time are the ones that take the app
> down.** A `runtimeOnly` artifact has no call site; a memory heuristic has no type. The compiler had
> nothing to say about either, so a port marked *compile-verified* was verified against the one class
> of failure that could not occur.

Both were latent from S103 and neither was findable without running it. S103 flagged the map port as
first on the S104 watch list, which was right — it just under-stated what "unexercised" was hiding.

---

## 5. Leak by fame — the link route is dead

The kickoff's §2 puts one question ahead of every argument about thresholds, because it decides which
options are even available: **are the leaking terms wikilinked in the fed section, or bare prose?**
`tools/probe_leak_by_fame.py` reads the raw wikitext of the sections the records say each clue was fed
from.

```
TOTAL   1 entity-linked · 1 media-embed · 5 bare   (7 occurrences)
```

**The decisive case is *Hershey*, where both forms sit in ONE SENTENCE:**

```
BARE    '''Hershey's Chocolate''' — The iconic candy company is
        headquartered in the eponymous town of [[Hershey]].
LINKED                                                ^^^^^^^
```

A link-based rail strips `[[Hershey]]` and leaves the **bolded, line-leading** *Hershey's Chocolate* —
which is exactly what [[project-1bit-vivid-detail-hijack]] says the model reaches for. It removes the
citation and keeps the leak. **That is not partial coverage; it is perverse on the one case that has
both.** ⇒ **do not design a link-based rail.** Of the kickoff's four options, the cheapest and most
attractive is out, and the remaining three (model-side check · sitelink fame threshold · accept it
under *derive, don't hand* / unearned-rung tolerance) are what S105 chooses between.

**Two caveats the probe reports rather than hides:**

- **Its own first read was wrong, in the direction that keeps a dead option alive.** It scored
  `[[File:Carnegie_Deli_Cheesecake.jpg|thumb|New York–style cheesecake…]]` as a *linked* occurrence of
  *New York*. That bracket resolves to a photograph, not the city. Media embeds are now their own
  column. **This is the fifth reader defect in the S102–S104 run, and like the other four it was found
  by hand-reading the output.**
- **Two of the four cases cannot be scored at all** — *New York* in `United States/Climate` and *Kaaba*
  in `Saudi Arabia/Talk` are not in those sections today. The articles moved in the **eight days**
  since S102. That is missing evidence, not evidence of absence, and the probe now prints where the
  term lives instead. For the US article that is **~32 sections**, so the class is pervasive *and* the
  source moves under any rail tuned to it.

---

## 6. What this session did not do

**The batch still has not run, and it is still the whole job.** Everything in the S104 kickoff §1
carries to S105 unchanged: the pre-registered rows (recitation, clue words, strip residue, welds,
`typed_forbidden`), the unexercised rail widening, the unwatched screens, and `CLOSE_S99_LENGTH`.
The one thing that changed is that the build now survives its first screen, and the map surface is no
longer the thing most likely to end the session.

Probe steps **(2)** *does a sitelink count separate a leak from a good clue* and **(3)** *what would a
firing threshold cost the feed* were not run.

---

## Commits

```
9a0e6c5  fix(s104): ship the render backend 0.15.0 split out of the library
e08723f  fix(s104): disarm JavaCPP's process-memory cap, which counts the GGUF
d494016  feat(s104): the library's scale bar, and the game speaks the device's unit
e2dec26  feat(s104): probe whether a leak-by-fame term is linked — mostly it is not
```

Next: [`session-105-kickoff`](../../plans/archive/session-105-kickoff.md).
