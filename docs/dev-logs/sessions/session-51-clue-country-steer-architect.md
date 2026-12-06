### Session 51 — bench clue-tuning arc: country/region steering + ARCHITECT rework + a shared data-layer fix

**On-device (Wend_E2B emulator, CPU); baseline read + four measured re-batches (×10 each) + reads; 2
commits; tests + `assembleDebug` green.** The first work session of the bench clue-tuning arc
([`clue-bench-tuning`](../../plans/clue-bench-tuning.md)) — validate/tune the 4-lens clue set on the
finalised itinerary pipeline before it's ported into the Track-B clean build. The arc's premise (user's,
recorded): **improve clues by applying the OPENER sessions' proven mechanisms — check against that work,
don't recreate it.** Two-track: bench game path + clue runners only; harness untouched; E2B.

#### Baseline read (10 random worldwide places)

`runBatch` (×10) over the real pipeline, read with the guesser question ([[feedback-good-clue-not-no-defects]]).
**TRANSIT + LINGUIST are the workhorses** (both data-fired — TRANSIT lifts distinctive local transport from
Get-around; LINGUIST fired on all 7 non-English places, the S46 data-fire fixing the S37 recall-gate that
gated it out of 4/5). **FORAGER + ARCHITECT were the weak lenses**, and the failure was exactly the
opener's own S46 "pizza red herring": FORAGER, with no country steer, picked *any* eatery → wrong-country
red herrings (Pad Thai in Australia → Thailand, Mama Africa in Copenhagen → Africa). ARCHITECT led with
generic material ("made of white stone") and sometimes picked non-distinctive structures.

#### FORAGER — country steering, then region steering (commit `9df9ed7`)

Hand `PlaceContext.country` (the opener's already-resolved P17, no re-fetch) to FORAGER/ARCHITECT as
**steering, never printed** — mirroring the itinerary opener's `buildItineraryUserMessage` discipline
("lean into what is specific to here, but never write it"), not a new mechanism. **Non-English → clear
win** (stamppot/udon/babi guling chosen over the Italian/Chinese/Western options in the same reserve).
**English-speaking → the country is too diffuse a unit** ("United States"/"Australia" still surfaces a lone
ethnic restaurant), so a **region steer** ("prefer what THIS PLACE is locally famous for"), triggered on
`language English-or-null`. Region-steer is a **bounded win**: London → fish & chips (clean), but
multicultural suburbs (Parramatta → cendol, a Mexican-American Chicago neighbourhood → birria) still point
abroad — inherent, and the map-pin scoring blunts a single off food clue. Kept. Also tightened the no-name
rule to the demonym ("Dutch"/"Italian").

#### The Hawaiian bug — a shared data-layer fix (commit `9df9ed7`)

The reads surfaced **Winter Haven, Florida → an "Aloha"/"Mahalo" LINGUIST clue** (a confidently-wrong clue
pointing at Hawaii). Diagnosis: the **resolution logic was already correct** (live USA Q30 P37 has English
*deprecated* + Hawaiian/Spanish P518-qualified → the S47 filter drops all three → null, as Mesa Verde
correctly got), so the Hawaiian was a **stale 7-day cache entry** from a pre-fix run. Fix: **version the
`PlaceContext` cache key** (`wikidata-v2::`) to invalidate stale entries, and widen the region trigger to
English-*or*-null so the null-language US (English deprecated on Wikidata) still region-steers. **A shared
`WikivoyageFetcher`/`WikidataClient` fix → benefits the opener too** (the opener's `buildItineraryUserMessage`
was fed the same "Hawaiian"). Validated: US resolves null + region-steers + no Hawaiian; Chatham Islands
correctly → Māori (a genuinely good NZ clue: "Kia ora"/"Tangaroa"). This is the arc's reuse-from-openers
principle in action — a continuation of the S47 P518 work in the same shared layer, not a parallel resolver.

#### ARCHITECT — selection + description rework (commit `554c7b4`)

Two failures the reserve-vs-pick diagnosis showed: **(1) SELECTION** — it picked a generic structure (a
plain bridge, a supermarket, a convention centre) over a distinctive landmark in the *same* reserve
(Parramatta: a plain bridge over a mosque + churches + town hall); **(2) DESCRIPTION** — generic material
buried the type ("Jade Emperor Pagoda… made of white stone"). Rework: prefer a distinctive landmark
(place of worship / castle / old-or-civic) over an everyday one; lead with what KIND it is + one VISIBLE
feature (tower/dome/spire/roofline/facade), not the material. A first pass **over-corrected** into hedgy
purpose-speculation ("suggests a civic purpose") and a **type-confabulation** (called the Faroese national
BREWERY a "church") → the committed version says only what's *visible* and forbids guessing purpose/type.
Validated over two batches: **hedge + type-confab eliminated, form-led descriptions, landmark selection
working** (church over stadium; Stadthuys over malls; Peace Pagoda over an electronics store). The
remaining ARCHITECT weakness is **not the prompt** — it's the **clue reserve** (3/10 skipped at rich
places — Asakusa/Guanajuato/Tromsø — because their iconic buildings were opener *stops*, not in the
reserve), the parked data lever.

#### Process + memory

- Surfaced [[feedback-prompts-instruct-not-explain]] (user: keep prompts as clean directives — drop the
  reasoning "…that gives it away"); applied it to the S51 prompts, and parked a whole-prompt cleanup pass
  (opener + clue, A/B-tested) for after the arc.
- Recorded a **reuse-from-openers checkpoint** in the plan (shared `PlaceContext`; data-layer fixes benefit
  the opener; clue steering mirrors the opener discipline; open reuse = the opener's `leaksLocation` guard
  for the clue picker).
- **BATCH_COUNT 20 → 10** for the read loop.

#### Verdict + next

Prompt-side, **FORAGER + ARCHITECT are now in good shape** (country/region steering + landmark selection +
form-led descriptions), TRANSIT/LINGUIST were already strong. Ended here; the rest of the arc is handed to
a fresh session ([`session-52-clue-arc-remaining`](../../handovers/session-52-clue-arc-remaining.md)): the
**reserve-enrichment data lever** (highest value — the opener eats the best buildings/food, limiting both
ARCHITECT + FORAGER), two small LINGUIST tightens (naming the source language; transcribing a town-name
sign), the ARCHITECT gate (events-only reserve), then the plan's closing steps (map-pin reconcile; lens-set
reconsider; explicit-only guesser-eval). The validated set is what `E2BNarrator.clue` re-implements in
Track-B. Reads local (gitignored): `docs/test-results/session-51-clue-baseline/`. See
[[feedback-good-clue-not-no-defects]], [[feedback-ai-driven-choices]], [[feedback-answer-leak-definition]],
[[project-clue-gate-principle]], [[feedback-prompts-instruct-not-explain]], [[feedback-session-separation]],
#2, #16, #23.
