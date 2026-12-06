# Session 14 Handover — Country-scope guessing (DEFERRED)

> **DEFERRED post-S13a close.** Decision: Session 14 will instead test the sibling direction — **Path C city-scope data enrichment** ([`data-enrichment-direction.md`](../notes/data-enrichment-direction.md)) — because it (a) preserves the conceit ("Pip really went to a specific real place" rather than "Pip's somewhere in France"), (b) directly tests the freshly-found Wikivoyage data layer against the S13a "not enough detail" observation, and (c) keeps the existing framework largely intact while only changing the data-fetch layer.
>
> Country-scope returns to the table **only if Path C concludes that richer city-scope data isn't enough** — i.e., if widening the signal doesn't close the gap and we genuinely need a wider target. Until then, this stub is the "alternative we considered and deferred" record; the reasoning below remains accurate as a parallel-universe direction if it ever needs to resurface.

> **Original framing preserved below for the record.**

---

# Session 14 Handover — Country-scope guessing (seed)

> **Stub.** Captured mid-Session-13a playtest. Idea-stage, not a designed plan — the design questions below are the next session's first task. Detail fills in after 13a closes.
>
> **Sibling direction surfaced mid-13a:** [`data-enrichment-direction.md`](../notes/data-enrichment-direction.md) — Path C, on-device model + fetched public-API data, addresses the same "not enough detail" observation from the opposite direction (richen the signal vs widen the target). Decide whether Session 14 tests one, the other, or both as siblings during the planning step.

## Where this came from

Mid-Session-13a playtest of the live end-to-end loop (Pip → Overpass → two-stage opener → background-prefetched clue cells) surfaced a real observation:

> **"There just isn't enough real detail to accurately guess a place from this."**

The opener + clue rounds, even at Probe 6 quality (4/8 strict STRONG, ~6/8 quality re-read STRONG), don't carry enough locale-anchoring information for a user to land on the specific UK anchor reliably. The gap isn't a prompt issue (we've been working that for sessions) — it's a **geographic resolution issue**: the small radius around a UK city + an Overpass menu of nearby features + a 1.5B-class on-device model doesn't combine into enough "you could only be here" detail.

Two interpretations:
1. **Overpass-derived menus aren't rich enough** at the scale the small model can narrate from.
2. **The model is too limited** to draw enough world knowledge to supplement the menu — even when it knows the city, it can't reliably narrate place-specifics without leaking the name (principle #15) or fabricating (#11).

Either interpretation lands in the same place: the *target* (correct anchor at jitter-circle resolution) is too precise for the *signal-carrying capacity* of the pipeline.

## The hypothesis

**Widen the geographic scope — make the guess target larger.** If Pip is dropped in a country instead of a coordinate, the guess target is one of ~150-200 countries (or one of N candidates from a curated list) rather than one of ~50-100 UK anchors at sub-kilometre precision. The signal density we already have might be enough for the wider target.

This is a **scope shift**, not just a prompt shift. It changes:
- What Pip writes about (country-level travel impressions, not specific street-corner features).
- What data feeds the prompt (country-level facts, not Overpass-near-coordinate features).
- What the model needs to know world-knowledge-wise (broad cultural / geographic / culinary signals at country level, not specific village place-names).
- What the guess game asks of the user (recognise country signals — script, climate, food, architecture — not a specific city).

## The experiment

**Pip is dropped in a country.** The user reads Pip's writeup, guesses the country, asks Pip for clues if stuck.

That's the seed. Beyond that, several big design questions need a session of focused planning before code:

### Open design questions

1. **What data source replaces Overpass?**
   - Wikipedia summary / facts API? Rich but the model already has overlapping training data — risk of either redundancy or RAG-vs-knowledge conflict.
   - Curated per-country fact sheet (parallel to `UkAnchors.seed` but at country scope)? Author-controlled but doesn't scale to ~200 countries.
   - **Trust the model's world knowledge** (no RAG)? The model knows about France, Japan, Brazil far better than it knows about Helvellyn or Whitstable. This is the *opposite* of methodology principle #2 (constrained RAG > free generation) — but #2 was justified at city/feature precision where invention fails. At country level the model has the knowledge.
   - **Hybrid:** trust model knowledge for narrative; cross-check generated facts against a curated allow-list before showing the user?

2. **What's the variant matrix?** The cleanest design tests at least two:
   - **A.** Free-generation country mode (no RAG, trust model knowledge). Probes: does the model invent things that aren't true? Does it leak the country name?
   - **B.** RAG-assisted country mode (curated facts per country fed in as a menu). Probes: do the levers we built for city scope (planner, lens viability gate, multi-candidate) transfer to country scope?

3. **What replaces the `UkAnchors.seed` list?**
   - World countries — maybe a curated set of 20-30 that have strong distinctive signals (Japan, France, Egypt, Brazil, India, etc.). Avoid countries the model hasn't seen much of.
   - Or: regions / continents (even broader)? Or a mix of scopes (some country, some city, the game tells the user which)? The mixed-scope question is its own design ask.

4. **What changes about the lenses?** The 6-lens clue rotation (Forager / Watcher / Walker / Architect / Linguist / Sound) was designed for city-scale specifics. Some translate (Linguist: country = script family). Some need rewording (Architect: country-typical building style, not a specific building). One or two may not apply.

5. **What's the guess-match rule?** Country names are simpler than the multi-word anchor labels — exact-name match probably suffices, with a synonym list for common variants ("UK"/"Britain"/"United Kingdom"/"England"). The 13a `guessTokens` work doesn't transfer directly.

6. **What's the failure mode?** At city scale, "leaking the city name" was the hard failure. At country scale, "leaking the country name" is the equivalent — but the model is *much* more likely to default to naming the country at this scope. The honest-failure mode (S10.5) probably fires more often; the leak-detection logic needs to be readier.

7. **What about the conceit?** Pip "really goes" anywhere in the world — that's still the load-bearing fiction. The mechanic just zooms out. Worth checking the existing CLAUDE.md / spec language doesn't bake in the assumption that Pip goes to a *coordinate*.

### What this experiment would answer

- **Does scope-widening dissolve the "not enough detail" problem at on-device scale?** If yes, country-level guess is viable on E2B with the existing framework + small prompt tweaks. If no, the problem is deeper than scope.
- **Does the model's world knowledge of countries reliably surface in narrative form?** Or does it still need RAG to avoid invention?
- **Is the framework transferrable across scope?** The two-stage opener, the lens viability gate, the multi-candidate runner — do they still bite at country scale, or were they over-fit to city scale?
- **What's the new failure mode profile?** Anchor leaks, scorer false-positives, locale-coherence vs locale-genericness at country scale — how do these compare to city scale?

## Methodology connection

This experiment lives at the intersection of several existing principles:

- **#2 Constrained RAG > free generation** — country scope challenges the principle's scope. #2 was earned at city/feature precision; country scope may be the regime where free generation wins because the model has the knowledge.
- **#7 (provisional) Sampler config is load-bearing** — should carry over unchanged.
- **#9 Design prompts for what the USER needs to extract** — re-applies. What signals does a guesser need to identify France vs Italy? Different from what they'd need to identify Bristol vs Edinburgh.
- **#12 Persona-as-domain bites IFF orthogonal to the model's active output mode** — at country scope, what is the model's "default" mode? Travel-brochure? Wikipedia tour? The orthogonality question recurs.
- **#15 Characters AS content are clues; only city/country naming is the leak** — at country scope, country naming becomes the *primary* leak; the calibration changes.

The experiment is potentially a **principle #25 candidate** depending on what it shows:
- If country scope works cleanly on E2B with free generation → principle about geographic scope ↔ free-vs-RAG tradeoff at small-model scale.
- If country scope fails the same way city scope did → reinforces #2 across scopes and rules out scope-widening as the lever.

## Position in the probe menu

Slots in as **Probe 7** in `docs/investigation.md`. The existing Probe 7 (`N=3 → N=9 candidates per cell`) renumbers — or this becomes Probe 9 if the existing slot's number is canonical. Pick whatever's cleanest when we get there.

## Position relative to the broader direction

Acknowledged Session 13.3 close: Wend-this-codebase is a research artefact; planning docs seed the future product. Session 14 fits that framing two ways:

1. **As research output** — the country-vs-city scope question is exactly the kind of "what scale of geographic precision is viable for on-device narrative?" finding that the planning docs will draw on. Either result is publishable.
2. **As a product-direction signal** — if country scope works, the future product's anchor type is country (or mixed-scope), not city. If it doesn't, the future product needs hosted-tier inference for any city-scale narrative.

## What this is NOT

- Not a Session 13a follow-up that "fixes" the city-scope issue. The 13a loop validated end-to-end; the not-enough-detail observation is an investigation finding, not a 13a bug.
- Not a UI session — the GameScreen + GameSession from 13a transfer with minor tweaks (different opener data source, different guess-match rule, possibly different lens prompts).
- Not in scope: country-scope persistence, country-scope onboarding, sharing, monetization. All product concerns, all 13b+ territory.

## Decisions needed before coding Session 14

For the focused planning session that precedes 14, settle:
1. Variant matrix — A only, B only, or A+B?
2. Country list source / size.
3. RAG-or-no-RAG decision (which is mostly question 1 reframed).
4. Lens prompts — keep / rewrite / drop one or two.
5. Guess-match rule + synonym list scope.
6. Scorer changes — does `detectAnchorLeak` need a country-level variant? Does the leak threshold change?
7. Recording — does country-scope session data feed the same per-session recorder we discussed mid-13a (yet to build)?

## Read-first for the planning session

- This handover (the seed + open questions).
- 13a's closing dev-log entry (what the city-scope playtest actually surfaced — observations, not just impressions).
- Methodology principles #2, #9, #11, #15 (the principles most directly challenged by scope shift).
- `docs/notes/on-device-ai-notes.md` — section on "Real menus, not free invention". The Session 14 question is essentially: at what geographic scope does that pattern stop being needed?
