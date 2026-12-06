# S148 — the story arms: three cycles, and the quota was the stack (2026-11-13)

> Kickoff: [`session-148-kickoff`](../../plans/archive/session-148-kickoff.md). Plan and every number:
> [`session-148-story-arms`](../../plans/session-148-story-arms.md) §8. Commit `d46e79e`.
> **Five opener arms built OFF and run over three fresh n=12 passes. Candidate: `seeded-default-joined`. Not
> concluded** — n=11 behind it; the n≈30 confirm is S149.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"next session"* | Built arms A (no slots) and B (carried) from the plan, ran pass 1. |
| 2 | *"what do you think - which one tells the story of Pips day out best"* · *"I like 4. Buffalo A"* · *"we don't need to do away with formatting"* | Buffalo A was arm A, the inventory arm: the right ARC, the wrong content. **Paragraphs are fine**; the defect is the heading and the name-led paragraph. |
| 3 | *"are we still giving the model things like local weather, transport and other info?"* | Weather yes (live, *"felt at one stop, not recited"*); country line; ~20 sights + 2 eat/drink with descriptions. **No transport or between-stop geography** — so *"walked east"* is invented, and B's *"how you got there"* is ungated. |
| 4 | *"as long as you are clear on the goal I'm happy to let you make the decisions and refine them"* | **Delegated.** Cycles 2 and 3 decided by me, recorded in the plan before each run. Memory: [[feedback-opener-picture-not-answers]]. |
| 5 | *"the idea is for it to form something that gives the users clear picture of a location without giving it away … engaged by it but not fed answers"* | **The goal, sharpened.** It makes the stop count a LEAK control: `named` is now guarded in BOTH directions. |
| 6 | *"commit then new session for the confirm"* | `d46e79e`; S149 kickoff is the confirm. |

## What was built

Five `OpenerRail` entries, each `seeded-default` with ONE rail moved. **The rail carries both prompt halves**
(`OpenerRail.story` → `BonsaiPrompts.TaskStory`), so a system close and its task line cannot disagree (S123), and the
arm label is the rail name. `OpenerAngle.task(story)` **refuses** a story on a base with no slot rather than feeding
the slots silently. `StoryArmsTest` (12): round trips back to the default on both halves, the shipping task pinned to
a **pre-change S132 record** (the review caught that the first pin compared the code to itself), the composite pair
differing only in the bound, every arm derived from the control. An adversarial review found no blocking defect; its
second gap — no test that the story reaches the user message — was covered by reading `compare_arms`' wiring rows on
every pass (system/task 0/n identical where expected, feed n/n).

## The three cycles (all `seeded`, macOS 27.2 host model via the iOS 27.1 sim)

| cycle | arm | headings + inline | name-led ¶ | `named` med | "home" close | verdict |
|---|---|---|---|---|---|---|
| 1 | control | 3 + 0 (one anchor) | 13/37 | 2 | 0 | |
| 1 | A · no slots | 0 | 2/16 | **10** | 12/12 | inventory — a list read aloud |
| 1 | B · carried | 0 + 2 | 5/36 | 3 | 0 | joins, still stacks |
| 2 | control | 3 + 6 | 20/34 | 2 | 0 | |
| 2 | **arc-three** | **0** | **0/23** | 2.5 | **11/12** | structure fixed |
| 2 | arc-few | 0 | 5/36 | **8** | 12/12 | inventory |
| 3 | control (10) | 6 + 5 | 13/28 | 2 | 0 | |
| 3 | arc-three | **0** | 2/24 | 2 | 12/12 | replicates |
| 3 | **joined** (11) | **0** | 1/13 | 2 | **1/11** | candidate |

- **The per-stop QUOTA was the stack, not the count.** *"two or three sentences each"* fills one paragraph per slot;
  *"three stops"* is what bounds the list. Without it the arm inventories (A, arc-few).
- **A scripted endpoint is a constant ending.** *"from setting out to coming home"* → 12/12 close on home; removing
  it (joined) → 1/11, but **the close migrates** to *"The day ended with…"* (7/11).
- **Guardrail:** pass 3 lost 2 control anchors and 1 joined — fail-closed, not the arms.
- **Read:** joined's Copenhagen is the session's best line for the goal — *"the fountain where the oxen stood still, the
  goddess watching"*: Gefion, derived, never named.

## What this session got wrong

- **The pre-registration guarded `named` only against FALLING.** A's failure was the opposite — an inventory. Fixed
  in §8 (both directions); now in the memory.
- **The first blind read used the raw `text`, not `masked_opener_text`** — rebuilt in the same order. 15/36 openers
  carry a mask block. And it was never fully blind: I quoted A before the read, and A's shape is recognisable.
- **The heading counter is blind to a masked heading** (`███ Raceway —`): 2 found of 3. It lives in the scratchpad
  (`story_rows.py`), not `tools/` — the confirm should promote it before relying on it.

## Not done

- **The n≈30 confirm** (S149). **`wend-gen` hardcodes `armRailsNamed(null)`** — needs an arm flag before the batch.
- **The badge** (`switches`) leaves the rail out — a playtest of a story arm would show `default`.
- Clue cycle (plan §7) waits on the opener.

## Tests

`tools/test_totals.py`: **866 (29 `androidApp` + 837 Android-host), Native 825, JVM 822, `generator` 14, js 116.**
`shared`, `androidApp` and `generator` ran this session (2026-11-13); `game-rules` is S146's (2026-11-12), unchanged.
