# S165 — how it went, and reactions (branch `planned-day`)

> Kickoff: [`session-165-kickoff`](archive/session-165-kickoff.md). Trial: [`planned-day-trial`](planned-day-trial.md). Nothing here touches the
> main docs or `APPLE_DEFAULT`.

## Step 1 · the count, no batch (S163 + S164, 180 openers, six arms)

**Instrument:** `tools/day_beats.py`, which labels each sentence of the picked opener: `went` / `reaction` / `why` (a reaction that
carries a reason) / `mood` (a feeling with no object) / `stock` (stock causality and closes). **37/37 planted sentences**: 22 written
before the corpus run, 15 taken from the corpus after the first pass.

**Validated both ways:**
- **False positives (the corpus read):** the first pass fired `went` on the model's tics, not on events: objects *waiting* (*"the
  ferry waited"*), *"the day folded shut / had closed"*, *crowd* as scenery, *late* as an era or an hour of light. Those cues were cut.
  Nine to ten `went` openers per arm fell to 0–3.
- **Misses (a blind full read):** a fresh agent read all 180 openers without seeing the counter. `went` catches **2 of its 9 clear
  events**, roughly 1/4 recall, so it is a FLOOR. It misses *"because the trail vanished beyond the reeds"*, *"reached the cultural
  centre just as the concert ended"*, *"left the park because the chill deepened"*. `reaction` catches **both of the clear ones**, which
  are one sentence twice. **So the arm's primary row is the read; the counter steers and catches tics.**

**What the corpus holds:**

| per 30 openers | went (clear, read) | reaction (clear, read) | mood (incl. marginal, read) | `stock` (counter) |
|---|---|---|---|---|
| S163 control | 1 | 0 | 4 | 8 |
| S163 distance | 1 | 0 | 3 | 6 |
| S163 distance + plan | 1 | 0 | 5 | 7 |
| S163 plan | 3 | 0 | 5 | 9 |
| S164 reach control | 2 | 1 | 5 | 10 |
| S164 reach | 1 | 1 | 2 | 8 |

- **Both columns are essentially empty on every arm**, which confirms the trial's *untouched*. Across 180 openers there are 9 clear
  *how it went* events and **one** clear reaction.
- **The one beat that meets the bar** is Innamincka (S164, both arms): *"the green grass there surprised me — so alive in the dry
  stretch"*. It is a specific reaction and a clue (the outback) at once.
- **Real events that are no clue:** *"the check-out line slow"* (Quy Nhon), *"after the ice cream line thinned"* (Mainz), *"the
  children had pointed the way"* (Mui Ne). Any town would fit them. An arm can raise `went` with these and still fail the bar.
- **The mush that is already there looks like how-it-went:** *"drawn by the sound of…"*, *"I stayed because the warmth pulled me in"*,
  *"the weight of the day settled"*, *"that was enough"*. It is in 6–10 of every 30 openers. **This is the row an arm could buy its win
  with**, so `stock` is pre-registered as a veto, beside `mood`.
- **The feed already carries hooks:** 116 of 180 feeds (a crude lexicon, some noise) have at least one fed bullet a grounded beat could
  stand on. Taketomi's tower: *"the steps up are very steep"*. Pine Island: *"a mango farm open from May to September"*. Lantau: *"fast
  and slow ferry services from Central"*. Barts: *"only open for scheduled evening events"*. Ansan: *"road to the lighthouse appears only
  at low tide"*. Several are clues in their own right.
- **A pairing note for reading S164:** 10 of the 30 reach openers are word-for-word copies of their control twin. That is expected,
  since no far pin means an identical input and seed. Hits on those count in both arms.

## The invented-event question (to decide before the batch)


**Decided (user, S165): invention is allowed, Pip's day and place facts both.** First answer: *Pip's day yes, place facts no*.
Revised the same session: *"most of those as you describe them aren't too bad · I think we just allow them, let the model speculate."*
- An invented wait, wrong turn, closing day or queue is the model speculating as a person on a day out. **No veto.**
- **The existing S164 wrong-place row stays a veto.** It is a different failure: a beat that puts Pip in another town (Falmouth's
  carousel *"moved to the island"*) misleads the guess itself.
- The read still marks each how-it-went beat *grounded* (the feed carries it) or *invented*, as a description, not a gate.

## Step 2 · the arms (built, tested, OFF)

Both derive from S164's reach arm (`reachArm()` in `GameEngine.kt`), the trial's current best and the control:

| arm | what changes |
|---|---|
| `…-distanceplan-reach` (control) | nothing |
| `…-reach-went` | the task gains **[`WENT_REACT`]** after the carry: *"Say how it went and what you made of it."* |
| `…-reach-went-speculate` | the same, and the system drops *"Stay to what you were given."* and *"If you weren't given it, leave it out."* (S153's `NO_GROUND`) |

**Why two arms where the kickoff said one (said out loud):** the reach system prompt tells the model *"If you weren't given it, leave
it out"*. Its task already asks *"what happened on the way"*, and events are still near-absent. Once the user allowed invention,
that line became a suspect, and only removing it shows whether it holds the beats back (*removal establishes cause*). The went arm
against the control attributes the sentence; speculate against went attributes the removal. The wording carries no examples, because a
listed example becomes an instruction (S158's boots).

## Pre-registration (written before the batch)

**The run.** `fm-writer --info` first (26B131 at S164). A fresh `wend-gen --n 30` draw on the control; the two arms replay its
`ab-anchors.json` with `itinerary-context.json` copied in. A prompt-only change, so the frozen fetch holds the comparison. Output goes
to `docs/test-results/session-165/went/{control,went,speculate}/`, run under `caffeinate`.

**Wiring, before any row (30/30 per arm):**
- Seed and pin sets are identical across the three arms.
- `went`'s `user_message` differs from the control's only by the one sentence; `speculate`'s matches `went`'s exactly.
- `went`'s system prompt matches the control's; `speculate`'s differs only by the two lines.
- The control lands near S164's reach arm: `far` ~11, `ends_clean` ≥ 29, 0 runaways.

**The rows (thresholds fixed now, each arm against the control):**

| | row | adopt if | veto (the row the arm could buy its win with) |
|---|---|---|---|
| **primary (the read)** | openers with ≥ 1 clear *how it went* or *reaction* beat (blind reader, the step-1 rubric) | ≥ control + **8** | — |
| **the bar (the read)** | openers with a beat that reads as story AND clue (Innamincka's grass) | ≥ control + **4** | — |
| steer | `day_beats.py` went / reaction | read, no threshold | — |
| mush | `stock` openers (*"drawn by"*, *"pulled me in"*, *"the weight of the day"*) | — | ≥ control + **5** |
| mush | `mood` openers (counter + reader) | — | ≥ control + **4** |
| register | a reaction held as voice, not content: openers where every reaction is generic (*"I was glad"*, *"I loved it"* with no specific object), read | — | ≥ control + **4** (S2/S4's warm diarist) |
| planned | `far` (`route_rows.py`) | — | ≥ control + **4** |
| thin | `named` median ≤ control − 2, or a 3-statement opener on ≥ 3 more anchors | — | veto |
| shape | `ends_clean` < 29, runaways or looping ≥ 2 where the control has none; words median ≥ control × 1.25; tense ≥ 3 | — | veto |
| leaks | opener leaks ≥ control + 2 | — | veto |
| wrong place | an opener beat putting Pip in another named town or island | — | ≥ control + **3** |
| invented place (speculate only) | the opener names a place that is in neither the feed nor the area (an invented landmark, not an invented event) | — | ≥ control + **3** |

**Invented events and place facts are counted and described only, never a veto** (user, S165). The read marks each beat *grounded*
or *invented*.

**The four-part read under the bar** (*read well, tell a story, give clues, not just facts*): *planned*, *what it did where*, *how it
went*, *reactions*. Read side by side on the same anchors before the counters, by a blind reader given the arms shuffled. One reader
is one reader (S158); the second read is mine, unblinded, and disagreements are quoted.

**n=30 limits:** the control's base is ~2 openers with a clear beat, so +8 is a clear move. The `went` counter catches ~1/4 of events
and cannot carry the primary row. A null on `went` with a rise on `speculate` says the grounding line was holding the beats back; a
null on both says asking is not the lever.

## Result (n=30 paired, `082cb38`, fm-writer 26B131): BOTH ARMS FAIL. A null on the primary row, and the register veto trips on both

Records: `docs/test-results/session-165/went/{control,went-full,speculate}/`.

**The run, honestly:**
- The previous session ended with `went` at 26/30. The 4 resumed games ran on their own, which restarted the angle rotation (the angle
  is keyed on batch position), so they had a different task cell.
- The whole arm was re-run as `went-full`. **The 26 came back byte-identical**, which confirms seeded determinism, and `went-full` is
  the arm read here (`went/` keeps the interrupted run).
- **Wiring, 30/30 on both arms:** the seed and pins are identical, `user_message` is the control's plus the one sentence, and the system
  prompt is the control's (or minus the two lines, on speculate).
- **One moving input:** Sheki's Silk Factory listing (a live fetch, not frozen) gained *"not far from the palace complex"* between the
  control run and the later runs. It is one clause in one game; the game is kept and the drift recorded.
- The control lands inside S164's reach band (`far` 6, `ends_clean` 30, 0 runaways).

**The read:** one blind reader saw all 90 openers, shuffled A/B/C per anchor, with the step-1 rubric and the bar. Mine is the second,
unblinded read, from the side-by-sides; it agrees in kind.

| row | control | went | speculate | line | |
|---|---|---|---|---|---|
| **primary:** openers with a clear went or reaction beat | 3 | 3 | 4 | ≥ ctl + 8 | **FAIL both** |
| **the bar:** a beat that is story + clue (incl. weak) | 3 | 4 | 4 | ≥ ctl + 4 | **FAIL both** |
| the reader's best of three per anchor | 8 | 12 | 10 | — | a mild preference, not on the bar |
| `day_beats` went / reaction | 3 / 0 | 3 / 1 | 6 / 0 | steer | flat |
| **register:** reactions only generic (read) | 9 | **16** | **17** | ≥ ctl + 4 | **VETO both** |
| `stock` openers | 6 | **13** | 8 | ≥ ctl + 5 | **VETO went** |
| words median | 149 | **195** (×1.31) | 178 (×1.19) | ≥ × 1.25 | **VETO went** |
| `far` | 6 | 6 | 9 | ≥ ctl + 4 | clear (speculate one short) |
| `named` median / thin | 4 / 1 | 4 / 0 | 4 / 0 | | clear |
| opener leaks | 2 | 2 | 1 | ≥ ctl + 2 | clear |
| `ends_clean` / runaways / looping | 30 / 0 / 0 | 30 / 0 / 0 | 30 / 0 / 0 | | clear |
| tense / timetable | 0 / 1 | 0 / 5 | 0 / 3 | tense ≥ 3 | clear (timetable not pre-registered) |
| wrong place / invented place | 0 / 0 | 0 / 0 | 0 / 0 | ≥ ctl + 3 | clear |
| echo of the prompt (*"I made of it…"*, *"made it through"*) | 0 | 2 | 3 | — | new, small |
| conceit-meta (*"it felt real, not imagined"*) | 0 | 1 | 4 | — | new, speculate |

**What it says:**
- **Asking for how it went and what Pip made of it buys REGISTER, not content.** That is S2/S4's warm-diarist collapse, measured:
  *"the weight of the day"*, *"that was enough"*, *"I knew I'd carried the day's quiet with me all the way"*, *"I made of it the clarity
  after the storm"*. Reactions are a voice to hold, which is exactly what persona = appetite, never tone predicts.
- **Removing the grounding lines did not release events either** (3 → 4). *"Leave it out"* was not what held the beats back. It does
  add the conceit-meta tic (*"it felt real, not imagined"*, 4 of 30), plausibly the model filling the space the ground lines held with
  the system prompt's *"you really go"*.
- **The beats that work come from FED hooks, in every arm:** Staten Island's *"beach still closed for radiation screenings"*, Zion's
  *"the shuttle runs April through October — closed now"*, Göttingen's *"the path hard to find — I had to ask a man"*, Tagbilaran's
  rain sending Pip to the cathedral, Cork's *"the bus idling… and I walked instead"*. Several are lifted facts wearing a beat
  (Zion's mileages), which is the *not just facts* failure.
- **Limits:** one blind reader; my read is unblinded. A 3-vs-4 null needs no second reader to be called a null.

**Next (not this session's call):** the content has to come from the feed, not the ask. **The hooks are already fed.** Step 1
counted them in the `user_message` bullets, which come after `capStopDescription`: 116 of 180 feeds carry hours, closures, steep
steps, tides or ferries. The model rarely turns them into a beat. The open lever is pointing at them, for example a carry sentence
asking for *"something you were given that changed the plan"*, rather than asking for reactions. It is one arm, and it must carry the
register veto again, since any ask for feeling buys voice.
