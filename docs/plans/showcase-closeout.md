# Plan — showcase framing + close-out roadmap (the "call it done" anchor)

> **Captured 2026-06-29 (post-S36), as the standing close-out plan.** After Phase 1 of the Android PoC
> closed on stock E2B, the user raised the right strategic question: *if we ship a stock model
> prompt-only, what value does the work bring — and are we showing enough?* This doc is the answer made
> durable: how to **present** the whole body of work so the value is the headline, and a **roadmap to
> "done"** with the finish line made explicit. It does not change the technical direction — it frames
> what already exists and sequences the close-out.

## The core repositioning (the one move)

The headline is **not** "I built an on-device AI game." It is:

> **"How to put AI on a phone for a narrative product — the framework, the boundary map, and a working
> proof."**

And the stock-model fact is **promoted from apology to finding**:

> *"You don't need to train a custom model for this — a stock ~2 GB model carries it **if** you build the
> right framework around it. Here's the framework, and here's exactly the line where you'd reach for
> something bigger or train your own."*

That is the value proposition: counter-intuitive (most assume you must fine-tune), reusable (a method, not
a one-off), and **earned** (we measured the alternatives — the S21–24/36 pilot). The investigation's own
thesis backs it: at this scale **the framework matters more than the model** (#3, #22) — so
stock-model-steered-by-framework is the thesis *succeeding*, not a shortcut.

## Why this is true (the substance, made legible)

The risk the framing fixes is **legibility, not substance**: the engineering is invisible if you only
play the app. What's actually wrapped around E2B (≈36 sessions):

- **Constrained-RAG data layer** — Wikivoyage-primary, article-specificity resolution, structured-listing
  parse, type-balance, menu-as-fact-sheet (S14–16, 27–28).
- **Two-stage opener** (planner → writer) + the **appetite×form hidden-rotation variety engine** (S29–31).
- **Lens-viability gate + multi-candidate clue generation + distinctiveness selection** (S12–13.2).
- **The eval instrument** — scorer, picker, honest-failure mode, the guesser-eval, reflex-classification.
- **KMP + Compose + LiteRT-LM on-device integration**, GPU enablement, staging/cache.
- **The controllability pilot** — trained Llama-1B / Gemma 270M / 1B through the full
  fine-tune→merge→convert→on-device toolchain, and **measured the boundary**: FORM-control is trainable
  at any size; CONTENT coherence is base-capacity (S21–24, confirmed on-device S36). The negative finding
  is a *deliverable*, not a gap — it's what makes the breakpoint map credible.

Stock E2B + a one-line prompt = *"Dear friend, lovely day"* mush (milestone-0, S21). The distance from
that to a playable guess-game with grounded, recognisable, varied clues **is** the work.

## The narrative spine (the arc that makes it a story, wrong turns included)

The honest journey is the content (the dev-log tone section wants the wrong turns):

1. **Hook** — can a phone-sized AI write an offline guessing game?
2. **Naive failure** — stock model + prompt = mush.
3. **Building the framework, lever by lever** — constrained-RAG, two-stage, persona-as-appetite, the eval
   instrument. *The substance.*
4. **The wall** — "not enough detail to guess" / the variety floor. The honest limit.
5. **The fork** — train a smaller model, or move up a model tier?
6. **The pilot** — trained models, full toolchain, found the boundary (FORM trainable / CONTENT
   base-capacity).
7. **The map** — when A1 (stock on-device) is enough, when A2 (manufacturer) / B2 (verified cloud) earn
   their cost, when training pays.
8. **Proof + honest close** — the playable PoC on stock E2B; next = iOS→PCC; what we'd *not* bother with
   (training smaller, measured).

Credibility lives in steps 4 and 6 — the limits found, not just the wins.

## The artifact stack (what gets published, for whom)

Layered so each piece stands alone and points inward:

| Layer | Artifact | Audience | Source |
|---|---|---|---|
| **Hook** | Narrative post in Pip's voice | indie devs, generalists, sharers | dev log → blog |
| **Toolkit** | Technical reference: methodology + on-device patterns | KMP/mobile devs ("on-device LLM") | Part 1 + `on-device-ai-notes` |
| **Differentiator** | **The breakpoint map** — when each tier earns its cost | architects, decision-makers | Part 2 |
| **Credibility** | The pilot + negative findings | skeptics, depth-checkers | Part 3 + S21–24/36 |
| **Proof** | The playable PoC + a landing page | everyone (the "it's real" moment) | the app |

The **breakpoint map is the differentiator** — the thing another dev would actually *use*, and almost
nobody publishes it because almost nobody measures the boundaries.

## The four takeaways a reader carries away (= the value, stated plainly)

1. **The framework matters more than the model at this scale.** (The reusable thesis.)
2. **Constrained-RAG + two-stage + persona-as-appetite + an eval instrument** is the transferable pattern.
3. **The breakpoint map** — ship stock-on-device until *X*, go manufacturer/cloud at *Y*, train your own
   only at *Z*.
4. **The boundaries are measured, negative findings included** (variety floor, training cliff) — what makes
   1–3 trustworthy.

## Roadmap to "done" — three honest finish lines

Much is already written. "Done" has three defensible definitions; **pick the line, then the rest is
sequencing.**

### Finish line A — "Research done" *(closest — ~80% there)*
- ✅ Deliverable Parts 1–3 drafted (S19–20); 25 principles; process nucleus; Q5 latency measured;
  breakpoint map carrying the A1/A2/B2/B1 + C tiers with honest evidence grades.
- ⏳ **Backfill** the missing principle full-text (#19/#20/#21/#25, flagged S20) in `methodology-principles.md`;
  finish the half-empty `on-device-ai-notes` sections (state management, quality safety nets, distribution,
  lessons); one editorial polish pass over Parts 1–3.
- **The smallest, most defensible "done."** The intellectual work is essentially complete.

### Finish line B — "Showcase done" *(A + something people can see)* ★ CHOSEN (2026-06-29)
- Everything in A, **plus**: **Phase 2 (clue refinement on E2B)** + **Phase 3 (game integration)** → a
  **playable** PoC; the **narrative writeup** actually written (not just raw dev log); a simple **landing
  page** (~½ day, per the spec).
- **This is the target.** A is a subset (reached on the way); C (publishing) is optional momentum after B.
  Phase 4 (store-hardening — onboarding, model-download UX, crash reporting, store assets) is **out of
  scope for B** — B wants a *demo build* people can see, not a store-listed app.

### Finish line C — "Published" *(B + out in the world)*
- Everything in B, **plus** posting the writeup(s), the landing page live, build-in-public posts.
  (Discoverability was always a first-class concern.)

## Recommended sequencing (≈4 focused sessions to Finish Line B)

1. **Finish the PoC loop** — Phase 2 (clue refinement, [`session-37-clue-refinement-e2b`](../handovers/session-37-clue-refinement-e2b.md))
   → Phase 3 (game integration). You want a *playable proof*, and Phase 2 also settles "are the clues
   actually good?", which the writeup needs.
2. **Close the research deliverable** — principle backfill + `on-device-ai-notes` completion + a Parts 1–3
   polish pass (parallel, low-effort, makes the deliverable citable).
3. **Write the showcase** — narrative post (Pip's voice) + technical reference + landing page. Once 1 and 2
   are solid this is assembly, not invention.

Path to "call it done": **Phase 2 → Phase 3 → deliverable polish → writeup + landing page.** Publishing
(Finish Line C) is then optional momentum.

## Decisions settled

- **Finish line = B ("Showcase done")** *(2026-06-29)* — a playable PoC + the narrative writeup + a
  landing page. A (research) is reached on the way; C (publishing) is optional momentum after B.
- **Phase 4 store-hardening = out of scope for B** — B is a *demo build people can see*, not a store
  listing. (Revisit only if the line later moves to C.)

## What this does NOT change

- The technical direction (E2B holds; iOS→PCC is the genuine model upgrade, blocked on the entitlement).
- The plan-of-record for the PoC build ([`android-showcase-poc`](android-showcase-poc.md)) — this doc is
  the *presentation + close-out* layer above it.
- No retraining for showcase optics — our own finding (FORM trainable / CONTENT base-capacity) says a
  trained smaller model wouldn't improve the product; it'd be theater.

## Read-first

- The deliverable: [`part-1-methodology`](../deliverable/part-1-methodology.md),
  [`part-2-breakpoint-map`](../deliverable/archive/part-2-breakpoint-map.md),
  [`part-3-planning`](../deliverable/archive/part-3-planning.md).
- The PoC plan: [`android-showcase-poc`](android-showcase-poc.md); Phase 2 handover:
  [`session-37-clue-refinement-e2b`](../handovers/session-37-clue-refinement-e2b.md).
- `docs/notes/on-device-ai-notes.md` (technical reference, sections to complete),
  `docs/notes/methodology-principles.md` (principle backfill), `docs/dev-logs/wend-devlog.md` (narrative
  source). Spec's discoverability/writeup intent: `docs/specs/wend-v1.md`.
