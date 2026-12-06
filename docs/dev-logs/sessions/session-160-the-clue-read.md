# S160 — the clue read (2026-11-19)

> Kickoff: [`session-160-kickoff`](../../plans/archive/session-160-kickoff.md). **Done:** a player-view packet of the S159 control (30)
> and S154 (15), the user's read, Claude's sealed read, the three S154 symptoms grepped, the country-feed repetition traced to the
> code and measured on the corpus, and the brevity arm seeded after S161 (`50cb07f`).
> **914 tests** (29 `androidApp` + 885 Android-host), **870 Native, 868 JVM, 15 `generator`, 121 js**. **Only `shared:jvmTest` ran
> this session (16:28)**, because the one new file is a jvmTest. Every other suite carries its S158/S159 date
> (`shared` host and Native 18 Nov 13:38, `generator` 18 Nov, `game-rules` and `androidApp` 17 Nov); nothing in them changed.
> Next: [`session-161-kickoff`](../../plans/archive/session-161-kickoff.md), step 3, the overall appearance of the game.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"whats our next session"* | the S160 kickoff summarised |
| 2 | *"ok - build it, also prep to read it as well"* | §1 the packet; §2 Claude's read, sealed |
| 3 | *"how similar are country level clues … do we always feed it the same info … is it because the rotating lense is talk … I can't remember if we still rotate"* | §3 the rotation traced |
| 4 | *"is there a solution to it?"* | §3 four options, ranked |
| 5 | *"note it in carried and run the corpus check while I read"* · *"I think they look good"* · *"both the openers and clues could do more with all the info they are being given — its too brief?"* · *"tidy up the artifacts"* | §4 the corpus check; §5 brevity; the packet artifact deleted |
| 6 | *"remove the 3 cap and see what happens to the opener … 3 was chosen so that it left some for clues … we removed the clues from the opener pool … it was also done for the simpler bonsai model … if it doesn't need a hard cap we should let it speak"* | §5 premises checked; the arm seeded in the S161 kickoff |
| 7 | *"yes run the suite and commit"* | `50cb07f` |
| 8 | `/close-session` | this close |

## 1 · The packet

An artifact (since deleted, at the user's request) showed each game as the player sees it. The masked opener was split with a Python
port of `messageParagraphs` (opener: no single-newline split; clue: split), and the clues followed in reveal order with their rung.
The place, the fed slice and the photo's subject sat behind clicks. Unreached pre-generated clues were dimmed; withheld clues showed
only that the player got nothing, because the withhold note names the answer (*"every attempt leaked: Finnish"*). Marks went to the
artifact's db. **The user's verdict was *"they look good"*, with one mark recorded (S159-01 country, good).** No BROKEN count from
the user; this was a gestalt read, not a graded one.

## 2 · Claude's read (sealed until the user's, kept in `docs/test-results/session-160/claude-read-S159.md`)

- **S159: 2 broken of 93 text clues.** 12[3] *"the mini fountain at the centre of the fountain's base, three times for good luck"*.
  13[2] *"very metropolitan, with at its hub."*: a masked name leaves a hole, the same kind of fault as S154's *"U."*.
- **S154: 3 broken of ~50.** All three are S154's named symptoms plus one garble. **The rate is flat; at these n there is no trend.**
- **Symptom grep, served and unreached text clues (S159 n=115 / S154 n=60):** ends on `U.` 0 / 1; a temperature clause 6 / 2;
  a peak or height in metres 3 / 1. **The string `U.` is gone, but its mechanism is not** (13[2]). S159's temperature clauses are
  well-formed, not garbled, and **5 of the 6 are one sentence stamped across five Hungary games**.
- **One invention a player might notice:** 13[6] (unreached), *"a Betsy Ross original"* on Prospect Hill.
- **A natural pair:** Gyenesdiás is in both sets, and its country clue and altar clue are word-for-word identical. The seed is the
  place.

## 3 · The country clue repeats within a country, and why

The user saw S159-02's country clue lead on Talk and asked whether rotation still runs. **It does**: `buildRungSlice` rotates the
leader over Eat/Climate/Talk (Understand never leads), and every section slides to one of up to 3 windows, seeded from the place's
article title. **But the caps (340 + 220 + 200 + 320) exceed the 900-character budget, so every section is fed every game.**
Rotation reorders a fixed set of facts and changes which window of each is read. A short section has few windows, so it arrives
near-verbatim. The model then picks the most concrete line whatever leads: Lenti led on Talk and wrote the climate sentence. The
redaction leaves holes in the feed that the model can copy: *"mainly in the of Pest"*.

Options, ranked: (1) feed the leader plus one other section; (2) widen the pool to Respect/Drink/Buy/Do; (3) seed per game (no help for
a short section, and it costs the replay); (4) per-player history (the product's answer, not the bench's).

## 4 · The corpus check (input side, no model)

93 countries (every one in the records; Paraná has no page), 200 seeds each, the real `rungSections` + `buildRungSlice`. The variants
come from a test-side `compose()` asserted byte-identical to `buildRungSlice` on all 93×200 feeds when handed every section.

| | median top-sentence share | countries ≥ 90% | distinct sentences | feed |
|---|---|---|---|---|
| today | 0.60 | **18 / 93** | 20 | 736 chars |
| leader + 1 + Understand | 0.41 | 2 | 20 | 600 |
| leader + Understand | 0.36 | 0 | 20 | 430 |
| leader + 1, wider pool | 0.36 | 0 | **38** | 555 |

- **The known-answer check corrected the claim that motivated it.** Hungary's sentence is in **70%** of feeds, not 100%: its
  Climate section has a second window. Five of five in S159 was a 17% draw. The mechanism is still real across the corpus: Nigeria,
  Senegal, Slovenia, Chile, Norway, Belgium and Latvia sit at 1.00, almost all on a one-window Climate sentence.
- **The floor is about 0.36, and it is Understand**: unrotated, fed every game, 3 windows.
- **Limit:** this is input only. What the model picks can concentrate a 20% sentence into more than 20% of clues.

Carried with its candidates, not fixed: the clue side closed at S159, and only a player who repeats a country sees it.

## 5 · Brevity, and the "three stops" premises

The user: the openers and clues *"could do more with all the info they are being given"*. **Measured on S159, it is the prompt, not
the model.** The opener is fed ~890 words and 18 items and writes **135 words naming 3**, under *"Three stops, one day going by. Keep
it tight and finish your sentences."* Clues are fed 130–180 words and write **29–34**, under *"a sentence or two … Then stop."*

The user asked to remove the cap (*"let it speak"*). Three premises were checked:

- *"3 was chosen to leave some for the clues"*: **not in the record.** S148 made the count a bound on list mode and, by the user's
  goal, a leak control.
- *"We removed the clues from the opener pool"*: **false.** All 84 S159 town clues were fed an item from the opener's own menu;
  clues dedupe against what the opener NAMED (`GameSession.kt:563`). Every extra name the opener writes is one fewer for the clues.
- *"It was done for Bonsai"*: it started there, **and S148 re-earned it on Apple**. Dropping the count inventoried (`named` 2 → 10),
  n=12, on two arms. The user picked that inventory arm, Buffalo A, as the best story at the time.

So the count is earned, but on n=12 and an older prompt, against a user read that now points the other way. **The arm:** remove
`"Three stops,"` and nothing else, OFF, n≈30. Pre-registered rows: `named` in both directions, runaways and words max, **town-clue
supply after the dedup** (the row the arm could buy its win with), and the human read on story vs list. The clue arm (*"two or
three sentences"*, risk row invention) runs separately, after it. **Seeded in the S161 kickoff as its own session after S161.**

## What this session got wrong

- **"Hungary's Climate section is only two sentences, so it is fed every game" was read off the code and stated to the user as a
  fact.** The corpus check's known-answer row was the first thing to test it, and it said 70%. The mechanism stood; the instance
  was overstated. *A mechanism read off the code is a prediction, and its own instrument is what checks it.*
- **The user's read was not graded**, so no BROKEN count from the user exists for S160. The kickoff asked for one. The verdict
  *"they look good"* stands as given, and Claude's 2 broken of 93 is one reader.
