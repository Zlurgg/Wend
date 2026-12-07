# The roadmap: one main line, one exploration branch, and the break between the bench and the app

> ## ⇢ S134 STATUS — THIS DOC IS HISTORY; THE LIVE PLAN IS [`web-game-and-site`](web-game-and-site.md)
>
> The bench stopped at S130 and the project is now **the web game, the blog, and the method behind
> them**. Nothing below is a next step: the run store and backfill, the agentic A/B, the game-engine
> baseline and the Track-B build are all **parked**, and re-open only if the demo's read
> ([`web-game-and-site` §7.1](web-game-and-site.md)) says an app is worth building. Read this doc for
> the REASONING behind those items (the measured run sizes, the daily-cadence decisions), not for order.

> ## ⇢ S163 — A SECOND BRANCH, SAID OUT LOUD: `planned-day`
>
> The user, after S163's planned-day batch: *"idea is worth it … lets branch and do this properly so nothing is lost while working and
> we can use small focused sessions with handovers as usual"*. **`planned-day`** carries the trial of a fuller opener — Pip's planned
> day out, what it did where, how it went, its reactions — with the far famous landmarks moved to the clues. It is a **trial kept off
> the main docs** until its results earn them (user, S163); `main` keeps `APPLE_DEFAULT` as it is. Plan:
> [`planned-day-trial`](planned-day-trial.md). Sessions stay linearly numbered; the arc-map row says which line.
>
> **⇢ CLOSED at S174** (merge `0eb8a0b`, arms OFF). No-figure goes to a steer on `APPLE_DEFAULT` (S175); reach stays OFF. Next: the
> agentic probe on its own branch cut from `main` ([`agentic-day-probe`](agentic-day-probe.md)), then the clue pass ([`web-game-and-site`](web-game-and-site.md) §0.1).

**Written S109 at the user's request**, because the session sequence just forked and the fork needs a
home that is not a paragraph in CLAUDE.md's *Current state*. Two things live here: **what the main
line does next**, so it is not lost while we are elsewhere, and **what the branch is for**.

Sessions stay **linearly numbered** — S110, S111, … — because a session is a unit of context, not a
unit of git. CLAUDE.md's rule is **work on `main`**, whose stated exception is *a genuinely throwaway
experiment, said out loud* — **S110 used it**, on `on-device-model-test`, for a platform-model spike on
hardware we may not keep. So: no branch by default, and a branch is a thing to say out loud. Each row in
[`arc-map.md`](../dev-logs/arc-map.md) says which line it belonged to.

> ## ⇢ THE BRANCH REJOINED AT S128 — THIS DOC IS NOW ABOUT THE MAIN LINE
>
> `on-device-model-test` was merged into `main` at the S128 close (`2294cc3`, `--no-ff`; `main` never
> diverged, so it was a fast-forward in content). **The spike stopped being throwaway** — it became
> the iOS front-end on Apple's `SystemLanguageModel`, and its UI/UX work landed on both games, which
> is why it belonged on `main` rather than being discarded.
>
> **What it answered:** two of the three routes. Apple works and is measured
> ([`the verdict`](../notes/apple-foundation-model-verdict.md)); Bonsai works on Android. **Android
> on-device (ML Kit/AICore) is still blocked on hardware** (S110) — an external block, not unfinished
> work, and it is now a main-line backlog item with its route in
> [`android-on-device-fork`](android-on-device-fork.md).
>
> **So *The main line — RESERVED, not abandoned* below is no longer reserved.** The run store and
> backfill is the next main-line step, and [`carried.md`](../notes/carried.md) is live again.


> ## ⇢ S130 RE-ROUTED THE MAIN LINE — THE BENCH STOPS, THE GAME GOES UP FIRST
>
> **Decided (user, S130):** the destination is **hosted, pre-generated games** (O4), which **reverses
> S109's *unique per user, device-driven*** — so the run store and backfill below is **superseded as
> the next step**, kept for its reasoning. The next build is a **£0 web fun test — 10 "daily" games on
> GitHub Pages in a small separate public repo**; Apple is parked (no spending); an app, if any, is
> Android. The bench stops. Record: [`session-130`](../dev-logs/sessions/session-130-the-options.md);
> plan: [`session-131-kickoff`](archive/session-131-kickoff.md).

## The main line — reserved at S109, LIVE AGAIN since S128

### Next: the run store and backfill

**The obvious next point of the current track (user, S109).** Pre-generate whole games, ship a set,
and backfill more on the device as the player works through them. It is the thing that makes the app
actually playable, because today a run costs a generation the player has to sit through.

Decided at S109, before any of it is built:

- **Daily cadence, ~3 in reserve**, not ten topped up. One game a day is ~5 minutes of decode, which a
  phone does overnight on charge without noticing; ten topped up is a binge-able product, and a
  backfill that has to keep up with a binge structurally cannot.
- **Unique per user, device-driven — not a shared corpus** (user). A shared daily run is the Wordle
  property (comparable, shareable) and it is also the version where **the on-device model stops being
  load-bearing on the shipping path**. Personal runs keep it load-bearing, which is what the app is
  for. The cost is the shareable-score mechanic, and it is accepted.
- **Draw them, never pick them.** A shipped set that is a best-of makes backfill read as the app
  degrading at run 4, and it is the curation [[feedback-dont-curate-anchors]] and
  [[feedback-watch-creeping-curation]] exist to prevent.
- **Version the run set and generate host-side**, so a prompt fix later is a regeneration rather than
  a re-ship decision. A run store is a **cache of a surface still being tuned**, and the only thing
  that makes that safe is being able to throw it away cheaply.

Measured at S109 so the design is not argued from feel:

| | |
|---|---|
| a full session record | mean **48.3 KB** |
| the **playable** run — anchor, coord, ladder, opener, served clues, image URLs | mean **3.19 KB** |
| 500 runs of text | **1.6 MB** — storage is a non-issue, do not design around it |
| a sharp Commons image | ~157 KB · the `?width=40` blur is **837 B** |
| ⇒ the image fork | ship the blurs (~1 MB / 500 runs, offline first impression), fetch sharp on tap |
| generation | **120 s median per run on device GPU** (S110) — the 273 s below was emulator-CPU |

**ANSWERED AT S110, and it moved the arithmetic.** The 273 s was emulator-CPU and, worse, a median
over 75 games spanning many architectures. Measured on the handset with the same ×10 ladder batch:
**120 s median on device GPU**, against **350 s** for S109's own emulator batch — **2.92×**, and the
comparator is the previous session's batch, not the corpus (S106). ⇒ **a daily run is ~2 minutes of
decode, not ~5**; the design does not change and its headroom roughly doubles.
[`device-gpu-cost`](../test-results/session-110/device-gpu-cost.md).

⚠ **Two caveats the figure carries.** It is licensed for a **~20-minute** run: the handset reached
`Thermal Status: 3` SEVERE, and although drift over the batch was only 1.07×, a **sustained overnight
backfill is a different measurement** — and overnight is what the run store depends on. And if the
generator ever becomes a **platform model**, the whole argument restarts: ML Kit's error codes include
**`BACKGROUND_USE_BLOCKED`** and **`PER_APP_BATTERY_USE_QUOTA_EXCEEDED`** (S110).

### Still owed on the main line, in the order the road already had them

The agreed road (user, S78-close) is unchanged and this branch does not delete any of it:
**Test 2 Phase 4** (the playtest, where S109's town image is mid-read) → the **agentic A/B**
(sourcing vs selection) → the **game-engine baseline** → playtest → the Track-B plan → build.

⚠ **The run store sits BEFORE the agentic A/B, and that is a real ordering cost**: a shipped set
freezes whatever clue quality exists the day it is generated, including the carried defects with no
counters. Host-side generation + versioned runs is the mitigation, and it is the reason those two
bullets are in the list above rather than in an implementation note.


## The exploration branch — S109 → S128, CLOSED (merged into `main`)

**Purpose (user, S109):** *"pause the current work we are doing and do some sessions trying new /
different things, we can then use those findings"*. Not a detour from the deliverable — the
deliverable is *answers*, and this branch is where the answers about **other shapes** come from.

### The tension it exists to resolve, stated plainly

*"we've been running into the self imposed glass ceiling of the quant model we've been testing (size,
speed, quality) — for an actual viable app we'd need a different approach — but this conflicts with
the goal of seeing if we can create a game using a small model we can push onto a device"* (user).

**It conflicts less than it looks.** The investigation's stated output is *"a reusable methodology, a
breakpoint map, or a 'don't bother yet, here's what works instead'"* — three options, and the third
was named at the start. **Hitting the ceiling and being able to say exactly where it is IS the
result**, not a failure to reach one. What would make it a failure is hitting it and not being able to
say where, or quietly moving the goalposts to a bigger model and reporting the win.

So the branch's discipline is: **every alternative is measured against the Bonsai baseline on the same
anchors**, and the write-up says which ceiling each one lifts and what it costs. That is the
breakpoint map.

### Candidates, in cost order — the user is open on form, these are proposals

1. **The platform model** — Gemini Nano via ML Kit's GenAI Prompt API, Apple Foundation Models on
   iOS. Probed at S109: [`read`](../test-results/session-109/platform-model/read.md). **Viable and
   not small.** Seed, system instructions and context all present; our largest prompt uses half the
   available input. What is hard is an **unpinnable model** (every carried baseline assumes a fixed
   generator) and **non-disableable guardrails** on a surface that is entirely voice. **No longer
   blocked, and never on an emulator** (S125): AICore provisioning is server-side per device, and our
   own handset passes every hardware and package check and still throws `606-FEATURE_NOT_FOUND`, so an
   emulator — which cannot attest as a supported device — is strictly worse placed. **Android Device
   Streaming reaches a real Pixel 9 over ADB for ~£0** (30 free minutes/project/month).
   ⇒ [`android-on-device-fork`](android-on-device-fork.md), a session after S126.
2. **A bigger local model.** The honest control for the ceiling: same anchors, same scaffolds minus
   the rails, a model with room. [`big-model-control-read`](big-model-control-read.md) already exists.
3. **A different game shape.** *"Other ways of doing the app itself"* is deliberately the widest of
   these. The repo has three parked shapes to start from —
   [`yes-no-locate-quiz`](yes-no-locate-quiz.md),
   [`twenty-questions-breakpoint-spike`](twenty-questions-breakpoint-spike.md),
   [`live-qa-constrained-spike`](live-qa-constrained-spike.md) — each of which asks *less* of the
   model than free prose does, which is the direction a ceiling argues for.

### The rule for every branch session

**Subtract, don't port** ([[feedback-subtract-dont-port-for-new-model]]). Thirty sessions of
compensation rails exist because Bonsai does things a stronger model may not do at all. Carrying them
into a new arm hides the very thing the arm is being run to measure.

### How it ends

A branch session closes like any other, and its findings land in
[`lessons.md`](../notes/lessons.md) and the arc-map. The branch as a whole ends when there is enough
to answer **"what form does the app take"** — at which point the main line resumes with that answer in
hand, and the run store is generated against whatever generator won.


## The break between the bench and the app

**Unchanged and re-affirmed (user, S109): *"ideally I want a clean break between our track A and B —
the app and the research — as planned."***

- **Track A is this repo.** The bench, the probes, the readers, the records. It is not a product and
  is not being cleaned up into one ([[project-feasibility-investigation]]).
- **Track B is a separate clean build** — KMP shared engine, native front-ends, seeded by planning
  docs derived from this work ([`track-b-clean-build`](track-b-clean-build.md),
  [[feedback-session-separation]]).
- **What form the app takes is OPEN** (user, S109), and the exploration branch is what closes it.
  Nothing in Track-B's shape — the S75 `PlaceNarrator` seam, `expect/actual`, weights and leak policy
  in `commonMain` — depends on which generator wins, which is why the branch can run without stalling
  the Track-B plan.

**A secondary goal, stated by the user at S109 and worth writing down because it changes what "done"
means:** part of the point of this work is **experience with using AI** — the practice of it, not only
the product of it. A branch that produces a clear negative is not a wasted session by that measure.

## The shape the road assumed (user, S78-close)

*Moved here from `docs/notes/tuning-rules.md` (housekeeping, 2026-12-07): roadmap context, not a tuning rule.*

**Step 1 — the bench ladder build + playtest — is DONE (S93–S115). The live order and every remaining
step are above, in this file**, and the Android fork's route decision
is in [`android-on-device-fork`](android-on-device-fork.md).

**Two things about the shape, because they constrain what gets built rather than when:** Track-B is a
KMP shared engine with NATIVE front-ends and **S111 built that shape on the bench**, so it inherits a
proven one ([`track-b-clean-build`](track-b-clean-build.md)); and **"multi-source data
layer" means STRUCTURE, not breadth** (S78) — almost everything Pip writes comes from *one article's
flowing prose*, the direct cause of every weld, and **typed fields cannot weld**. Retrieved, never
hand-authored ([[feedback-ai-driven-choices]]; [`agentic-retrieval-pcc`](agentic-retrieval-pcc.md)).
