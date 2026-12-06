# S119 — the placebo, the playtest, and the verdict

**695 tests** (21 `androidApp`, 641 shared, **633 on Native**), up from 647. Seven commits, three
paired n=30 opener passes' worth of arms, two ladder batches, and the arc's deliverable.

Planned as three phases. It ran five, because the playtest asked a question the plan had not.

---

## 1. THE PLACEBO — the words do nothing, and half the S118 read is void

S118 measured `PinFraming.PASSED` taking wrong-place naming **50% → 18%** and runaways **8/30 → 0/30**,
and offered a mechanism: *"passed"* reframes a near-pin so the model stops treating it as a stop.
**A perturbation and a mechanism look identical without a placebo.**

**Two placebos, because one cannot carry the read.** A placebo heading cannot be neutral — every
candidate leans somewhere, and which way it leans decides which error the read is exposed to. So the
pass bracketed it: `PLACEBO_TIGHT` (`"Landmarks and sights today:"`, **27 chars, an exact length
match** — the two prompts differ by ten characters in one span) leans toward `STOPS`, the conservative
direction; `PLACEBO_WIDE` (`"Other things for today:"`) shares nothing and carries the broader claim,
at the risk of re-merging the block it splits.

**Neither may contain the word *list*.** S113 established that a runaway IS list mode, so a placebo
naming the failure mode could re-arm it and an underperforming arm could not be told apart from a
re-triggered one. That ruled out the kickoff's own candidate, *"Also on the list today:"*.

### The result

Paired on 25 anchors clean on all four arms:

| | `seeded` | `passedpins` | `tight` | `wide` |
|---|---|---|---|---|
| named a pin >5 km | 11/25 | 7/25 | 6/25 | 7/25 |
| pins named | 20 | 13 | 9 | 12 |

**Arm against placebo: exact McNemar p = 1.000, both ways.** On the only row that moved, a
semantically empty heading of identical length does exactly what the real one does. **The split is
the mechanism; the wording is decoration.**

### And the runaway half could not be tested at all

`seeded` ran at **1/30** here where S118's ran at **8/30**. With one runaway in the baseline there is
nothing to suppress — *unexercised*, not null (S106, third time). The framed arms **fixed one runaway
and created three**. Across four draws on one fixed arm the rate has been **0/12, 0/12, 8/30, 1/30**;
no n=30 draw can measure suppression against a baseline that unstable.

The human read agreed with the arithmetic and not with the hope: **broken 4 / 4 / 4 / 10.** S118's
12 → 1 did not replicate. **`placebo-wide` is retired** — it produced the verbatim-frame failure its
own pre-registration predicted (Dublin repeating *"most interiors were off-limits to tourists"* three
times, applied to a distillery and a shopping centre).

**Nothing adopted. `PinFraming` stays `STOPS`.**

## 2. THE VERDICT — the arc's deliverable

[`apple-foundation-model-verdict.md`](../../notes/apple-foundation-model-verdict.md), its own doc
rather than a section of the running notes, because a conclusion is not reference material.

**Two claims refused before any number was used.**

**(a) The model's size is not in the record.** The kickoff calls it *"`instruct_300m` class"*; that
string appears **nowhere else in this repository**, and `model_version` records as null. It entered at
a planning doc and would have been laundered into the deliverable.

**(b) EVERY APPLE NUMBER IN THIS ARC WAS MEASURED ON A SIMULATOR, AND THE RECORD SAID OTHERWISE.**
Apple states that *"simulators use the host Mac's model and ML stack for inference"* (WWDC25);
`run_ios_arm.sh` drives `xcrun simctl` throughout; `UIDevice.currentDevice.name` returns the
**simulated** device. So all **552** Apple games carry `device.build = "iPhone 17 Pro"` and **none ran
on a phone.** S110's rule one field over: *a UI label that names a model is a claim about the model* ⇒
**a record field that names a DEVICE is a claim about the hardware.** It voids every cost figure
(Bonsai's 120 s is device-GPU; Apple's ~49 s/game is a Mac) and leaves thermal and battery unmeasured.

**Fixed, and verified on a live record**: `build` gains `(Simulator)`, `backend` names the host asset,
and `model_version` goes from `null` to an explicit **UNVERIFIED** — `SystemLanguageModel` exposes no
version and the asset is SIP-protected, so saying so is the whole fix. Detection is on
`SIMULATOR_DEVICE_NAME`, at runtime, because the thing being labelled is a record written at runtime.
Three tests in `iosTest`, meaningful only because `iosSimulatorArm64Test` runs on a simulator by
definition.

## 3. THE PLAYTEST — and the app was not running the arm we measure

Ten scripted games first. The worst finding: **Deventer's town clue, fed `Lebuinuskerk · Waag`, served
a description of the LEANING TOWER OF PISA** — wrong country, named 0 of 2, **kept after a retry**.
Nine of 21 town clues named nothing they were fed and the gate kept every one. A clue ran to **164
words** of list mode. The District of Columbia got **109 words naming nothing**.

Then the user played, and reported the openers were worse than the goal wants.

**Chasing the report rather than the theory** ([[feedback-harness-driving]]'s sibling rule, S115):
the record said `sampled: false`. **`-play` resolves to `ArmRails.BASELINE`, which is greedy.** Every
number since S117 — the decoder result, both S118 passes, the placebo pass, both ladder batches — was
measured on `seeded`. **The arm we have spent three sessions measuring is not the arm the app plays.**

Two mechanisms, both exact:
- Rock Hill's repetition is greedy's signature (S112: *greedy loops, 5/20 openers*).
- **Kathmandu leaked `Nepal` because the retry rail is inert under greedy.** The gate fired, retried at
  seed 836670 → 836672, and got a **byte-identical** generation. S111's rule, live on the shipping path.

**And the changes were exonerated by differential, not by argument.** The same anchor drawn before and
after the session's prompt-builder edit differs only in the date and the weather; every structural
line is identical. Greedy today is also *better* than the greedy of S116, which produced a 2,098-word
opener repeating one sentence **201 times**.

## 4. THE ROTATION — the first prompt-tier arm ever run on this model

The user's real complaint was quality against the goal, not regression. The corpus said why: **540 of
552 Apple games ran the single cell `WEATHER_V11`**, and the variety engine designed for exactly this
— `AnglePolicy.ROTATE`, five cells each gated on a typed channel ([[project-rotate-gated-cells]]) —
had been off the whole time.

**The prompt tier was unmeasurable, not merely unmeasured.** All five arms existed only as
`sampled-*`: unseeded, so they would have measured sampling variance alongside the prompt with no way
to split the two. Six seeded variants registered.

**And the rotation could not rotate.** `OpenerAngle.rotating()` takes an index; `runBatch` passes the
loop counter but **`startNewGame` and `runLadderBatch` passed nothing and took 0**, resolving to
`viable[0]` — `EATEN` for almost any menu. The arm would have worked on the one path that happened to
be measured and been inert for a real player and for the openers+clues batch. **S106 one layer down:
the ARM fires, the ROTATION does not, and a null reads as "the idea does not work".** Fixed with a
session-level counter, per session because a player's variety must hold across consecutive games.

### The result — the strongest the arc has produced, and it does not fix the prose

`angles used` **1 vs 5**, all five cells drawn, `feed identical` 29/29, `task identical` 0/29.

**`named a pin >5 km` 12/27 → 5/27, McNemar exact p = 0.0156, 7 fixed and 0 broken** — the framing arc
never got below p ≈ 0.18. **Pins named 26 → 15 while menu items named RISES 68 → 74**: the arm spends
the day at the anchor's own venues. Csepel stops going to St Stephen's Basilica, Christiania stops
going to Kongens Nytorv, Paris/4th opens in the Marais instead of at the Arc de Triomphe. Runaways
2 → 0; worst sentence repeat **125 → 3**; max words **2,094 → 328**.

**The human read does not agree with the table: broken 4 → 3, good 11 → 12.** And the arm introduces a
**new** failure rather than a milder old one — **thinness**. Nanao 42w, Nusa Penida 44w, Arches 42w.
Its worst game is **Listvyanka, and it is mush**: *"I went to the Kalinka … Then I went to **the
market** … Finally, I went to **the museum**"* — one nameable thing, where the control named the
Angara, Pribaikalsky National Park and the Retro-Park museum. **Monotony moved from sentiment to
structure** rather than going away (29 → 24 shared 5-grams; *"i felt a sense of"* ×9 becomes *"finally
i went to the"* ×6).

## 5. OPENERS + CLUES ON THE ROTATION ARM

5 correct, 5 out of guesses, **0 gave up**. **Leaks shipped 4/10** — every one the anchor's own name,
exactly S98's baseline, accepted under *prefer leaks to mush*. Town grounding **14/23** against 12/21.
**No Pisa-class defect recurred**, which is one batch and not a rate.

**The 9 ungrounded clues fail differently**: they *describe the fed item without naming it* — *"The
museum was huge."* `namedInOpener` is a string test and cannot see a common noun (S109), so `named 0`
is partly a **counter false-negative** — and still a real GUIDE failure, because a player cannot work
from it. **Recitation got worse at the top**: a **40-word** verbatim lift at COUNTRY against 26.

Only **4 pins refused, all at COUNTRY**, against 14 last batch — D.C. was not drawn, so **the tap-fest
is a property of small units, not of the batch.**

## CORRECTIONS THIS SESSION MADE TO ITSELF

- **CLAUDE.md's *"it cannot see RECITATION, and nor can anything else here"* is too broad** —
  `read_ladder.py` has measured verbatim lifts since S101. True of the opener instruments only.
- I asserted openers were weather-led; the measurement is **6 of 30** first sentences. A tic, not the
  dominant one — the dominant one is the single fixed cell.
- I attributed the bad played opener to the arm before proving it, and had to go back and do the
  byte-level differential the user's question actually deserved.

## CARRIED

- **The context budget was NOT compressed** — the kickoff's §4 says do it deliberately, not at a close,
  and this session added two docs. It is now the largest owed item.
- **Four prompt arms registered seeded and still never run** — `ban-plain`, `no-short-note`,
  `no-scoping`, `minimal`. They target the **prose**, the half the rotation did not fix.
- **`seeded` is still not the default**, so the app still plays greedy.
- **No Apple number has been measured on a phone.**
- The diacritic-blind leak rail is still live (0/119 this session — unexercised, not absent).
