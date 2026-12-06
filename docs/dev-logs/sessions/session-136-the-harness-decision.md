# S136 — THE HARNESS DECISION: APPLE RUNS ON THE MAC, AND WEND GOES WEB AS KMP

> **Planning only, no code.** Tests unchanged: **823** (29 `androidApp` + 794 shared), **782 on Native**.
> Output: [`web-generator-kmp`](../../plans/web-generator-kmp.md). Next:
> [`session-137-kickoff`](../../plans/archive/session-137-kickoff.md) — the feasibility checks F1–F7.
> S136b (Bonsai on its own opener rail) ran in parallel on `main` and owns its own record.

---

## 1 · Step zero — Apple's model on THIS Mac (macOS 27.2, build 26B123)

`tools/fm-probe`, built in the scratchpad:

- `avail` → **AVAILABLE**, `isAvailable = true`.
- `replay` on S133 `arm-apple/game-20261102-192344-chapel-hill.json` (sys 923 + user 5,367 chars) →
  **OK, 5,395 ms, 531 chars**, no refusal, no guardrail text, in register.
- **Same model as the S133 sim batch, probably:** the Mac output's first two sentences are
  word-for-word the recorded iOS 27.1 sim attempt (seed 307527); `replay` is unseeded, so the
  divergence after that is expected. **Not proven** — F5 re-runs it seeded.
- Incidental, n=1: that record's prompt carries *City Garage Yard and Fire Drill Tower* — **Durham,
  14.0 km** from the Chapel Hill anchor — and both runs took it as a stop. The S135 off-anchor-stop
  defect again; not a finding on one instance.

## 2 · The decisions (user)

1. **The web game's content is a recurring batch, and the harness should be simple** — *"if we are
   going to do it as a batch that runs to add more games every so often which one is best? I think we
   harness it and keep it simple."* The sim harness was rejected for this job: Xcode + booted sim per
   run, one host-OS model break already (S132), and Apple-only.
2. **The app and the web game are two separate things** — *"we don't gain anything from having an app
   if all it is for is generating game content for the web version."* The app stays the bench.
3. **No separate repo — KMP extends to the web** — *"we do it as kmp extend the project to web as well
   as android and ios … it keeps us in the same shape with a shared backend."*
4. **Session order** — *"plan in this one, handover and do checks in the next; then plan the web part
   of the kmp; then implement it."*

## 3 · What the plan says (the plan is the record; this is the index)

- **`shared` gains `jvm()`** (host generator) and **a web target** (the page's game rules). `jvm()`, not
  the kickoff's `macosArm64()` option, because `shared` already runs on a host JVM in `androidHostTest`.
- **One writer seam** `(system, user, seed) → text`: Apple via a Swift CLI over FoundationModels,
  Bonsai via mainline `llama-server` on the Mac (the sibling clone at `~/StudioProjects/llama.cpp` has
  `GGML_TYPE_Q1_0`; the app's JNI already builds against it).
- **The web target replaces `web-game-and-site` §6.3's hand-ported JS scoring** — the compiled Kotlin
  instead of a second copy. The page stays plain HTML + MapLibre (native front-end per platform, S114).
- **The public repo still receives output only**; a grep for prompt/persona strings on the bundle is
  a pass condition (F3), not an assumption.
- **The checks run in a worktree** — the throwaway exception, said out loud — because S136b had
  uncommitted engine changes on `main` and a build under it.

## 4 · What did not happen, and is carried

- **G3, the review read of Apple's 15** — not started. Carried; independent of the harness.
- **The off-anchor stop** — not sized. Carried; size it on the corpus before any fix.
- **The writer** — Apple stands unless S136b comes back ≤ 1 combined broken of 15 (S135's rule).
