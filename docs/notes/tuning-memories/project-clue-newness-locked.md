---
name: project-clue-newness-locked
description: "Clue newness: dedup-by-OUTPUT at the opener↔clue boundary (S57), but PARTITION within a set of clues generated together (S98) — because dedup only works if the output names what it spent"
metadata: 
  node_type: memory
  type: project
  originSessionId: 17ede33f-f3e9-4597-9833-a16c5460fd59
  modified: 2026-08-29T13:33:12.924Z
---

S57 (2026-07-14) locked in **clue newness** on the bench. The load-bearing principle (user's): **the named
activities/places ARE the location clue; E2B only adds flavour, and it can't make new info out of the SAME
thing — so a clue reusing an opener item is worthless → surface a NEW named thing or SKIP.**

**The levers (Track-B inherits these; validated over 3 device batches):**
1. **Hard-dedup the clue channels against what the opener actually NAMED** (not just the stops menu) — match
   on the opener TEXT, normalise accents + `&`→`and` + a conservative all-tokens subset ("Compañ**i**a" vs
   "Compañ**í**a", "Crane **&**/**and** Company"). An emptied channel → the lens SKIPS (no fallback that
   restates the opener's own stops). This **reverses S52's "buildings not deduped"** — re-naming an opener
   building adds no new location info.
2. **Don't feed the opener text to the reserve-grounded lenses** (FORAGER/ARCHITECT) — only LINGUIST keeps it
   (its sign source). The read proved the residual bleeds were the model **copying the opener text even when
   fresh deduped material was right there**. Removing it forces narration from the fresh listing. **The S55
   opener-drop fear (voice flattens to guidebook) did NOT recur** under dedup + listing descriptions + the
   CLUE_VOICE regurgitation lever — voice held.
3. **TRANSIT dropped from the rotation** — it copied the opener's movement line 7/9, unfixable by prompt; its
   Get-around material is also handed to the opener, and transit mode is a weak locator (S30/S56).
4. **The opener must not name the language** — it wrote "Hungarian script" (a leak). Hand the language for
   context but forbid printing its name (mirrors the country guard); show the real sign WORDS instead.

**The finding (methodology milestone):** with the pipeline clean, **the residual floor is the E2B armature,
not the pipeline** ([[project-1b-reflex-pool]]) — FORAGER stapling two details ("a pint… the burger"),
ARCHITECT's grey-stone fallback ("a big stone structure") at thin-material places. Further gains need a
bigger model, not more prompt. Don't chase these on E2B. General rule reinforced: opener and clues should
**partition the named material** — the same datum in both = the copy-bleed that killed TRANSIT (also why
climate must go in EITHER the opener OR a clue, not both — [[project-climate-weather-axis]]).

## S97/S98 — the rule survived the model swap, but only on one of its two boundaries

**The E2B lens machinery above is DELETED from the code** (FORAGER/ARCHITECT/LINGUIST/TRANSIT, the
CLUE_VOICE lever, the skip-on-empty channel). Read §1–4 as reasoning history. What survives is the
principle, and S97/S98 split it in two:

- **At the opener↔clue boundary, dedup-by-OUTPUT still holds** (`namedInOpener`) — we cannot predict
  the opener's picks, so we subtract what it actually named.
- **Within a set of clues generated TOGETHER, partition beats dedup.** S97 measured the failure:
  **9 of 13 consecutive clues led with the same item**, because a clue that *describes* something
  without *naming* it leaves it at the head of the next pool. ⇒ **a newness rule keyed on OUTPUT only
  works if the output always NAMES what it spent.** S98 replaced it with `dealTownCluePools`, which
  deals one ordered candidate list into per-guess slices, **disjoint by construction** — repeats
  19 → 0. We can do this here and not at the opener boundary because we control every member's inputs.

**Lever #4 ("the opener must not name the language") is under active revision at S99** — the country
clue's best channel is the language, and *French* is Senegal/Belgium/Canada/Switzerland/DRC where
*Senegalese* is one country. Counter-evidence to weigh: S18 Step B measured the country rung
**saturated** at 24/24 with language among the resolvers ([[feedback-answer-leak-definition]]).

## Detail carried in the index (moved here S82)

clues must surface a NEW named thing or SKIP (named things = the clue, E2B adds flavour, can't make new info from the same thing). Levers Track-B inherits: hard-dedup clue channels vs what the opener NAMED, don't feed opener text to FORAGER/ARCHITECT (S55 drop re-tested → voice held), TRANSIT dropped, opener doesn't name the language. Pipeline now at the E2B armature floor.
