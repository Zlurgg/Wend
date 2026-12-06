# Session 28 handover — implement the activity-menu rework (the real gate)

> **Implementation session.** S27 found (user-confirmed) that the gate on opener quality + variety
> is **upstream of the writer**: the *activity menu*. The full design is already written —
> **[`activity-menu-distiller-rework`](../plans/activity-menu-distiller-rework.md) is the spec;
> read it first.** This handover is the cold-pickup orientation, not a re-statement.

## The architecture (3 prompts, one model)

The opener is **3 model rounds, all on the single `app.engine`** (verified in code; the only second
engine is the pilot controllability rig, not the product loop):
1. **distiller** — get material → a menu of distinctive, recognisable things.
2. **planner** — pick *a day* from the menu.
3. **writer** — write it.

Code does *structure* (fetch / parse / type-balance / cap); the model does every *semantic* call
(distinctiveness, day-coherence, prose). Three jobs, kept separate.

## Locked constraints (do not relitigate — user decisions, S27)

1. **General framework, no one-offs.** Every lever is a general rule for *any* anchor. No
   place→article map, no per-place weights, no hand-listed junk tokens. The spike's places were
   probes for the mechanism, nothing more. (Plan principle 0.)
2. **One model, all prompts, always.** Distiller + planner + writer (+ clues + gate) on the same
   model. No mixed-model (no big off-device distiller + small narrator). A bigger model = the whole
   pipeline moves, not one round.
3. **Menu organic + uncached per play.** Re-distilled live each play with a fresh seed → per-play
   variance + zero-setup new anchors. The lift stays *inside* the live round; no precomputed/bundled
   lists. (Only the raw article text is cached — variance-neutral; keep it.)
4. **Match output to material — flexible length.** Length + pick-count are **outputs of the
   material, never inputs.** Rich place → longer, fuller day; quiet place → honest short day. Never
   pad/invent to hit a target (the ④/long-form failure). The richness floor is accepted; variety
   for thin places comes from the *telling* (form rotation), not from manufacturing activities.

## What to build (levers — full detail in the plan)

In sequence: **0** resolve to the most-specific destination article (kills category-aggregation
bias; uses Wikivoyage's article-type/status template as the signal) → **A** fetch *structured typed
listings* not prose (spike-decided; multi-line `{{listing}}` parse; enables structural type-balance
+ count-cap, less junk) → **C** type-balance + Eat/Drink count-cap on the typed list (supersedes the
prose char-weighting) → **B** distiller prompt (spread-across-kinds, prefer-distinctive-don't-over-
drop, return-up-to-N-not-fixed, keep names; #16 conditions) → **D** `maxMenuLines` = ceiling not
target, raise ~12–14 (mind the 4096-token cap) → **E** planner picks *what fits a day* (flexible
count) + writer writes natural length (drop the hard 150–280 band) + measure planner pick-variance.

## Measurement (the arbiter)

1. **Isolate the menu first:** fixed-form (CHRONO-only) **old-menu vs new-menu** run — else
   form-rotation confounds menu-driven variety (#23).
2. Full opener A/B (baseline / form-rotation) on improved menus, 8 anchors × repeats, emulator,
   **user drives** ([[feedback-harness-driving]]).
3. Read ([[feedback-judge-content-not-shape]]): category-domination down? junk gone? **length tracks
   material** (rich→long, thin→short, no padding)?
4. Variety (same overlap calc as the S26 doc, form held constant for the isolated run).
5. **Gated guesser-eval** ([[feedback-guesser-eval-explicit]]) — **explicit go only**; final arbiter
   of whether improved menus help the median guesser's ladder-climb.

## Carried-forward / done (don't redo)

- **S27 form re-cut is in code, compiles, parked:** dropped LIST; kept CHRONO/NOTEBOOK/SNAPSHOTS;
  added REVERSE_CHRONO + THROUGH_THREAD as candidates in `OPENER_FORM_SHAPES`/`OPENER_ROTATION_FORMS`.
  Still need an on-device obedience check + the gated guesser-eval to cut — **composes into the same
  opener A/B** as this menu rework. Form rotation is the variety source for thin places.
- **Spike done (S27, read-only):** anchor→article specificity is the dominant variety lever;
  structured typed listings are cleanly parseable + cleaner than prose (→ adopt); a genuine richness
  floor exists and is accepted.
- **④ result:** raising the word target without material just buys invention / self-capped padding —
  *why* the philosophy is "write to material, flexible length," not "force longer."

## What S28 is NOT

- Not pilot training / the model fork (E2B vs bigger vs hosted) — this rework is model-agnostic and
  portable. (If spread-across-kinds doesn't bite at E2B even on a clean typed list, that's a
  breakpoint-map data point, not a reason to swap mid-session.)
- Not the deferred district/neighbour widening (floor accepted for now).
- Not the physical-device latency run / <300 MB int4 lever (deferred, unchanged).

## Read-first

- **[`activity-menu-distiller-rework`](../plans/activity-menu-distiller-rework.md)** — the spec.
- `androidApp/.../harness/WikivoyageFetcher.kt` — resolution (`searchArticleTitle`/`nearestArticleTitle`),
  `WIKI_DISTILL_SYS`, `buildWeightedSlice`/`splitSections`, `maxMenuLines`, `WikivoyageClient.extract`
  (the `prop=extracts` call to replace with structured listings).
- `androidApp/.../harness/TwoStageOpenerRunner.kt` + `Prompts.kt` — planner/writer plumbing
  (`buildOpenerPlanUserMessage` pickHint, `buildOpenerWriteUserMessage` lengthBand/form).
- `androidApp/src/test/.../WikivoyageFetcherTest.kt` — parse tests (will change with structured A/C).
- S27 dev log: [`session-27-form-set-and-menu-gate`](../dev-logs/sessions/session-27-form-set-and-menu-gate.md).
- Principles: #2 constrained RAG (the load-bearing one — never demand more output than material),
  #16 conditions-not-examples, #23 measure-first, [[feedback-ai-driven-choices]],
  [[feedback-judge-content-not-shape]], [[feedback-guesser-eval-explicit]].
