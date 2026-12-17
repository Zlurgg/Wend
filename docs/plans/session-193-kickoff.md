# S193 kickoff: plan goal 2, the results and the three routes (planning only)

> S192 set the project's goals with the user: [`project-goals`](project-goals.md). The order is goal 2 → goal 1 → the blog
> (goal 5) → goal 3 → stop. **The user's working style:** small, tight sessions, each with a targeted end point or clear
> steps to reach one. A planning session comes first, then the implementation sessions.

## The work: write the plan for goal 2, not the write-up

**Output:** `docs/plans/results-writeup.md`. The user signs it off at the end of the session. **No verdict prose and no
edits to `docs/deliverable/` this session.**

The plan must settle:

1. **The reader.** There are two: someone hiring (goal 7), who reads the top page for about 2 minutes, and an AI
   developer, who follows a claim down to its evidence. Decide what each of them sees, and in what order.
2. **The verdict page's skeleton.** The headings, and the one-line answer each heading has to give: the question, the
   answer, where each tier breaks, what works instead, and how it was measured.
3. **The routes table.** Its rows (the same ones for Apple, Bonsai, Android AICore, and the strong model as a
   reference), and **a source session for every cell**. Any cell without a source becomes a lookup task, never a
   number from memory.
4. **What is stale in Parts 1–3.** `docs/deliverable/` holds 277 + 471 + 270 lines, written in the early arc. Inventory
   each section as current, superseded or missing (the Apple tier, *rails must be earned*, the S136b writer decision,
   the agentic findings). Decide for each part whether to refresh it, fold it into the verdict page, or archive it.
5. **The implementation sessions.** Each one needs a done-condition that can be checked, for example *"the routes
   table, every cell cited, a review subagent finds no uncited figure"*. Expect about 2–4 sessions.

## Inputs (read only what the plan needs)

- `docs/investigation.md` (the original questions), `docs/deliverable/part-1..3`, and the README's *Where to read* table.
- Route knowledge: the [Apple verdict](../notes/apple-foundation-model-verdict.md), [`carried.md`](../notes/carried.md),
  [`on-device-ai-notes`](../notes/on-device-ai-notes.md), and session 110 (AICore).
- The writer decision: sessions 133, 135 and 136, plus `session-136b-bonsai-rerun-kickoff`. The agentic answers:
  [`agentic-day-findings`](../notes/agentic-day-findings.md).
- Use `arc-map.md` to find a session, then read that session's file.
- **Item 4 is a good fit for one Explore subagent**: give it the three parts and the list of what changed since, and
  get back one table. That keeps about 1,000 lines of reading out of the main context.

## Not this session

Writing the verdict or the table. Changing the README (that is goal 1e). Any bench run, default change or guesser-eval.
