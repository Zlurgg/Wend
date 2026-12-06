# Session 86 — the rails come out, and the control was never held

**Date:** 2026-08-13 · **Branch:** `main` · Plan: [`session-86-rails`](../../plans/archive/session-86-rails.md)
Results + tables: [`session-86`](../../test-results/session-86/) · `~/StudioProjects/quant-spike/out/pair_s86.md`

## What the session was for, and what it became

The plan was one narrow arm: scope the town ban so a listing's name is explicitly permitted, read it
against S84's baseline, decide. Mid-session the user widened it — *"strip out all the tuning that was
for E2B; it's not relevant to Bonsai and is actively hindering us… simple is better, let the model do
the work"* — and the session became a **de-E2B subtraction arm**.

It then produced a finding neither version of the plan was looking for.

## THE HEADLINE — every "place-matched A/B" this arc has run was not menu-matched

`WikivoyageFetcher.kt:92` drew **a fresh `Random.nextInt()` per fetch** and balanced the listing menu
with it, so replaying an anchor re-drew *which listings it fed*.

| comparison | anchors | identical menus |
|---|---|---|
| S86 v9 vs v11 | 9 | **0** |
| S84 arm A vs arm C | 10 | **0** |

Quirindi's two arms shared an anchor and almost no stops — `Royal Theatre` / `Burning Mountain Nature
Reserve` against `Quirindi RSL Golf Club` / `Quirindi Swimming Centre`. Same place, different day out.

**This is fatal for naming specifically**, which is the axis those A/Bs were read on and the one thing
already known to be a data property rather than a prompt property ("it tracks the listings drawn").
The pairing removed *place* variance and left *listing* variance untouched, while the read assumed
both were controlled. It reaches backwards: S83's arm B and S84's arm C were compared the same way.
Neither rejection flips — B went on prompt-token cost (menu-independent), C on a null, and menu noise
pushes toward nulls — but "we checked and it did nothing" was weaker than it read.

**The seed was vestigial.** It existed to vary what *the distiller* saw; S80 deleted the distiller
("the menu IS the balanced listings. No model round"). **Fixed:** `seed = title.hashCode()`.

## What the run established — three E2B rails removed, nothing worse anywhere

Held-out anchors (a fresh capture, drawn *after* the changes were designed — the user's call:
*"fresh ones… we judge them independently so as not to get fixated on the shape of one set of data"*).

| axis | v9 | v11 |
|---|---|---|
| `next_day` (rail removed) | 0/27 | **0/30** |
| judgement words (ban removed) | **`great` ×2** | **none** |
| **ends_clean** | 13/27 (48%) | **23/30 (77%)** |
| clean | 12/27 | 16/30 |
| latency / attempt | 55.5 s | **40.7 s** |
| prompt tokens | 1,293 | 1,226 |
| sign / plaque sentences | 17 | **7** |
| **ungrounded quoted inscriptions** | **10** | **3** |

Three rails subtracted, all E2B-era, each measured before removal on the 60 recorded S84 candidates
and confirmed after on unseen anchors:

1. **`never write "the next day"`** (E2B S66) — fired 0/60 before, 0 on four paraphrases; 0 after.
2. **`never judge it ("lovely","amazing","the best")`** (E2B S66) — 0/60 before, and 0 for eleven
   *unbanned* synonyms, with controls firing normally. **Worse than inert:** the arm *with* the ban
   emitted `great` twice; the arm without emitted nothing.
3. **`Signs here are in X. You may show the real words on signs`** (E2B S66) — the harmful one. We fed
   **no sign text at all**, so the invitation could only be met by invention: 21 sign sentences in the
   S84 records, 8 of 9 quoted inscriptions fabricated — invented slogans (`Golf & Green`,
   `Cold Brew, 100% Real`), an invented street address on a signboard (`Waldstraße 12 – Einkaufsraum
   für alle`), and an invented street corner naming streets from **the wrong district of the right
   city** (Rue des Abbesses, Montmartre, on a Paris/10th anchor). That is a **false pin** — the same
   failure class S84's guesser-eval found paraphrase producing.

**The transferable prompt lesson.** The judgement ban began as a *stance* ban on E2B — "never a
verdict **on it**", examples framed as utterances (*"it was lovely"*, *"a good meal"*). S70's
compression to three bare quoted words turned it into a **vocabulary** ban, so a fed description
reading *"One of the best new bakeries"* contained a forbidden *string* and the whole line looked
unusable. A rewording silently converted a prompt rule into a data filter.

## What it did NOT establish

**Naming — void.** town-trapped 19% → 15%, `no-desc` control 17% → 16%, clean flat, 5 of 9 anchors
down. Against a 6pp target effect and unquantified menu-draw variance this distinguishes nothing.
**The scoping half of v11 is unmeasured** — kept because it costs nothing observable, not validated.

Also unmeasured and riding along: dropping `Open on something other than the place name` from the
task, and dropping the user message's duplicate town ban.

## Two harness defects found and fixed

- **The menu seed** (above).
- **A cancellation race that ate an anchor.** `record` is one shared field. A cancelled `startNewGame`
  caught `CancellationException` in its generic `catch (t: Throwable)` and called `finalizeRecord`,
  which wrote *the replacing run's* builder as `ABANDONED_PRE_OPENER` with zero attempts and nulled
  the field; the batch's own finalize then found null and wrote nothing, reporting 9/10 with no error.
  Kathmandu's v9 opener was generated and lost. `runBatch` had always guarded this; `startNewGame`
  had not. **Fixed** with the same guard. First diagnosis (a session-id collision) was wrong — the
  two games started 25 s apart — and the stub's `started_iso` is what distinguishes the hypotheses.

## The human read

Quirindi, v9 (named 1/18) invented two shop signs, a lavender flavour and a 5,500-year number, and
gave a guesser nothing to work with. v11 on the same anchor (named 4/18) wrote Chaffey Dam, the
Quirindi RSL Golf Club, Who'd A Thought It Lookout and the Peel River valley — real, findable pins —
in the same voice, with the same texture. **The atmosphere did not die when the fabrication did.**

The counterweight: Sheki v11, the richest and best-named opener of the batch, ran off the end at
*"I saw the Silk Factory at"*. `ends_clean` is partly measuring budget exhaustion, so the openers that
name most are the ones most likely to be guillotined at 400 tokens — a concrete argument for the
deferred `@600` run.

## Method change adopted (user, S86-close)

**Stop re-running a fixed anchor set; draw fresh anchors and judge each run independently**, so we
don't fixate on the shape of one draw. Consequence to hold: the surviving error bar is the
between-draw floor (~20pp on naming at n=10), not the ±2–3 that pairing bought — so **naming is not
readable at this n**, which is what the standing rule already said. The axes that survive independent
judgement are termination, fabrication, leaks, and the human read.

Instruments: `pair_s86.py` (off-repo) — per-anchor deltas, slice cuts with an in-experiment control,
and a fabrication axis that separates quoted inscriptions (a claim about the world) from italics (a
register choice). A first version conflated the two and over-counted v11's residual fabrication
threefold; a second used a wider judgement word list than the prompt bans and produced a striking
`0/21` that was pure artefact. Both were caught before they reached a conclusion.
