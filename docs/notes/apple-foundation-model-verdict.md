# The verdict on Apple's on-device foundation model

**Written at S119, closing the arc that ran S111–S119.** This is the deliverable
([[project-feasibility-investigation]]: *the answers are the product*). It answers five questions in
the form they were asked: **can we use it, can we tune it, can it work — where and how much, how does
it compare with Bonsai, and what else.**

Every claim below is sourced to the session that measured it. Where the record does not support a
claim, that is said instead of filled in.

---

## 0. TWO CORRECTIONS BEFORE ANY NUMBER IS USED

**(a) The model's size is not in the record.** The S119 kickoff describes it as *"`instruct_300m`
class"*. That string appears **nowhere else in this repository** — not in code, notes, session files
or records — and `model.model_version` records as `null`. What is known is the API surface:
`SystemLanguageModel.default` via `FoundationModels`, reported as *"Apple on-device
(FoundationModels)"*. **Do not carry a parameter count into Track-B.** It entered at a planning doc
and would have been laundered into this verdict.

**(b) EVERY APPLE NUMBER IN THIS ARC WAS MEASURED ON A SIMULATOR, AND THE RECORD SAYS OTHERWISE.**
`tools/run_ios_arm.sh` drives `xcrun simctl` throughout, so the model runs on the Mac's silicon.
`DeviceInfo.ios.kt` reports `UIDevice.currentDevice.name`, which on a simulator returns the
**simulated** device — so all **552** Apple-backend games in the corpus carry
`device.build = "iPhone 17 Pro"` and none of them ran on a phone.

This is S110's rule arriving one field over: *a UI label that names a model is a claim about the
model* ⇒ **a record field that names a DEVICE is a claim about the hardware.** It matters most for
cost (§d) and it is not fatal for quality, since the same weights run either way — but **thermal
behaviour, sustained throughput and battery are entirely unmeasured**, and those are precisely what
S110 had to measure separately for Bonsai.

**(c) S132 — THE SIMULATOR'S MODEL IS THE HOST MAC'S, SO A HOST OS UPDATE IS A MODEL CHANGE.** The
simulator runs no model of its own: `HostInferenceProvider` forwards every call to the host's
FoundationModels asset, and the record says so (`model_version`: *"UNVERIFIED — no version exposed;
simulator, so the asset is the HOST macOS one"*). Between S128 (2026-09) and S132 the host moved to
**macOS 27.2 / Xcode 27.1**, and the S111 device — **iOS 26.5** — then failed **15 of 15** openers:
13 `GenerationError -1`, which the system log names `promptTemplateNotFound`, and 2
`unsupportedLanguageOrLocale`. The **iOS 27.1** runtime works (15/15 on the same frozen inputs).
**So every Apple number from S132 on is the macOS-27.2 host model, almost certainly not the one behind
§a–§e** — compare across that line only by saying so. The same run showed a **~900 s stall on single
generations** (2 of ~50 calls in one game), cause unread.

---

## a. CAN WE USE IT?

**Yes — and the integration cost is the lowest of any option this project has tried.** No GGUF to
ship, no asset pack, no JNI, no `expect/actual`: `AppleNarrator` is a Swift class conforming to the
exported `PlaceNarrator` (S111). Against that, four costs, all measured:

**1. It is byte-deterministic per (place × prompt × seed) — and this is the arc's most valuable
finding.** S116 measured within-place variance at zero across three replays. S118 replayed a batch
three times and got **11/11 openers byte-identical each time**, with first-attempt seeds matched
**30/30**. S119 reproduced it across four arms — **29/29 and 30/30** — and the four anchors fed no
pins came back **byte-identical on all four arms**, word for word.

**Read this as a methodology asset, not a product feature.** It is what makes a paired A/B legible at
n=12 instead of n≈30, and it is the only reason this arc could measure a **29-character** prompt
change at all. Bonsai cannot do this: it samples without a stable seed, so every arm must clear a
~20 pp noise floor at n=10 ([[feedback-verify-the-control-is-held]]).

**2. The guardrail fails closed and costs the whole game.** Two losses across S118 and S119 — both
**Hungarian** anchors, both on a framed arm, and two *different* reasons (`REFUSED — unsupported
language or locale`; `REFUSED — guardrail violation`). It cannot be disabled (S109). The failure is
not a degraded output: the game does not exist. **Two events is not a rate**, and Edelény (also
Hungarian) ran on all four S119 arms — but any non-English feed is exposed, and a prompt change of 29
characters was enough to cross the boundary once.

**3. The tuning surface is three knobs.** `sampling`, `temperature`, `maximumResponseTokens`. **No
repetition penalty exists** (S113) — which matters because the model's dominant failure mode is
repetition.

**4. The model is unpinnable.** It ships and updates with the OS. Every number here assumes a fixed
generator and **none of them is guaranteed across an iOS update.** S109 raised this against AICore
and it applies identically here; for a bench whose whole output is measurements, it is a standing
liability.

## b. CAN WE TUNE IT?

**Three tiers, and the honest answer differs at each.**

### Decoder — YES, and it is the largest lever found
`seeded` (top-k 20 + a stable seed) against greedy, S117, n=12 paired: runaways **2 → 0**, worst
sentence repeat **52 → 2**, `ends_clean` 10/12 → **12/12**, longest **1,504w → 218w**, and half the
wall clock. It also makes the retry rails live for the first time — **a retry rail assumes the seed
varies the sample**, and under greedy every retry was byte-identical and every rail inert (S111).

**A recorded negative worth as much as the positive:** nucleus `p=0.9` is **worse than greedy** — more
runaways, 2,087 words, 3× the wall clock (S117). `top: 20` was a borrowed Bonsai constant that turned
out to be right, now measured rather than assumed.

### Feed — YES, but smaller and far less specific than S118 concluded
S118 measured one heading taking wrong-place naming **50% → 18%** and runaways **8/30 → 0/30**, and
offered a mechanism: *"passed"* reframes a pin so the model stops treating it as a stop.

**S119's placebo pass killed the mechanism and kept half the effect.**
- A semantically empty heading of **identical length** (`"Landmarks and sights today:"`) performs
  **exactly as well** as `"Landmarks you passed today:"` — exact McNemar **p = 1.000**, paired, both
  placebos. **The words do nothing; the structural split is the whole mechanism.**
- The runaway result **could not be re-tested**: S119's control ran at **1/30** where S118's ran at
  **8/30**, so there was nothing to suppress. The framed arms fixed one runaway and **created three**.
- What survives both draws is a **modest, individually non-significant** reduction in wrong-place
  naming (50→18% at S118, 44→28% at S119; p ≈ 0.18–0.22), bought with **35–55% less pin naming** and a
  shorter opener.

**So: the feed is a real lever, the effect is smaller than one draw suggested, and its direction is
"break the menu block up", not "tell the model it passed them".**

**S163–S171: the feed's ORDER is the largest feed lever found, because the model builds the day from the top of it.** 28 of 51 named
stops came from slots 1–3 (S163); a plan call shuffled within blocks kept 0.75 of 3 items (re-seed band 2.33, chance 0.58), 7 of 12
shuffled plans were exactly the top three, and the last slot was never picked in 36 (S169) — the reverse of Bonsai (S105b). Sorting the
feed by distance moved the day nearer and dropped the famous stops with it (S171). **Asking is not a lever for events** (S165/S166: three
ask-arms, three nulls; an ask buys a voice). **Data is:** distance in words moved the route where a planning instruction alone did not (S163).

### Prompt — PARTLY MEASURED; the clause-by-clause map is [`prompt-anatomy.md`](prompt-anatomy.md)
**Corrected at S152.** This said *"no prompt arm has ever run on this model"*, which was false from S120 on.
- **S120:** four seeded subtractions at n=12. **Three were harmful** (`ban-plain`, `no-scoping`, `minimal`); `no-short-note`
  helped and went into the S121 default.
- **S148–S151:** the story arms. The per-stop quota is gone, the count is load-bearing (`named` 2 → 10 without it), the
  scripted endpoint and the stated end state are gone, a carry sentence was added, and *"Keep it tight"* is load-bearing both
  ways.

**What is still unknown:** 20 of the shipping prompt's 32 clauses are inherited from Bonsai or E2B and have never been removed
on this model. [`prompt-anatomy.md`](prompt-anatomy.md) §4 ranks them as the removal queue.

## c. CAN IT WORK? WHERE? HOW MUCH?

**Split by surface, because the record does.**

### The opener — YES, this is where it works
Human read of 30 openers on the shipping decoder (S119, one sitting, four axes): **10 good, 16
flawed, 4 broken.** So roughly **one in three is good and one in seven is broken**, and the broken
count is the only figure comparable across sessions (S118: two human reads of one batch disagree on
~2 of 12).

**And one property makes the whole design viable.** Across **119 openers**, every time the opener
named its anchor town, **the town was in the fed message — 0 of 119 came from recall.** Three
independent corroborations now (S116 Tromsø, S117's twelve, S119's four arms). The model *narrates
what it is handed and does not invent places.* For a product whose premise is *derive, don't hand* —
retrieved material, never hand-authored — **this is the most important thing measured in the arc.**
The same run also fed a scarred description (`"a public square in , Denmark"`) into **47 of 119**
games and **none reproduced the damage**, which retires a carried defect and confirms S89's
excise-don't-repair decision on a second model.

> **CORRECTED, S120, by a played game.** The 0-of-119 figure holds for those 119 seeded openers; **the
> universal claim does not.** A greedy played game on **Palenque** was fed *"the ruins of the ancient
> Maya city of **,** now the National Park, in… Chiapas"* — the redaction having removed the answer —
> and wrote *"the ruins of the ancient Maya city of **Palenque**."* **The model filled the hole with
> the right answer.** So the refinement is: the excision does not leave visible damage in the output
> (still 0 of 119 reproduced a scar), **it leaves an INVITATION** — S106's *it does not read a gap as
> absence, it fills it*, on the shipping path. It bites where the surviving material makes the answer
> nearly determined: Temple XIII, the Temple of the Sun, a Maya city in Chiapas. That is **leak by
> fame**, which is an accepted cost under *derive, don't hand* — but it is recall, not the feed, and
> the verdict must not claim otherwise.

### The clue ladder — NO, not yet, and the failures are FEED and GATE, not model
The S119 playtest, ten whole games:
- **9 of 21 town clues named nothing they were fed**, and the gate **kept every one after a retry**.
- One described the **Leaning Tower of Pisa** for **Deventer**, fed a Dutch church tower and a weigh
  house. Wrong country, served alone as help.
- One ran to **164 words** of *"reading books / newspapers / magazines / novels / poetry"* — list mode
  on the clue surface, stopped only by `CLUE_MAX_TOKENS`.
- The **District of Columbia** region clue was **109 words naming nothing**; Illinois got *"Chicagoland
  is a mostly flat plains state"* — 26 words recited verbatim with the subject swapped, and
  Chicagoland is not a state.

This is the same conclusion S114 reached from the other direction: **recitation and the upper-rung
clue are feed problems, not model ones** — both models recite at **60% at the COUNTRY rung**. S115
found the upper-rung feed does not constrain the output at all, and S119 reproduced it.

### What is working and should not be lost
Pre-generation has **removed the wait**: median **0.0 s**, **25 of 35** clues served in under a second,
against S97's median **33 s**. Strip and scan agree on every rung. Image keying was exact on all 8.

### What no counter can see
**Recitation on the OPENER** — and here CLAUDE.md's *"it cannot see RECITATION, and nor can anything
else here"* is **too broad**: `read_ladder.py` has measured verbatim lifts since S101 and reports
**8/35, longest 26 words**. The claim is true of the opener instruments only. **And the GUIDE axis is
still eyeballed** — whether a player can actually get somewhere. The designed answer is the
knowledge-stratified guesser-eval ([[project-guesser-eval-loop]], methodology #25), which is built and
is **explicit-request only** ([[feedback-guesser-eval-explicit]]).

## d. COMPARED WITH BONSAI

**On rails — they are not comparable as "better" and "worse".**
- **A leak rate is a property of the (prompt × model) pair, never of the prompt** (S111). Bonsai's
  rails leave Apple sitting at its **pre-rail baseline**; a rail tuned on one model is not a rail on
  the other.
- **The model that uses the feed more, leaks more.** Apple names the anchor in **24%** of games against
  Bonsai's **8%**, and leaking games name **more** fed items (S116). That is not Apple being worse at
  the rails — it is the model that does more of what we ask shipping more of what we hand it. Given
  *prefer leaks to mush* (user, S116), it is arguably the **right** trade.
- **Recitation is level**: 47% Apple vs 41% Bonsai overall, and **identical at 60% at the COUNTRY
  rung** once split by rung (S114).

**On measurement — Apple wins outright, and it is not close.** Determinism removes the largest noise
term for free. Bonsai's ~20 pp floor at n=10 means an effect the size of S119's wrong-place result
(44%→28%) is **invisible** on Bonsai at any batch size this project can afford, because between-draw
variance swamps it. **This arc's entire method — paired, seed-matched, fresh-anchors-per-pass — is
only possible on Apple.**

**On cost — THE COMPARISON CANNOT BE MADE, and claiming it would repeat S110's error.**
Bonsai is **120 s per run, device-GPU** (S110; the circulating 273 s was emulator-CPU). Apple measured
**~7 s per opener** and **~49 s per whole game** — **on a Mac, through the simulator** (§0b). A Mac is
not a phone, and S110 exists precisely because the corpus once compared an emulator figure to a device
one. **Apple's apparent speed advantage is unestablished.** Settling it needs one `ladder` batch on
physical hardware, which is also the only way to learn its thermal and battery behaviour.

## e. ANYTHING ELSE

**1. A PERTURBATION AND A MECHANISM LOOK IDENTICAL WITHOUT A PLACEBO.** Under sampling, *any* prompt
change is a different trajectory, so any change produces an effect. S118 measured a large one, formed
a specific and coherent mechanism, and S119's placebo showed the words were doing none of it. **This
generalises past Wend**: prompt-engineering results on small models are perturbation results until a
same-length, semantically-empty control has been run.

**2. A RATE THAT SWINGS 0/12, 0/12, 8/30, 1/30 CANNOT BE TUNED AGAINST.** The runaway rate on one
fixed arm across four draws of comparable inputs. Anchor-correlated failure means **the unit of
measurement must be the paired anchor, never the batch rate** — and a single n=30 draw cannot measure
suppression of a failure whose base rate moves that far.

**3. A 29-CHARACTER HEADING FLIPPED A PROMPT ACROSS A GUARDRAIL BOUNDARY.** A portability warning for
any prompt work on a platform model: the refusal is invisible in the output and shows up as a lost
game that looks like an arm defect. It was only diagnosable because S118 started recording the
failure's **reason** at the boundary that had been discarding it.

**4. EVERY COUNTER THIS HARNESS OWNED MEASURED A DEFECT** — a leak, a truncation, a runaway — until
S118 built one that measures a *property*. S117 graded four openers BROKEN that scored clean on every
counter. **A defect scan is not a quality measure**, and the gap is not closable by adding more defect
counters.

**5. AND THE RECORD CAN LIE ABOUT ITS OWN PROVENANCE** (§0b). 552 games say "iPhone 17 Pro" and none
ran on one. Whatever else Track-B inherits, **a record field that names hardware must be able to say
"simulator".**

**6. MAPKIT IS A CANDIDATE PLACE SOURCE FOR THE iOS ARM — AT PLAY TIME ONLY** (user, S187). Not a model
fact, but iOS-only, so it lives here. Its terms bar storing the data or deriving datasets from it, so
it can never feed the web game (stored, published stories); fetched live in an iOS app it is the
intended use. Evidence: [`mapkit-step0`](../plans/mapkit-step0.md) (S185: free, ~50 calls/min,
famous-first region search) and [`mapkit-arm`](../plans/mapkit-arm.md) (S186: wrong town 0/12 vs main
3/12). S187 tests which part of that win needs MapKit at all — **check its result before re-opening this
when work returns to the iOS arm.**

---

## THE ONE-PARAGRAPH ANSWER

**Yes, we can use it, and it is the best-instrumented generator this project has had — but the opener
is the only surface it currently carries.** It integrates almost for free, it narrates its retrieved
feed faithfully and **never invents a place from recall** (0/119), and its byte-determinism makes a
rigour possible here that Bonsai cannot support at any affordable batch size. Its weaknesses are
concrete and mostly **not the model's**: the clue ladder's failures are feed and gate problems, its
guardrail fails closed on non-English material, its tuning surface is three knobs with no repetition
penalty, and it is unpinnable. **Tune the decoder — that is settled and large. Treat feed changes as
structural, not semantic, and size them properly. Run the prompt tier, which has never been
measured.** And before any cost claim reaches a plan, **run it on a phone.**


---

## The standing rules this model earned

**Moved out of CLAUDE.md at S120.** These are FACTS ABOUT THIS MODEL rather than triggers about method, and this is the document that owns them — it did not exist when they were written. CLAUDE.md keeps one pointer at them. **Read this list before tuning the model or quoting a number about it.**

- **APPLE EXPOSES NO REPETITION PENALTY** — `sampling`, `temperature`, `maximumResponseTokens` is the whole surface (S113).
- **GREEDY DECODING LOOPS** — 5/20 openers, one sentence ×145; top-k/top-p is what prevents it (S112).
- **…BUT TOP-K DOES NOT UNLOOP IT *UNSEEDED*** — flat 3/12 → 3/12 when the seed is drawn per run (S113).
- **THE PROMPT TIER IS THE LARGEST GROUNDING LEVER ON THIS MODEL** — rotation `named a pin >5 km` 12/27 → 5/27, p=0.0156, where the feed arm never beat p≈0.18 (S119).
- **…AND IT FIXES THE PLACE, NOT THE PROSE** — broken 4 → 3, monotony merely moves from sentiment to structure, and `EATEN`/`BOUGHT` produce a 42-word errand (S119).
- **THE v11 RAILS ARE LOAD-BEARING ON THIS MODEL** — 3 of 4 removals made it worse; only the short-note framing was Bonsai furniture (S120).
- **RECITATION AND THE UPPER-RUNG CLUE ARE FEED PROBLEMS, NOT MODEL ONES** — both arms recite at 60% at COUNTRY (S114).
- **THE MODEL THAT USES THE FEED MORE, LEAKS MORE** — Apple 24% vs Bonsai 8%, and leaking games name MORE fed items (S116).
- **A LEAK RATE IS A PROPERTY OF THE (PROMPT × MODEL) PAIR, never of the prompt** — Bonsai's rails leave Apple at the PRE-RAIL baseline (S111).
- **A GUARDRAIL THAT FAILS CLOSED COSTS THE WHOLE GAME** — 29 chars flipped a Hungarian prompt to `REFUSED — unsupported language or locale` (S118).
- **A HEADING STEERS VOCABULARY** — *"Landmarks you passed today:"* put *"I walked past X"* in the output (S118).
- **THE ORDER OF THE FEED PLANS THE DAY, FROM THE TOP** — last slot 0 of 36; Bonsai's habit was the last (S163/S169).
- **AN ASK FOR EVENTS OR REACTIONS BUYS REGISTER** — generic reactions 9 → 16, `stock` 6 → 13; three arms, three nulls (S165/S166).
- **A STRUCTURED CALL IS DETERMINISTIC ON CONTENT, NOT ON `jsonString`** — compare sorted-key JSON; fields generate in declaration order (S169).
- **A FED FIGURE IS RECITED PAST A "NOT RECITED" LINE** — removing the °C: 4 → 0 at n≈30 (S173).
- **ON THE macOS 27.2 HOST (`26B131`) `contextSize` READS 8,192** — the record's *4,096, fixed* was the iOS 26 asset (TN3193); a phone on 27 is unverified (S177).
- **TOOL CALLING WORKS AND FAILS CLOSED** — a throwing tool fails the whole call (`ToolCallError`); overflow is a `GenerativeError`, not `LanguageModelError`; the guardrail fires on a bare place name (Gunnedah) and on content a tool fetched (S177).

