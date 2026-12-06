# Session 37 handover — Phase 2: clue refinement on E2B (bring clues up to the opener's standard)

> **Cold-pickup for a fresh implementation session.** Android PoC **Phase 1 is closed** (S36): the
> model gate swept the whole self-bundled A1 tier on-device and **E2B holds the showcase** (E4B out
> +41%, 4B undeployable, trained-1B out −54% / base-capacity content floor). **Phase 2 is the clue
> rounds** — the meatiest remaining refinement, because the openers are done (S29–S31) and the clues
> are **not**. Read first: [`session-36-trained-1b-device`](../dev-logs/sessions/session-36-trained-1b-device.md)
> (Phase 1 close) + the plan [`android-showcase-poc`](../plans/android-showcase-poc.md) Phase 2 + S32
> [`session-32-clue-round-pass`](../dev-logs/sessions/session-32-clue-round-pass.md).

## The question (and why it's genuinely unrun)

**Are the clue rounds good enough on E2B — the model that ships?** Two facts make this a real, open
session, not a re-run of S32:

1. **The clues have NEVER been measured on the current S16/S29 pipeline.** The clue cell takes the
   **opener + reserve menu** as its context, and *both changed completely* since the last clue data
   (S13.2 Probe 6): Overpass menus → S16/S28 **Wikivoyage structured menus**; plain opener → **S29
   appetite×form** opener. So every existing clue result is stale-context.
2. **S32's governing premise is void.** S32 was a *deliberately light* pass (read + one edit) premised
   on *"don't over-invest E2B clues — real tuning happens AFM-side."* There is **no AFM in the Android
   PoC**; **E2B ships**, so the clues have to be good on it. The light pass is spent; this is the real
   measure-and-refine.

**Bar:** judge clues by **whether a guesser gets closer to the place** ([[feedback-good-clue-not-no-defects]]
— a good-clue read, not a failure-mode scan), not just "no leaks / no confab." Judge content, not shape
([[feedback-judge-content-not-shape]]).

## What's already there (wired, don't rebuild)

The clue architecture is mature and lives on `app.engine` (E2B), one model:
- **`CLUE_VOICE`** persona + **6 `ClueLens`** (`Prompts.kt`): FORAGER / WATCHER / WALKER / ARCHITECT /
  LINGUIST / SOUND, each with a purpose-framed prompt (#19) + some with a `viabilityQuestion`.
- **Lens viability gate** (`ClueGate.kt`, `LENS_VIABILITY_GATE`) — the model judges yes/no whether a
  lens has material before generating (affinity-bound lenses gate; LINGUIST is always-on).
- **`MultiCandidateClueCellRunner`** (N=3, packed seeds) + **`DistinctivenessScorer`** (4-axis: menu /
  non-Latin / italic / proper-noun) — the S13.2 Probe 6 canonical selection. Also `GatedClueCellRunner`
  (single-shot) for reference.
- **Live path:** `GameSession` already prefetches clues in-game via `MultiCandidateClueCellRunner`
  (S13.3 background prefetch, serial — the LiteRT-LM one-conversation constraint).
- **S32's one fix is in:** FORAGER dropped *"who brought it"* (confabulated server identities, zero
  guess value — constrained-RAG #2) → re-pointed the third descriptor slot at *"how it was made or what
  was in it"* (#16), with a regression test. Don't redo.

## The gap to build — measure clues on the CURRENT pipeline

The runner consumes an **`OpenerFixtureSet`** (`OpenerFixture.kt`: `openerCellId`, `anchorLabel`,
`menu`, `reserveMenu`, `openerText`), and the **current fixtures are old-pipeline** (the
`MultiCandidateClueCellRunner` default `batchIdPrefix = "session-13.2-batch-probe-6-clue-cells"`). So
the harness has **opener buttons (①②③) but no clue button**, and no current-pipeline clue fixtures.

**Step 1 — build current-pipeline fixtures + a harness clue button:**
- An **E2B appetite×form opener batch already contains everything an `OpenerFixture` needs**:
  `anchor_label`, `menu` (full), `picked_items` (→ `reserveMenu = menu − picked`), and the opener text
  (`writer_attempts[picked_attempt_index].response_text`). So either **(a)** write a tiny converter
  (opener-batch JSON → `OpenerFixtureSet` JSON the runner parses), or **(b)** build the fixture set
  in-harness from a fresh ② run. **(a) is cleaner** — it reuses real openers and needs no live opener
  re-run.
- Add a **harness clue button** (mirror the `runArm` pattern in `HarnessScreen.kt`) that runs
  `MultiCandidateClueCellRunner` over that fixture set on `app.engine` (E2B) and writes a `ClueBatch`
  JSON to the device test-results dir (same path `tools/pull-results.sh` reads). Set a current
  `batchIdPrefix` (e.g. `session-37-clue-cells`).
- Source openers: an existing **E2B** appetite×form batch (e.g. an S31 `appetiteform` JSON) is fine as
  the fixture source — it's the current pipeline on the ship model. (Do **not** use the S36 *1B* batch —
  that's the rejected model.) If you'd rather have a fresh set, run ② on the **Wend_E2B** AVD first.
- **Type-balance is enforced at the menu build, not the planner** — `balanceListings`
  (`WikivoyageFetcher.kt:368`, S28 lever C) round-robins across kinds + applies `EAT_DRINK_CAP` to the
  structured listings *before the distiller*; the distiller prompt reinforces it. So the menu is
  balanced at source (the "no 5 food ones" guarantee). **But the *reserve* balance is not guaranteed** —
  reserve = `menu − picked`, so a planner that picks all the See/Do for the opener can leave a
  food-heavy residue. **Check reserve-kind balance in the batch read**, don't assume it inherits the
  menu's balance.

**Step 2 — measure the CURRENT six-lens model (baseline + diagnosis confirm; user drives the harness, [[feedback-harness-driving]]):**
- Run the clue button on **Wend_E2B** (8 anchors × 6 lenses), pull the JSON.
- **Read every viable cell with the guesser question** ([[feedback-good-clue-not-no-defects]]): would a
  guesser get closer? Grade good / generic-anywhere / bad. This is the load-bearing arbiter.
- **First job of the read: re-confirm S32's strong/weak split on fresh context** (#23 — don't carry the
  stale verdict) and the reserve-kind diagnosis below. This baseline is the A/B's control arm.

## The design hypothesis (S37's sharpened direction) — clues as non-chosen activities

**User-proposed, S36-follow-on.** Reframe a clue from "a generated sensory observation" to **"a real
non-chosen activity, surfaced as an alternative path"** — *"I didn't make it to the slate mines today,
but I want to go back."* The raw mechanism is **already half-built**: clues already consume
`reserveMenu = menu − pickedItems` (`GameSession.kt:284`). The shift is in *what the clue does with it*:
narrate a real, named reserve item rather than invent a sensory detail.

**Why it's principled, not just neat:** it's constrained-RAG (#2) applied to clues — the same discipline
that makes the openers work. It gives both clue requirements **for free**: novel-by-construction
(reserve ≠ opener) and locale-grounded-by-construction (Wikivoyage named feature, not model-knowledge).
The viability gate becomes **deterministic** — no reserve item of this kind → no clue (the user's "no
activities → no clues, that's fine"), replacing the model-judged `LENS_VIABILITY_GATE`.

**The reserve-kind diagnosis (this is the load-bearing finding):** map each lens against *does it
correspond to a real reserve item kind?* (reserve = menu = Wikivoyage **See / Do / Buy / Eat / Drink**
listings) — and the six split **exactly along S32's strong/weak line, which explains the split**:

| Lens | Reserve-groundable? | S32 verdict | Why |
|---|---|---|---|
| **FORAGER** | ✅ Eat/Drink | strong | a real food item is a real clue |
| **ARCHITECT** | ✅ See (buildings) | strong | a real landmark is a real clue |
| **WALKER** | ⚠️ sort of | strong | its strength was naming *passed features* (See items), **not** the transit its prompt asks for |
| **WATCHER** | ❌ no "people" item | weak | forced to **invent** → "man in a dark coat" |
| **LINGUIST** | ❌ no "script" item | weak | forced to invent → often fails to write the chars |
| **SOUND** | ❌ no "sound" item | weak | forced to invent → "distant clang" |

The strong lenses were strong *because they were already half-doing constrained-RAG*; the weak ones have
**no corresponding menu item** (people / script / sound are *attributes* of being there, not listings),
which forces generation — exactly the S32 weakness. Same lesson as the S32 FORAGER "who brought it"
fix, generalised across all six: **don't ask for what isn't in the material.**

## Per-lens verdicts (decide on the read, #23 — not pre-committed)

**We have the opener-persona experience to draw on directly** — S29/S30/S31 developed appetite-personas
at the opener and the lessons transfer: persona = appetite/attention-domain, **never tone**
([[project-persona-voice-only]]); an appetite/lens **bites IFF it forces a non-default action** and
collapses when it overlaps the model's default mode (#12/#4 — the S29 Watcher→Talker recut is the
template here); steer by *foregrounding the real*, never by demanding invented incident (E2B
confabulates when pushed). Apply that same discipline to the lenses:

- **FORAGER, ARCHITECT — keep, sharpen into pure reserve-selectors.** FORAGER already directs from the
  reserve + has a viability question; give ARCHITECT the same. Add the deterministic gate. Minimal
  change; these are the wins.
- **WALKER — rethink; it's miscategorised.** Its prompt asks for *route/transit* (which **confabulates**
  — [[project-transit-confabulates-e2b]], S30's hallucinated bus #13), but its S32 strength came from
  *naming passed features*. Re-point it at "a place you passed / didn't stop at" grounded in a reserve
  See/Do item, and **drop the transit ask** → it becomes an alternative-activity lens.
- **WATCHER / LINGUIST / SOUND — the three with no reserve home. The decision to *measure*, and they're
  not equal:**
  - **SOUND** — lowest ceiling, weakest (sound rarely locates a place). **Drop candidate #1.**
  - **WATCHER** — weak average, but *clothing* occasionally lands (thobe, fedora) and its invented
    *person* is fine (the clothing is the clue, unlike Forager's noise-valued bringer — don't strip the
    person). **Drop, or demote to a generative fallback** when reserve is exhausted.
  - **LINGUIST** — weak *average* but **highest ceiling**: script ≈ region, orthogonal signal *no
    reserve item can supply*. The one place pushing the model to generate earns its keep. **The keeper
    of the three** — if it can be made to reliably write the characters (constraint-shaped #16, not an
    example list — the 5h recovery doesn't hold).

**The A/B (Step 3, after the baseline read):** reserve-grounded alternative-activity lenses (FORAGER /
ARCHITECT / WALKER-repointed) **+ LINGUIST retained as the one high-value generative lens, SOUND
dropped, WATCHER on probation** — vs the current six-lens model (the Step-2 control). Decide per-lens
on the guesser-question read.

## Principles / constraints (don't relitigate)

- **#2 constrained-RAG** — don't ask a lens for what isn't in the menu (the S32 Forager lesson; it
  invites confabulation). Conditions, not example lists (**#16**).
- **Answer-leak definition** ([[feedback-answer-leak-definition]]) — **named features are clues, not
  leaks.** Naming *Dung Gate* / *sarde in saor* / a real venue is the clue; a blanket "don't name
  landmarks" would strip the very signal. Only a place *famous enough to resolve without knowledge* is
  a giveaway, and that's player-relative. **Don't add a name-stripping directive.**
- **#23 measure-first** — no prompt commit on N=1; the read across the batch is the signal.
- **One model (E2B), all prompts; no output suppression** — prompt-side directives only (#22). Display
  prose is raw model output.
- **Don't change the *voice* — change the *lenses*.** All six lenses share one voice (`CLUE_VOICE`),
  and per [[project-persona-voice-only]] we never tune voice (it's the output). The lenses are
  attention-domains; the reframe pushes them *further* from voice (pure reserve-kind selectors), not
  toward it. `CLUE_VOICE` stays as is.
- **Naming overlap to stay conscious of:** the *opener* appetite-crew (Forager/Talker/Rambler/Magpie/
  Time-digger, S29) and the *clue* lenses both contain "Forager" and converge conceptually under the
  reframe ("what kind of thing does Pip surface"). Different mechanisms (opener appetite biases
  planner-pick + writer-foregrounding; clue lens selects/shapes one observation) — don't merge blindly,
  but a shared *kind* vocabulary is the eventual tidy.
- **Guesser-eval is explicit-only** ([[feedback-guesser-eval-explicit]]) — the real arbiter
  (Claude/agent guessers over the openers+clues) is agent/billing-heavy; **do not run it without an
  explicit user ask.** The cheap human good-clue read is the default.

## Env

- **Run on Wend_E2B** (the ship model) — *not* the Wend_1B AVD (rejected S36). If reusing the existing
  E2B AVD, confirm the harness header reads `model=Gemma 4 E2B IT` before running. Build/tests green at
  close.

## What this session is NOT

- Not Phase 3 (game integration — wire the appetite×form opener + refined clues into the playable loop;
  the game is baseline-config, see `GameSession.kt:249–259`). That's next.
- Not re-opening the model gate (Phase 1 closed — E2B).
- Not the iOS/PCC track (parked on the entitlement grant).
- Not a heavy clue rewrite for a bigger model — E2B ships; tune for E2B.

## Read-first

- `androidApp/.../harness/Prompts.kt` — `CLUE_VOICE`, `ClueLens` (the 6 lens prompts + viability
  questions), `CLUE_LENSES`, `buildClueCellUserMessage`, gate user message.
- `androidApp/.../harness/MultiCandidateClueCellRunner.kt`, `ClueGate.kt`, `DistinctivenessScorer.kt`,
  `ClueCellScorer.kt`, `ClueBatch.kt`, `OpenerFixture.kt` (the fixture shape to build).
- `androidApp/.../harness/HarnessScreen.kt` / `HarnessActivity.kt` — the `runArm` button pattern to
  mirror for a clue button; `tools/pull-results.sh` (pull+delete).
- `androidApp/.../game/GameSession.kt:284` — `reserveMenu = menu − pickedItems` (the alt-activity raw
  material); `:308` — how the live path constructs the clue runner (reference).
- `androidApp/.../harness/WikivoyageFetcher.kt:368` — `balanceListings` + `EAT_DRINK_CAP` (where
  type-balance is enforced — menu build, not planner; the reserve-balance caveat).
- S32 dev log (the weak-lens read + the Forager fix), S31 (the opener floor vectors clues echo).
- Principles: #2, #16, #19, #23; [[feedback-good-clue-not-no-defects]], [[feedback-answer-leak-definition]],
  [[feedback-judge-content-not-shape]], [[feedback-guesser-eval-explicit]], [[feedback-harness-driving]],
  [[feedback-ai-driven-choices]].
