# S137 kickoff — THE FEASIBILITY CHECKS: CAN WEND GO WEB AS KMP?

> **The plan is [`web-generator-kmp`](../web-generator-kmp.md).** This session runs **its §1 only** —
> F1–F7 — and writes each row's result into that file. S136's record:
> [`session-136`](../../dev-logs/sessions/session-136-the-harness-decision.md).
> **The order the user set (S136):** S137 checks → S138 plans the web part of the KMP → S139+ implements.
> **Do not build the generator or the page here.**

## 0 · Settled — do not re-derive

- **Apple's model runs natively on this Mac** (macOS 27.2): `avail` AVAILABLE; one S133 replay 5.4 s,
  531 chars, clean. Same weights as the iOS 27.1 sim *probably* (two sentences matched unseeded).
- **The shape (user):** recurring batch, simple harness, app and web game separate, **one repo, KMP
  extended** — `jvm()` for the generator, a web target for the page's rules. No macOS-native target,
  no separate repo, no sim harness for content.
- **S136b has CLOSED — the writer is APPLE** ([`session-136b`](../../dev-logs/sessions/session-136b-bonsai-on-its-own-rail.md)).
  Bonsai on its own rail: **9 broken (7 strict) of 15**, needing ≤ 1; one judge sitting gave Apple 3,
  S133 Bonsai 7. So **F5 (Apple's writer) is the critical path; F6 (Bonsai) is a blog/fallback row**, not
  a writer decision.
- **Bonsai already runs on this Mac's Metal** (S136b §6): Homebrew `llama-cli` b10150 (mainline) loaded
  `Bonsai-4B-Q1_0.gguf`, one opener in **10.6 s**, generation 66 tok/s, GPU. F6 still owes the
  `llama-server` row and the backend line — but *"will Q1_0 load on mainline Metal"* is answered: yes.
- **Writer-independent defects S136b handed over** (not this session — for S138's plan): the mask missed
  *Dorrigo Rainforest Centre* and the accented *Santo Niño de Cebú* for BOTH writers, and the off-anchor
  stops (Verrières, Parsonage Moor) broke both. **Android's angle counter does not start at 0 on a fresh
  launch** — irrelevant to a JVM generator, relevant to any paired emulator run.

## 1 · Before the first command

- **S136b is closed and `main` is clean** (`cb4db4d`) — no worktree is needed for its sake; plan §1's
  worktree rule was written for while it ran. Use one only if the F1 build change is itself throwaway.
  Tests at start: **824** (29 `androidApp` + 795 shared — S136b added one), 782 on Native.
- **Versions:** web-check that the KMP web target choice (`wasmJs` vs `js(IR)`)
  and the ktor JVM engine are current before picking ([[feedback-verify-current-standards]]).

## 2 · The checks — in this order, because each gates the next

1. **F1** `jvm()` + the five platform actuals + a ktor JVM engine; **all 794 shared tests still pass**
   on Android-host and Native (795 since S136b). *If this fails structurally, stop — everything else rests on it.*
2. **F4** a JVM `main` drives `capture` → `GameSession.generateCapturedLadders` with a FAKE writer;
   diff the record's keys against an S133 record.
3. **F5** the Swift `fm-writer`, seeded — S133 Chapel Hill, seed 307527, against its recorded text.
4. **F7** F4 + F5 → one real game, **read by a human**.
5. **F2 / F3** the web target on the game-rules subset; a browser smoke test on a Kotlin fixture; the
   bundle grep for prompt strings returns zero.
6. **F6** `llama-server` + `Bonsai-4B-Q1_0.gguf` on Metal — **read the reported backend** (S75).

**Exit:** each row PASS/FAIL with the output quoted, in the plan. F1+F4+F5 ⇒ the Apple generator is
buildable; F2+F3 ⇒ the web target is viable; F6 ⇒ Bonsai's writer. **Any FAIL is an answer**, and
S138 plans around it.

## 3 · Carried, not this session

G3 (the review read of Apple's 15) and sizing the off-anchor stop — both still owed, both independent
of the checks; take them only if the user asks.
