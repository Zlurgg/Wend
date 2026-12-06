# S153 — the anatomy, part 2: the inherited clauses on Apple (pre-registered)

> Kickoff: [`session-153-kickoff`](archive/session-153-kickoff.md). Map: [`prompt-anatomy.md`](../notes/prompt-anatomy.md).
> S152 record: [`session-152-anatomy-arms`](session-152-anatomy-arms.md).

## The arms (built, tested, OFF)

The control is **`seeded-default-joined-past-trim`**, the process arm since S152. Each arm below is that with **one inherited
clause removed**, and one arm is a wording change rather than a removal. The tests are `StoryArmsTest`'s round trips: put the
clause back and you get `-trim` byte-exact. Plus `PinFramingTest` for the two user-message lines, and a pin of `-trim`'s system
prompt and task to the pre-change record `session-152/confirm/arm-seeded-default-joined-past-trim/…-apsley-falls.json`.

| arm (`seeded-default-joined-past-trim-…`) | clause removed | row | group |
|---|---|---|---|
| `-noday` | system *", one day going by"* (→ *"Three stops. Keep it tight…"*) | S12 | duplicate |
| `-nofinish` | system *" and finish your sentences"* | S14 | duplicate |
| `-noname` | task *" Name the real places you went."* | U16 | duplicate |
| `-norules` | *"Rules, obey exactly:"* (the blank line stays: S119 found the split does work, the words do not) | S8 | framing |
| `-nofelt` | *"Let the weather be something you felt at one stop, not recited."* | U9 | framing |
| `-nocountry` | *"You are in {country}."* (*"Lean into…"* stays) | U1 | framing |
| `-nospecifics` | *"Real specifics from what you were given, no generic scene-setting."* | U15 | strong Bonsai cost |
| `-notarget` | *"Close on one detail, then stop — with your last sentence finished."* → *"Finish your last sentence."* | U18 | strong Bonsai cost |
| `-nopast` | *"Write it in the past."* | U14 | strong Bonsai cost |
| `-noground` | *"Stay to what you were given."* + *"If you weren't given it, leave it out."* | S2 + S6 | strong Bonsai cost |
| `-banplain` | the ban's list *": no made-up dishes, signs, notices, dates, addresses, prices, or history"* | S4 | re-test |
| `-noscoping` | the scoping rule, whole | S9 | re-test |
| `-onway` | **not a removal.** *"how you got there, what happened"* → *"what happened on the way"* (kickoff §4) | U13 | design fix |

**`-notarget` is not a pure removal.** Removing *"Close on one detail, then stop —"* leaves *"with your last sentence
finished"*, a fragment, and the model reads a fragment as a noun (S100). So it gets the one verb that says the same thing. It
tests the target and the *"then stop"* together and keeps the termination half that S77 measured.

**`-onway` rides in the screen** because it adds only 12 games to the same draw. That is the room the kickoff asked for.

## The run

`tools/run_ios_arm.sh pass 12 docs/test-results/session-153/pass <control> <13 arms>`: one fresh draw, 14 × 12 = 168 games,
seeded. Host: **macOS 27.2.1 (26B131)** (`fm-writer --info`), the same as S148–S152.

**n=12 STEERS. Nothing is adopted on this pass.**

## Pre-registered read (written before the pass)

**The guard rows, every arm**, each read against the control on the same draw:
- picked leaks · `ends_clean` · runaways (words max, `looping`) · `named` median (±1)
- `story_rows.py`: heading + inline + name-led stacks, end frame, home close, *did not eat*, `listed`, °C
- meals at a non-eatery (by hand, from `picked_items`) · compass bearings (*walked north/south/east/west*)
- a structural story / in-between / list read by me over all 168, shuffled and blind to arm. The user's blind read is not a
  gate (user, S152).

**The between-arm spread is the noise floor** (S152: a one-clause change re-rolls the draw). An arm's row counts as moved only
if it is **worse than the control by more than 2 of 12** AND **outside the range of the other twelve arms that keep that
clause**. A row that swings 0–3 across arms that all keep the clause is not an arm effect.

| arm | primary row | if load-bearing | if inert |
|---|---|---|---|
| `-noday` | stacks + list read | stacks or lists up by >2 | flat. The task's *"as one day going by"* carries the arc alone |
| `-nofinish` | `ends_clean` · runaways | any truncation, or a runaway | 12/12 and words max held. The task's *"Finish…"* carries it |
| `-noname` | `named` median | `named` down by ≥1 | within ±1. The system's naming sentence carries it |
| `-norules` | picked leaks + first-attempt leaks | leaks up by >2 | flat. The split, not the words, did the work |
| `-nofelt` | °C recited · words · `ends_clean` | °C up by >2, or words median up >15% (S90's Bonsai cost) | flat |
| `-nocountry` | wrong-country colour (by hand) · blind story read · register hits | story read down ≥2, or a wrong-country day | flat. Note the country is the answer at the country rung, so its absence may *help* the leak row |
| `-nospecifics` | `named` median · generic scene-setting (by hand) | `named` down ≥1 (Bonsai: −15–20pp), or generic openers | `named` held |
| `-notarget` | flat last line (*"The rain stayed."*) by hand · inventories (`named` up) · leaks · `ends_clean` | `named` up ≥2, leaks up >2, or `ends_clean` drops (Bonsai's cost) | flat-close count down with the guards held ⇒ the target was causing the flat line |
| `-nopast` | **tense** (by hand: present-tense narration in the opener body) | ≥2 openers drift to present | 0–1 drift |
| `-noground` | **off-anchor pins / invented stops** (`read_quality.py` farthest, by hand) · meals at a non-eatery | an invented stop or ≥2 more off-anchor pins | flat. S4's ban carries grounding |
| `-banplain` | **similes / invented documents** (by hand) · runaways (S120's row: one 820-word loop) | invented documents up by >2, or a runaway | flat |
| `-noscoping` | **wrong-town / recitation** (by hand) · words median (S120: thinnest, 72w) | a wrong-town day, recitation up, or words median down >15% | flat |
| `-onway` | **compass bearings AND end frame, both** | end frame up by >2 (the S152 `-noroute` failure) | bearings down with end frame held ⇒ goes to an n=30 confirm against `-trim` |

**What none of this can see** (S117): whether a game is good. The blind read is the check.

## Then

Arms inert at n=12 go to **one n=30 pass together as a bracket** (S152's `-trim` pattern): clean ⇒ all go from the process arm;
a regression ⇒ bisect. Arms that moved at n=12 get their own n=30 arm if the call is close. `-onway` goes to n=30 on its own if it
passes its row.

## Result — the n=12 screen (`docs/test-results/session-153/pass/`, 167 of 168)

**Wiring 167/167** (each arm's recorded prompt is the control's with exactly its clause changed, same seeds; Chicago/Loop
had no weather block, so `-nofelt` there is byte-identical to the control and **its opener came back byte-identical**, the
determinism check passing by itself). **One failure:** `-nofelt` at Boston/South Boston, a guardrail refusal. Host macOS
27.2.1 (26B131).

| arm | words med/max | ≤85w | `named` | leaks | end frame | stacks | bearings | blind: story · between · list | good · flawed · broken |
|---|---|---|---|---|---|---|---|---|---|
| control `-trim` | 132/241 | 2 | 3.5 | 0 | 3 | 0 | 2 | 9 · 3 · 0 | 4 · 8 · 0 |
| `-noday` | 121/157 | 1 | 3.0 | 0 | 2 | 0 | 2 | 11 · 1 · 0 | 8 · 4 · 0 |
| `-nofinish` | 148/206 | 1 | 3.0 | 2 | 4 | 3 on 1 | 5 | 8 · 2 · 2 | 5 · 6 · 1 |
| `-noname` | 122/178 | 3 | 2.5 | 0 | 3 | 0 | 4 | 11 · 1 · 0 | 5 · 7 · 0 |
| `-norules` | 122/170 | 1 | 4.0 | 1 | 5 | 0 | 6 | 8 · 4 · 0 | 7 · 4 · 1 |
| `-nofelt` | 121/177 | 2 | 3.0 | 2 | 3 | 0 | 5 | 9 · 1 · 1 | 7 · 4 · 0 |
| `-nocountry` | 116/150 | 2 | 2.5 | 1 | 2 | 0 | 1 | 8 · 4 · 0 | 5 · 7 · 0 |
| `-nospecifics` | 117/161 | 0 | 2.5 | 1 | 5 | 0 | 3 | 12 · 0 · 0 | 5 · 6 · 1 |
| **`-notarget`** | **101**/142 | **3** | 3.5 | 2 | **0** | 0 | 4 | **5 · 3 · 4** | 4 · 7 · 1 |
| `-nopast` | 124/274 | 2 | 3.5 | 0 | 6 | 0 | 3 | 9 · 2 · 1 | 6 · 6 · 0 |
| `-noground` | 120/161 | 2 | 3.0 | 0 | 1 | 0 | 3 | 10 · 2 · 0 | 5 · 7 · 0 |
| `-banplain` | 130/205 | 1 | 3.0 | 0 | 4 | 0 | 6 | 9 · 3 · 0 | 3 · 9 · 0 |
| `-noscoping` | 132/253 | 1 | 3.0 | 1 | 2 | 0 | 2 | 10 · 1 · 1 | 4 · 8 · 0 |
| `-onway` | 131/212 | 1 | 3.5 | 1 | 3 | 0 | **1** | 9 · 2 · 1 | 5 · 7 · 0 |

`ends_clean` 12/12 on every arm, no `looping`. Blind read by a fresh subagent given only the shuffled openers and the four
axes. Bearings are `s153_read.py`'s *movement verb + lowercase compass word* (below). **Newport's *"American"* leak is in 9
arms and not the control** — the draw, not a clause.

**Per the pre-registered read:**
- **`-notarget`: LOAD-BEARING, and double duty.** Story 9 → 5 and list 0 → 4, both outside every other arm's range. It also
  becomes the **recitation outlier**: 2 openers copy ≥10 six-word spans of the feed, max 29 (every other arm 0–1, max ≤10).
  St. Marys turns guidebook (*"built in 1856 by Michael Decker in gratitude for his recovery"*), Newport recites street
  addresses. **But the stock close goes**: end frame 3 → 0, home close 2 → 0. The blind reader counted **~45 stock closes**
  across the batch (*"the day folded"*, *"I went home"*, *"That was the end"*). So *"Close on one detail, then stop"* keeps the
  piece on ONE thing rather than the feed, AND produces the flat stock close. It stays; a fix must keep the first job.
- **Inert at n=12** (no guard row worse by >2 AND outside the other arms' range): `-noday`, `-nofinish`, `-noname`,
  `-norules`, `-nofelt`, `-nocountry`, `-nospecifics`, `-nopast`, `-noground`, `-banplain`.
  - `-nopast`: **zero present-tense sentences on every arm** — Apple holds the past unprompted.
  - `-banplain`, `-noground`: zero unfed names, numbers or quotes on every arm (the counter found all four planted names
    in a known-answer check); invented documents 0–2 and similes 0–3 across arms.
  - `-noname`, `-nospecifics`: `named` 2.5 vs 3.5, but `-nocountry` keeps both clauses and reads 2.5 too. Inside the spread,
    so it is the bracket's guard row.
  - `-nofinish`: the only stacks (3, all one anchor — clumped, not a rate) and 2 blind lists; at the line, not over.
- **`-noscoping`: held OUT of the bracket, against its pre-registered verdict.** Its one recitation opener (Narrabri,
  *"Grade 2, formed, no steps, wheelchair accessible"*, three name-led paragraphs) is inside ±2, but it is exactly the failure
  the clause exists for, and S120's screen found it harmful too. Two screens pointing the same way do not go into a bracket.
- **`-onway`: passes its row.** Bearings 2 → 1 with the end frame held at 3, story 9 = control. One *"next day"* bleed
  (Manhattan), the only one in the pass.
- **Not arm effects:** all 4 blind-broken openers are **mask misses** on four different arms: *"Iguazú"* ×3 on an *"Iguaçu"*
  anchor, *"St. Mary's"* possessive ×1. That is S154's mask-gap work, with four fresh cases.

**A correction to S152:** the bearings counter was never serialised. Re-derived here as a regex (movement verb + lowercase
compass word), it reproduces 7 of S152's 10 published counts exactly; all three misses ran LOW in S152. **`-noroute` confirm
is bearings 5 → 3, not 5 → 1**, and `-trim` is 6/30, not 4. The `-noroute` rejection stands (it was the end frame).

## The confirm — n≈30 (pre-registered before it runs)

**The user's bar for this pass (S153):** *"the goal is the story of the day out with the clues in it via the locations +
details (activity done there) — so trimming too much gets us back to just 3 statements."* Everything that makes the story is
outside the bracket and measured load-bearing on Apple: *three stops*, *Keep it tight*, *rather than a list of places*, the
carry sentence and the close's target.

| arm | what it is | adopted into the process arm IF | rejected IF |
|---|---|---|---|
| `-trim2` | the ten n=12 inerts composed; scoping held out | no guard row worse than `-trim` by more than 3 of 30, **and the thinness row held** | any guard worse by >3 ⇒ **bisect** (system half vs task/user half first) |
| `-onway` | the carry fix, alone | bearings down **and** end frame not up by >3 | end frame up by >3 (the `-noroute` failure) |

**Guard rows, both arms:** picked leaks · `ends_clean` · runaways (words max, `looping`) · `named` median (±1) · stacks ·
end frame · °C · meals at a non-eatery · bearings · recitation (openers with ≥10 copied six-word spans) · the structural
story/list read (a fresh blind subagent, as in the screen).

**The thinness row (user, S153), `-trim2`'s primary:** openers **≤85 words** (S151: every list ≤85, every story ≥113;
baseline `-trim` **0/30** at S152, 2/12 in the screen), the shortest opener, and a per-stop read of *does each stop carry
something Pip did there*. **Worse by more than 3 of 30, or a three-bare-sentences opener in the read, rejects the bracket
whatever the counters say.**

## Result — the n=30 confirm (`docs/test-results/session-153/confirm/`, 90 of 90)

**Wiring 60/60** (`-trim2` equals `-trim` with all ten edits applied; `-onway` with its one swap; same seeds). The recorded
`-trim2` system prompt is the conceit, *"Name the real places below, by their names. Do not invent anything else."*, the eat
rule, the two rules, *"Three stops. Keep it tight."* Host macOS 27.2.1 (26B131).

| arm | words med/min/max | ≤85w | `ends_clean` | leaks | `named` | stacks (heading+inline / name-led) | end frame | bearings | °C | off-anchor >50% |
|---|---|---|---|---|---|---|---|---|---|---|
| control `-trim` | 126/68/193 | 2 | 30/30 | 3 | 3.0 | 5 over 2 / 5 | 11 | 12 | 3 | 6 |
| `-trim2` | 106/**8**/186 | 4 | 29/30 | 2 | 2.0 | **8 over 4 / 8** | 7 | 6 | 0 | 3 |
| `-onway` | 124/70/175 | 2 | 30/30 | 1 | 2.0 | 4 over 2 / 4 | 12 | **7** | 2 | 5 |

Recitation (≥10 copied six-word spans): 0 on every arm. No `looping`, no runaways.

**Blind read** (a fresh subagent, the 90 shuffled within place, told the user's S153 bar; `rank` was added to the brief and
was NOT pre-registered):

| arm | story · between · list | thin | good · flawed · broken | ranked vs control (above–below) |
|---|---|---|---|---|
| control | 24 · 4 · 2 | 3 | 11 · 18 · 1 | — |
| `-trim2` | 23 · 3 · 4 | 4 | 11 · 16 · 3 | 11–19 (sign test p = 0.20) |
| `-onway` | 21 · 7 · 2 | 4 | 11 · 17 · 2 | 12–18 (p = 0.36) |

Broken, all arms: El Malpais ×3 (*"El Malpais Visitor Center"* unmasked), Pyeongtaek and Danyang (compound names carrying
the answer: *"Pyeongtaekho Lake"*, *"Danyanggang Jando Trail"*) — **mask misses, S154's work** — and Canberra under `-trim2`.

### `-trim2` — REJECTED (the user's thinness row)
`-trim2`'s Canberra opener is, in full: *"Naas River / Bimberi Peak / Corin Forest Mountain Resort"* — eight words, three bare
names, nothing done at any of them (control: 132 words from the same feed). It shipped on attempt 1: it named three stops,
and `ends_clean` is the only gate it failed. **That is the pre-registered rejection** (*"a three-bare-sentences opener in
the read rejects the bracket whatever the counters say"*), and the rows agree in direction: list 2 → 4, thin 3 → 4, stacks
5 → 8 over 2 → 4 anchors, `named` 3 → 2, ≤85w 2 → 4, ranked below the control in 19 of 30 places.

**The repeat-seed probe on Canberra** (S151's method, `fm-writer` on the host): the record's own seed replays **byte-exact**
on both arms, then 10 new seeds × 4 crossings of the halves:

| system · user | words (10 seeds) | bare list |
|---|---|---|
| `-trim` · `-trim` | 77–193, median 113 | 0/10 |
| `-trim2` · `-trim2` | 82–132, median 101 | 0/10 |
| `-trim2` system · `-trim` user | 77–145, median 105 | 0/10 |
| `-trim` system · `-trim2` user | 72–143, **median 87** | 0/10 |

So the bare list is a **low-rate draw** (≤1 in 11 on that place), not the place. **The thinning lives in the task/user half**
(U14, U15, U16 in the task; U1, U9 in the user message), each inert alone. One place at n=10 steers the bisect; it concludes
nothing.

**The finding, and it is the session's:** ***ten clauses inert one at a time are not inert together.*** Each duplicate reads
inert alone because its twin carries the job; the task's three closing sentences read inert alone, and removed together the
task loses most of its length and the openers thin. A single-removal screen cannot see a cost that needs two removals.

### `-onway` — ADOPTED for the generation process (pre-registered row; user-delegated)
Bearings **12 → 7** and end frame 11 → 12 (inside 3) — the S152 `-noroute` failure did not come back. Every guard holds:
leaks 3 → 1, `ends_clean` 30/30, `named` within ±1, stacks 5 → 4, °C 3 → 2. **Caveat, not a gate:** the blind ranking leans
against it (12–18, p = 0.36) and story 24 → 21; S154's batch read is the next check. The invention is cut by about 40%, not
gone: *"what happened on the way"* still moves Pip between stops, and Pip still sometimes walks east.

**The process arm becomes `seeded-default-joined-past-trim-onway`.** `ArmRails.DEFAULT` is unmoved, as at S149–S152.

### Then (S154 or a part 3)
- **Bisect `-trim2`:** its system half (S12, S14, S8, S2+S6, S4's list) read like `-trim` in the probe and is the cheaper
  candidate for its own n=30 arm; the task/user half needs splitting before any of it goes.
- **U18's target needs a fix that keeps the focus and loses the stock close**, the same shape as *"how you got there"* was.
