### Session 27 — product form-set re-cut + the menu-gate finding (planning)

**No device run, no host work.** A code change (the form-set re-cut) + analysis of the S26 ④
long-more run + the surfacing of the *real* gate (the activity menu), closed with a plan for the
menu rework. Read-first: [`session-27-opener-form-product-set`](../../handovers/session-27-opener-form-product-set.md),
plan: [`activity-menu-distiller-rework`](../../plans/activity-menu-distiller-rework.md).

#### ④ variety dip — confirmed (S27 task 1)

Computed per-anchor opener word-overlap for the ④ (LONG + more material, planner picks 6–8) run
vs the S26 short form-rotation: **short-formrot 0.141 → ④ 0.171** (lower = more varied), and ④ even
dips *below* the fixed-writer baseline (0.165). Mechanism confirmed: both runs have a fixed 8-line
menu; ④ picks **6–7 of 8** → 1–2 item reserve → the days converge. So the ④ "more clues" route is
real (invention collapsed, grounding up — S26) but **kills per-day variety at an 8-line menu**.
"More clues *and* keep reserve" is impossible without a richer menu. → the menu is the unblock.

#### The product form-set re-cut (S27 task 2; done in code, parked)

The pilot's 6 forms proved CONTROLLABILITY; the product opener is a *story of a day* — so each form
is re-judged story-or-not ([[feedback-form-set-story-not-test]]):
- **Kept** (reliable story registers, full clue density): **CHRONO** (spine), **NOTEBOOK** (terse
  diary fragments — product-length reads tied a named stop to each fragment), **SNAPSHOTS** (titled
  moments).
- **Dropped: LIST** — a numbered enumeration is not a story (and at length it pads by *inventing*
  items, the constrained-RAG #2 failure). Its testing job is done.
- **Replacement candidates** (story-preserving tellings, wired as hypotheses for the on-device
  obedience check + gated guesser-eval to cut — not pre-judged): **REVERSE_CHRONO** (same clues,
  reversed order = maximal telling-variety, zero clue loss) and **THROUGH_THREAD** (the day along
  one thread). Obedience risk flagged: S22 found reverse/hold-a-moment coin-flip even at 4B
  prompt-only, so a candidate that collapses to CHRONO half the time buys no variety and drops.

`OPENER_FORM_SHAPES`/`OPENER_ROTATION_FORMS` updated in `Prompts.kt`; `:androidApp:compileDebugKotlin`
green. The `FormRotationRunner` pilot LIST is a separate controllability rig — untouched.

#### The real gate: the activity menu (user-surfaced)

The user redirected upstream: the opener's quality + variety are gated by the **activity menu**,
not the writer. Traced it — the menu is decided by two model rounds, **both the shipped E2B**:
1. **distiller** (`WIKI_DISTILL_SYS`, `WikivoyageFetcher.kt`) — "6 to 8 things" from a weighted
   article slice, **live every play, fresh seed, not cached**, capped at `maxMenuLines = 8`;
2. **planner** (`OPENER_PLANNER`) — picks 3–5 of the 8.

Correction to the user's "ran on a previous model" hunch: the distiller **does** re-run live — but
on **E2B, the small model** (only the *raw article text* is cached, 7-day TTL, variance-neutral).
Same conclusion: the small model is the gate. The S26 menus are largely strong (Banksy, York
Minster, Shambles, Jorvik, Tate St Ives, Hepworth, Llechwedd Slate Mines) but show fixable defects:
**category over-pull** (Snowdonia = 6 railways of 8, Snowdon-the-mountain absent — a direct cause of
the landmark-monodominant variety collapse), **junk** ("Bristol Blue A3 tourist maps", "Ride
Cornwall Ranger" bus ticket, "1 Bristol Blue Glass" leaked listing number), and the **8-line cap**.

#### Two constraints locked (user decisions)

1. **One model, all prompts, always.** Distiller + planner + opener writer + clue cells + lens gate
   all run on the single `app.engine` — verified in code (the product/game path uses `app.engine`
   throughout; the only second engine is `HarnessActivity.pilotEngine`, the controllability A/B rig,
   not the product loop). No mixed-model (no big off-device distiller + small narrator). If a bigger
   model is ever wanted, the *whole pipeline* moves to it.
2. **Menu organic + uncached per play.** The activity list is re-distilled live each play with a
   fresh seed → per-play activity variance + zero-setup new anchors (a new label resolves live on
   first use). The quality lift must live inside this live round — no precomputed/bundled lists.

#### Output + next

The menu-quality rework is planned (not coded — planning session,
[[feedback-session-separation]]): [`activity-menu-distiller-rework`](../../plans/activity-menu-distiller-rework.md)
— lift menu quality inside the one-model live distiller round via (A) distiller prompt
(spread-across-kinds, drop junk, conditions-not-examples #16), (B) section-weighting rebalance
(input-side, structural), (C) `maxMenuLines` 8→~12–14 (within the 4096-token context cap), (D)
planner pick-hint to enable "more clues + keep reserve". Arbiter = re-run opener A/B on improved
menus → menu read + variety + gated guesser-eval. The honest risk (if spread-across-kinds doesn't
break the railway pull at E2B, the menu gate is model-capacity-bound — a breakpoint-map data point)
is itself a finding. Form candidates + guesser-eval compose into the same A/B.
