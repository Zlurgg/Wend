# S168 — the structured day, planned: plan-then-write, and the position probe that decides it (2026-11-26, branch `planned-day`)

> Kickoff: [`session-168-kickoff`](../../plans/archive/session-168-kickoff.md). Trial: [`planned-day-trial`](../../plans/planned-day-trial.md).
> **Output:** [`structured-day-plan`](../../plans/structured-day-plan.md). A planning session: no code, no batch.
>
> **Done:**
> - Read the kickoff's required set: the Apple verdict, `tuning-rules.md` whole, `settled.md`, the trial doc and S167.
> - Read the code the plan touches: `OpenerPins.kt`, `fm-writer.swift`, `FmWriterNarrator`, `PlaceNarrator`, and the distance bands in `Prompts.kt`.
> - Checked Apple's current guided-generation docs and the Xcode 27.1 SDK interface (a subagent; nothing run).
> - Counted coordinate coverage over S167's reach records.
> - Answered the kickoff's eight questions and wrote a draft pre-registration and the S169 build step.
>
> **Tests: 945** (29 `androidApp` + 916 Android-host), **901 Native, 899 JVM, 15 `generator`, 129 js**. **None ran this session:**
> no code changed, and every date is S166's (`2026-11-25 12:05`) or S165's (`game-rules`, `11:54`), per `tools/test_totals.py`.
>
> Next: [`session-169-kickoff`](../../plans/archive/session-169-kickoff.md), the probe and the instrument.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"whats our next session"* | restated the loaded S168 kickoff |
| 2 | *"yes"* | the plan doc |
| 3 | *"okay whats next?"* | the close, then S169; I recommended S169 be **the probe and the instrument only**, arm wiring after. The user went straight to the close, so it is a recommendation, not a decision |

## 1 · The finding the plan is built around

**A plan call is a pick from a list, and *do not ask the model to pick from a list* is a standing rule** (`tuning-rules.md`;
S105b: shuffled, 10 of 24 picks took the last slot, the rank histogram was flat). The plan goes ahead for two reasons:
- **The single-call opener already picks by position** (S163's slots 1–3; S167's Boggabilla). A plan call exposes that pick to code.
  It doesn't add one.
- **S105b was Bonsai**, so on Apple it is a hypothesis.

**So S169 measures it first: the position probe.** Plan calls only, on 12 fresh anchors, each planned in feed order and again shuffled
on the same seed. If picks follow the slot, the order is doing the choosing, and the feed-order arm is the design.

## 2 · The design, in one table (the full answers are in the plan doc)

| question | answer |
|---|---|
| Schema | exactly 3 stops by id (`anyOf` the fed ids), then a `turn` (stop id + free-text fact). No reaction field (three ask-arms, three nulls) |
| Reach | the code sorts (bands, fame within), the model picks, the code checks legs by haversine. No distances to the model (recitation). A failed plan ships: no re-ask (best-of-N) |
| Writer's feed | the three chosen lines, the fact, the weather. Not the whole menu (it would read top-down again) and not the ids |
| Fame | in candidate order within each band. S98's hold-back runs first, unchanged. The clue dedup stays keyed on output |
| Infrastructure | `fm-writer` + `AppleNarrator` schema call. `PlaceNarrator.plan` defaults to throwing (Bonsai untouched). The whole plan is recorded. A refusal falls back to the single call, counted |
| Arms | reach / feed-order / plan-on-feed-order, so the sort and the second call can be told apart |

## 3 · What the docs check found (2026-11-26)

- **Supported:**
  - `DynamicGenerationSchema(anyOf: [String])` for runtime choices, plus arrays with min/max counts.
  - `GeneratedContent.jsonString` for JSON output.
  - Constrained decoding.
  - The same `GenerationOptions`.
  - Properties generated in declaration order.
  - The schema counts against the window (`includeSchemaInPrompt`).
- **Risks named in the plan:**
  - **An Apple forum bug has `anyOf` emitting values outside its list** (thread 812501, 26.2, tool-call args), so every id is checked in code.
  - **Determinism under a schema is undocumented**, and the paired method rests on it. Re-measure it first.
  - **iOS 27 replaced `GenerationError` with `LanguageModelError`** (no `decodingFailure`), so both `describe` functions must map both.
  - A schema can't refer to earlier output, so `turn.stop` is checked by the instrument.
  - Whether a plain JSON Schema decodes into `GenerationSchema` is undocumented, so build it from parts in Swift.

## 4 · Counted on records

- **Menu coordinates in S167's reach batch: 185 of 225.** Grand Junction has 4 of 18. A plan stop without coordinates reads `unknown`,
  never reachable.
- **Distance bands are measured from the anchor, never between stops** (`withStopDistance`, `route_rows.py`'s own caveat). Legs are new.

## Carried

- From S168:
  - S169's scope is my recommendation (probe + instrument), not the user's decision.
  - Determinism of structured calls is unmeasured.
  - The `anyOf` bug's status on 27.x is unknown.
- From S167:
  - `looping` misses Baltimore's loop.
  - Far menu listings are never cut or ordered.
  - Pinless days at 35%.
  - The blind pages are unplayed.
- From S166: the prompt echo, timetable openers.
- From S164/S165: wrong-place far-pin clues; pinless suburbs as mush; clue-side recitation; back-and-forth; °C recited.
- On `main`: the clue-half arm, phone paragraphing, `post_batch_check.py`'s *Siam* false fail, the stale `ArmRails.kt:1014` comment.
