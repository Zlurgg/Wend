# S162 — the no-count arm, the play's fixes, and one arm per model (2026-11-23)

> Kickoff: [`session-162-kickoff`](../../plans/archive/session-162-kickoff.md). **Done:** the no-count arm built, pre-registered and
> run (NOT ADOPTED). The page's message split was made random-but-seeded and word-capped. Three prompt fixes from the user's play
> were built and run as paired arms (two nulls, one does-no-harm). **The default became one arm per model route** (Apple = web + iOS,
> Bonsai = Android), 15 fresh games were generated on the new Apple default, and two page fixes came from playing them.
> **928 tests** (29 `androidApp` + 899 Android-host), **884 Native, 882 JVM, 15 `generator`, 129 js**, all run this session
> (`game-rules` 14:01–14:02, the rest 16:41–16:42; the last Kotlin change is `ac6ecd4`). `check_web_bundle.py` **PASS** on every build.
> **The user was still playing the 15 games at the close;** that feedback opens S163.
> Next: [`session-163-kickoff`](../../plans/archive/session-163-kickoff.md).

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"ok whats our next session - agp has been updated"* | kickoff summarised; AGP 9.5.2 committed (`198d6aa`) |
| 2 | *"yes go ahead and build it"* · *"yes commit both and write the pre-registration"* | §1 the no-count arm, OFF (`df49a11`), premise corrected (`bda329e`) |
| 3 | *"lets add a randomisation to this logic … so that it reads like someone messaging"* · *"1–4 weighted to 2–3"* | §2 the seeded split (`6501241`) |
| 4 | *"yes start the batch"* | §1 the result: NOT ADOPTED (`454d991`) |
| 5 | *"generate 5 fresh games on the process arm and play them"* · *"the openers read better"* · *"I agree with all the issues … what solutions do you suggest 1 at a time"* | §3 four issues |
| 6 | *"build #1 with 60"* · *"I'm not sure I want to limit sentences … push us back to just listing wiki facts"* | §3 the 60-word bubble (`6abcaf7`) |
| 7 | *"hear #3 first, then batch them together"* · *"yes hear #4 then build them all"* | §4 the three arms and their batch (`8ba282b`, `e7bf181`) |
| 8 | *"we should be combining all our findings into a final arm (default) … one arm that serves web / ios same model and one arm that serves android via bonsai"* · *"what works for one doesn't work for another"* | §5 per-route defaults (`ac6ecd4`) |
| 9 | *"generate 15 games on the new default and play them"* | §6 |
| 10 | *"I don't think we should unzoom the user if they are correct"* | §6 camera (`f1a2c08`) |
| 11 | *"we should warn that's what we are giving … 'They flew this flag'"* | §6 flag lines (`f559a5e`) |
| 12 | *"More interaction with the user would be good … next session"* | seeded into S163's kickoff (`ecc8a68`) |

## 1 · The no-count arm: NOT ADOPTED

**The kickoff's premise was wrong:** it said to pair with DEFAULT because the prompt was *"since joined"*. DEFAULT was not joined; it
still had the per-stop quota (3 blocks in 70 of 75 openers), and S161 had played DEFAULT. So the arm and its control became the
**process arm** (`seeded-default-joined-past-trim-onway`), corrected in the pre-registration before the batch
([`session-162-no-count-arm`](../../plans/session-162-no-count-arm.md)). n=30 paired, wiring 30/30.

**V1 and V5 fired:** `named` median 3 → 5.5, openers naming ≥6 0 → 15; town-clue supply short 1 → 6 (every extra opener name is one
fewer clue, `alreadyNamed`). V2–V4 held. **It is S148's inventory again**: the count is earned on Apple, and *"three stops"* stays.

## 2 · The page's message split

The page split every unparagraphed text 3 sentences at a time, so every ~8-sentence opener drew the same three bubbles. **Now:**
chunk sizes 1–4 drawn at weights 1:3:3:1, **seeded by the text** (FNV-1a + a hand-written LCG, so JVM, Native and js agree, pinned to
an outside computation). Then **a drawn chunk closes before a sentence that would take it past 60 words** (§3). Never inside a
sentence; model blank lines and ≤3-sentence texts untouched. `tools/shown_paragraphs.mjs` counts bubbles with the bundle's own function.

## 3 · The play: four issues, one at a time

Five fresh process-arm games. The user: *"the openers read better"*, and agreed four issues:
1. **Wall bubbles: display, shipped.** Bubbles over 70 words 23.6% → 5.8% on 65 openers, median 3 bubbles per opener, no words
   changed. The remaining 5.8% are the model's own paragraphs plus one 3-sentence opener. **The user ruled out limiting sentence
   length** in the prompt: it would cost the prose and push back toward listing wiki facts.
2. **Recited weather**: the feed's own bullet copied (*"—0°C now, feels like -3°C—"*), 65 of 685 openers S150–S162.
3. **The stock close**: *"The day ended there"*, *"I finished at…"*. S153 traced it to U18's *"Close on one detail, then stop"*.
4. **Invented bearings**: *"I walked east…"*, from the carry sentence's *"on the way"*.

## 4 · The three arms: two nulls, one does no harm

Pre-registered ([`session-162-play-fixes`](../../plans/session-162-play-fixes.md)), each the process arm with one span changed,
n=30 paired on one fresh draw. `tools/play_fix_rows.py` was validated both ways on S162's earlier batches and on planted names first.
**Wiring exact:** each arm's `user_message` = control's with its one change, 29/29 · 30/30 · 30/30.

| arm | control → arm on its row | verdict |
|---|---|---|
| no *"then stop"* | close 14 → 15 (needed ≤ 9) | **NOT ADOPTED**, null |
| no *"on the way"* | bearing 3 → 2 (needed ≤ 1) | **NOT ADOPTED**, null |
| one figure (`- N°C now` only) | temp 0 → 2, doubled copy **0/29** (vs 4/90 in the arms still fed it) | **does no harm**; control drew 0, so no win shown |

- **The close row swings 9–16 across arms that never touch it** (one-figure moved it 14 → 9). The stock close is the draw's, and no
  single-phrase removal moves it beyond that. The levers left: U18's whole target (costs focus) or acceptance (S154).
- **Bearings were smaller than counted:** Lovina's and Praia's were FED (*"8 km east of Singaraja"*). Truly invented: 1–2 per 30.
- **Tsuyama refused on one-figure:** *"LanguageModelError: Response may contain sensitive or unsafe content"*. A NON-GENERATION failure,
  so no retry. The control's Tsuyama on the same feed passed. One anchor, not a rate; seeded, so it will likely reproduce.

## 5 · One default arm per model route

**User: one arm for web + iOS (the same Apple model), one for Android (Bonsai); what works for one model is a hypothesis for the
other.** Before this, one `ArmRails.DEFAULT` served both, and it was still the old per-stop prompt. All tuning since S148 was on the
process arm, so the arm measured was not the arm played (the standing rule, live again).
- `ArmRails.APPLE_DEFAULT` = the process arm's opener + one-figure weather, **`deterministicSeed` false** (a player drawing one anchor
  twice must not get the same day). `ArmRails.DEFAULT` stays **byte-exact as Bonsai's**.
- **`armRailsFor(route, name)`** is the one entry point. iOS and `wend-gen` pass APPLE; Android passes BONSAI. `armRailsNamed(null)`
  now returns null, so a caller that does not say its model fails loudly. `buildGameSession`'s `BASELINE` default is gone.
- Tests pin `APPLE_DEFAULT` = the bench one-figure arm minus its seed, and that Android never plays it. iOS app built (`xcodebuild`).

## 6 · Fifteen games on the new default

`wend-gen --n 15` with no `--arm`, 16:47 → 17:00, 15/15; every record `…_ON_WAY_ONE_FIGURE`, seed unfixed, no `feels like` or `high/low`
fed. Counters: temperatures 0, closes 4 (batch check's end frame 2), bearings 3 (Phnom Penh's *"west bank"* is real), no runaways,
`ends_clean` 15/15, median 126 words. **Counter FAILs 4/15, all the known gap**: one word of a multi-word town name unmasked because
`maskAnswerWords` is off (*Prudente Parque Shopping*, *Hull and District Society*, *Cheongsong*, *Genting* in an unserved clue).
Exported to `docs/test-results/session-162/default/g3/`, served on `127.0.0.1:8745` (`?day=1`–`15`).

**From the play:**
- **The camera unzoomed a correct player** (game 1, USA): the page fitted the country's frame unconditionally, and the USA frame is
  9°N–70°N, near world zoom on a phone. Now a view already inside the established unit is left alone. Driven both ways in headless
  Chrome: zoom 6 → 6.00 unchanged; zoom 1.2 → framed on the USA.
- **The flag is introduced before it is uncovered:** the export copies `image_property` as `clue.kind` (P41 `flag`, P94 `emblem`),
  and a wordless flag clue opens with a line (four country variants, four region variants, picked by day and rung). Seen on day 2:
  *"I kept seeing this flag."* Page only.

## What this session got wrong

- **The kickoff's premise was not checked against the code before the arm was designed:** *"since joined"* was false, and the
  pairing had to be corrected before the batch. Read the DEFAULT rail, not the doc's description of it.
- **The first `messageParagraphs` test name carried a comma** and failed Native's compile; the standing rule existed and was not
  applied until the compiler fired it.
- **The first driven camera check placed the pin on the answer itself**: a bullseye ends the game and the reveal camera moved, so both
  runs ended on the same view and read as a failure. A correct-country pin that is NOT the answer was the right probe.
- **The stock-close threshold (−5) sat at the edge of the row's between-arm spread (±5)**, which the S152 rule (*a one-clause change
  re-rolls the draw*) predicted. The spread was knowable from S152 before the batch.
