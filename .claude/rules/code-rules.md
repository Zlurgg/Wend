---
paths:
  - "**/*.kt"
  - "**/*.kts"
  - "**/*.swift"
  - "**/*.js"
  - "**/*.html"
  - "**/*.css"
---

# Standing rules — on the code

Moved out of `CLAUDE.md` (housekeeping, 2026-12-07) so they load when code is touched, not in every
context. They are still part of the one standing-rules list: **do not re-litigate**. Evidence for each is
in [`lessons.md`](../../docs/notes/lessons.md) under *On the code*.

- **A constant tuned against one front-end's render is wrong on the other** — the 12-px flag needs iOS's blur to cover anything; Android had the width and none of it and shipped a legible flag (S126 → S128).
- **A camera box from raw `min`/`max` cannot cross the antimeridian** — a 2,200 km miss framed as 544° (S125).
- **Store structured data structurally** — terms joined and split on `", "` corrupt `Washington, D.C.`, the one anchor the field exists for; a join is a display format (S127).
- **A verdict must separate the rung from the distance** — a wrong country is wrong at any distance, and a positive distance phrase beside it gets read as the verdict: *"Oh, you're right"* (S123).
- **A win line must not claim more precision than the win had** — four wins at 14–18 km were told *"exactly where I went"* (S123).
- **An HTML entity is text to the model** — `10&nbsp;km` was fed, copied and served; decode at the fetch (S123).
- **A fallback promoted to the only path inherits the primary's guarantees** — the page's stock verdict lines skipped S123's ladder-first, which lived in the model's prompt: *"So warm!"* for a wrong country (S143).
- **A proxy that holds by a timing accident stops when you fix the timing** (S98).
- **Making a stub real can open a hole its speed was hiding** (S97).
- **A structure safe because only one case exists stops being safe at the second** (S99).
- **A check scoped to the wrong set reports red on a healthy build** (S99, twice).
- **An image channel fails invisibly** — no text counter has anything to scan; `?width=` or an empty bubble (S108).
- **A UI label built from a rung's `name` prints the answer** — the question lives on the kind (`RungKind.huntingQuestion`, S114).
- **A second hand-written copy is a second chance to pick the wrong field** — shared projection, not a per-platform one (S114).
- **A dropped guard is a port defect with nothing left to compile** — read the source for its reasons, not its behaviour (S111→S115).
- **An enumerated list of surfaces is only as good as what was put on it** — a mechanic in an argument list is not a view (S115).
- **Dead-code elimination is not a leak check** — Kotlin/Wasm kept all 44 top-level `const val String`s whether referenced or not; grep the bundle, and keep the method out of the page's module by structure (S137).

## True across routes (moved from CLAUDE.md's *three routes*)

**True across routes:** Bonsai is GPU-first on Adreno OpenCL, and **`-PwendOpencl` failure is silent**
(a bundled `libOpenCL.so` shadows the vendor driver ⇒ CPU at ~1/3 speed) — **read the reported backend
on a device run, never infer it** (S75). **LiteRT-LM and MediaPipe are gone** (S80) — never reach for
`tasks-genai` or `litertlm-android`. `AppleNarrator` is a **Swift class conforming to the exported
`PlaceNarrator`**; the `expect/actual` set is `Log`, `foldDiacritics`, `currentDeviceInfo`,
`deviceUsesMiles`, `getPlatform`, and that is the whole list (S111) — **since S140 a new one in `shared` owes
Android, iOS and JVM actuals; `deviceUsesMiles` lives in `game-rules`, which owes js as well.**

**An agentic arm meets main at one point (S190, `agentic-seam`):** `GameSession(dayFeed: DayFeed?)`, built by `dayFeedFor(rails, …)`;
null is main, and `GameSession` reads no `ArmRails.agentic*` flag. A new arm is a new `DayFeed`, and a platform's list source is a
`PlaceSource` (`MapKitPlaceSource` on the host): a second platform implements it, never forks the arm.
