---
name: close-session
description: Close a Wend session: write the record, add the index row, swap CLAUDE.md's current state and kickoff import.
disable-model-invocation: true
---

Write three things and only three:

1. **The session file** — `docs/dev-logs/sessions/session-NNN-<slug>.md`. **The record.**
2. **One row in `docs/dev-logs/arc-map.md`** — one sentence on what the session settled.
3. **The long-form devlog entry** in `docs/dev-logs/wend-devlog.md` — capture for the eventual writeup, not
   an index.

Then swap CLAUDE.md's *Current state* block for the new session's, **and the `@`-import, which is the next
session's kickoff and goes stale in one session** (S103). Run `tools/test_totals.py` and quote its output,
never a sum done by hand; read the dates beside each suite, and say so if one did not run this session.

**When you added a standing rule to CLAUDE.md, its derivation goes to `docs/notes/lessons.md`; when you added
a tool, its caveats go to `docs/notes/tools.md`.** The trigger is the half that has to be loaded, because it
is what makes you stop and go and read. **A rule that fires only when an arm is TUNED** (a prompt, rail, gate,
fetch or port mechanic) goes to `docs/notes/tuning-rules.md`, not CLAUDE.md (S134). Write a rule's trigger in **bold
sentence case**; caps only for labels (TOWN, WARM, OFF), never for emphasis (housekeeping, 2026-12-07).

Before finishing, apply the budget in `docs/notes/session-close.md`: count CLAUDE.md plus its `@`-import, and
ask **is any section a copy?**
