### Session 45 — plan C, step 1: the random-Wikivoyage-location build plan

**Planning session — no code, no device run ([[feedback-session-separation]]).** The roadmap's next item
was "plan C — the graded guess ladder." A step got skipped: **the ladder needs a random worldwide
substrate first.** So this session reordered C and produced a build-ready plan for the prerequisite —
random Wikivoyage location selection — leaving the ladder itself for a later plan built on top. Output:
[`random-wikivoyage-location`](../../plans/random-wikivoyage-location.md) (build plan), promoted from the
S39 note [`random-anchor-selection`](../../plans/random-anchor-selection.md) (rationale).

#### Why random-location comes before the ladder (the reorder)

Two reasons, both decisive:
- **The ladder barely bites on the curated corpus.** S18 measured the *country* rung **saturated** on
  the 14-anchor corpus (both guesser tiers 24/24 → zero spread). A graded country→region→town ladder is
  only worth building once "which country?" is a genuine question — i.e. once Pip can go *anywhere*.
- **Random Wikivoyage hands the ladder its ground-truth for free.** The ladder needs each place's
  country/region; a random Wikivoyage pull carries that in the article's own category tags. So random
  selection isn't just prior to the ladder — it's what makes the ladder's ground-truth
  hand-annotation-free.

C therefore splits: **(1) build + test random Wikivoyage location selection → (2) plan + build the
graded ladder on it.** This session is the plan for (1).

#### What was settled into the build plan (design — from S39, not relitigated)

- **Curate a filter, not a list** ([[feedback-dont-curate-anchors]], [[feedback-ai-driven-choices]]):
  pool = a random member of Wikivoyage's **Guide/Star status maintenance categories** (the few-thousand
  richest articles), then **type-filter**. No place-name curation.
- **Type filter = extend the existing `articleSpecificity`** (S28 status-template parse) + a
  **structured-listings floor** (require ≥N `{{see}}/{{do}}/{{eat}}` entries). The one floor does double
  duty — rejects thin place stubs *and* admits **activity/itinerary "day-*doing*-something" articles**
  (diving a named site, walking a named trail) as a differentiator exactly when they carry liftable
  sites; rejects phrasebooks / disambiguation / aggregate-regions.
- **Swap is `GameSession.pickAnchor()` only** — anchor *selection*. The bench keeps the curated corpus
  (A/B needs fixed places) and is unaffected for free because the harness never calls `pickAnchor`.

#### Two explorations grounded it

- **What we fetch today:** `parse&prop=wikitext` — the raw wikitext is decoded, distilled into
  listings + Understand + Get-around, then discarded. No country/region anywhere in `Anchor`,
  `OpenerFixture`, or `ClueEnrichment` (country ground-truth was tracked externally in the S18 eval
  config, never on the data layer).
- **Ground-truth is fetchable, no hand-annotation:** adding `prop=categories` to the article fetch
  yields `[[Category:Cities in France]]` / `[[Category:Cornwall]]` / `[[Category:England]]` — a
  deterministic regex parse gives (region, country). `{{IsPartOf}}` is single-level/sparse → don't use.
  Natural-park articles are the one soft spot (intro-prose fallback). **Confirmed available for the
  ladder; not built here.**

#### The adversarial self-review — three fixes folded in

The user asked for a review before committing the plan. It caught three things:
1. **Clue-set verification was missing.** The S37 lenses are section-dependent (TRANSIT ← Get-around,
   FORAGER ← eateries, LINGUIST ← non-English); a random/activity article may lack those sections →
   more skips. Added verification check: a random pull must still yield a **playable clue set** (the
   gate skips gracefully — [[project-clue-gate-principle]] — but confirm it isn't a near-clueless game;
   worldwide random should make LINGUIST fire *more*).
2. **The game gets harder — expectedly, not a bug.** Random *obscure* places on the still-binary
   `matchesGuess` (town-only win) crater the casual win rate **until the ladder lands**. Added a loud
   callout: the step-1 bar is *rich + guessable-in-principle + varied + clued*, **not**
   *casually-winnable*; low winnability here is precisely what the ladder fixes.
3. **Accuracy fix:** the swap is anchor *selection* in `pickAnchor`, not a DI menu-source change (I'd
   mis-described it as injecting a fetcher). The shared fetcher stays shared.

Refinements also folded in: step-0 check for *type-split* status categories (pre-filter the pool, cut
re-rolls), lazy pool fetch + pre-warm note (first-game latency), log reject reasons + chosen title to
the recorder.

#### Settled for the eventual ladder (step 3 — recorded so it doesn't relitigate)

- **Progressive-climb UX:** confirm the country when reached, then let the player keep trying for the
  place; give-up reveals the answer and the best rung climbed (matches S18's "climb-height is the
  fitness signal").
- **The ladder rungs ARE the closeness** — no geocoding; continuous hot/cold stays the deferred
  map-picker (product-app).
- **The open call — model-as-referee.** The user wants to *try* letting the model judge the guess (a
  fuzzy "true judge"; "the whole point is to get the model to do as much work as possible"). This runs
  against the just-folded S42/S43/S44 **judgement axis** ([[e2b-voice-not-referee]]: the verdict must be
  deterministic code). **Reconciled as a probe-first breakpoint question:** S42 failed *conversationally*
  (played along with any guess even with the true answer in-prompt), but S43 showed **grounded bounded
  yes/no holds ~95%** — a structured per-rung *grounded* judge (true answer handed in; "right country?
  region? place?" one yes/no each) sits between the two results and is **genuinely untested**. So step 3
  **measures it harness-first, kill-criterion driven, before wiring**, with a deterministic
  exact/synonym backstop against the one disqualifying failure (a false-confirm poisons the round).
- **The unresolved crux I surfaced:** grading is **two-sided** — grounding the *answer* (Kyoto→Japan)
  doesn't help the model resolve *where the user's guess is* ("Manchester"→UK), which is parametric
  geography on the guess side and the exact S42 danger zone. That's the real thing the step-3 probe has
  to hit, not "can it compare two labels handed to it."

#### Verdict + next

Plan for roadmap-C step 1 is build-ready. **Next session = build + on-device test** the random-location
switch (user drives the device — [[feedback-harness-driving]]): does a random pull resolve rich,
guessable-in-principle, varied, with a playable clue set? Then plan the graded ladder (step 3) on the
proven substrate. See [[feedback-dont-curate-anchors]], [[feedback-ai-driven-choices]],
[[project-clue-gate-principle]], [[e2b-voice-not-referee]], [[feedback-session-separation]], #2, #23.
