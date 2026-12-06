# S159 — the invention confirm (2026-11-18)

> Kickoff: [`session-159-kickoff`](../../plans/archive/session-159-kickoff.md). **Done:** a third placebo with nothing to act out, the
> pre-registration (`1f0579a`), the n=30 four-arm batch, four blind reads with the second reader varied on model and rubric, and the
> result (`14445bf`, [`session-159-invention-confirm`](../../plans/session-159-invention-confirm.md)).
> **914 tests** (29 `androidApp` + 885 Android-host), **870 Native, 867 JVM, 15 `generator`, 121 js**. `shared` and `generator`
> ran on this session's code (13:38). **`androidApp` (17 Nov 15:27) and `game-rules` (17 Nov 12:11) did not run**; nothing in them changed.
> Next: [`session-160-kickoff`](../../plans/session-160-kickoff.md), read the clues (user), then step 3 at S161.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"next session"* | §1 placebo drafts, wiring, pre-registration |
| 2 | second reader: *"Different model + rubric"* · band: *"Absolute rules"* | §2 the registration's two open choices |
| 3 | *"yes, commit and start the capture"* | `1f0579a`; §3 the batch |
| 4 | *"is it done yet"* (×2) | progress; placebo3 at 29/30, then q1 still reading |
| 5 | *"yes, commit it"* | §4 the result, `14445bf` |
| 6 | `/close-session` | this close (`2d9fef3`) |
| 7 | *"we are probably owed a small session between actually reading some clues to see how they've changed?"* · *"yes, commit it"* | S160 becomes the clue read as a player; step 3 moves to S161 (`62b1fd4`) |
| 8 | `/close-session` | this addendum |

## 1 · The placebo with nothing to act out

`ClueRail.PLACEBO_3` / `-clue-placebo3`: *"Accept that every prime past two is an odd number."* It is 50 characters, in the same slot,
and an imperative like own words. Three drafts were checked against S158's lesson. *"Recall that…"* was rejected because there is
nothing to see, but *recall* invites memory, and memory is the row being measured. *"Keep in mind…"* was rejected for its grammar and
the same drift. `ClueArmsTest` covers three placebos now, and *recall* and *remember* are on its banned list. placebo2 (the boots) is
retired.

## 2 · The pre-registration

Invention is the only verdict row. A **void row** came first: a placebo whose grep words appear in more than 5 pp more of its served
clues than the control's sets no band. **q1** is the default model on S158's rubric. **q2** is Sonnet on a claim-decomposition rubric
(supported / altered / absent; it never sees the word *invented*). Agreement over 95% would make them one read. The band is
**absolute** (user), and the signed band is reported but decides nothing. The narrowing veto was carried over, with n1 on the default
model and n2 on Sonnet.

## 3 · The batch

13:54–16:00, on AC under `caffeinate`, no sleep. Control ~34 min, a little over S158's 27. **30/30 on every arm, exit 0; opener
byte-identical 30/30; 102 clues pair** (COUNTRY 19, REGION 4, TOWN 79). The first watch's *runner gone* check used `pgrep -f run159.sh`,
which matches the watch's own command line and so could never fire; it was re-armed on `kill -0 <pid>`. The reads took ~1 h (n1, n2,
q2) and ~1¾ h (q1).

## 4 · The result

| arm | invented q1 · q2 | paired worse / better (q1 · q2) |
|---|---|---|
| control | 21 · 19 | — |
| own words | **16 · 15** | 9/14 · 11/15 |
| placebo (notebook) | 28 · 31 | 17/10 · 19/7 |
| placebo3 (primes) | 19 · 24 | 8/10 · 12/7 |

**Own words NOT ADOPTED.** Δ −5 / −4 against bands of 7 / 12. **Both placebos are valid** (grep excess +0.0%). **The readers are
independent at 90.4%.** The veto did not fire: own words gained 16 S. The signed band (2 / 0) passes on both, and decides nothing.
**The clue side closes on V1**, and **~1 in 5 V1 clues invents a fact** (21 · 19 of 102) is on record as V1's cost. **q2 abbreviated
its claim lists** to the triggering claim; its 0/1 flag, the registered output, is intact.

## 5 · What it adds to the deliverable

- **A real second reader is cheap and measurable.** Changing the model and the rubric moved agreement from 98% to 90.4%. S118's two
  humans disagree on ~2 in 12 (~83%), so a varied subagent pair sits between one reader and two people.
- **A clause's direction can be stable across three batches while its size stays inside the noise.** Own words lowered invention on
  all five reads, by −6, −12, −8, −5 and −4. A direction is not an effect until it clears what a meaningless clause does.
- **Appending a clause to V1's system prompt tends to raise invention**: 8 of 9 placebo reads across S157–S159. Own words is the one
  clause that has not raised it.

## 6 · Carried

- **S160: read the clues as a player** ([`session-160-kickoff`](../../plans/session-160-kickoff.md); user: the clue side closed on subagent counts, and nobody has read a clue since S154). **S161: step 3**, the game's overall appearance ([`web-game-and-site`](../../plans/web-game-and-site.md) §0.1). It includes the app's
  paragraphing on a phone (S155), which needs the user on the emulator or handset.
- `post_batch_check.py`'s *Siam* false fail. `maskAnswerWords` stays OFF.
