# S110 kickoff — the first BRANCH session. Paste this to start.

> **S109 built the town image and its own batch corrected it**, then probed whether any of this could
> run on the model the phone already has. Read:
> [`session-109`](../../dev-logs/sessions/session-109-the-common-noun.md) ·
> the fork: [`session-roadmap`](../session-roadmap.md).

**This is a BRANCH session** (user, S109): the main line — the run store and backfill — is **reserved,
not next**. Its decisions and its measured sizes are already written down in
[`session-roadmap`](../session-roadmap.md#the-main-line--reserved-not-abandoned); do not re-derive them.

---

## 0. STEP ZERO, and it decides the whole session

**Plug in the OnePlus and run this.** It costs a minute and the session forks on it.

```sh
adb devices -l
adb shell pm list packages | grep -iE 'aicore'
adb shell dumpsys package com.google.android.aicore | head -20
```

| result | this session is |
|---|---|
| **AICore present** | §1 — build the platform-model arm |
| **absent** | §2 — and say so out loud; the platform path is then blocked on hardware, which is a purchase decision, not a coding one |

**The emulator is not a fallback.** It has no AICore (checked, S109), and **1,158 of 1,256 recorded
games are on it** — so this arm cannot be probed on the hardware 92% of this corpus was made with.

---

## 1. If AICore is present — the platform-model arm

Everything known is in [`platform-model/read`](../../test-results/session-109/platform-model/read.md).
**Do not re-derive it**; it already answers seed, system instructions, context, download, and limits.
Its §F is the pre-registered read and **it was written before any output existed** — keep it that way.

**The seam is not the work.** S75's `PlaceNarrator` exists so the generator can swap; this is a second
implementation. **The work is SUBTRACTION** ([[feedback-subtract-dont-port-for-new-model]]): thirty
sessions of rails exist because Bonsai does things a stronger model may not do at all. Porting them
hides the thing the arm is being run to measure. Remove one at a time
([[feedback-removal-establishes-cause]]) — the naming gate and `trimToLastSentence` first.

**The two rows that outrank the rest, because neither has a counter today:**

1. **Does it refuse?** Guardrail/safety refusals over a random anchor draw, opener and clue counted
   separately. New failure mode, no counter, and it lands on the one surface with no fallback.
2. **Does the seed reproduce?** Same prompt, same seed, twice. If not, every place-matched A/B in the
   roadmap is off the table and the bench cannot replay.

**And stamp the model version in `ModelInfo` from the first run.** An unpinnable model is an
unpinnable baseline; a generator that changed silently is the failure the whole read is about.

---

## 2. If AICore is absent — the other two candidates, user's pick

Both are in [`session-roadmap`](../session-roadmap.md#the-exploration-branch--starts-after-s109); both
obey the same rule — **measured against the Bonsai baseline on the same anchors**, with the write-up
saying which ceiling it lifts and what that costs. That is the breakpoint map, which is a named
deliverable, not a consolation.

- **A bigger local model** — the honest control for the ceiling.
  [`big-model-control-read`](../big-model-control-read.md) exists.
- **A different game shape** — the widest option and the user's own framing. Three parked shapes ask
  *less* of the model than free prose, which is the direction a ceiling argues for:
  [`yes-no-locate-quiz`](../yes-no-locate-quiz.md),
  [`twenty-questions-breakpoint-spike`](../twenty-questions-breakpoint-spike.md),
  [`live-qa-constrained-spike`](../live-qa-constrained-spike.md).

**Get a Bonsai device-GPU cost-per-run figure while the handset is plugged in, whichever branch runs.**
There is none in the corpus, and the run store's whole feasibility argument currently rests on an
**emulator-CPU** 273 s.

---

## 3. Carried, in the order the evidence supports — do NOT start here

1. **The case-B restriction is UNREAD.** Shipped S109, pre-registered at **coverage 45–55%,
   mismatches 0**. The corpus and the S109 batch disagree at n=3. It needs a ladder batch, and a
   branch session is not it.
2. **`Rome/Vatican` is unplayable** — 14 pin refusals, `GAVE_UP`, because the map constraint refuses
   every pin outside an established 0.49 km² country. The most player-visible defect S109 found and
   nothing to do with images.
3. **P18 can be a satellite image** (1/13). Not enumerable away; wants a counter.
4. **53 rungs, 0 arrow-only.** The unit channel's founding argument has had no opportunity across two
   batches. P94/P158 still unexercised.
5. **The clue surface** — S107's §2 list, still uncountered: the dropped negation (eight batches now),
   family-membership becoming co-location, a qualitative claim becoming a quantity, a rendered figure
   altered, the wrong unit noun, the clue narrating Pip.

---

## 4. What S109 settled, so it is not re-opened

| | |
|---|---|
| **the unnamed case is served at pool size 1 ONLY** | the plan's own argument, applied where it is true |
| **the image rides WITH the text** | shape (a); a picture without words is not a town clue |
| **the blur is asked of Commons** | `Modifier.blur` is a silent no-op below API 31 |
| **daily cadence, unique per user** | user — a shared daily run is the version where the model stops being load-bearing |
| **storage is a non-issue** | a playable run is 3.19 KB; the fork is images, not text |
| **locating the ceiling IS the result** | *"don't bother yet, here's what works instead"* was a named deliverable from the start |
