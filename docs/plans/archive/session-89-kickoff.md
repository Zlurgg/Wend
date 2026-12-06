# S89 kickoff — build the per-category fetch in Kotlin, then play the game

> Handoff written at S88 close. Paste this to start the session.

**S89 — port the per-category pin fetch into the app, get the app running on it, and playtest.**

Read first: the S88 block in `CLAUDE.md`, then
[`session-88`](../../test-results/session-88/README.md) — §8 is the design being built, §1/§5/§7 are the
three architectures that were measured and rejected on the way, and you should not re-propose them.
The working reference is `pin_ab.py` in the bench (`~/StudioProjects/quant-spike/`), function
`cat_pins`.

## What S88 settled

**The model uses a fed pin.** This was unmeasured for two sessions and it is the finding everything
else hangs on: a fed landmark is named in **63–75%** of openers against a **19%** baseline for an
ordinary fed listing — roughly a 3× lift, far outside the ~20pp naming noise floor. It frequently
opens the piece ("I walked across the Golden Gate Bridge at dawn…"). **The channel works.**

**Per-category (CAT) beats the S87 near-pin pipeline (NEAR)** — on everything except naming, where the
two are inside noise and cannot be separated at n=8.

## The build

Mirror `cat_pins`. Eight narrow queries, **run concurrently**, top 1–2 each, drop any that time out:

```
?item wdt:P31/wdt:P279* wd:<ROOT> .
SERVICE wikibase:around { … 15 km … }
?item wikibase:sitelinks ?sl .
?article schema:about ?item ; schema:isPartOf <https://en.wikipedia.org/> .
ORDER BY DESC(?sl) ?item  LIMIT 2
```

Roots — the variant-D set **split out rather than unioned**: `museum Q33506 · religious building
Q1370598 · landform Q271669 · body of water Q15324 · park/protected area Q473972 · archaeological
site Q839954 · monument Q4989906 · tourist attraction Q570116`.

Then one batched `prop=extracts&exintro&exlimit=20` for the intros, capped by `capStopDescription`.

**Why this shape, in one line each:**
- **Concurrency is load-bearing.** Summed, the eight queries are 2–5× a single global query; run in
  parallel the cost is the slowest one — 12.2 s median vs NEAR's 14.4 s, and a 20 s worst case
  against NEAR's 82 s-then-failed.
- **The category IS the filter.** It subsumes both the variant-D allow-list and the admin exclusion —
  a county cannot win the "museum" slot — so `PLACE_ROOTS`/`ADMIN_ROOTS` and the whole union pool
  come out. Fewer moving parts than what is in `NearPin.kt` today, not more.
- **`?article` is not OPTIONAL.** No enwiki article means we can neither describe it nor expect
  anyone to recognise it; requiring it does the fame filtering and the description sourcing at once.
- **Keep the name-leak exclusion and the bare-QID guard.** Both are ported and unit-tested in
  `NearPinTest`; a fresh draw produced `Q125335943` as a top pin without the latter.
- **Rank within a category by sitelinks, not pageviews.** Once communes and admin units cannot enter
  a category, sitelinks ranks same-kind candidates acceptably — and it is free, where pageviews is a
  separate service with a cold-cache continuation trap (§2).

**What to delete from `NearPin.kt`:** the union pool, `PLACE_ROOTS`/`ADMIN_ROOTS` as a filter stage,
`PageviewClient`, and the `rootsFor` classification query. Keep `answerTokens` / `namesTheAnswer` /
`QID_LABEL` / `median` and their tests. `NearPinPortCheck` becomes obsolete — replace it with the
equivalent check against `cat_pins`.

## The one thing that must be solved before it ships

**Feeding descriptions imports town-name leaks.** Measured: **5 of 15 arm-runs wrote the town name
into the opener**, and in 4 the fed pin's own description contained it — Gonzaga University's intro
says *"in Spokane, Washington"*, and the opener said Spokane. v11's rule (*"If its description names
the town, write the place and leave that part out"*) was ignored about a third of the time.

**Fix it on the DATA side, not with another rail.** Strip the known town/country from the description
before feeding it. This is not the text-redaction pass S58 reverted — it is redacting a *known
answer* from *our own input*, precisely what `deLeakAttribution` already does for the postcard
credit. Re-measure the leak rate after.

## Then: get the app running and play it

The point of the session. Wire CAT into `fetchItineraryContext`, keep the dev-dialog arm button,
run a batch, then **actually play some games** — the S87/S88 arc has been entirely instrumented
reads and nobody has played a game with pins in it.

Watch for, and judge as a player ([[feedback-good-clue-not-no-defects]]):
- Does the day read as a real day, or as a landmark plus a shopping list? The pin lines are
  *nouns*; the listings are *activities*. Pip's writeups are supposed to centre on what Pip did.
- Is it now **too** guessable? Golden Gate Bridge in the first line is not a puzzle.
- How many pins should be fed? CAT returned 1–6. The **clue-reserve vs opener split** is still an
  open decision and now has real material to decide on: route the top-N to the ladder, the rest to
  the opener — or the reverse.

## Known-unresolved, carried

- **The extent problem.** Wembley Stadium for the City of London (13.7 km); Aachen Cathedral for
  Vaals — 4.8 km but **across a national border**, pointing a guesser at Germany when the answer is
  the Netherlands. A point coordinate cannot say whether Pip could have been there. S87's position is
  that this goes to a **model-ranker**, not to geometry.
- **Coverage.** CAT returned zero pins for one anchor in eight (Neuland) and one pin for two others.
  A fallback matters more now that the pin is load-bearing.
- **Dense-city latency.** Unsolved by every architecture tried; CAT merely makes it tolerable
  (20 s worst case here). If it bites, the options are a density-keyed radius or precomputation —
  the latter rejected by the user on the grounds that a shipped table makes the app a renderer for a
  static corpus.

## Standing rules that bit this session

- **Fresh anchors every pass** ([[feedback-fresh-anchors-each-pass]]). S88 probed the same five
  places repeatedly before catching itself; the per-category result only became trustworthy when it
  was re-run on a fresh draw, where the unfiltered pool returned *an airline* and two historical
  states.
- **Run the configuration you are about to adopt** ([[feedback-verify-the-control-is-held]]). Three
  architectures were proposed with a rationale and killed by their first measurement.
- **Measure the channel before refining it.** Two sessions went into ranking *which* landmark to
  fetch before anyone checked whether a landmark gets used at all. Cheapest decisive question first.
