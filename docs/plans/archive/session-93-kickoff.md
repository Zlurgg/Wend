# S93 kickoff — paste this to start

> The handoff written at S92-close. The full plan is
> [`session-93-the-clue-surface`](../session-93-the-clue-surface.md) — it carries the audit checklist, the
> decision, and the **session map** for the whole Test-2 arc. `CLAUDE.md` carries the S92 state.

---

**S93 — the clue surface: verify, audit, decide.** Read
[`session-93-the-clue-surface`](../session-93-the-clue-surface.md) first. **This is a deliberately SHORT
session** — one batch, some code reading, one decision, **no building**.

**Where things stand.** S92 tried the last two opener levers and **both failed**: the simile engine did
not move on a shape constraint (per 100 words 1.09 → 0.97, then 1.26 → **1.34**), and the enumerated
ban is inert. It also measured why the next arm would be unreadable — the **identical prompt gave 17
then 28 similes** on consecutive draws. **The opener is done.** Not perfect, done. The headroom is in
the clues now, which is the second half of the axis that has never changed: *does each opener read well
and give real clues to the location.*

**Do these three, in order.**

1. **Verify the viability gate** — S92 built it, unit-tested it, and **never saw it fire on device**.
   Run one *"Run batch — rotating angles (×10, random)"*, then confirm `Viability gate FIRED` and
   `PASSED`/`FAILED` in logcat plus a record whose `attempts` has two entries. Expect ~1–2 firings in
   ten; **zero is a null result, not a pass.** Record the **rescue rate** — how often the retry
   actually cleared three stops — because nothing predicts it yet and it decides whether the gate earns
   its ~15% latency.
2. **Audit the clue surface.** Preliminary finding, worth 20 minutes to confirm: **nothing generates
   clues.** `narrator.clue(` has no caller, `queuedClues` is drained but never filled, `clue_reveals`
   is `[]` in all 100 records. **This is by design** — decision #9 of
   [`test-2-ladder-build`](../test-2-ladder-build.md) deleted the clue lens machinery because the rung
   axis replaces it, and S80 executed that. Write down what survives and is reusable, what is
   E2B-shaped and must not be ported (assume `buildClueCellUserMessage` is, until checked —
   [[feedback-port-every-surface]]), and what is missing outright.
3. **Decide the ladder scope**, and write it down — everything after depends on it. The user's idea is
   clues drawn from the menu items **the opener didn't name** (the settled S57 dedup, no new fetch) —
   but that is the **town rung only**, and the upper rungs need data we don't fetch yet. **The
   recommendation is: build the ladder SKELETON first and serve only the town rung**, letting the upper
   rungs degrade to arrow-only (which the design already supports). Structure gets played early, and
   structure problems invalidate content work done underneath them.

**Then stop.** The image **fetch** half, the chain walk, and everything else move to S94 per the
session map at the end of the plan — eight sessions from here to the Track-B write-up, each ending in
something runnable.

**Two rules that now apply to the clue work.** **A stylistic count at n=10 is unreadable** — size an
arm to its base rate before running it, or don't run it. And **judge on the 50:50** — content (clues)
and style (does it tell a story) weigh equally, so a rising count bought with an inventory is a loss.

**One amendment to [`image-channel`](../image-channel.md)** to fold in when it lands: **key images on what
the opener NAMED, not on pin category.** The category doesn't guarantee the pin appears in the story,
and an image of a stop Pip never mentioned is a false lead a player can chase. `countNamedMenuItems`
already does the matching — `count` → `filter` gives the named set.

**Not optimising for CPU** — that steer stands.
