# S114 — the first clue baseline on the Apple arm. **The model is not the bottleneck.**

`tools/run_ios_arm.sh ladder seeded 10 docs/test-results/session-114/ladder-baseline`
Whole games: opener, every clue rung, both image channels, scripted guesses at known distances.

## First finding: there was nothing to port

The kickoff said every iOS entry point routes to an opener path and the session's job was to port the
ladder. **Both false.** `-batch N` → `runBatch` → **`GameSession.runLadderBatch`**, wired since S111,
with `buildGameSession` already supplying `upperRungMaterial`, `unitImageFor`, `itemImageFor`,
`reverseGeocode` and `anchorPicker`. The button labelled *"Ladder batch ×3"* was accurate.

**Nothing was blocked — it was never run.** S112 and S113 used `-capture` / `-replay` / `-openers`
exclusively, so three sessions measured the game's opening move and nothing below it. The only thing
built this session is `run_ios_arm.sh ladder`, so the batch is repeatable and self-reading.

## The structure works, first time, with no changes

| row | n=10 games |
|---|---|
| outcomes | 5 `GUESSED_CORRECTLY`, 5 `OUT_OF_GUESSES` |
| chain shapes | 4 `COUNTRY→REGION→TOWN`, 6 `COUNTRY→TOWN` |
| rung moves | **earned 7**, reveal-and-advance 4, town-rung exhausted 5 |
| clues by rung | COUNTRY 10, TOWN 25, REGION 1 — **served 36, dropped 0** |
| bands below country | TOWN: BULLSEYE 5 · HOT 5 · WARM 11 · LUKEWARM 4 — **the scale spreads** |
| wrong-country pins | 6/56, **all voiced at COUNTRY** — S95 routing holds |
| waited | **median 0.0 s**, 26/36 served with no wait — pre-generation works |
| unit image | 10 served, all P41 | 
| town image | **13 of 25 town clues = 52%** (projection 59%) |

**Every path the S94 scripted player exists to reach, fired.** No new engineering was needed to make
this model play a whole game.

## The headline: RECITATION IS A FEED PROPERTY, NOT A MODEL PROPERTY

**17/36 = 47% of served clues lift ≥6 words verbatim from their fed slice**, longest 40 w. That looks
alarming until it is put beside the baseline it belongs to.

| | Apple (S114) | Bonsai (S107) |
|---|---|---|
| all rungs | **47%** (17/36) | **41%** |
| COUNTRY | **60%** (6/10) | **60%** (COUNTRY+REGION, pre-fix) |

**The rates are the same.** Both models recite the upper-rung prose slices at the same rate, because
the upper rungs feed *article prose* and prose invites lifting. S98b already moved this once, 56% →
41%, by changing the feed — not the prompt, and not the model.

*A baseline computed on a different denominator is not a baseline* (S107): the all-rungs and
COUNTRY-only figures differ by 13–16 pp on both arms, so they are quoted separately.

## …and the human read says the same thing, by rung

**The TOWN rung is good.** Grounded 23/25, specific, observational, in Pip's voice:

> *"Plaza Rizal was a busy, bustling place. People were walking past the monument to José Rizal, and
> a group of children were playing with a ball near the statue of Carlos P. Garcia."*
>
> *"The crypt of Notre-Dame Basilica-Cathedral was full of people, mostly men."*

**The COUNTRY rung is encyclopedia, and often not Pip at all** — first person appears in only **6 of
10** COUNTRY clues against 15 of 25 at TOWN:

> *"In the region, there are hundreds of less prominent languages spoken by 40–50% of the population,
> serving as the 'lingua franca' of the Northern region. The cuisine is among the great cuisines of
> the world."*
>
> *"The country was large and complex, with **over 340 million people**"*

**That second one is S107's wrong-unit-noun defect, with the same figure**, found there on Bonsai as
*"The city has a diverse population, with over 340 million people"*. Same defect, same number,
different model — which is as clean a demonstration as this corpus offers that the upper-rung clue
problem belongs to the feed.

Two clues invented outright, both from thin upper-rung slices — *"I walked with the OCC Founder
through Kibera"* and a **fabricated sign** (*"a sign that read 'Jaspal Rana Shooting Range'"*, with
people *"holding guns"*) — which the clue system prompt explicitly bans. That is S107's
*narrating-Pip-with-invented-detail* class, also found on Bonsai.

## The decision this batch earned: DO NOT run the prompt bracket

The kickoff planned `ladder` vs `ladder-minimal` from the first batch. **The baseline says that would
measure the wrong variable.** The clue prompt is not what is failing — the town rung works under it,
and the upper rungs fail in ways already documented on Bonsai under the *same* prompt. Tuning a clue
prompt against a feed problem is *tuning a feed before knowing whether it is needed* (S100) pointed
the other way.

It is also not runnable as a clean A/B yet: **`runLadderBatch` has no place-matched replay by
design** (user, S94), which is right for structure rows and wrong for a prompt arm — it would be two
independent draws carrying the full ~20pp floor, the mistake S113 spent a session diagnosing.

## What this means for the branch's question

**On the clue side the Apple model is not the bottleneck.** It plays whole games, its clue counters
sit on Bonsai's baselines, its town clues are good, and its upper-rung clues fail in exactly the ways
this repo has documented on Bonsai since S106 — *"that is the player's first complaint — the clues
don't help — and none of it is fixed."*

**No disqualifying clue-side failure was found.** The remaining opener question is thinness, and the
remaining clue question is the upper-rung feed, which is model-independent and pre-existing.
