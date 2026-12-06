# S148 — story arms: the plan (part 1 of each cycle)

> The cycle (user, S148): **part 1 plans and builds the change · part 2 tries it and the user reviews it
> against the previous runs, subjectively · repeat until the output is right.** Kickoff:
> [`session-148-kickoff`](session-148-kickoff.md). S149's batch runs on whatever wins.

## 1 · What "story" means on the page (agreed with the user, S148)

All four, and every arm is judged against them:

1. **Movement between stops.** The stops are joined, not stacked: getting there, on the way, heading back.
2. **A throughline.** Pip has a reason for the day, or something small happens that the stops hang on.
3. **Facts folded into actions.** *"I climbed the stairs down to Sand Dollar Beach"*, not *"Sand Dollar Beach
   had stairs"*. This is [[feedback-postcard-action-first]] again.
4. **No paragraph per place.** No three blocks that each open on a name, and never a name as a heading line.

**Not story:** more atmosphere or adjectives (action comes first), and **naming less**. A story arm that wins
by naming fewer places has bought readability with mush (*prefer leaks to mush*, S116).

**Scope decisions (user):** cycle 1 touches the **opener only**; clues get their own cycle once the opener has
a winner. **This widens S126 and does not lift it.** The rule *"the thin clue needs no fix"* stays closed,
because this is about structure, not too little content.

## 2 · Diagnosis: the shipping prompt asks for "place: fact"

`ArmRails.DEFAULT` = `V11_NO_SHORT_NOTE` + `AnglePolicy.ROTATE` (`plainTask`). Read against S143b's three
Apple games:

- **A slot template, stated twice.** `PART_CLOSE` says *"Three stops, two or three sentences each, one day
  going by."* and `plainTask` says it again. The model fills three slots, so it writes three paragraphs with
  nothing joining them.
- **List in, list out.** The stops are fed as `- Name — description` bullets under *"Things you saw and did
  today:"*. The `Name —` shape turns into the paragraph's subject (*Whale Watchers Cafe had… / Santa Lucia
  Range ran… / Sand Dollar Beach had…*), and on S143b day 3 it turns into a bare heading line (`"Coop  \n"`).
- **Wiki register.** The description is Wikivoyage prose, and the model recites it (*"conical roof…
  semicircular windows… the apse stood firm at the east end"*).
- **The only story clause is** *"as one day going by rather than a list of places"*. Nothing asks why Pip
  went, how Pip moved between stops, or what happened.

## 3 · Cycle 1 arms: control + A + B, paired

Each arm is **one change from `DEFAULT`**, registered OFF, with the weakest wording that moves the mechanism
([[feedback-levers-are-partial]]) and no explanation in the prompt ([[feedback-prompts-instruct-not-explain]]).

| arm | change | where |
|---|---|---|
| **control** | `DEFAULT`, unchanged | — |
| **A · no slots** | *"three stops, two or three sentences each"* → *"one day going by, from setting out to coming home"* | **both** `PART_CLOSE` and `plainTask`, so the system prompt and the user message agree (S123) |
| **B · carried** | `DEFAULT` + *"Let something carry you from one stop to the next — why you went, how you got there, what happened."* | `plainTask`, after *"one day going by"* |

**Parked for cycle 2: C · feed shape.** Render the stops without the `- Name —` bullet head, so there is no
heading to copy. That is a projection change, not a fetch change, so a paired replay can still test it
(unlike S122's inert fetch arm). It waits so cycle 1 has two levers, not three.

**Build constraints:**
- `OpenerRailPartsTest` keeps v11 byte-exact. Add the new parts beside it and do not edit the reference literal.
- The arm name goes through the resolver, never a named constant (S121 → S128).
- **Check which arm `wend-gen` plays** before S149 (*the arm you measure may not be the arm the app plays*).
- Tests cover structure and negative invariants only. Prose gets judged in the read
  ([[feedback-dont-unit-test-prompt-prose]]).

## 4 · Run

`run_ios_arm.sh pass`: a fresh anchor draw, every arm replayed over it, list never reused. **n=12 to
steer**, n≈30 to conclude a winner. Simulator via `WEND_SIM` (iOS 27.1). **The model is the macOS 27.2 host
asset; label every number with it.** Seeded, so the control should come back byte-identical to itself. If it
does not, find the moving input before reading any other row (S112).

## 5 · Pre-registered rows (written before the run)

Count every row on **all three arms**, give the denominator, and check whether the numerator is spread across
anchors or clumped on a few (S127). Exclude runaways before reading any naming row (S113 → S118).

| row | why | win / lose |
|---|---|---|
| **Heading line:** a bare place name alone on a line | the S146 complaint | A or B < control |
| **Name-led paragraphs:** paragraphs whose first sentence has a fed item as its subject, out of all paragraphs | the milder S146 form | lower is better |
| **`named`:** fed items named (TOWN rung) | **the row a story arm could buy its win with** | must not fall materially; a drop + "reads better" = mush, **loss** |
| **Length + runaways:** words, max repeat, `ends_clean` | A removes the count that bounded length (S113: *a runaway is list mode*) | any new runaway is read individually |
| **Leaks** | invariant | must not rise |
| **Broken** (human) | the only count comparable across sessions (S118) | must not rise |

**And the read that decides.** Counters describe defects; they cannot see story (S117).

## 6 · Part 2: the user's review

- **Blind and paired.** For each anchor, the three openers are shown shuffled and unlabelled
  (`tools/blind-shuffle.py` / `blind_read.py`). For each one, the user records **which reads best, and any
  that are broken**, scoring content and story **50:50** ([[feedback-list-vs-story-5050]]). They check story
  against §1's four points.
- **Against previous runs too.** Include S143b's three games as a reference for what was complained about.
- **Unblind only after** the preferences are written down. Then the §5 rows go beside them.
- **Decision per arm:** keep (merge into the next cycle's control), adjust (new wording, **fresh anchors**),
  or drop. Never re-run an arm on the same draw to tune it ([[feedback-fresh-anchors-each-pass]]).

## 7 · Then

- An arm wins at n=12 → cycle 2 adds **C** and/or combines A+B, on fresh anchors.
- A winner holds → confirm at n≈30 → it becomes the S149 batch's arm (`wend-gen --writer apple --n 15`).
- Opener settled → **clue cycle**: the town clue's *"pick one thing… what you saw"* fact shape. Upper-rung
  recitation stays a feed question (the verdict, §c) unless the user says otherwise.

## 8 · Cycle 1 result and cycle 2 (S148, same sitting)

**The user delegated the calls** (*"as long as you are clear on the goal I'm happy to let you make the decisions
and refine them"*) **and sharpened the goal:** the opener must **give the player a clear picture of the place
without giving it away — engaging, not fed answers.** That is §1's four points plus *derive, don't hand*, and it
makes the stop count a LEAK control as well as a length one: every extra fed name is another famous name handed
over, and a list paints no picture.

**Pass 1** (`docs/test-results/session-148/pass1`, n=12, seeded, macOS 27.2 host model via the iOS 27.1 sim; wiring
checked: noslots system 0/12 + task 0/12 identical, carried system 12/12 + task 0/12, feed 12/12 both):

| row | control | A · no slots | B · carried |
|---|---|---|---|
| leaks | 0/12 | 1/12 | 0/12 |
| words median (max) | 103 (161) | 167 (220) | 135.5 (156) |
| fed items named, median | 2 | **10** | 3 |
| heading lines (+ inline `Name —`) | 3 + 0, all Bergen | 0 + 0 | 0 + 2, Buffalo |
| name-led paragraphs | 13/37 over 6 anchors | 2/16 over 1 | 5/36 over 4 |

- **A failed the other way from the one §5 guarded.** Unbounded, it inventories the feed: 13–18 names, *"LaSalle Park
  had the pool, the skate park… — I passed"*. It has the only real day-out ARC (the user liked Buffalo's), but it
  is a list read aloud. **§5 only guarded `named` against FALLING; an inventory is the same loss from above.**
- **B is the best story when it works** (Biatorbágy: *"walked east… climbed the steps, the chill deepening"*) but
  keeps one paragraph per stop and, at Buffalo, the inline heading.
- The inline counter cannot see a masked heading (`███ Raceway —`): a known blind spot, 2 found of 3.
- Formatting (user): paragraphs are fine; the defect is the heading and the name-led paragraph, not the break.
- **Not blind:** the reader (me) built the shuffle and quoted A before the read. The user's read is delegated.

**Cycle 2 — control + two composites, fresh anchors.** Both take A's arc and B's carry sentence and allow
paragraphs; they differ ONLY in the bound, so the pair answers *is the stack caused by the per-stop sentence quota or
by the count?*

| arm | system close | task head |
|---|---|---|
| `seeded-default-arc-three` | *"Three stops, one day going by, from setting out to coming home."* | *"three stops, from setting out to coming home"* + B's sentence |
| `seeded-default-arc-few` | *"A few stops, one day going by, from setting out to coming home."* | *"a few stops, from setting out to coming home"* + B's sentence |

**Pre-registered:** `named` median within the control's band — **neither below 2 (mush) nor above ~5 (inventory)**;
heading + inline lines and name-led paragraphs below control; leaks not above control; no runaway; read for **picture
without give-away**: does the reader learn what the place is LIKE, and is any line a free answer?

### Cycle 2 result (`docs/test-results/session-148/pass2`, fresh n=12; wiring: system 0/12 + task 0/12 both, feed 12/12)

| row | control | arc-three | arc-few |
|---|---|---|---|
| leaks | 0/12 | 0/12 | 0/12 |
| words median (max) | 106 (137) | 110 (223) | 201 (277) |
| fed items named, median | 2 | **2.5** | **8** (to 14) |
| heading lines + inline | 3 + 6 over 5 anchors | **0 + 0** | 0 + 0 |
| name-led paragraphs | 20/34 over 9 | **0/23** | 5/36 over 3 |
| "home" in the close | 0/12 | **11/12** | 12/12 |
| °C recited | 0/12 | 1/12 | 2/12 |

- **The count is the bound; the per-stop QUOTA was the stack.** arc-three keeps "three stops", drops "two or three
  sentences each", and every structural row goes to zero with `named` in band. arc-few inventories as A did.
- **Read:** arc-three is a day out on all six read (Shaw, Vienna, Tywyn, Nagykanizsa, Butte, Pensacola) — getting
  there, moving on, facts as actions; Vienna's Strauss statue → Staatsoper is a picture you can stand in.
- **New tic: the close.** *"from setting out to coming home"* is a constant directive and became a constant ending
  (11/12) — S77's "head home" again ([[project-rotate-gated-cells]], [[project-directives-do-double-duty]]).
- One Cyrillic glitch (`Deл́l`, the feed is clean): a decoder artefact, n=1, not the arm.
- **Decision: arc-three wins cycle 2.** Cycle 3 subtracts the scripted endpoint.

### Cycle 3 — subtract the endpoint (fresh n=12)

| arm | system close | task head |
|---|---|---|
| `seeded-default` | shipping | shipping |
| `seeded-default-arc-three` | the incumbent | — |
| `seeded-default-joined` | *"Three stops, one day going by."* | *"three stops"* + B's sentence |

**Pre-registered:** joined keeps arc-three's structural rows (heading/inline 0, name-led ≲ 2 of ~24 paragraphs) and
`named` in 2–5, and drops "home" in the close to near control. If it re-stacks, the arc phrase was structural too and
the fix is to vary the endpoint, not drop it. The control row gives arc-three its second fresh n=12 against shipping.

### Cycle 3 result (`docs/test-results/session-148/pass3`, fresh n=12; wiring: system 0/10 + task 0/10, feed 10/10)

**Guardrail:** the control lost Munich/North and Tarra-Bulga, joined lost Tarra-Bulga — *"safety guardrails were
triggered"*, fail-closed (the verdict). arc-three wrote all 12. Rows are over each arm's RUN games: 10 / 12 / 11.

| row | control (10) | arc-three (12) | joined (11) |
|---|---|---|---|
| leaks | 0 | 0 | 0 |
| words median (max) | 103 (142) | 115.5 (189) | 109 (180) |
| fed items named, median | 2 | 2 | 2 |
| heading lines + inline | 6 + 5 over 4 anchors | **0 + 0** | **0 + 0** |
| name-led paragraphs | 13/28 over 5 | 2/24 over 2 | 1/13 over 1 |
| "home" in the close | 0 | **12/12** | **1/11** |
| "the day ended/finished…" close | 0 | 4/12 | **7/11** |
| paragraphs per opener | 2.8 | 2.0 | 1.2 |

- **arc-three, second fresh draw against shipping: the structural win REPLICATES** (pass 2 + pass 3: heading/inline
  0 of 24 openers vs 20 over 9 control anchors; name-led 2/47 vs 33/62; `named` 2.5 and 2 vs 2). n=24 now.
- **joined keeps the structure and loses "home"** — but the close MIGRATES to *"The day ended with…"* (7/11). The
  endpoint was not the whole cause: once the opener has an arc, the model frames its end. It is milder than "I came
  home" (it closes on a detail — the shipping *"Close on one detail"* obeyed through a frame) and still a constant.
- **joined runs to one block more often** (1.2 paragraphs). Paragraphs are fine (user); a 150-word block is the
  readability cost to watch, not a defect.
- **Read (5 anchors, both arms):** both paint the place as a walked day. joined's Copenhagen is the best of the
  session for *picture without give-away*: *"the fountain where the oxen stood still, the goddess watching"* —
  Gefion, derived, never named.

**Decision: joined is the candidate.** Same structure as arc-three, no scripted endpoint, and the ending tic it keeps is
a weaker one. **Next: confirm joined against shipping at n≈30 on a fresh draw** (`pass 30 … seeded-default
seeded-default-joined`), reading the close frame and the block length as named rows. **Do not tune the close in the
same step** — a confirm runs a fixed arm. S149's batch waits on it, and `wend-gen` needs an arm flag first
(`generator/.../Main.kt:121` hardcodes `armRailsNamed(null)`).
