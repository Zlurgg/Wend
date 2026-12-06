### Session 17.5 — S18 planning: guess granularity = country-graded, country Step-0 first

**Planning session, no code, no measurement.** Settled the one design choice the S17 close flagged as load-bearing for the guesser-eval runner build (thread E) — *guess-match granularity* — and the consequences cascaded far enough to re-sequence Session 18. Read alongside the updated [`session-18-guesser-eval-runner`](../../handovers/session-18-guesser-eval-runner.md) handover, which carries the *now*; this entry is the *why*.

#### The decision chain

Started at the S18 handover's open question (region vs town) and the discussion walked it one rung further than either:

1. **Town rejected.** Every printed-token cell becomes a giveaway, and it only challenges players who already know UK micro-geography.
2. **Region rejected as the ceiling.** User's load-bearing point: *region names only work for countries you know well.* "Drop me in a French town and I won't name the French region" — region granularity silently assumes a home-country player.
3. **Country chosen** — the original Geoguessr inspiration. The move that **converts place-names and region-names from giveaways into genuine clues**: "Cornwall" / "Tate St Ives" / "the Lake District" all just point at *the UK*, reachable only by *knowing* those are British. Nothing on the page is the answer; everything is a clue you convert with knowledge.
4. **Scored as a graded ladder country → region → town** (closer = more credit, not binary) — Geoguessr-faithful, and the first rung of the eventual hot/cold similarity scoring (Köppen / language-family / cultural-distance from `location-data-api-options`).

**Key distinction — this is NOT the deferred S14 country-scope.** S14 proposed coarsening *what Pip writes* (country-level travel impressions), which would throw away the rich S16 Wikivoyage town detail. Here **Pip's narrative stays specific and town-level (unchanged); only the *guess target* widens to country.** Richness stays, the ruler coarsens — keeping the conceit ("Pip really went to a specific real place") *and* getting the Geoguessr win-condition. This partially **un-defers S14**: only the anchor-list-and-corpus half, not the narrative-coarsening half.

#### Why it re-sequenced Session 18

The country decision changes the *guesser itself*, not just the scoring rule — so building the runner around the S17 UK-town guesser would mean re-authoring the load-bearing artefact (the prompts) and re-deriving the buckets anyway. Two things are granularity-dependent:

- **The median persona flips** — from S17's UK-resident casual to a **global Geoguessr casual** (recognises scripts, world landmarks, climate, broad cultural markers; *no home-country assumption*).
- **The G1/G2/G3 taxonomy may transform** — G1 fame-giveaway survives (Eiffel Tower → France), but **G2 copy-to-win largely dissolves** (copying a town name no longer wins without knowing its country — the whole reason country was chosen) and G3 grows. Per #23, measure whether the UK taxonomy transfers; don't assume it.

The runner *plumbing* (pull JSON → drive agents → LLM-judge grade → bucket → output spread) is granularity-agnostic and survives either way. So the session re-sequences to build the runner **once**, against a validated country guesser:

- **Step A** — generate a small multi-country corpus (~6-8 distinctive countries via the S16 Wikivoyage pipeline; one device run — the prerequisite the old "build on UK data first" lean was dodging).
- **Step B** — country Step-0: a manual ceiling + global-median guesser pass (no code, exactly as S17 did for UK) to validate the flipped persona + confirm the bucket taxonomy *before* hardcoding it.
- **Step C** — build the runner around the validated country guesser.
- **Step D** — expand to the full ~20-30-country set for the production measurement.

(The earlier "Phase-1-first / build on UK data" framing is superseded — the UK S16 batch reads flat-100% at the country rung, so it can't validate the country-scope guesser; it stays useful only for the region/town rungs.)

#### Methodology

- Applies **#23** (no commit on N=1 / don't assume): the UK-derived G1/G2/G3 taxonomy is *measured* at country scope (Step B), not carried over.
- The leak definition stays player-relative ([[feedback-answer-leak-definition]]) — but the *player's reference frame is granularity-dependent*. At country scope even region names are clues, and true giveaways shrink to globally-famous fame, not UK-internal fame. Memory updated this session with the global-median refinement.
- #25 (knowledge-stratified guesser spread) promotion criterion unchanged — still pending the runner corroborating the spread on a second corpus.

#### Docs changed

- `handovers/session-18-guesser-eval-runner.md` — `DECIDE FIRST` → `SETTLED` block (country-graded); `The build` → re-sequenced `Sequence` (Step A→D, country Step-0 first); open-questions trimmed to the genuinely-still-open (hosted-guesser mechanism, median honesty, multi-country anchor list, region-key labels).
- `handovers/post-14b-roadmap.md` — thread-E line carries the decision + re-sequence one-liner.
- Memory `feedback-answer-leak-definition` — added the granularity-dependent median-persona paragraph.

#### Verification

- No code, no build, no tests (planning + doc session). Verification is the consistency of the three updated docs + memory, which now all describe the same sequence.

#### Next session

Session 18, opening at **Step A** (multi-country corpus) — the planning is done, granularity is settled, the runner is built last. Read the S18 handover's SETTLED + Sequence sections first.
