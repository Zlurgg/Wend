# S166 — point the carry at the fed hooks (branch `planned-day`)

> Kickoff: [`session-166-kickoff`](archive/session-166-kickoff.md). Trial: [`planned-day-trial`](planned-day-trial.md). Last step:
> [`session-165-how-it-went`](session-165-how-it-went.md). Nothing here touches the main docs or `APPLE_DEFAULT`.

## The arm (built, tested, OFF)

| arm | what changes |
|---|---|
| `…-distanceplan-reach` (control) | nothing |
| `…-distanceplan-reach-hook` | the task gains **[`WENT_HOOK`]** after the carry: *"Let something you were given change the plan."* |

- **The same slot as S165's went sentence**, so the two steps compare cleanly. The system prompt is unchanged: grounding lines kept,
  since S165 showed removing them released nothing and added conceit-meta.
- **The wording.** It is the kickoff's example, taken as written. *"Something you were given"* points at the feed without naming a
  kind of hook, because a listed example becomes an instruction (S158's boots). *"The plan"* is [`PLAN_DAY`]'s own noun. There is no
  ask for feeling, since any such ask buys voice (S165).
- **Its two foreseeable costs, both pre-registered below:** the model can recite the hook as a fact (*"the shuttle runs April through
  October"*), and it can echo the prompt (*"my plan changed"*).
- **Pinned by tests** (`ArmRailsTest`, `StoryArmsTest`): the arm is the reach arm with only the opener rail changed, the task is the
  control's plus the one sentence on every cell, and the system prompt is byte-equal.

## Pre-registration (written before the batch)

**The run.** First `fm-writer --info`; S165 ran on 26B131. Then a fresh `wend-gen --n 30` draw on the control. The hook arm replays its
`ab-anchors.json` with `itinerary-context.json` copied in. The change is prompt-only, so the frozen fetch holds the comparison. Output
goes to `docs/test-results/session-166/hook/{control,hook}/`. Run under `caffeinate`, and re-run the whole arm rather than resuming a
subset, because a resume restarts the angle rotation (S165).

**Wiring, checked before any row is read (30/30):**
- The seed and the pin set are identical across the two arms.
- `hook`'s `user_message` is the control's plus the one sentence, and nothing else.
- `hook`'s system prompt is byte-equal to the control's.
- The control lands near S164/S165's reach band: `far` 6–11, `ends_clean` ≥ 29, 0 runaways.
- Any live-fetch drift is listed (S165: Sheki's Silk Factory listing).

**The rows (thresholds fixed now, hook against control):**

| | row | adopt if | veto |
|---|---|---|---|
| **primary (the read)** | openers with ≥ 1 clear *how it went* beat, meaning something that happened changed or shaped the day (a closure, a wait, a tide, a missed ferry, a hard climb), grounded or invented | ≥ control + **8** | — |
| **the bar (the read)** | openers with a beat that reads as story AND clue | ≥ control + **4** | — |
| describe | each beat marked *grounded* (the feed carries the hook) or *invented* | — | none (user, S165) |
| **lifted fact (the row it could buy its win with)** | openers whose only "beat" is a fed fact recited with no consequence in Pip's day: hours, seasons, mileages, prices (Zion's *"the shuttle runs April through October"*), read | — | ≥ control + **4** |
| register | openers whose every reaction is generic (*"I was glad"* with no object), read | — | ≥ control + **4** |
| echo | the prompt echoed (*"the plan changed"*, *"changed my plan"*, *"something I'd been given"*), grep + read | — | ≥ control + **5** |
| tense | future or intent tense (*"I planned to"*, *"I would"*) carrying the day rather than a turn in it | — | ≥ **3** |
| mush | `stock` openers (`post_batch_check.py`) | — | ≥ control + **5** |
| planned | `far` (`route_rows.py`) | — | ≥ control + **4** |
| thin | `named` median ≤ control − 2, or a 3-statement opener on ≥ 3 more anchors | — | veto |
| shape | `ends_clean` < 29, runaways or looping ≥ 2 where the control has none, or words median ≥ control × 1.25 | — | veto |
| leaks | opener leaks ≥ control + 2 | — | veto |
| wrong place | an opener beat that puts Pip in another named town or island | — | ≥ control + **3** |
| steer | `day_beats.py` went / reaction | read, no threshold | — |

**The reader is not S165's** (*two subagent readers on one prompt are one reader*, S158). S165 used one blind subagent on the step-1
rubric. S166's blind reader is a **Sonnet** subagent on a **claim rubric**: for each opener it quotes every candidate beat, then
answers yes/no per row with the quote as evidence. The arms are shuffled A/B per anchor and the key is held back until the read is in.
My unblinded side-by-side read is the second read, and any disagreements are quoted.

**Reading it:**
- A rise on the primary row with the lifted-fact row flat means pointing at the feed works where asking for feeling did not.
- A rise that is mostly lifted facts means the model recites hooks rather than living them, which is the *not just facts* failure.
- A null means how it went is not a prompt lever on this model. S167 then composes reach alone, and the user plays it beside the
  control (kickoff, *if it fails too*).

**Limits at n=30:** the control's base is ~3 openers with a clear beat, so +8 is a clear move. One blind reader is one reader. Mine
is unblinded.

## Result (n=30 paired, `8fe1616`, fm-writer 26B131): FAILS. A null on the primary row; the register and stock vetoes trip

Records: `docs/test-results/session-166/hook/{control,hook}/`. Both runs exit 0, 30/30.

**Wiring, 30/30:** on every anchor the seed, angle, near pins and reserved pins are identical, the system prompt is byte-equal, and
`hook`'s `user_message` is exactly the control's plus the one sentence. That means no live-fetch drift this time. The control sits in
the reach band (`far` 5, `ends_clean` 30, 0 runaways, 0 looping).

**The read.** A blind Sonnet subagent on the claim rubric read all 60 openers, shuffled A/B per anchor; the key was applied after it
wrote. Mine is the second read, unblinded, from the side-by-sides, and it agrees in kind.

| row | control | hook | line | |
|---|---|---|---|---|
| **primary:** openers with a clear how-it-went beat (read) | 2 | 4 | ≥ ctl + 8 | **FAIL** |
| **the bar:** a beat that is story + clue (read) | 1 | 3 | ≥ ctl + 4 | **FAIL** |
| beats grounded / invented | 1 / 1 | 3 / 3 | describe | — |
| the reader's better of two | 10 | 20 | — | a preference, not on the bar (S165: 8 → 12) |
| lifted fact as the only beat (read) | 3 | 3 | ≥ ctl + 4 | clear |
| **register:** reactions only generic (read) | 16 | **21** | ≥ ctl + 4 | **VETO** |
| **`stock`** openers (`day_beats.py`) | 12 | **17** | ≥ ctl + 5 | **VETO** (at the line; every hit read as real: *"drawn by"*, *"pulled me"*, *"the weight of the day"*) |
| end frame (`post_batch_check.py`) | 9 | 15 | — | not pre-registered; same direction |
| echo (read / grep) | 0 / 0 | 3 / ~4 | ≥ ctl + 5 | clear (*"what was given"*, *"changed my mind"*) |
| `day_beats` went / reaction | 2 / 1 | 4 / 0 | steer | flat |
| words median | 134 | 156 (×1.16) | ≥ × 1.25 | clear |
| `far` | 5 | 6 | ≥ ctl + 4 | clear (flips 2 / 3) |
| `named` median / thin | 4 / 1 | 4 / 3 | ≥ 3 more | clear |
| opener leaks (answer word in opener) | — | — | ≥ ctl + 2 | clear (FAILS 7 / 7, all clue-side) |
| `ends_clean` / runaways / looping | 30 / 0 / 0 | 30 / 0 / 0 | | clear |
| tense / timetable | 0 / 0 | 0 / 4 | tense ≥ 3 | clear (timetable not pre-registered) |
| wrong place | 0 | 0 | ≥ ctl + 3 | clear |

**Note on the pre-registration:** it named `stock` as `post_batch_check.py`'s. The counter called `stock` is `day_beats.py`'s, which is
what S165's table used, and that is the row read above. `post_batch_check.py`'s nearest row, end frame, moves the same way (9 → 15).

**What it says:**
- **Pointing at the feed buys the same register that asking for feeling did,** at a smaller dose. Generic reactions rise 16 → 21 and
  `stock` 12 → 17. *"Change the plan"* is read as an invitation to narrate motive, and the model's motive vocabulary is *drawn by* /
  *pulled me in* / *the weight of the day*.
- **The one beat that meets the bar is the one the feed hands over as a consequence.** Narrabri's *"slippery when wet"* becomes *"the
  path … made slippery by the drizzle, so I turned back the way I came"*. The other three hook beats are incoherent (Munich: *"I left
  when the photo-ID request came — someone needed proof"*) or decorated (Goroka's wait comes with an invented bag of greens carried
  *"not knowing why"*).
- **The reader prefers the hook arm 20 to 10, as S165's preferred went 12 to 8.** The preference is real, but it rides on something the
  rows do not count: the hook openers are shorter per stop and paragraphed, and several control twins loop. It is not the bar.
- **Across S165 + S166, three prompt arms aimed at how it went have all failed the primary row:** 3 → 3, 3 → 4, 2 → 4. By the kickoff's
  own rule, **how it went is not a prompt lever on this model.**

**Limits:** one blind reader, and my read is unblinded. The reader's register base (16 of 30) is far above S165's (9), which is the
rubric moving. Pairing within the batch holds the comparison, but the absolute numbers do not carry across sessions.

**Next (the kickoff's *if it fails too*):** S167 composes reach, the one earned piece, and the user plays it beside the control. That is
the trial's decision point.
