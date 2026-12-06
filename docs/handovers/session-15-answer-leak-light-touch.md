# Session 15 — Answer-leak: FOLDED INTO the data-layer session

> **Retired 2026-06-19.** The answer-leak work was thread C in the [post-14b roadmap](post-14b-roadmap.md). It turned out to be one half of a single **place-name policy** — the writer must not *state* its location; the distiller must *keep* named features (they're the clues, not leaks). Those two halves must be decided together, so thread C is now folded into **thread D**, the data-layer rewrite.

**Where it lives now:** [`session-16-data-layer-rewrite`](session-16-data-layer-rewrite.md) → "Place-name policy (folds in former thread C)" section. That section carries the leak definition, the light-touch `GUESS_OPENER` stance, and the small confirmation diagnostic (is bare-naming actually happening — probably not).

**The definition, for quick reference:** the only leak is Pip *stating where he is* ("today I'm in Snowdonia"). A place-name inside a real feature / street / dish name ("York Road", "Snowdon Mountain Railway", "San Marco") is a **clue, and is wanted**. Light touch, no lists, trust the model — bare-naming slips are the ceiling. Memory: [`feedback-answer-leak-definition`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/feedback-answer-leak-definition.md).
