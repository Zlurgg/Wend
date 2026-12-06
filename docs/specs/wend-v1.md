# Wend — v1 Design Notes

> **About this document.** This describes *Wend the test bench* — the app design used as the medium for an on-device AI feasibility investigation. The actual goal of the work is the investigation; see [`docs/investigation.md`](../investigation.md) for the research questions, refinement axes, probe menu, and current state of findings. The product-design content below is the test bench, not a roadmap to ship.
>
> **Direction acknowledged Session 13.3 close.** Wend-this-codebase will not be shipped. The investigation's deliverable is **planning docs that seed a future product** (with on-device AI as a component); this codebase is a research artefact and the future product inherits the principles, not the code. The test-bench design below is preserved as the design that *produced* the research evidence — not as a spec to build against.
>
> **Reframed Session 10.5 (post-Probe 3).** Original framing was calm-postcard-reader; current framing is **verbal Geoguessr** — read Pip's writeup, guess where Pip went, ask for clues if stuck. The Mystery mode (originally a 10% toggle) is now the entire app. See [`session-10.5-product-reframe`](../dev-logs/sessions/session-10.5-product-reframe.md) for the reframe reasoning.

*(working title)*

A pocket companion — call them Pip for now — that goes out into the world each day, writes about the trip, and lets the user guess where they went. Daily-cadence light game with a calm-tech read. KMP / Compose Multiplatform with on-device LLM as the narrative + clue-generation engine. Free release; monetization is a nice-to-have problem.

**Why "Wend":** old English verb meaning *to go on one's way*. Short, timeless, low-collision, brand-able at any size. Matches the postcard-a-day calm-tech feel. Working title — easy to rename for store launch if a better name surfaces during build.

## Positioning

Solo-dev portfolio / self-promo piece. Not a personal-use hobby project. Realistic outcome: feather in the cap that demonstrates on-device AI work in KMP. Pie-in-the-sky outcome: it gains traction on its own. Both outcomes shape the same decisions — ship something small, polished, and publicly explainable.

Implications:
- **Quality bar matters.** Visual polish, smooth onboarding, no obvious bugs. The app represents the dev.
- **The on-device AI is the headline.** Be able to talk fluently about model choice, `expect/actual` wrapper, prompt scaffolding, preference profile. Keep notes during the build.
- **Discoverability is part of the project.** Mystery share card, landing page, and build-in-public posts are first-class concerns, not afterthoughts.
- **Shipping wins over feature scope.** Don't let "portfolio piece" become an excuse for sprawl. A small polished thing beats a sprawling unpolished thing.
- **Time-allocate accordingly.** Polish bar is high, total time investment is not unlimited. The win is "I shipped this and it's good," not "this paid my rent."

## Companion docs

Two living documents grow alongside this spec. Both written into during each session — capture material when fresh, refine later.

- **[`wend-devlog.md`](../dev-logs/wend-devlog.md)** — session-by-session dev log. Working post title: *"Using AI to build on-device AI in KMP"*. Captures decisions, learnings, and build-in-public material as it happens. The eventual blog post(s) draw from this.
- **[`on-device-ai-notes.md`](../notes/on-device-ai-notes.md)** — topical reference / guide for the on-device AI side. Doubles as tutorial material that can stand alone, and the dev log can reference it instead of inlining technical depth. Grows as the prototype reveals real numbers and gotchas.

## The core conceit (load-bearing)

The mini — "Pip," or whatever the user names theirs — **actually goes out**. Not dreams, not imagines. Goes. The fiction is committed to without hedging, same way Toy Story doesn't explain how the toys move. This conceit is the entire emotional hook and must not be softened in copy or persona prompts. Pip writes about Rome and the local bookshop in the same matter-of-fact first-person lived-experience voice.

**Pip writes for a friend who already knows where Pip is.** Critical for the guess-mode framing — the writeup should not headline that the user is supposed to guess ("guess where I went today"). That breaks the fourth wall and gets stale fast. Pip writes as if to a friend who knows. The user knows they're playing the game; the writeup itself doesn't say so.

## Core loop (post-reframe)

1. User opens app (once a day is the design target).
2. If today's writeup hasn't been generated: "Pip is out exploring..." → tap to generate (~10–20s).
3. Read Pip's day-writeup — the "opener." Specific places, foods, transit, people Pip noticed.
4. **Guess where Pip went** — text input (v1; map-picker is post-v1).
5. If wrong: ask Pip for a clue. The model generates a new locale-specific detail (under-the-hood query routed through one of three attention-domain prompts: people / food+textures / movement+distance).
6. Repeat 4–5. Hot/cold feedback if a map picker arrives in a later version; for v1, text guess + scored-on-correctness.
7. User gives up or guesses correctly → place is revealed, optionally saved to the scrapbook.
8. (Optional, post-v1) Preference profile updates silently from save signal.

## The mechanic (one path, one mode)

Every day, the app picks a coordinate from the anchor list, jitters it, queries OpenStreetMap for a short menu of real nearby features, hands the menu to the LLM, and Pip writes about the day. Pip *really goes*, to real places, doing things that actually exist in the data. No invented venues, anywhere.

Working tagline: **"Pip's grand day out — guess where."**

The original spec had three modes (Local / Away / Mystery). Session 1.7 collapsed to one. Session 10.5 collapsed further: **the Mystery framing is now the whole app**, not a toggle. The user always guesses where Pip went. There is no "always show the name" mode — that's just a calm-postcard-reader app, which the investigation surfaced isn't where the model's strengths land.

Anchor selection is locale-agnostic (UK for v1's seed list; world post-v1). Pip's writeup is generated by a **hidden crew of appetite-personas rotated × forms** (revised S28-close — see [`pip-personas-and-forms`](../plans/pip-personas-and-forms.md)): each day a different appetite (what Pip's into: Watcher's people / Forager's tastes / Rambler's movement / …) drives what Pip foregrounds, none of them named to the user. Variety comes from this appetite × form rotation (the appetite is the menu-independent variety engine) + sampler + menu — *not* from a tone the model must hold (voice is the output, never an instruction).

**Clue rounds use personas as under-the-hood attention-domain prompts.** When the user asks for a clue, the app routes the request through one of three focused queries:
- "What did you eat or drink there?" (Forager lens)
- "Describe one person you saw briefly." (Watcher lens)
- "How did you get from the last stop to the next?" (Walker lens)

The user never sees a persona name. They see a clue. Lens choice rotates per round (or is picked to surface a fresh menu item not yet mentioned). The Probe 3 finding — that personas-as-domains bite asymmetrically — becomes a feature here, because the user asking for a clue *implicitly defines orthogonality* (each clue is a different question, so each one is orthogonal-to-default in a different way).

Dropping Local explicitly: in v1 Pip does not visit places near the user. The "pocket discovery agent" angle is gone; the "tiny adventurer the user follows" angle is what remains. No location permission asked at onboarding.

## Personas — dual role (post-Probe-3)

Personas now serve **two distinct purposes** that should never be conflated:

### 1. Opener — a hidden crew of appetite-personas, rotated (revised S28-close)

> **Revised S28-close — supersedes the "unified single Pip" framing below.** See
> [`pip-personas-and-forms`](../plans/pip-personas-and-forms.md). S28 measured that the menu rework
> lands but the opener reads as a *tour log, not an adventure* — the forms vary packaging not mode,
> and Pip lacks character. The fix: rotate a **hidden crew of appetite-personas** (each a different
> *what-Pip-is-into-today*: Forager / Watcher / Rambler / …) composed with the rotating **forms**
> (`appetite × form`). The user **never sees a persona name** — user-facing it's always one mini-me
> on adventures; the crew is an internal authoring device (same hidden mechanism as the clue-level
> personas, lifted up to the opener). **The discipline:** a persona is *appetite / attention-domain
> / want — never tone*; the distinct voice is an OUTPUT of (appetite × form), never an instruction.
> Appetite is also the menu-independent variety + interiority engine (it changes what Pip selects /
> foregrounds, so a thin place reads fresh under a different appetite). The opener still directs Pip
> to locale-coherent specifics for clue density.

*Original framing (preserved for the record):* the day-writeup was generated by **one tuned Pip
prompt** absorbing traits from the Probe 3 personas (notice people / textures+food /
movement+distance) but not named as any of them; variety from sampler + menu, not persona rotation.
Probe 3 had surfaced that personas-as-*domains* bite asymmetrically at the opener level (Walker
overlaps the default chronological-walk mode), so a single unified Pip avoided that confound. **The
S28-close revision uses the *other half* of that finding:** persona-as-*want* bites where
persona-as-*voice* collapsed — so a hidden appetite-rotation works at the opener after all.

User-authored persona deferred to v1.1 — variance in user-written prompts hurts small models too
much without guardrails. Only developer-shipped persona prompts are the source of truth for v1.

### 2. Clue rounds — personas as under-the-hood attention-domain prompts

When the user asks for a clue, the app queries the model with a focused question:
- "What did you eat or drink there?" (Forager lens — surfaces food / textures / objects held)
- "Describe one person you saw briefly today." (Watcher lens — surfaces people / clothing / language overheard / what they were carrying)
- "How did you get from the last stop to the next?" (Walker lens — surfaces transit / distance / landscape / routing)

**The user never sees a persona name.** They see a clue. The model's job is one focused observation, not maintaining a persona across the whole writeup.

Lens choice strategy is TBD (likely round-robin starting from a randomly-rotated index, with a bias toward whichever lens hasn't been used yet on this place). Session 12 probes the clue-round design.

**Persona = appetite / attention-domain — NEVER tone, at both opener and clue level (revised
S28-close).** Asking a small model to *hold a voice register* is flaky (Session 4 voice-only collapse
— still true); asking it to write through a focused *appetite/lens* is reliable (Probe 5). The
opener now uses this same hidden-attention-domain mechanism (appetite × form), not a unified voice.
Voice is the output of appetite + form, never a directive; no shared tonal background across the
crew (Session 2). (Memorised as `project-persona-voice-only`, updated with the appetite-vs-voice
nuance + the opener-level unlock.)

## UI (4 screens, Compose Multiplatform)

- **Home / Guess** — today's writeup from Pip (the opener), a text input for the user's guess, an "ask for a clue" button (with a count of clues used), a "give up / reveal" button. Clue rounds append to the displayed text in place; no page change.
- **Reveal** — shown after correct guess or give-up. The place name, a small map (post-v1), Pip's full writeup + all clues used, optional Save (adds to scrapbook).
- **Scrapbook** — chronological grid/list of saved places. Each entry is a place + Pip's writeup + number of clues the user took to guess (or whether they gave up).
- **Settings** — Pip's name, model status. No location permission (we don't use the user's location).

Presentation: journal-entry style for the writeup itself. Date stamp, handwritten-feel typography optional. Single place-of-the-day; user can keep asking for clues until they give up. Calm-tech tone — no streaks, no leaderboards, the only score is "clues taken" which exists for the user's own curiosity, not for ranking.

## Tech stack

- KMP + Compose Multiplatform shared UI
- SQLDelight for local storage (preferences + scrapbook)
- Ktor client for OpenStreetMap (Overpass for nearby features, Nominatim for reverse-geocoding; shared)
- `expect/actual` LLM wrapper:
  - Android: **LiteRT-LM** (Google AI Edge's current on-device LLM framework; replaces the now-deprecated MediaPipe LLM Inference)
  - iOS: llama.cpp via Swift bindings (MLX as alternative if curiosity warrants)
- Model: **Gemma 3 1B int4** to start (~600MB download)
  - Half-day prototype with 20 sample postcards before committing
  - Phi-3.5 mini (~2GB) as upgrade path only if Gemma quality is unacceptable

## Preference profile

Structured KV-style profile — **not** history-in-context. Small models can't hold history. Profile is fed into prompts as 2–3 short lines.

- ~10 weighted tags: e.g. `books: 0.8, loud_places: -0.4, food: 0.6, nature: 0.2`
- Short list of remembered specifics, max ~5: "loves the canal area"
- Updated by a second small LLM extraction call on save/dismiss

## Adventure data

One data source, one shape:

- **Anchor list** — hand-curated set of seed coordinates. v1 scope: **UK only — cities + national parks + places of interest** (~50–100 entries). Adding other countries is post-v1 work; the mechanic is identical. Each anchor: `(label, lat, lng, jitterRadiusKm, kind)`. `kind` distinguishes urban-dense / urban-historic / natural-park / coastal / village / mountain / island etc., which mainly affects radius and OSM tag preprocessing emphasis.
- **Anchor + jitter** — for a day's postcard: pick anchor (uniform random; persona-independent), sample a random offset within the anchor's `jitterRadiusKm`, that's the day's coordinate. Variety per anchor is large — Bristol's harbour, Bristol's Clifton, Bristol's outskirts all share one anchor.
- **OpenStreetMap via Overpass API** — query for interesting nearby features in a small bbox around the jittered coordinate. Returns tagged elements (amenities, transit, ferries, paths, parks, peaks, viewpoints) which are preprocessed into a short natural-language menu of ~8 lines for the LLM. Genuinely free (fair-use ~10k queries/day on the public instance; self-host or pay past that scale).
- **OpenStreetMap via Nominatim** — reverse-geocode the jittered coordinate to a place name (used in the user-message framing: *"Today you are near Helvellyn, Lake District."*). Free, 1 req/sec hard limit — cache aggressively (one geocode per coordinate, in-memory daily cache is plenty).
- **Probe-and-retry** — if the Overpass query returns fewer than ~5 interesting features, re-sample the offset (same anchor, up to 3 retries). If still thin, fall back to the anchor center coordinate itself, which by definition has features. The probe budget per day per user averages ~1.5 queries; well within OSM fair-use for v1 scale.
- **Latency is a feature** — the ~1s of probing + ~10s of LLM inference is the storytelling pause. Pip is actually out there doing things; the wait makes the generation feel earned, not generated.

Attribution required by both APIs ("Map data © OpenStreetMap contributors") — surface in Settings or About screen. Identify the app with a `User-Agent` header like `Wend/1.0 (contact@example.com)`.

**Self-hosting:** at v1 scale (sub-2000 DAU) the public Overpass instance is comfortably enough. Past that, run a self-hosted Overpass (Docker image exists, ~64GB UK extract) or pay an Overpass-as-a-service provider. Nice problem to have.

## The guess loop (post-reframe — what was "Mystery" is now the whole app)

The user reads Pip's writeup, types a guess, asks for clues if stuck. The *clues are real* — they're either (a) OSM-derived menu items Pip already mentioned in the opener, or (b) new locale-specific details the model generates in response to a focused under-the-hood query (a Forager / Watcher / Walker lens). Clues are never authored by the developer; they emerge from the model's interaction with the menu.

Pip mentioning "the 28 tram" and "Alfama" reveals Lisbon to a player who knows; mentioning "pastéis de nata" gives it away faster. The opener prompt is tuned to seed enough such anchors that engaged guessers get traction; the clue rounds provide more specifics when the opener wasn't enough.

**Honest-failure mode for clue leakage.** If the model leaks the place name during a clue round (e.g. "the souk was busy in Marrakech"), the round ends — we don't post-process or redact. The scorer flags the leak in the batch JSON for measurement; the user-facing experience is "Pip slipped, here's the answer." Investigation principle (Session 10.5): design the prompt, don't rewrite the output.

**Natural share moment** when a user solves a particularly tricky one (or when Pip leaked early on a hard place). The share-card affordance — a card image showing Pip's writeup with the place name hidden, pointing at a tiny landing page where viewers can guess — is now first-class to the product, not a nice-to-have.

## Quality safety net

Single postcard per day means a dud has nowhere to hide. Generate two, score (length sanity, no repetition, mentions the destination), display the better. Cheap insurance.

## Trigger

Generate-on-open. No background work in v1. User opens app → loading state → postcard. Skips WorkManager / BGTaskScheduler complexity, battery permissions, and notification setup.

## Onboarding

First launch: pick Pip's name, download the model with clear progress UI, tutorial round (one fixed "easy" place with the opener pre-generated so the user gets a worked example of the loop). **No location permission ask** — Pip's adventures are anchor-driven, not user-location-driven. **No persona picker** — the user never picks or sees a persona; the opener rotates a hidden crew of appetite-personas (× forms) and clue rounds rotate the under-the-hood lenses, both automatically. Day 1 writeup uses a random anchor from the UK list (no preference data yet, no preference profile in v1).

## Discoverability and growth loops

First-class concerns given the portfolio/self-promo positioning. Not store-listing afterthoughts.

- **Mystery share card** — elevated to v1 stretch goal. Saved Mystery postcards get a "share" affordance that generates a card image with the destination hidden. Shared image points to a tiny landing page where viewers can guess. Free growth loop *and* free self-promo if the card subtly references the dev's profile.
- **Landing page** — simple static site (GitHub Pages or Cloudflare Pages). Concept blurb, screenshots, store badges, link to dev presence / blog. Roughly half a day to ship. Gives social posts something to link.
- **Build in public** — Threads/Bluesky/Mastodon updates with screenshots and on-device AI design decisions during the build. Often more visible than the app itself. The dev log file is the source material.
- **Dev log writeup** — the post(s) the dev log is building toward. Working framing: *"Using AI to build on-device AI in KMP."* Honestly higher-leverage self-promo than the app, and the app is the proof. Possibly two posts: one narrative (dev log → blog), one technical-reference (on-device AI notes → standalone guide).

## Sparse-data behavior

If the probe-and-retry mechanic in *Adventure data* exhausts retries on an anchor (rare for UK v1 anchors which are hand-chosen), fall back to the anchor center coordinate, which by construction has features. There is no rural-fallback case in v1 because there is no Local mode — the anchor list IS the curation that avoids sparse landings. When the anchor list expands to other countries, anchors with thin OSM data get dropped during curation.

## Production hygiene (in v1)

Promoted into v1 because they signal professionalism on a portfolio piece, are cheap to wire up, and you actually want them when real users hit the app:
- **Crash reporting** — Firebase Crashlytics or Sentry. ~30 min to wire up.
- **Basic privacy-respecting analytics** — PostHog free tier or Firebase Analytics. Used to tune mode weights from real usage *and* provide concrete material for dev log writeups ("here's what 100 real users did with mode X").
- **Privacy policy** — required for store listing. Write a real one, not boilerplate. Reflects on the dev.
- **Onboarding polish** — see Onboarding section. Not just functional. First impression is the only one.
- **Store listing assets** — screenshots, copy, icon. Treat as part of v1, not "later."

## Explicitly NOT in v1

- Other minis / social / multiplayer
- Background generation
- Push notifications
- Image generation
- TTS narration
- User-authored personas
- Persona customization (none exposed in UI — the appetite-persona crew is hidden; user sees one mini-me)
- Map-picker for guesses (text-input only in v1; map is a v1.1 stretch)
- Hot/cold feedback on guesses (requires the map-picker)
- Preference profile + extraction
- Streaks, leaderboards
- Adventure history beyond the saved scrapbook

## Open questions deferred until prototype

- Final persona prompt content
- Exact mode selection weights (tune after sample runs)
- Friday bias for Mystery — ship or skip
- Scoring rubric for the two-generation safety net
- OSM Overpass query bbox size + tag filter — what counts as an "interesting feature" worth Pip noticing; tune per anchor `kind` from prototype data
- UK anchor list contents (~50–100 entries) — cities, national parks, places of interest
- OSM tag → natural-language menu line preprocessing rules (which tags matter, how verbose to be)
- Default Mystery probability when toggle is on (start ~10%)
- Mystery share-card design

## Suggested build order (historical — superseded)

> **Superseded — Session 13.3 close.** This 10-step order was drafted as a ship-Wend roadmap before the investigation pivoted to a research/dev focus. Wend-this-codebase is now a research artefact, not a product foundation. Planning docs derived from the investigation will seed any future product; this codebase isn't its base.
>
> The list is preserved for historical context — it captures the original pre-investigation framing. Current direction lives in [`investigation.md`](../investigation.md) and the active session handover under [`handovers/`](../handovers/).

1. KMP project from wizard
2. LiteRT-LM + Gemma 3 1B on Android, real OSM Overpass query + UK anchor seed list, run 20+ sample postcards — answers model quality, OSM preprocessing quality, and end-to-end pipeline at once
3. Decide persona voice content based on output quality
4. UI skeleton (3 screens: Home, Postcard, Scrapbook, Settings)
5. Add Nominatim reverse-geocode for the user-message framing line
6. Expand the UK anchor list to ~50–100 entries
7. Preference profile + extraction call
8. iOS `expect/actual` for LLM (likely the longest pole — budget it)
9. Mystery toggle UI + share-card affordance
10. Polish, onboarding, store listing
