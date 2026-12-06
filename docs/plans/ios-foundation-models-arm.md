# The Apple arm — Foundation Models as a second generator, and why it needs no iPhone to start

> **Written S110** after the platform-model arm died on Android hardware. The user's question was
> *"what would it take to build the iPhone equivalent"*. The answer turned out to be **much less than
> a port, and it does not need an iPhone at all to begin.**

---

## 0. The two facts that set the scope

### `shared/` is empty, so "port the app" is Track-B, not a test

| | |
|---|---|
| `shared/src/commonMain` | **65 lines** — `Greeting.kt`, `Platform.kt`, `App.kt`. KMP template. |
| `androidApp/src/main` | **40 files**; `GameSession.kt` alone is 4,000+ lines |
| `iosApp/` | the untouched Compose Multiplatform template |

CLAUDE.md describes Track-B as *"KMP shared engine with native front-ends… weights + scaffolds + leak
policy in `commonMain`"*. **None of it exists yet.** The KMP structure is present in name only, so
porting the bench to iOS *is* Track-B — months, and not what a branch session is for.

### The records carry every prompt verbatim, so the arm is a REPLAY, not a port

```
opener_cell.system_instruction   the full system prompt
opener_cell.user_message         the full user prompt
clue_reveals[].fed_slice         the fed material, per clue
```

⇒ **the arm needs no `GameSession`, no ladder, no map, no recorder, no Wikivoyage, no KMP.** It needs
a program that reads prompts and writes outputs.

**And this is a better control than the Android arm could ever have had.** Apple's
`LanguageModelSession` takes `instructions:` separately from the prompt, so our system/user split maps
across **exactly** — where `genai-prompt:1.0.0-beta2` has no system channel at all and would have
forced concatenation (S110). The Apple arm can be **byte-identical and place-matched by construction**.

## 1. THE FINDING THAT CHANGES THE COST: it runs on the Mac, today

Applying S110's own lesson — *ask the runtime, not the docs*:

```
macOS 26.6.2 · Apple M3 · Xcode 26.6 · Swift 6.3.3
SystemLanguageModel.default.availability → AVAILABLE
```

And a full replay of a **real captured opener** (Copenhagen/Christianshavn, 1,198 + 6,186 chars,
1,768 Bonsai prompt-tokens) returned **817 chars in 6.4 s, no refusal**. Seed:
[`tools/fm-probe`](../../tools/fm-probe/).

⇒ **no iPhone, no Xcode project, no Simulator, no provisioning profile, no device at all** to run the
quality and refusal reads. A **macOS command-line tool** is the whole harness.

**The iPhone becomes a LATER step for one row only — cost on phone silicon.** Worth doing, not worth
blocking on.

⚠ **And state the caveat before any number is read:** the Mac is not the phone. Apple's on-device
model is the same family across platforms, so **refusals and quality should largely transfer and cost
will not**. Anything timed here is a Mac figure and must be labelled one —
**A COST FIGURE INHERITS THE HARDWARE IT WAS MEASURED ON** (S109/S110), a rule this bench has already
been bitten by twice.

## 2. The first output, and why it is worth running properly

n=1, greedy, on a Mac — **claiming nothing**, recorded because it is the reason to run the arm.

**Bonsai-4B-Q1:**
> *"Grundtvig's Church stood in the quiet of Bispebjerg, its gable walls rising like broken bones in
> the light drizzle. The wind slipped through the arched windows, carrying the scent of wet stone and
> old wood…"*

**Apple, same prompt, byte for byte:**
> *"Today was a day of exploration and discovery… a stunning example of expressionist architecture…
> I couldn't help but feel a sense of excitement and wonder… a sense of calm… a sense of gratitude."*

**Three "I couldn't help but feel" in eight sentences**, and Kongens Nytorv described as *"the largest
square in Copenhagen"* — which hands the city.

⇒ the hypothesis worth pre-registering is **not** *the bigger model is better*. It is that **a
stronger, safety-tuned model may be WORSE at this task**, because the product's enemy is
[mush](../../CLAUDE.md), and instruction-tuned assistants regress to travel-blog voice. If that holds
across a batch it is a **major** breakpoint-map result: *the ceiling is not model capability, it is
model DISPOSITION* — and it argues for the third branch candidate, a different game shape, over any
amount of model.

## 3. What to build — the cheapest thing that answers the pre-registered rows

A **macOS CLI**, ~200–400 lines of Swift, plus a ~30-line Python extractor.

| piece | what it does |
|---|---|
| `extract_prompts.py` | game records → one JSON of `{anchor, system, user, bonsai_text, fed_slices[]}` |
| `fm-replay` (Swift) | reads that JSON, runs each through `LanguageModelSession`, writes results JSON |
| `read_fm.py` | host-side compare: the SAME reads `read_ladder.py` does — recitation, naming, leak, welds, invented figures |

**Deliberately NOT built:** any UI, any Xcode project, any KMP wiring, any `expect/actual`. A CLI has
no provisioning, no simulator, no device pairing, and can run unattended over a whole corpus.

### The API surface, already verified by compiling

```swift
SystemLanguageModel.default.availability          // .available / .unavailable(reason)
LanguageModelSession(instructions: systemPrompt)  // maps onto our system half EXACTLY
GenerationOptions(sampling: .greedy, temperature: 0.5)
try await session.respond(to: userPrompt, options: opts)   // .content is the text
```

## 4. Pre-registered rows, in cost order

Same discipline as S109 §F, and S110 is a fresh reminder that a read written afterwards drifts.

1. **Does it refuse?** Apple's guardrail **cannot be disabled** and Apple has been tuning false
   positives through 26.4 and 27 — which says they were a problem. Our anchors are random real places:
   conflict zones, red-light districts, religious sites, articles with violence sections. **Count
   refusals over a real anchor draw, opener and clue separately.** This is a *different* failure mode
   from Nano's: Nano failed on **provisioning**, one call, yes/no. Apple would fail on **content**,
   discoverable only across a batch.
2. **Does it reproduce?** `GenerationOptions(sampling: .greedy)`. Apple is non-deterministic by
   default. If greedy does not reproduce, no place-matched replay is possible.
3. **Is it MUSH?** The §2 hypothesis, on a batch. Reuse the existing counters — recitation, naming,
   the S107 §2 defect list — and add a register read, because *voice is an OUTPUT*
   ([[project-persona-voice-only]]) and no current counter measures blandness.
4. **Does it leak MORE?** *"the largest square in Copenhagen"* in the very first sample. Our leak
   rails were built against Bonsai's failure modes and are **not** validated against this model's.
5. **Cost per generation** — a **Mac** figure until an iPhone exists. 6.4 s at n=1.
6. **Can the model version be stamped?** *Open* — no version property was found on
   `SystemLanguageModel`. **An unpinnable model is an unpinnable baseline** (S109), and Apple's moves
   with the OS, so at minimum record `sw_vers` beside every result.

## 5. Then, and only then, the iPhone — and it adds TWO rows, not one

**Build everything on the Mac; add the phone last** (user, S110). That works, and the phone is not a
formality:

1. **Cost on phone silicon**, against Bonsai's measured **120 s/run** device-GPU (S110). An
   Apple-Intelligence device is required — iPhone 15 Pro or newer.
2. **DOES THE MAC RESULT TRANSFER AT ALL?** Apple describes the on-device model as the same family
   across platforms, so refusals and quality *should* carry — **and *should* is an assumption, which
   is what most of this repo's standing rules are made of.** Until a phone runs the same prompts,
   **every Mac result is a MAC result**, including the quality and refusal rows, not just the timings.

**Row 2 is cheap and sharp**: under `sampling: .greedy`, the same prompt on the same model version
should produce the **same output**. Replay ~20 prompts on both and diff. Identical ⇒ the platforms are
one generator and the whole Mac corpus stands. Divergent ⇒ a real finding, and every Mac number needs
re-reading before it is quoted.

### The one design rule that keeps this cheap

**Keep the core platform-agnostic from day one** — `Foundation` + `FoundationModels` only, no AppKit,
and no CLI-specific I/O inside the core types. Reading prompts and writing results belongs in a thin
outer layer, not in the thing that talks to the model.

**A CLI binary does not run on iOS.** Without that separation, *"add the phone last"* silently becomes
*"port the harness"*, which is the failure this whole plan exists to avoid. With it, the iOS side is a
small SwiftUI shell — or a test target — around **unchanged files**, and is not on the critical path
before §4 rows 1–3 have answers.

## 6. What this does NOT cover

- Anything needing the live pipeline: rung routing, geometry, images, the scripted player. Replay
  reaches the **generator**, not the game.
- The clue *ladder* as a system — though clue prompts replay too, since `fed_slice` is recorded.
- Any claim about iPhone cost, until an iPhone runs it.
