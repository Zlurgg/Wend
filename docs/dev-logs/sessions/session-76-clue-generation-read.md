# Session 76 — Test 1: clue-generation read on Bonsai (all three tiers GO)

**Date:** 2026-08-04
**Type:** implementation session ([[feedback-session-separation]] — the beat-2 Test-1 gate, not planning)
**Branch:** `end-to-end-spike`
**Harness:** `~/StudioProjects/quant-spike/` (off-repo; `read_clues.py` new)

## What this session was

Beat-2 step 1 of the Bonsai re-base: **Test 1 — the host-side clue-generation read** ([`bonsai-pipeline-rebase`](../../plans/bonsai-pipeline-rebase.md),
"How we test it → Test 1"). The gate before building any ladder flow: **does each tier of the tiered
narrowing ladder (country → region → town) actually HAVE real clues on Bonsai-4B-Q1_0?** The **region
row was the hinge** — town proven S71-L1, country + region unproven. Cheapest-gate-first, host-side
(Mac Metal, `llama-server` 10150), no device.

## How it was built (`read_clues.py`)

Unifying idea: **each tier = a Wikivoyage article AT THAT ALTITUDE, stripped of the names at-or-below the
target, fed to Bonsai with a "narrow toward here, don't name it" task** — real data, model narrates (the
S71 enabling property: 1-bit narrates *fed* facts faithfully, confabulates from recall). So clue quality
is a **data-fetch lever, not a prompt lever** — exactly as the re-base plan predicted.

- **Country** ← country Wikivoyage article (Eat/Climate/Talk/Understand): USA, Germany, Japan, Austria, Andorra.
- **Region (the hinge)** ← state/province article, stripped: California, Louisiana, Lower Saxony, Queensland(AU).
- **Town** ← cached listings the opener did NOT use (S57 dedup): Berkeley, New Orleans/Algiers, Soltau, Tokyo/Roppongi, Igls.
- **Cross-tier newness** ← Berkeley across all three.

Reuses `fetch_context.py` (fetcher/parser/cleaner); mirrors `tune_opener.py`'s server/best-of-3/leak-scan.
Leak-check is **tier-parametrized** — forbidden = names at-or-below the tier (country forbids
country+region+town; region forbids region+town; town forbids town — [[feedback-answer-leak-definition]]).

## The result — GATE ANSWERED: all three tiers produce real clues ✅

The first run passed country + region-mostly but surfaced two failure modes; both fixed in a second run,
confirming the fixes. **Final verdict (best-of-3, temp 0.5, zero leaks across all 42 candidates both runs):**

- **Country — works (5/5).** Feed distinctive facts (cuisine/language/climate), model narrates
  faithfully. Germany (Roman ruins + meat/potatoes/gravy + Duden/Zuse "thinkers who shaped language and
  machines"), Japan (white rice/soybeans/kaiseki, "no known kin to English"), Andorra (Escudella
  meatballs, Catalan-only) strong. USA weakest (inherently generic) but functional — improved once the
  feed led with Buffalo-wings/blue-cheese.
- **Region (THE HINGE) — answered YES (4/4).** A stripped parent-region article yields genuine
  region-narrowing clues: Louisiana (bayou/gumbo/crawfish/Mississippi), Lower Saxony (North-Sea coast /
  Grünkohl-kale / smoked pork), Queensland (sugarcane/mango/tropical/Aussie-slang), and California once
  fixed (see below). **Tier 2 has real clues — it is NOT arrow-only.**
- **Town — works (5/5).** S71-L1 holds for clues. Tokyo/Roppongi now uses the gold fact ("Japanese fish
  released after surviving in outer space" — Mohri Garden killifish); Soltau, Igls, Berkeley, New Orleans
  all narrate a real fed listing faithfully.
- **Leaks: zero.** Strong clue-giveaways (Japanese script 会席, "Deutsch", "Sunshine State", "bayou/gumbo")
  appear — those are clues, not leaks ([[feedback-answer-leak-definition]]). **Newness holds** (Berkeley's
  three altitudes don't overlap — altitude separation gives it near-free).

## Two findings (banked to memory)

1. **1-bit latches onto the most vivid detail in fed prose.** California confabulated a whole *alpine /
   thin-air* picture off one stray "Emerald Bay, Lake Tahoe" image caption, dropping the real narrowing
   facts. **Fix = lead the feed with the distinctive/narrowing sections** (Eat/Climate/Talk before
   Understand) so an unrepresentative detail can't hijack. A **data/feed-curation lever** — and it
   validates the "richer/better data" steer: cleaner data directly improved the clue, and the model uses
   rich fed context faithfully → **agentic/on-demand retrieval is genuinely viable on Bonsai** (it wasn't
   on E2B). Banked as [[project-1bit-vivid-detail-hijack]].
2. **Task framing steers confabulation.** My first town task said "one hint *pointing at this specific
   place*" → the model reflexively invented a **town origin** ("The town was built on [a water tower /
   railway line]", ignoring gold facts). Rewording to the opener's narrate-the-thing register ("Pick one
   real thing and write what you saw there") killed it completely. **Keep clue tasks in the
   narrate-the-thing register.** Also re-confirmed the simple-directive / no-justification / no-invented-
   recipient prompt style (user corrections mid-session — [[feedback-prompts-instruct-not-explain]],
   [[project-persona-voice-only]]). Banked as [[project-clue-task-framing-steers-confab]].

## Threads opened / touched

- **User steer: not against new/deeper data — the opposite.** If better/different/more sources (initial
  or on-demand, real-time) improve the clues, do it; we avoided it on E2B because E2B couldn't, and the
  goal is to **use the model's upper capacity**. This revived the **multi-source curated-resource** idea
  and **agentic (model-driven) retrieval**. Reviewed [`agentic-retrieval-pcc`](../../plans/agentic-retrieval-pcc.md)
  against Bonsai (tier escape-hatch gone post-S75; the "same well" objection overturned by multi-source;
  capability must be re-tested not inherited) and **queued a scoped host-side capability probe as its own
  session** (can Bonsai emit a clean fetch request, pick the right category, and terminate a multi-hop
  loop?). Doc updated with the Bonsai reframe.

## Minor items for the Track-B data layer (not blockers)

- **File-caption residue** still leaks into the prose feed ("Mission Santa Clara", "Bad Hersfeld") —
  survives `clean_understand` because it's caption text, not params. Harmless-ish (adjacent place names =
  clues), but a cleaner File-strip would tighten it.
- **Best-of-N pick** occasionally chose a blander/less-locating candidate (Igls picked the generic church
  over the sharper alpine-garden; USA run-1 picked the bland one). Pick is a nav aid; a "prefer concrete
  named facts" signal could help.
- **Country Eat-first reorder** slightly softened geography (Austria read "flat", Germany lost the
  Duden/Zuse flourish). Tunable; not a gate issue.

## Refinement (S76 cont.) — the clue recipe, tuned against the human read

After the gate passed, a live tuning arc (user reading every cell) landed the actual clue recipe.

- **"Headline the fact" is the wrong framing → "grounded" is right.** A "build around the most distinctive
  thing" task over-stripped prose to a plaque AND confabulated on thin prose (USA "fermented mustard…
  elders"). The winning task is a **grounding rail** — "using only the details below · real specifics · no
  invented details · no generic scene-setting" — which kills confab AND vagueness without prescribing
  voice ([[project-clue-task-framing-steers-confab]]). Town adds **pick-one** (else it tour-dumps every
  listing and leaks the town name embedded in one). Voice stayed the model's own output ("I saw…" emerged).
- **Rich AND grounded is achievable — gated on DATA density/cleanliness, not the prompt.** Germany (dense
  facts: döner + Roman fort + Duden/Zuse) reads rich and true; USA (thin facts) reads true-but-dry.
  Confirms the user's thesis: feed more real facts → richer grounded prose.
- **Data cleanup (structural, in-rules):** `alt=` accessibility text was misread as prose (California
  "Surfers on the water" → a fake cuisine). Fix = strip `alt=` but **KEEP captions** (they carry the
  concrete gold — buffalo wings, Duden/Zuse statues, "wetsuits invented in Santa Cruz"; blanket-dropping
  File links threw the gold out with the junk). Live in `fetch_context.clean_wikitext`; the app mirrors
  the gap → a Track-B fix too. [[project-1bit-vivid-detail-hijack]]
- **Primacy effect:** whichever fed section LEADS dominates the model. **eat-first** surfaces distinctive
  food across ~8 places (kept); source-order dulls long-Understand places (USA went dry). A trade, not
  neutral → keep eat-first.
- **The one persistent failure = California (region):** stripping the compound name "California cuisine"
  leaves a run-on 1-bit welds into a fake "Wetsuits cuisine." **Every prose fix either regressed others**
  (a sentence-drop nuked USA/Germany gold — reverted) **or dulled them** (source-order). So California is
  the **accepted casualty and the poster child for: region tier wants DISCRETE facts from a real
  structured source, not name-stripped prose** — the multi-source data direction, pending a real source
  (no hardcoding — [[feedback-ai-driven-choices]]).

**Rule audit (user asked):** clean — model's own voice, no hardcoded content in the shipped recipe (the
hand-curated discrete bundles were a shape-isolation *test* only, kept out of the real run), code parses
structure only (`alt=` / name strips). One slip caught + reverted (hand-authored bundles as product).

**Accepted (user calls):** New Orleans embedded-name leak ("Great Algiers Fire" — a real clue, don't
mangle to mush); California weld (discrete-facts is the real fix); model chooses its own listing (don't
force the pick — Igls).

**Recipe (final, generalizes 13/14):** grounded task + pick-one at town · `alt=` strip / keep captions ·
eat-first · strip-in-place. Harness (off-repo `quant-spike/`): `read_clues.py`, `fetch_context.py`.

## Next

Beat-2 continues. The verdict + opener-polish host-side read folds alongside this harness; **Test 2** =
the bench 3-tier ladder build + playtest. The **agentic-retrieval capability probe** is queued as its own
cheap host-side session, to run before the Track-B data-layer design locks (it decides whether that layer
is a served-bundle assembler or a fetch-request servicer). The **region tier's discrete-facts need** (the
California poster child) is an input to both — it's the clearest case for the multi-source data layer.
