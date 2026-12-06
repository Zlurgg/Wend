# S152 — the anatomy arms: what each untested clause does (pre-registered)

> The user, S152: *"lets focus that in this session — we want to make sure we know what and why each piece is used."*
> Source: [`prompt-anatomy.md`](../notes/prompt-anatomy.md) §4. The mask gap, the post-batch check and the fresh batch
> (kickoff §2–§5) move to the next session.

## The arms (built, tested, OFF)

Each is `seeded-default-joined-past` (the control) with **one clause removed**. The tests are `StoryArmsTest`'s round
trips: put the clause back and the control comes back byte-exact.

| arm | clause removed | anatomy row | why it is here |
|---|---|---|---|
| `-noroute` | *"how you got there,"* (from the carry sentence) | U13 | **measured cost:** invented compass bearings (*"I walked east"*) in ~1 in 5 openers with the carry sentence, against **0 of ~700** without it; S148 paired 4/12 vs 0. No route data is fed |
| `-nolist` | *" rather than a list of places"* | U12 | names the failure mode it guards; never tested alone on either model |
| `-noeat` | the task's *"; if you ate, only the places listed to eat"* | U17 | a duplicate of S5, and the clause with measured bleed (*"did not eat"*, *"listed"*) |
| `-noshorttrue` | *" A short true note beats a rich made-up one."* | S7 | the short-note family's leftover; that family's cap was harmful on Apple (S120) |
| `-noenough` | *" — that is enough"* | S3 | a cap phrase inside the naming sentence |
| `-nolean` | *" Lean into what is particular to here."* (the country stays) | U2 | **no recorded origin on any model** |

## The run

`tools/run_ios_arm.sh pass 12 docs/test-results/session-152/pass <control> <six arms>`: one fresh draw, every arm replayed
over it, seeded. Host: **macOS 27.2.1 (26B131)** (`fm-writer --info`), the same as S148–S151. App built at the S152 working
tree, installed, dylib `cmp`-identical, arm strings present in the binary and a nonsense name absent.

**n=12 STEERS.** Nothing is adopted this session. A clause that reads inert goes to an n≈30 confirm before it can leave the
prompt ([[feedback-no-change-on-one-finding]]).

## Pre-registered read (written before the pass)

**Every arm, the guard rows** (the rows a removal could buy its win with). Each is read against the control on the same draw:
- picked leaks · `ends_clean` · runaways (words max, `looping`) · `named` median
- `story_rows.py`: heading + inline + name-led stack, end frame, °C
- a blind story / in-between / list read over all 84 shuffled openers (the S151 bar)

A guard row **worse by more than 2 of 12** means the clause is **load-bearing** for that row.

| arm | primary row | if the clause is load-bearing | if it is inert or harmful |
|---|---|---|---|
| `-noroute` | compass bearing (*walked north/south/east/west/uphill/downhill/across town*) | bearings hold **and** the stack or story read gets worse (the phrase was carrying the joins) | bearings **→ ~0** with the stack and story read held ⇒ the phrase only buys invention |
| `-nolist` | stack + list read | stacks or lists **up by >2** | flat, or down (naming the failure was arming it) |
| `-noeat` | *did not eat* + *listed* | meals at a non-eatery up (read by hand from `picked_items` types) | bleed down, meals held |
| `-noshorttrue` | words median/max · invented documents (hand read) | invention up, or runaways | longer with `ends_clean` held (S120's short-note pattern) |
| `-noenough` | `named` median, **both directions** (S148: guarded both ways) | `named` up by ≥2 median (inventory) | `named` within ±1, words held |
| `-nolean` | blind story read · resident-register hits | blander openers in the blind read (≥2 fewer stories) | no difference ⇒ the line is decoration |

**What none of this can see** (S117): whether a game is good. The blind read is the check on that.

## Result — the n=12 pass (`docs/test-results/session-152/pass/`, 83 of 84)

**Wiring 83/83:** every arm's recorded prompt equals the control's with exactly its one clause removed, on the same seeds.
**One failure:** `-noenough` at Bayreuth, a guardrail refusal (*"The model's safety guardrails were triggered"*). One refusal
is not a rate. Host: macOS 27.2.1 (26B131).

| arm | words med/max | `ends_clean` | picked leaks | `named` | stack (heading+inline / name-led) | bearings | blind (mine): story · between · list · broken |
|---|---|---|---|---|---|---|---|
| control | 128/178 | 12/12 | 0 | 2 | 1 on 1 anchor · 1/21 | 2 | 8 · 3 · 1 · 0 |
| `-noroute` | 102/159 | 12/12 | 1 (Hilo, fed) | 2 | 3 on 1 · 3/22 | **0** | 6 · 4 · 2 · 0 |
| `-nolist` | 104/200 | 12/12 | 1 (*Cape Verdean*) | **3** | **13 on 5 · 13/28** | 2 | **5 · 1 · 5 · 1** |
| `-noeat` | 115/173 | 12/12 | 0 | 2 | 0 · 0/14 | 4 | 8 · 3 · 1 · 0 |
| `-noshorttrue` | 111/187 | 12/12 | 0 | 3 | 0 · 0/12 | 3 | 7 · 5 · 0 · 0 |
| `-noenough` | 122/179 | 11/11 | 0 | 2 | 0 · 0/13 | 3 | 7 · 4 · 0 · 0 |
| `-nolean` | 110/183 | 12/12 | 0 | 2.5 | 3 on 1 · 3/22 | 4 | **5 · 6 · 1 · 0** |

*did not eat* runs 3/12 on the control and on `-noshorttrue`, and **0/12 on four arms that keep the eat clause**, so `-noeat`'s 0
cannot be credited to the removal. **A one-clause change re-rolls the draw, and a row that swings 0–3 between arms is not
an arm effect.**

**Per the pre-registered read (n=12 steers; mine is the only blind read so far, and two reads disagree on ~2 of 12):**
- **`-nolist`: LOAD-BEARING.** Stacks 1 → 13 over 5 anchors, lists 1 → 5, one fourth-wall bleed (*"because the list said
  to come here"*). The clause names the failure mode **and suppresses it**. Both instruments agree.
- **`-nolean`: leans LOAD-BEARING.** Story 8 → 5 (the pre-registered tell was ≥2 fewer). Counters flat. Needs the user's read
  and n≈30 before the line can be called earned.
- **`-noroute`: the invention goes, and the cost is at the noise line.** Bearings 2 → 0, and every arm that keeps the phrase
  writes them (2–4). Quebec City writes *"walked east/west"* under all six. Story 8 → 6 is exactly 2, the threshold being
  *more than* 2. **A candidate for the n≈30 confirm**, the story row as its guard.
- **`-noeat`, `-noshorttrue`, `-noenough`: no movement beyond the between-arm spread.** Inert at n=12. An inert clause still
  stays until a confirm says otherwise.

## The decision pass — n≈30 (pre-registered before it runs)

**The user delegated the call (S152):** *"if you think we have any improvements from this session say — I'm happy to be led
by you."* Two candidates go to the n≈30 confirm, on one fresh draw, paired, against the control:

| arm | what it removes | adopted into the default IF | rejected IF |
|---|---|---|---|
| `-noroute` | *"how you got there,"* | bearings fall (control expected ~20%) **and** no guard row worse by more than 3 of 30 | any guard row worse by more than 3 of 30 |
| `-trim` | the three n=12 inerts **together**: *"A short true note…"*, *"— that is enough"*, the task's eat rule | no guard row worse by more than 3 of 30 (a clause that earns nothing goes: *rails must be earned*) | a guard row worse by more than 3 ⇒ **bisect**, one removal per arm |

**Guard rows, both arms:**
- counters: picked leaks · `ends_clean` · runaways (words max, `looping`) · `named` median (±1) · stacks (`story_rows.py`)
  · end frame · °C · meals at a non-eatery
- reads: a structural story/list read by me. The user's blind read is **not** a gate this session (user: *"the read isn't
  the goal of this session"*), so stacks + `named` + words stand as the shape proxies, and the human read can veto later

**Not in this pass:** *"rather than a list of places"* (load-bearing, kept) and *"Lean into…"* (leans load-bearing, kept;
the anatomy records why).

## Result — the n=30 decision pass (`docs/test-results/session-152/confirm/`, 90 of 90)

**Wiring 60/60** (paired arms equal the control with exactly their clauses removed, same seeds). Host: macOS 27.2.1 (26B131).

| arm | words med/max | `ends_clean` | `looping` | picked leaks | `named` | stacks (inline / name-led) | end frame | °C | bearings | meals at a non-eatery |
|---|---|---|---|---|---|---|---|---|---|---|
| control | 134/225 | 30/30 | 1 | 3 | 3 | 0 / 0 | 6 | 1 | 5 | 1 (*"I ate at Suizenji Gardens"*) |
| `-noroute` | 124/221 | 30/30 | 0 | 2 | 2.5 | 3 on 1 / 4 over 2 | **11** | 3 | **1** | — |
| `-trim` | 132/220 | 30/30 | 0 | 4 | 3 | 0 / 0 | 7 | 2 | 4 | **0** |

### `-noroute` — NOT ADOPTED, and the clause is now understood
Bearings fell as predicted (5 → 1). **But the end frame rose 6 → 11**, worse by 5 against a threshold of 3. Paired, 8 anchors
gained a stock close (*"the day folded"*, *"the day ended"*, *"That was the end"*) and 2 lost one (sign test p ≈ 0.11, so not
significant, but over the pre-registered line). **So *"how you got there"* does double duty** ([[project-directives-do-double-duty]]):
- it causes the invented compass bearings, because no route data is fed;
- it holds back the stock close, plausibly by keeping the piece moving between stops instead of summing up.

S149 found the same close coming from a stated end state. Removing the movement cue brings it back. The defect stays, now
priced; a fix has to keep the movement and lose the invention.

### `-trim` — ADOPTED for the generation process (user-delegated call, S152)
Every guard row is within 3 of 30. Leaks 3 → 4 (Heerlen out; Bangkok and Westerkwartier in), end frame 6 → 7, °C 1 → 2,
`named` and `ends_clean` held, stacks 0. **Meals at a non-eatery 1 → 0** and *did not eat* 3 → 0. The task's eat-rule copy
was not holding anything up; the system copy carries the rule. Read with the n=12 pass, where all three were inert one by one:
***"A short true note beats a rich made-up one."*, *"— that is enough"* and the task's *"; if you ate, only the places listed
to eat"* earn nothing on this model.** Per *rails must be earned*, they go.

**What adoption means:** the generation arm becomes `seeded-default-joined-past-trim` (`wend-gen --arm …`), the way S149/S150
moved the process arm without moving `ArmRails.DEFAULT`. The batch read is still the human check on the games themselves.
