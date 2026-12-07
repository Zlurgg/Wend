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
context. They are still part of the ONE standing-rules list: **do not re-litigate**. Evidence for each is
in [`lessons.md`](../../docs/notes/lessons.md) under *On the code*.

- **A CONSTANT TUNED AGAINST ONE FRONT-END'S RENDER IS WRONG ON THE OTHER** — the 12-px flag needs iOS's blur to cover anything; Android had the width and none of it and shipped a legible flag (S126 → S128).
- **A CAMERA BOX FROM RAW `min`/`max` CANNOT CROSS THE ANTIMERIDIAN** — a 2,200 km miss framed as 544° (S125).
- **STORE STRUCTURED DATA STRUCTURALLY** — terms joined and split on `", "` corrupt `Washington, D.C.`, the one anchor the field exists for; a join is a display format (S127).
- **A VERDICT MUST SEPARATE THE RUNG FROM THE DISTANCE** — a wrong country is wrong at any distance, and a positive distance phrase beside it gets read as the verdict: *"Oh, you're right"* (S123).
- **A WIN LINE MUST NOT CLAIM MORE PRECISION THAN THE WIN HAD** — four wins at 14–18 km were told *"exactly where I went"* (S123).
- **AN HTML ENTITY IS TEXT TO THE MODEL** — `10&nbsp;km` was fed, copied and served; decode at the fetch (S123).
- **A FALLBACK PROMOTED TO THE ONLY PATH INHERITS THE PRIMARY'S GUARANTEES** — the page's stock verdict lines skipped S123's ladder-first, which lived in the model's prompt: *"So warm!"* for a wrong country (S143).
- **A proxy that holds by a timing accident stops when you fix the timing** (S98).
- **Making a stub real can open a hole its SPEED was hiding** (S97).
- **A structure safe because only one case exists stops being safe at the second** (S99).
- **A check scoped to the wrong set reports red on a healthy build** (S99, twice).
- **AN IMAGE CHANNEL FAILS INVISIBLY** — no text counter has anything to scan; `?width=` or an empty bubble (S108).
- **A UI LABEL BUILT FROM A RUNG'S `name` PRINTS THE ANSWER** — the question lives on the KIND (`RungKind.huntingQuestion`, S114).
- **A SECOND HAND-WRITTEN COPY IS A SECOND CHANCE TO PICK THE WRONG FIELD** — shared projection, not a per-platform one (S114).
- **A DROPPED GUARD IS A PORT DEFECT WITH NOTHING LEFT TO COMPILE** — read the source for its REASONS, not its behaviour (S111→S115).
- **AN ENUMERATED LIST OF SURFACES IS ONLY AS GOOD AS WHAT WAS PUT ON IT** — a mechanic in an argument list is not a view (S115).
- **DEAD-CODE ELIMINATION IS NOT A LEAK CHECK** — Kotlin/Wasm kept all 44 top-level `const val String`s whether referenced or not; grep the BUNDLE, and keep the method out of the page's module by structure (S137).

## True across routes (moved from CLAUDE.md's *three routes*)

**True across routes:** Bonsai is GPU-first on Adreno OpenCL, and **`-PwendOpencl` failure is SILENT**
(a bundled `libOpenCL.so` shadows the vendor driver ⇒ CPU at ~1/3 speed) — **read the reported backend
on a device run, never infer it** (S75). **LiteRT-LM and MediaPipe are gone** (S80) — never reach for
`tasks-genai` or `litertlm-android`. `AppleNarrator` is a **Swift class conforming to the exported
`PlaceNarrator`**; the `expect/actual` set is `Log`, `foldDiacritics`, `currentDeviceInfo`,
`deviceUsesMiles`, `getPlatform`, and that is the whole list (S111) — **since S140 a new one in `shared` owes
Android, iOS and JVM actuals; `deviceUsesMiles` lives in `game-rules`, which owes js as well.**
