# Session 81 — the pipeline conversion (Phase 1 + Phase 2)

> Plan: [`session-81`](../../plans/archive/session-81-pipeline-conversion.md) · build order:
> [`test-2-ladder-build`](../../plans/test-2-ladder-build.md) (this is its Phases 1 and 2) ·
> reasoning: [`e2b-vs-bonsai-workflow-map`](../../plans/e2b-vs-bonsai-workflow-map.md).

**S80 swapped the MODEL. This session converted the PIPELINE.** The distinction is the whole point of
the session: after S80 the game ran entirely on Bonsai with no E2B anywhere in it, but the *message*
Bonsai was being handed was still E2B-shaped — capped at 4 of 13 fetched stops, carrying Get-around
and climate prose, with no live weather, picked by a tier scheme that ignored termination. Every item
below was decided and measured in S76–S79; none of them had been implemented.

No tuning. Deliberately: tuning against a message shape that is about to be deleted fits the scaffold
to a structure that is moving, which is the same error class as S77's fixed-anchor overfitting
([[feedback-fresh-anchors-each-pass]]). The order is **convert → read → tune**, and the read belongs
to the next session, because only now does the app feed what the host harness fed.

## What landed

**1 · Get-around and climate deleted from the message.** Both had zero live consumers and the S80
Madrid opener narrated Get-around straight back at us — the metro, "Zone A". `ItineraryContext` went
from five channels to three (`placeContext`, `image`, `live`).

**2 · Live weather + the real local date, replacing the climate prose.** New `harness/LiveFacts.kt`,
ported from the host harness's `fetch_live.py` (proven S77): Open-Meteo current + daily on the
anchor's own coordinates — no `prop=coordinates` call, they were already in hand — keyless, one HTTP
call. The only decode is the **WMO weather-code enumeration**, an API enum with documented meanings,
not vocabulary we author ([[feedback-ai-driven-choices]]). The block is the tuned **lean** one:
condition word first (primacy), rounded temperatures, no clock times, no percentages, no decimals —
because the fat block got *recited* rather than felt. Wind stays a number; the Beaufort-word variant
was read on a fresh draw and not adopted, and that stays settled. The date is the local date **at the
place** (Open-Meteo resolves the timezone from the coordinates), which is what makes the fed weekday
right for Pip rather than right for the phone.

**3 · Arm B adopted properly — `ITINERARY_STOP_CAP` deleted.** S79 ran the A/B, arm B won, it was
adopted, and the code never followed; the S80 run fetched 13 menu lines and fed 4. The cap was built
for a measured *E2B* failure (S47/S67: openers over-listed and spilled into "the next day" when handed
6–9 stops) that did not reproduce on Bonsai — `ends_clean` 25/30 in both arms, and the invented
specifics the cap was meant to hold down actually fell. Adopted on the honest grounds: not "B wins"
(n=10, and naming sits inside the ~20pp noise floor) but that it costs nothing measurable and replaces
a shuffle choosing with the **model** choosing. Eateries merged into the one balanced menu, split by
type at render, so food is bounded by `balanceListings`'s own cap instead of a second channel with a
second cap.

**4 · `Listing` un-flattened onto the typed fields.** `parseOneTemplate` already parsed
`address`/`lat`/`long`/`directions`/`hours`/`price`/`alt`/`wikidata` into a map and dropped them. The
S79 census measured what that binned across 1,168 listings — address 78%, lat/long 67%, directions
43%, hours 41%, price 35%, alt 17%, wikidata 9% — while S77 watched the model *fabricate replacements*
for exactly that material. `MenuFetch.Success.menu` is now `List<Listing>`, so records stay typed to
the prompt builder and into the recorder; rendering a record to a line became a narrator concern.

Two properties this buys that the flattened shape could not: **typed fields cannot weld** (a parsed
address is present or absent — it cannot be stapled onto a neighbour the way S77's Bangkok adjacency
weld fused three listings out of one prose sentence), and **identity survives** (the distiller
*rewrote* listings, so `address`/`hours` could never be joined back — S79 §8b; nothing rewrites now).

**Deliberately NOT done: feeding the new fields to the model.** The menu still renders
`name — description`, the shape v9 was tuned against. Which typed fields reach the prompt is a content
change that wants a measurement, not a guess — richness is structure, not volume.

**5 · The host picker, ported.** The app's tier scheme (3 = clean and names ≥ 2, 2 = clean, 1 = leaks)
ignored **termination** entirely, so it could prefer a candidate that trails off mid-sentence over one
that finishes — and termination is the axis v9's adoption actually rests on (`ends_clean` 22/30 → 29/30
was the result that replicated; the naming advantage did not). Now the host's lexicographic key:
`(clean, ends_clean, named, -words)` where `clean = no leak AND ends_clean AND no next_day`. The
early-break on the first tier-3 is gone — it made the pick order-dependent, and with N cut to 2 it
saves at most one generation.

**6 · `ITINERARY_ATTEMPTS` 3 → 2.** Host-side best-of-N was free; on device it is the dominant
latency — ~21–35 s per attempt on the GPU tier and ~2:15 on the CPU fallback. N=3 is one to three and
a half minutes before the player sees a word. Noted for the later rail audit: best-of-N is itself a
small-model compensation, so this is a partial rail subtraction as well as a latency fix and should
not be counted twice.

**7 · The leak rail re-based.** Three changes, all data-supplied:
- **Phrases, not tokens.** Tokenising split "Norfolk Island" into {Norfolk, Island}, so Pip writing
  "the island" about an island scored as a leak; likewise "Cape" for Cape Canaveral and the literal
  strings "(North"/"Carolina)". Slashes **and commas** separate Wikivoyage title parts, parentheses
  hold the disambiguator — structural, not a curated list of generic nouns to ignore.
- **Handed-name stripping replaces the adjacency heuristic.** The old check asked "is the adjacent
  word capitalised?" — a proxy for "does this look like a feature name". Stripping every name we
  handed over asks the question that matters, *was it given to us*, and gets right the case adjacency
  silently cleared: a landmark the model pulled from **recall**. `detectBareLocationLeak` was deleted
  rather than kept alongside, because two contradictory answers to one policy question is worse than
  either.
- **P1549 demonyms + P1705 native label**, from Wikidata. The host harness carried a hand-written
  America/Britain table which cannot survive a random draw; S80 proved P1549 supplies those terms and
  many more with nothing hardcoded ([[feedback-ai-driven-choices]]). P1705 closes a hole a Latin-token
  scan cannot see at all — the town's own name in its own script. `PLACE_CONTEXT_CACHE_VERSION` bumped
  to 3 so pre-S81 entries can't silently run the rail with no demonym terms in it.

**8 · The UI stopped advertising a feature that does not exist.** The thread promised "Clues unlock
once you find the country", and reaching the country only downgraded that to "No more clues" — there
are no clues at all until Phase 3. The Ask-Pip control is hidden behind one flag rather than
relabelled, so the ladder restores it with a one-line change.

**Also: `SenseLens` deleted** (on the Phase 2 list). An E2B register compensation; v9 carries its own
register clause, and S80 had already taken the append off the game path.

## Verification

- **197 unit tests green** (was 186). Net of deleting the four adjacency tests and the two cap tests
  whose caps no longer exist, and adding coverage for the typed-field parse, the live block's shape
  and its independent gating, the phrase split, handed-name stripping, demonyms, and a native-script
  bare name.
- **`assembleDebug -PwendOpencl`** builds with `libggml-opencl.so`, no `libOpenCL.so`, no LiteRT.

### Live on the emulator (`Wend_Bonsai`, CPU tier — random anchor **Awashima**, a small Japanese island)

Every converted item shows up in one run:

```
narrator ready on CPU
Resolved 'Awashima' → 'Awashima' (14512 chars, 15 listings → 12 balanced candidates);
    12 menu lines (typed: 6 address, 12 coord, 6 hours, 10 alt)
Itinerary context 'Awashima' → country=Japan, language=Japanese, image=✓,
    weather=clear sky 24, date=2026-08-10T01:15
prompt 793 tok / 68482 ms | gen 237 tok / 27164 ms = 8.72 tok/s
Itinerary attempt 0 for Awashima: clean=true ends_clean=true next_day=false named=2/12 words=190
Itinerary attempt 1 for Awashima: clean=true ends_clean=true next_day=false named=3/12 words=192
```

- **Typed fields populate** — 12/12 coordinates, 6 addresses, 6 opening hours, 10 `alt` names, on a
  place whose article is only 15 listings long.
- **Live facts land, and the date is the LOCAL one** — `2026-08-10` in Japan while it was still the
  9th here, which is the property the whole date change exists for.
- **The full menu is fed** — 12 of 12, where the old cap would have fed 4.
- **The picker key reads out per attempt**, and both attempts were clean and terminating, so the
  third term decided it: attempt 1 at 3 named beat attempt 0 at 2.

The opener itself, which is the thing worth reading:

> The Itabi at Kanon-ji stood still in the morning, its mossy stone face catching the sun like a
> quiet breath. I walked to the edge of the shore, where the sea air carried the sharp tang of salt
> and the faint hum of tide. Wind stirred the seaweed at the edge of Kamaya Beach, lifting it in
> slow, rhythmic waves, as if the island itself was breathing.
>
> I stopped at Shop Kinbei, where dried octopus was wrapped in bamboo and sold with a smile that
> didn't quite reach…

Three real named stops, terminating, no bare-naming of Awashima or Japan. **No Get-around drift** —
the thing "Zone A" was. The fed `clear sky` is present as weather Pip is in rather than weather
recited, and no figure appears. The Ask-Pip control is gone from the action bar.

**One observation, not a claim: the prompt got SMALLER while feeding 3× the stops** — 793 tokens here
versus 894 in the S80 Madrid run. Deleting Get-around and climate more than paid for the full menu.
That is two different places with different-length descriptions, so it is not a controlled
comparison; it is worth a real measurement in the next session's read, because prompt size is now a
latency lever (prefill was 71% of this attempt's wall clock).

### The user played it to completion — and it made the clue-shaped hole obvious

Record: [`session-81-game-awashima-20260809.json`](../../test-results/session-81-game-awashima-20260809.json)
— `GUESSED_CORRECTLY`, 52 minutes, 8 guesses, **`clue_reveals: []`**.

Thailand (COLD, 4,640 km) → **Japan on guess 2, country won** → then Hokkaido 501 km → 377 → 158 → 45
→ **66** → 21 km BULLSEYE.

**The country was never the hard part.** The opener named Kanon-ji, Kamaya Beach and Shop Kinbei, and
that reads as Japan to anyone who has seen a Japanese place name — so the *upper* rungs the ladder is
designed around had nothing to do here, and **six of eight guesses were spent below the country**,
where there is currently no information at all. The trajectory regresses twice (guesses 3 and 7 land
further away than the one before): with only a warmth band and an arrow there is nothing to reason
*from*, only a gradient to feel along. That is the S62/S63 tap-fest, intact, and the clearest argument
yet for the ladder — **plus a hint about where it earns its keep: below the country, not above it.**
n=1 and an unusually legible anchor, so the honest claim is that **which rung strands the player is
anchor-dependent**, which is itself a design input against a fixed ladder shape.

**One live defect it exposed, on the verdict surface rather than the clue path:** guess 1, at 4,640 km
and scored COLD, was voiced *"You're not far off, but you're definitely in the wrong corner of the
world."* **"Not far off" contradicts the band it is voicing.** Same class as S77's inversion — the
geometry is right and the prose talks over it, against S77's finding that the band gloss is
load-bearing data. Carried into the clue-design session, because a ladder clue and a verdict that
contradict each other would be worse than either alone.

## Out of scope this session, by decision

- **The GPU check on real hardware** (user) — the conversion does not depend on it, S74 already
  measured the tier working, and the emulator is a correctness loop.
- **The rail audit** — the rails were built for a model that could do less than Bonsai, so each wants
  subtracting and re-measuring; that cannot be judged while the model is being fed the wrong shape.
- **Tuning of any kind**, per the top of this file.
