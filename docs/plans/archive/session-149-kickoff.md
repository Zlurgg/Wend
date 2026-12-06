# S149 kickoff — the confirm: `joined` against shipping at n≈30

> S148 ran three steer cycles (n=12 each) and left a candidate, not a winner: **`seeded-default-joined`**, n=11.
> Everything — the arms, every row, the decisions — is in [`session-148-story-arms`](session-148-story-arms.md) §8;
> the record is [`session-148`](../dev-logs/sessions/session-148-the-story-arms.md). **The user delegated the tuning
> calls** against one goal: **a clear picture of the place without giving it away** ([[feedback-opener-picture-not-answers]]).

## 1 · Read first

[`tuning-rules`](../notes/tuning-rules.md) whole (the standing rule), [`the verdict`](../notes/apple-foundation-model-verdict.md),
and §8 of the plan. Do not re-open the story definition (§1) or the cycle-1/2 conclusions.

## 2 · Before the run

- **Promote the counter.** `story_rows.py` (heading lines, inline `Name —`, name-led paragraphs) lived in S148's
  scratchpad and is gone. Rewrite it into `tools/`, then **validate both directions on S148's passes** (kept locally in
  `docs/test-results/session-148/`, gitignored): pass 2 control must read 3 + 6 headings and 20/34 name-led, pass 3
  joined 0 + 0 and 1/13. Known blind spot: a masked heading (`███ Raceway —`).
- Rebuild the iOS app; confirm `seeded-default-joined` is in `Wend.debug.dylib` (UTF-16LE).

## 3 · The run

`WEND_SIM=7B4CC044-44CA-4C64-86B8-DC8E12127519 tools/run_ios_arm.sh pass 30 docs/test-results/session-149/confirm seeded-default seeded-default-joined`
— fresh draw, ~1½ h. **A confirm runs a FIXED arm: do not tune the close inside it.** Wiring first (system/task 0/n,
feed n/n), guardrail losses counted per arm and the denominators stated.

## 4 · Pre-registered (from §8)

| row | joined must |
|---|---|
| heading + inline lines | stay ≈ 0, against a control that had 9–11 per draw |
| name-led paragraphs | stay well under control (S148: 1/13 vs 13/28) |
| `named` median | stay in **2–5** — below is mush, above is inventory |
| leaks · runaways · `ends_clean` | not worse than control |
| "home" in the close | stay low (S148 1/11) |
| *"The day ended with…"* close | **named row, reported, not a gate** (S148 7/11) |
| paragraphs per opener | reported (S148 1.2 vs 2.8) — block length is a readability cost |

**And the read decides** (counters cannot see story, S117): for each, *do I learn what the place is LIKE, and is any
line a free answer?* Clustering checked on every numerator (S127).

## 5 · Then

- **Joined holds** → it is the S150 batch's arm. `wend-gen` hardcodes `armRailsNamed(null)` (`generator/.../Main.kt:121`):
  add an arm flag (or move the default — **the user's call**, since that changes what the app plays), then
  `wend-gen --writer apple --n 15`, G3 review, export 10.
- **The close frame** gets its own steer cycle only if the read says it costs the game; it is the weakest defect left.
- **Joined fails** → back to arc-three (n=24, replicated) with the home close as its known cost.
- Carried: the badge omits the rail (`switches`); the clue cycle (plan §7); camera parity and the S145 note row
  ([`archive/session-148-kickoff`](archive/session-148-kickoff.md) §3).
