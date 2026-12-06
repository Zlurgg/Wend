# Session 56 — FORAGER known-dish + LINGUIST greeting-reframe + TRANSIT walking-last-resort

> Bench clue-tuning arc, continued ([`clue-bench-tuning`](../../plans/clue-bench-tuning.md)). S55 de-risked
> the clue VOICE (narrate the one thing in your own words). S56 carried that own-words pattern to the two
> weak lenses (FORAGER, LINGUIST) and, on the user's call, added a third lever (TRANSIT). **All three levers
> validated over 4 device batches**; the one remaining LINGUIST ceiling (under-grounding) is characterised
> and parked for Track-B. Two-track unchanged (bench game path + clue runners; one model E2B). User drove
> the device ([[feedback-harness-driving]]); prep + reads here. Prime process discipline: human comparative
> read, not a grounding-check ([[feedback-good-clue-not-no-defects]]).

## The three levers (all `harness/Prompts.kt`, prompt-only)

**FORAGER — name a DISH in Pip's words; known dishes welcome.**
- S55 issue: named a CUISINE not a dish ("French cuisine", "ramen", "pastries"); steer picked foreign/generic
  over the listed local speciality.
- First pass applied the own-words pattern + an honest-out that forced a bare name on category-only listings.
  The **user reframed it** (recorded): a real, FITTING dish the model KNOWS — even if not spelled out in the
  listing — is GOOD; it adds variety ([[feedback-judge-detail-by-fit]] — the enemy is wrong-for-place garble,
  not knowledge). So the confab-suppressing honest-out was DROPPED. The one genuine defect was Paris "coins
  for the pianist" (a NON-FOOD detail off a piano-bar listing). Final prompt: (a) stay strictly on food/drink;
  (b) PERMIT a real dish the place/its food is genuinely known for ("speak what you know, it adds a bit of
  colour"); (c) keep the LISTED-place anchor + the local-speciality steer; (d) anti-*invented*-padding rail
  kept (the S54 length-tracks-material invariant).

**LINGUIST — a greeting is fine, just don't DEFAULT to it; always gloss; place-name guard tightened.**
- S55 hardened the never-name rail (no "…in Latvian" slip, no "Doka Pica" mis-gloss — both held all session).
  But greetings persisted. Handover §3B read that as under-grounding.
- The **user reframed it**: a greeting in the country's language IS a valid clue (signals the language/region);
  the problem is only DEFAULTING every time = monotony. So the harsh "not a greeting" rail was softened to
  "a greeting is fine now and then, but don't always default … vary what you show". Firmed the gloss ("always
  what they meant" — batch-1 Pai returned a bare "烤面包"). Kept LINGUIST a prompt lens (NO grounding change).
- Batch-3 surfaced a real leak: Klaksvík "Velkomen til Klaksvík" — a "Welcome to [Town]" sign both greets AND
  names the town; the old guard ("just spells the name") let a greeting-plus-name slip through. **Tightened to
  "spells OR CONTAINS the name … not even inside a greeting or a longer phrase"** (condition, no worked example
  — avoids the reflex-pool risk of the model dodging "Welcome" entirely). Batch-4: leak gone, plain greetings
  still come through.

**TRANSIT — walking is a LAST RESORT (the user's call, same anti-default-to-the-generic family).**
- Batch-1/2 read: TRANSIT defaulted to walking ("I walked a lot today", "Walking was the easiest way", "bus
  or car") — but a clue's job is to NARROW location (the map-pin role) and walking fits everywhere, so it
  narrows nothing. The old "not walking" clause was too weak (the model latched onto walking whenever the text
  called it the MAIN mode). Reframed: prefer the mode PARTICULAR to this place; walking / ordinary buses / cars
  are a last resort **even when commonest**; honest-out sharpened for the car-free case ("if foot is the only
  way because vehicles can't go there, say so").

## Read arc (4 device batches, #23 measure-first, all human comparative reads)

Batches archived in `docs/test-results/session-56-clue-arc/` (raw + READ per batch; gitignored). Mixed-build
timing (user ran while edits landed) meant each lever got isolated reads:

- **Batch-1** (`raw-batch1`): baseline of the S55-era build read against the S56 questions. FORAGER 4/6 named a
  real dish (up from S55 cuisine-slips) but honest-out under-fired + Paris grabbed a non-food detail; LINGUIST
  greetings persisted (Bienvenidos, Välkommen), Pai dropped the gloss. → drove the user's two reframes.
- **Batch-2** (`raw-batch2`, FORAGER+LINGUIST reframed, TRANSIT still old): **FORAGER validated** — 8/8 named a
  real specific dish, zero cuisine-slips, zero non-food drift, zero confabs (Natty Boh @ Duda's the standout
  local-steer win; Shrimp Paesano, pies 'n' mash). LINGUIST inconclusive (only 2 fired, anglophone-heavy pulls;
  both greetings). TRANSIT still old → its walking-defaults (Bath "I walked a lot", St John's "bus or car") =
  the before-picture.
- **Batch-3** (`raw-batch3`, full new build): **TRANSIT validated** — walking-as-headline basically gone;
  distinctive modes surface (Vaals e-bikes/*groenfietsen*, Alishan Forest Railway, Klaksvík driving-over-walking,
  CyRide, Soya Bus). Only foot-led case = London ("Walk." is literally all the material gives). LINGUIST (6
  fired, judgeable): 4/6 still greetings, the 2 non-greetings odd non-sign generations — **confirms the
  under-grounding is the ceiling, not the wording** (handover §3B evidence) — PLUS the Klaksvík place-name leak.
- **Batch-4** (`raw`, LINGUIST guard tightened): **leak fix validated** — no place-name-in-sign anywhere; plain
  greetings still allowed (Bienvenidos) alongside real variety (Magome "お疲れ様/Good work", El Hierro "Buen
  provecho/good meal"). FORAGER + TRANSIT + ARCHITECT regression-clean. TRANSIT standout: El Hierro "I
  hitchhiked. Locals do it all the time here." (genuinely how you get around that island — very locating).

## What's validated vs what remains

- **FORAGER known-dish + stay-on-food:** validated. Real specific dishes every fire, known dishes add variety
  (Wheaton "Pad See Ew" not-in-listing but fitting), no confabs. Residual: the local-speciality steer is SOFT
  (occasional generic-drink/foreign pick — Klaksvík steak over Faroese fish/cider, Ames cappuccino) — accepted
  per the reframe (grounded + on-food + variety beats a maximally-locating pick). Mild opening-template creep
  ("I had a bite of…"). A small "prefer the dish this place is known for" nudge is the fallback if it bothers.
- **LINGUIST greeting-reframe + place-name guard:** validated (greetings varied + allowed, leak closed). The
  ONE ceiling: **under-grounding** — LINGUIST's only material is the language name, so it defaults to a greeting
  or free-generates an odd non-sign phrase; every *grounded* win in the arc came from a sign the OPENER surfaced.
  The reliability lever is a **grounding change** (feed LINGUIST the opener/listing foreign sign strings) —
  **parked for Track-B** (a data change, not a prompt tweak).
- **TRANSIT walking-last-resort:** validated. Residual: **opener-bleed** (right mode chosen, but the descriptive
  detail is sometimes lifted from the opener — Klaksvík copies the opener sentence, Alishan "planks creaked").
  The §3C item — mild (still Pip-voiced); left un-chased to avoid re-flattening.
- **ARCHITECT:** unchanged, no regression across all 4 batches.

## Method notes (carried)
- Human comparative read, not grounding-check ([[feedback-good-clue-not-no-defects]]); the extractor is a nav
  aid (material cap bumped 900→2000 this session to stop the truncation false-flags that bit S54/S55).
- Reframes came from the human read, not the metric: FORAGER (known dishes add variety) and LINGUIST (greetings
  are fine, don't default) both OVERTURNED my initial "defect" framing — [[feedback-ai-driven-choices]] +
  [[feedback-judge-detail-by-fit]] in action.
- One model E2B; constrained-RAG #2 (name-first, never invent a place); two-track (harness untouched).

## Output → Track-B
The validated/tuned 4-lens set is what `E2BNarrator.clue` re-implements in the clean build
([`track-b-clean-build`](../../plans/track-b-clean-build.md)). S56 closes the clue VOICE + per-lens content
work: FORAGER (known-dish/on-food), LINGUIST (greeting-reframe + place-name guard, under-grounding parked),
TRANSIT (walking-last-resort), on top of S55's own-words voice. The one deferred component is LINGUIST's
opener-sign grounding.
