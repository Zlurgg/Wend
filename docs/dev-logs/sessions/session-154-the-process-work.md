# S154 — the process work, on the settled prompt (2026-11-17)

> Kickoff: [`session-154-kickoff`](../../plans/archive/session-154-kickoff.md), which defers to
> [`session-152-kickoff`](../../plans/archive/session-152-kickoff.md) §2–§5.
> **All four done.** Word mask built OFF (+116 answer words covered in 58 of 930 games); `post_batch_check.py`; the pass bar
> in `web-game-and-site` §4.1; **one fresh batch through the whole process: 15/15** (S150: 14/15).
> **892 tests** (29 `androidApp` + 863 Android-host, `shared` ∪ `game-rules`), **850 on Native, 847 JVM**, 15 `generator`,
> 116 js. `shared`, `androidApp` and `generator` ran today; `game-rules` did not (11-12).
> Results (gitignored, local): `docs/test-results/session-154/` (`batch/` + `check.json`, `g3/` exports + `review.json`).
> Next: [`session-155-kickoff`](../../plans/archive/session-155-kickoff.md) — **the format and appearance of the text** (user), a
> display session, not a model one.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"next session - whats the plan"* | The plan from the two kickoffs: mask gap, then the post-batch check, the pass bar, one fresh batch. |
| 2 | *"go ahead, start with the mask gap"* | §1 below, `e060270`. |
| 3 | *"commit it, then on to the post-batch check"* | §2 below, `2b7ac46`. |
| 4 | *"commit it, then on to the pass bar"* | §3 below. |
| 5 | *"fail it, commit, then on to the batch"* | An answer word readable in the opener now FAILS (§4.1 rule 1, the check follows), `9032888`; §4 below. |
| 6 | *"pass Gyenesdiás, agree with your shapes, write it up"* · *"I agree"* | `review.json` **15/15**, shapes 12 · 3 · 0; §5. |
| 7 | *"what I think needs improving is the format and appearance of the text — a blob of text isn't that nice to read and doesn't make for a good game — that is a separate session as I don't think that's a model issue"* | **The next session**, §5. |
| 8 | *"we could replace the stock the day ended with other phrases manually but I'd prefer not to edit the model output"* | **Decided: no rewriting of model prose.** The end frame stays a measured property; saved to memory. |

## 1 · The mask gap (S152 §2)

**The defect.** `maskForbidden` covers the answer's label as a whole PHRASE with letter lookarounds, so a word of it survives
four ways: **inside another name** (*"the Daintree Discovery Centre"*, *"El Malpais Visitor Center"*), **in a compound**
(*Pyeongtaekho Lake*, *Danyanggang Jando Trail*), **in another spelling** (*Iguazú* on Iguaçu Falls) and **with an
apostrophe the label lacks** (*St. Mary's* on St. Marys).

**The counter first.** `count_mask_misses.py` saw the first two shapes (word match, and substring `PHRASE`) and was blind to
the last two. It gained a `VARIANT` line (apostrophe-stripped, or one letter off on a word of ≥6), written in Python apart
from the Kotlin rule so it can read the rule rather than agree with it. On S153's records it now flags all four.

**The rail, built OFF:** `ArmRails.maskAnswerWords` (`mask_answer_words`), arm `seeded-default-joined-past-trim-onway-words`.
The answer's distinctive words are [`answerTokens`](../../../shared/src/commonMain/kotlin/uk/co/zlurgg/harness/NearPin.kt), the
one existing definition (the near-pin exclusion's, with its type-noun list, which says *do not extend*). A **capitalised** word
is covered whole when it is the token, a compound on it (stem ≥5, or a bare `s`), or one letter off (stem ≥6). It's display
only: `detectLeak` and the leak retry don't see it, so the generations are unchanged. Every record site goes through one
`cover` helper; the app's projection goes through `GameState.maskAnswerWords`.

**The read, the real function over the corpus** (`MaskWordsCorpusRead`, `-DwendMaskWords=1`): **930 distinct Apple
mask-arm games, 1,367 surfaces; 135 words covered in 67 games** (122 opener, 13 clue).

| direction | hits | what |
|---|---|---|
| answer word now covered | **116** (43 of 51 pairs, **58 games**) | Altai/Tavan/Bogd ×39, Yeongdong ×7, Iguazú/Iguazu ×6, Chavín ×4, Apsley ×4, Malpais ×4, Neunkircher ×3, Daintree ×3, Del Valle ×5, Cebu ×4, Gorda, Innes/Inneston, Dorrigo, Christianshavns, Pyeongtaekho, Danyanggang, Milano, *Roman* Baths, Lunds, St. Mary's, Taif's ×3, … |
| ordinary word wrongly covered | **19** (8 pairs, **17 games**) | **`Falls` ×11** (Iguaçu 7, Apsley 4), `Stadt`park/`Stadt`tempel ×3 (Innere Stadt), `Vall` ×2 (*Erill la Vall*, a neighbouring village), `Fort` ×1, `Centre` ×1, `Gamcheon` ×1 (on Gimcheon) |

- **Clustered, not spread** (S127): 11 of the 19 are `Falls` on two anchors. The type-noun list doesn't carry `falls`, and
  extending it is the curation the list warns against, so it's left as the measured cost.
- **What it still misses:** *Buenaventura* on Ventura (the answer at the END of a compound, one anchor, not tuned for), and by
  scope the region, country and demonym (the phrase mask's job), and the type-nouns `Park`/`Mount`/`National`.
- **The rate it closes:** a word of the answer printed in the clear in **58 of 930 games (6.2%)**, almost all in the opener.
  The game counts come from a Python replica of the rule that matched the first Kotlin read exactly (930 / 132 / 64), plus the 3 Ta'if games the review fix added.

**Tests:** 10 in `MaskPolicyTest` (8, plus 2 from the review), on sentences verbatim from the masked records, both directions (*sandwich*, *Sand*, *the
falls* and *Ended* survive).

**The adversarial review** (fresh subagent, given the diff with no conclusions attached): the wiring was clean (byte-identical
OFF, no mask site missed, uncovers only on a win, nothing new for Native/JS). Two defects in the rule:
- **A label with an apostrophe had no tokens.** `answerTokens` split *Xi'an* into pieces under three letters, while the word
  side strips apostrophes, so 14 games (Xi'an, Ta'if) were blind, and the reader showed that as zero hits, the same as
  *nothing to cover*. **Fixed:** the label is folded and apostrophe-stripped before the split, which also fixes `İzmir`
  (lowercasing first left a combining dot). +3 true covers (*Taif's*). Two tests added.
- **`GENERIC` was written for pin labels**, so `Road`, `Near`, `Square`, `Hill`, `Point` count as answer words on Khao San
  Road, Near Northeast, Siam Square, Mission Hill, Fells Point, and the capital guard fails at a sentence start (*"Near the
  river"*). **Zero corpus hits** on the 3 games with those labels, so it's a predicted risk, not a measured one. **Not tuned;
  it's the risk row to pre-register for any read that adopts the rule** (wrong covers per game, sentence-initial covers).

**Tests:** `shared` 747 Android-host · 734 Native · 731 JVM, all green; `androidApp` 29 and `generator` 15 green.

## 2 · The post-batch check (S152 §3)

**`tools/post_batch_check.py <batch dir>`**, one command after `wend-gen`. Per game it prints the picked opener's
`words`/`ends_clean`/`looping`/`leaked`/`named`, the **town's name readable on any surface** (opener + every clue row,
served or not), the **stack** and tic rows (°C, bleed, bearing, end frame), **recitation** (six-word spans copied from the
user message, flagged ≥10), **thin** (≤85 words, or a bare stop: a fed name plus ≤3 words) and the **guardrail** frame.
It writes `check.json` beside the batch, because a counter computed and never serialised is a defect nobody can count
(S125). Every row is imported from the tool that owns it (`story_rows`, `read_mask`, `count_mask_misses`), not copied.
**`FAIL` is reserved for an answer word in a served clue**, the one counter-decidable ruling in the S151 bar; everything
else is a flag that says where the human read should look first.

**Validated on known answers, both directions:**

| batch | what had to happen | what happened |
|---|---|---|
| S150 (15) | day 1 fails on the served *Daintree* | **FAIL 1/15, day 1 only** (TOWN served + unserved) |
| S150 | a known-clean game reads clean | the **4 clean on every counter** (Yuzhno-Sakhalinsk, Siam Square, Hilo, Rotterdam) were all user passes |
| S150 | thin lines up with the user's *list* reads | thin = **Daintree, Bisbee, Tallinn** (the three lists) + **Alishan** (in between, exactly 85 w) |
| S153 `-trim2` | the three-bare-names Canberra | `thin`, `stack`, **3 bare stops** (*Naas River*, *Bimberi Peak*, *Corin Forest Mountain Resort*) |
| S153 `-trim` / `-onway` | the same Canberra is not thin | clean on thin; **bearing 12 → 7** reproduces S153's published row |
| S153 `-notarget` | recitation fires where S153 saw it | St. Marys **36**, Newport 10; St. Marys also shows `VARIANT Mary's` in the opener |

- **Recitation is a rewrite.** S153's counter lived in a scratchpad that wasn't kept; this one reads 36 where S153 quoted a
  max of 29, so S153's recitation figures aren't on this scale.
- **One counter fix on the way:** `read_mask.town_terms` turned a parenthetical region into town words, so `Island` on
  *Newport (Rhode Island)* flagged 13 S153 openers as answer leaks. The parenthetical stays a phrase (a whole *Rhode Island*
  in the clear is still worth a line); its words no longer count as the town's. `count_mask_misses` inherits it.
- **Can't see** (S117): story, whether Pip DID anything at a stop, a wrong landmark, a fame leak. Entry in
  [`tools.md`](../../notes/tools.md).

## 3 · The pass bar written down (S152 §4)

[`web-game-and-site`](../../plans/web-game-and-site.md) **§4.1**, with a pointer from §2.2: the order (check, then the human
read of every game), the two fail rules, the three things that pass anyway, the `review.json` fields, and **yield = pass/n,
comparable only on this bar** (S150's 14/15 was read on it).

- **One ruling widened, said out loud:** S151's *"an answer word in a SERVED clue fails"* now covers **every clue row with
  text**. `export_web_game.clues_for` serves the app's served rows, then its unserved leftovers, so on the web an unserved
  row is a later clue. S150 day 1 failed on both anyway. The check's `FAIL` follows; S150 still reads 1/15.
- **Two cases put to the user, not invented:** an answer word readable in the OPENER, **ruled FAIL** (user, row 5); and a
  bare-names opener (S153's `-trim2` Canberra), left open until a batch has one.


## 4 · One fresh batch through the whole process (S152 §5)

`fm-writer` built here, `--info` → **AVAILABLE — macOS Version 27.2.1 (Build 26B131)**, the same host model as S148–S153.
`./gradlew :generator:installDist`, then `wend-gen --writer apple --fm-writer <scratchpad>/fm-writer --arm
seeded-default-joined-past-trim-onway --n 15 --out docs/test-results/session-154/batch`, at `9032888` with a clean tree.
**n=15, not the kickoff's 12**, so the yield has S150's denominator.

**Written before any game was read:** the comparison is **yield on the §4.1 bar against S150's 14/15**. It compares the
PROCESS, not the prompt: the arm moved twice since S150 (`-trim` at S152, `-onway` at S153), the anchors are a fresh draw,
and the bar now fails an answer word in the opener and in any clue row, which S150 was not read against. (S150 re-checked
under the new bar still reads 1/15 on the counter.) This read is also `-onway`'s next check after its blind rank of 12–18
against `-trim` (p = 0.36). At n=15, a one- or two-game difference in yield is inside the noise.

**The batch:** 10:50 → 11:05, **exit 0, 15 of 15 anchors**, every record `V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY` on Apple.
Staged like S150: `jsBrowserDistribution`, `check_web_bundle.py` **PASS** (0/254 probes, 49/49 controls), all 15 exported
in record order as `001`–`015`, **none held**, kept in `docs/test-results/session-154/g3/` (gitignored), served on
`127.0.0.1:8743`.

**The check** (`batch/check.json`): **FAIL 0/15**, clean on every counter 7/15, **thin 0, stack 0**, recitation ≥10 0,
°C 3 (Delungra, Nonsan, Kununurra), bearing 1, **end frame 6**, looping 0, not `ends_clean` 0, leaked 1 (Saintes, masked).
Every opener is one paragraph. Words 92–226, median 122.

**My read, a proposal (the verdicts are the user's):** opener shape **12 story · 3 in between (Port Fairy, Kununurra,
Saintes) · 0 list**. **Broken on §4.1: 0 certain, 1 for the user.**
- **For the user — Gyenesdiás (12):** the opener says *"the Beach in Diás"* and *"the Beach in Gyenes"*. The answer is the
  two former villages' names fused. Under rule 1 (*a word of the town's name readable*) that is arguably a fail. It needs
  Hungarian knowledge to resolve, which by the leak definition is not a give-away. **No counter or mask sees it**,
  including S154's word mask: the answer is the compound and the parts are in the clear, the reverse of *Pyeongtaekho*.
- **A process defect, one instance — SF/Mission (11):** a TOWN clue ends *"designated as part of U."*. The **fed slice**
  is cut there: the clue slicer took *U.S. Route*'s dot for a sentence end and the model copied the fragment. S107's rule
  (*a dotted abbreviation is not a sentence end*) is still live on that path. Recorded, not fixed (one finding).
- **Flawed, not broken:** Delungra *"I waited for the phone to confirm rates"* (a listing recited as action); Nonsan *"I ate
  at Tapjeong Reservoir"* (a meal at a non-eatery) and *"11°C now, feeling like 11°C"*; Vancouver wanders to Nitobe
  Garden and Cypress Provincial Park (Vancouver-area, so right by S142's *the answer is the city*), and its COUNTRY clue is
  garbled (*"12 °C in July, except during the rest of the year when it stays very cold"*); Quito runs 226 words with three
  stops after the natural end.
- **End frame 6/15 = 40%**, the same rate as `-onway`'s 12/30 at S153: *"the day folded into the brick"*, *"I finished the
  day"*, *"the day done"* ×2, *"The day ended"* ×2. It is the U18 double-duty close carried from S153, now measured on a
  batch.

## 5 · The read, and what it says about the process

**The user's verdicts:** Gyenesdiás passes (its fused parts need knowledge), and the shapes are as proposed. **Yield 15/15,
12 story · 3 in between · 0 list** (`g3/review.json`). Against S150's **14/15, 7 · 5 · 3**: the yield moved by one game,
which is inside n=15's noise, and the prompt moved twice in between, so **this says the process reproduces, not that it
improved**. The shape did move: **0 lists against 3**, and that is the `-trim`/`-onway` arm, consistent with S153's confirm.

**What the process looked like, end to end:** `fm-writer --info` → `wend-gen` (15 min) → `post_batch_check.py` (seconds;
0 fails, flags on 8 games) → stage and export (bundle check PASS) → read → `review.json`. Nothing in it needed a hand-run
script that someone had to remember. Over-generating was not needed at this yield.

**Decided (user, row 8): the stock close is not rewritten.** *"The day ended"* and its variants (6/15) could be swapped for
other phrases after generation, and the user would rather not edit the model's output. It stays a measured property of the
arm (U18's double duty, carried from S153); a prompt-side fix remains the only kind on the table.

## Next session — the format and appearance of the text (user)

*"A blob of text isn't that nice to read and doesn't make for a good game … I don't think that's a model issue."* Every
opener in this batch is one paragraph, and S150's user read called single blocks *"a hard read"* three times. **It is a
display question:** the page's layout of the words, never a change to the words (row 8). The S151 carry already has the
candidate and its constraint: **a display-side paragraph break**, recorded beside the raw (S115/S123: a display transform
must be recorded beside what it transformed), because asking the MODEL for paragraphs risks bringing back the list shape
(the paragraphed openers were the list-like ones). Start from the staged S154 games (`g3/games/`, the same 15), on both
surfaces the player reads: the web page first, the app's `messageParagraphs` second.

