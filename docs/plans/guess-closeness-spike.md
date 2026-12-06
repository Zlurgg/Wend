# Plan — hot/cold "Marco Polo" guess-closeness (fresh-session spike)

> **Planned S41 (2026-07-03), for a FRESH session (its own context).** Surfaced by the user while
> planning the live-Q&A game integration: instead of binary win/lose, let the game **judge how close a
> guess is** and have Pip respond *"warmer — but further south."* Real synergy with the live-Q&A loop
> (the player can ask *"am I close?"* organically) and with the graded country→region→town ladder
> (S17.5/S18). This is a **distinct confabulation surface** and needs a **new data dependency**, so it
> gets its own session — do NOT fold it into the Q&A integration ([`live-qa-game-integration`](live-qa-game-integration.md)).

## The idea

Today a guess is **binary** — `matchesGuess` matches the anchor token or it doesn't (S38). Marco-Polo /
hot-cold makes the guess **continuous**: the player names a place (or asks "am I close?"), and Pip gives a
*directional warmth* — *"colder"*, *"warmer, and further north"*, *"very warm now"* — converging the
player toward the answer. It's the continuous version of the graded country→region→town ladder, and the
cheap text-first ancestor of the deferred **map-picker true hot/cold** (which needs UI the PoC doesn't
have — `wend-v1.md` puts it post-v1).

## Refined framing (S41 discussion) — judgement is DATA, the model is the VOICE

The appealing UX the user described — *"right country, can you get the place?"*, *"did you mean
Edinburgh?"*, *"warmer, further south"* — is right as **interaction** but almost none of it should be the
model's **judgement**:

- **"Is it Scotland" → "right country"** = geocode the guess → country, compare to the anchor's country
  (the S18 country→region→town ladder). Deterministic lookup, not reasoning. The model just *says* it well.
- **Misspelling → "did you mean X?"** = fuzzy string-match (edit distance) against a gazetteer / the
  anchor list. NOT the model (E2B is flaky at "did they mean…?").
- **"warmer / further south"** = haversine between two coordinates + a bearing. Pure code.

So: **the model is the conversational wrapper; the geography is data** (narrate-from-retrieval, not
judge-from-recall — the TRANSIT-lens split). Both the text route and the map route reduce to the SAME
engine: **get a coordinate for the guess, compare it to the anchor's coordinate.** They differ only in how
the guess becomes a coordinate:

- **Text guess** → needs a **geocoder** (name → coord) *and* the **fuzzy spell-match**.
- **Map pin** (user drops a pin) → hands you the coordinate **directly** — it sidesteps geocoding *and*
  spelling entirely, giving the distance engine concrete (x,y). So the **map-picker is not a separate
  feature from hot/cold — it's the most robust *coordinate source* for it.** Cost: more UI (a map
  dependency; `wend-v1.md` parks the map-picker as post-v1). Text-guess is lighter and fits the shared
  input box (S41 integration); map-pin is heavier but removes two failure modes.

> **OUTCOME — S42 (2026-07-03): Step 1 effectively ANSWERED early, as a side-effect of the live-Q&A
> raw-chat probe (harness ⑧). E2B fails geography — architecture B is confirmed.** Talking to bare E2B
> (persona knows it went to Kyoto, no RAG), it confabulated closeness/geography confidently and
> inconsistently: "southern hemisphere?"→yes (wrong), "china?"→"you've got the country!" (wrong), "hong
> kong"→"you won!", "europe?"→yes then **doubled down and told the user THEY were mistaken** when
> corrected. It confirms *any* guess because it can't compare the guess to the true place even with the
> answer in its own prompt. So the strong prior held: **the model cannot be the referee** —
> distance/ladder/bearing must be deterministic code, the model only narrates the verdict (architecture
> B). A dedicated `(answer, guess)` battery (below) can still quantify it, but the load-bearing question
> is settled. Captured in [[e2b-voice-not-referee]]; see [`live-qa-game-integration`](live-qa-game-integration.md)
> FINDING box. (The *voice* half is a strength — E2B narrates warmly and on-theme; only judgement fails.)

## Step 1 (do this FIRST, cheap) — how much geography does E2B actually have?

Before building anything, a **~30-minute probe** settles the architecture: a small battery of `(answer,
guess)` pairs — *"The answer is York. The player guessed Scotland. Right country? How close, and which
direction?"* — read for whether E2B **reasons correctly or confabulates**. **Strong prior: it fails**
(S31 put Marrakech's landmark inside Fez — its parametric geography is thin and confabulation-prone). If
it fails, that DECIDES it: deterministic distance/ladder + model-narration only; the model never judges
geography. If it surprisingly holds, that's a notable capability finding. Either way, cheap and decisive
(#23).

## The load-bearing question (the kill criterion)

**Can E2B judge geographic closeness, or must the geography be deterministic?** Two architectures:

- **A — model-judged closeness.** Prompt E2B: *"the player guessed X, you were at Y — how close, and in
  which direction?"* **High confabulation risk.** This is exactly the thin-parametric-geography failure
  the investigation keeps hitting (S31 landmark bleed = the model reaching for a famous-but-wrong prior
  when its specific place-knowledge runs out; [[project-transit-confabulates-e2b]] is the same shape). A
  small model asked to reason "how far is Bristol from York, and which way" will likely make it up.
- **B — deterministic distance + model narration** (the [[project-clue-gate-principle]] shape:
  narrate-from-retrieval, never judge-from-recall). Geocode the guess → coordinate; haversine to the
  anchor coordinate; map the distance to hot/cold **bands** + a **bearing**; Pip *narrates the band* ("you're
  warm, and a bit further south"). The **geography is code (reliable); the voice is model (safe)** — the
  same split that made the S37 TRANSIT lens work (data-fired, not recall-judged).

**Strong prior: B.** The spike's job is to *confirm* A fails (measure it — #23, don't assume) and to
stand up B end-to-end. If A surprisingly holds, that's a notable E2B-capability finding.

## The new data dependency

B needs **guess → coordinate** and **anchor → coordinate** (anchors already carry lat/lng) + a distance
calc. Options (all in [`location-data-api-options`](../notes/location-data-api-options.md)):

- **Geocode the guess** — Photon (self-host / demo) or Nominatim for a place name → coordinate; or, to
  stay offline, the **bundled GeoNames centroids** (country/region centroids, ~30 MB filtered) for
  coarse country/region-level closeness without a network call.
- **Distance** — haversine (trivial, device-side).
- **Bands + bearing** — code: distance → {cold / cool / warm / hot / boiling} thresholds; bearing → a
  cardinal hint ("further south"). Tune thresholds to the guess granularity (country-scale vs town-scale).

Granularity matters: at **country** scale (the S18 ladder) closeness is coarse (right country = hot); at
**town** scale it's fine-grained. Decide the scale first (likely start country/region — the S18 finding
was that the country rung is where casual players live).

## Synergy to name (why it's worth a spike, not a throwaway)

- **The graded ladder (S17.5/S18)** is the discrete cousin — country→region→town partial credit. Hot/cold
  is the same signal made continuous. Whatever coordinate/fact bundle this spike stands up **also powers
  the ladder** (they share the geocode + the country/region facts).
- **Live Q&A (S41)** — the player can ask *"am I getting closer?"* / *"is it north of Paris?"* in the same
  shared box; closeness becomes an *organic question type*, not a separate UI. The Q&A router would send
  closeness-shaped questions to the distance engine instead of the material-grounded answer stage.
- **The deferred map-picker true hot/cold** (`wend-v1.md`, post-v1) — text closeness is the cheap first
  version that de-risks the mechanic before building map UI.

## Scope / NOT

- A **fresh session** — new data dependency (geocoding/distance) + a distinct confabulation surface;
  don't entangle with the Q&A input-box wiring.
- **Harness-first** — stand up A vs B over a battery of (guess, anchor) pairs at a chosen granularity;
  read whether A confabulates and whether B's bands/bearings read naturally in Pip's voice.
- **NOT** the map-picker (that's the product-app / a separate later spike — this is text closeness only).
- Kill-criterion driven: if B stands up cleanly it's a real product mechanic; if even B's *narration*
  garbles the direction, that's a data point.

## Read-first (when picked up)

- [`session-41-live-qa-spike`](../dev-logs/sessions/session-41-live-qa-spike.md) (the Q&A loop it plugs into),
  [`live-qa-game-integration`](live-qa-game-integration.md) (the shared input box it extends).
- S17.5/S18 — the graded country→region→town ladder (`session-18-step-ab-country-guesser`), the guesser
  granularity findings, [[feedback-answer-leak-definition]] (player-relative closeness).
- [`location-data-api-options`](../notes/location-data-api-options.md) — geocode + GeoNames centroids +
  distance/similarity primitives.
- Principles: #2 constrained-RAG (narrate-from-data), [[project-clue-gate-principle]]
  (narrate-from-retrieval not judge-from-recall), #23 measure-first.
