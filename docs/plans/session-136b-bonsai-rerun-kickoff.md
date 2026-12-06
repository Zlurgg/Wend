# S136b kickoff — BONSAI ON ITS OWN OPENER RAIL (parallel to S136)

> **Runs in parallel with S136 on the same machine.** This kickoff is NOT `@`-loaded — CLAUDE.md loads
> exactly one, and S136 owns it. Start this session by reading this file. **At close, write only the
> session file (`session-136b-…`) and one arc-map row; do NOT swap CLAUDE.md's Current state or its
> `@`-import** — hand the result to the main line in the session file.

## 0 · The question, and why it is fair to ask

S135's fact-checked read: **Bonsai 10 of 15 broken (7 strict), Apple 4, strong 3** — Bonsai's errors are
almost all INVENTED (two fed items fused into one false claim). **But S133 ran Bonsai on Apple's
settings, not its own:** `ArmRails.DEFAULT` (`opener_rail: V11_NO_SHORT_NOTE`), which drops the
anti-florid paragraph Bonsai was tuned with at S111 (`V11`). S121 removed that paragraph on APPLE's
evidence; nobody has read Bonsai without it against Bonsai with it. Florid prose is where invention lives.

**One question:** does restoring Bonsai's own opener rail cut its broken count?

## 1 · Pre-registered (S135, before any of this runs)

- **Arm:** `ArmRails.DEFAULT.copy(openerRail = OpenerRail.V11)` — **one variable**. Not full `BASELINE`:
  that also turns the mask off (the strip is closed, S125), the angle to `CALLER`, retries off and the
  decoder greedy, and would answer five questions at once. Name it in `armRailsNamed` (e.g.
  `default-v11`).
- **Matched:** the same 15 anchors and the **frozen fetch** (`session-133/g1/ab-anchors.json`,
  `itinerary-context.json`, byte-identical). **Angle:** S133's Bonsai angles differed from Apple's in
  13/15 because `ROTATE` keys on run order — **match the run ORDER to S133's Bonsai run** so the control
  is the S133 Bonsai arm and only the opener rail moves. Diff the inputs before reading
  ([[feedback-verify-the-control-is-held]]).
- **Read:** the same instruments on the new 15 — the two blind judges (`judge-read` bar and four-axes),
  then a fact-check of every flagged version against its own record's fed text, the way S135 did
  (`session-133/g1/fact-check.md`). Paired by place against S133's Bonsai.
- **Decision row:** Bonsai replaces Apple as the web writer only if it is **> 2 clear of Apple's 4**
  (≤ 1 combined broken). Anything else is a **blog result** (what the rail does on a 1-bit model) and
  Apple stands. **Row the fix could buy its win with:** opener length and `named` — an anti-florid
  paragraph can win on facts by saying less; read the openers for mush, not just for errors.

## 2 · The build — Android cannot choose an arm today

`WendApplication.playedArm` is `armRailsNamed(null)` → `DEFAULT`, fixed (`PlayedArmTest` pins it). Add
a launch-time arm name (an intent extra, read once, falling back to `null`) so the default does not
move; keep the test's invariant for the unnamed launch.

## 3 · The run — S133 §4 is the procedure, and its traps

The emulator (`Wend_Bonsai`, CPU — 3h23 for 15 at S133; **not a cost figure**). From
[`session-133`](../dev-logs/sessions/session-133-the-three-arms.md) §4: launch `.game.WendActivity`
**by name** (`monkey -c LAUNCHER` starts the spike); the harness corner is a **long-press**; **never
make `game-sessions/` from the shell** (permissions, then setgid). Pull with `tools/pull_records.sh`
only ([[feedback-clear-device-records-after-pull]]). **The user drives the harness**
([[feedback-harness-driving]]). Read the reported backend.

**Optional, if time:** time one game with llama.cpp on the Mac (Metal) — the first host number for
Bonsai, which the web path needs whichever writer wins.
