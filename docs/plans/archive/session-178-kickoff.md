# S178 kickoff: build the agentic day probe (on branch `agentic-day`)

> Last session: S177 planned the probe and spiked the API on `26B131`. **The plan is [`agentic-day-probe`](agentic-day-probe.md). Read it whole
> first;** this kickoff is only the session's order and its stop conditions.
> The order since S172: the trial's close → **the agentic probe on its own branch** (now) → the clue pass ([`web-game-and-site`](web-game-and-site.md) §0.1).

## The question

*"How much can we let the model work?"* (user, S177). Pass 1 is a user asking an assistant to plan a day out at the pin's coordinates for
today's date, researching through tools (search, read, nearby, weather; cap 8). Pass 2 is today's Pip writer, fed only what pass 1 fetched.
Clues are unchanged. The games are **pregenerated on the host for the web demo**, so the tools fetch live.

## The order (one step at a time; stop where a step says stop)

1. **Cut `agentic-day` from `main`.** The third throwaway branch (CLAUDE.md). Nothing on it edits CLAUDE.md, `settled.md`, `lessons.md` or a
   default until the user's read.
2. **The planner in `tools/fm-writer`** (plan §6.2):
   - The four tools, as in `docs/test-results/session-177/spike/research.swift` (local, gitignored: copy what is needed, don't depend on it).
   - Failures returned as text, never thrown (a throw fails the whole game closed, plan §2a). The cap returns text too.
   - `GenerativeError` mapped by name beside `LanguageModelError` (S127).
   - **Every tool call and output recorded verbatim** in the record (S125).
   - **A replay mode** that answers tools from a recorded transcript, because live sources move and a re-run is otherwise a new draw.
   - **Differential first:** the writer path stays byte-identical. Replay a S176 control record through it before anything else (S111).
   - User-Agent carries the project contact address ([[feedback-project-contact-address]]).
3. **The section-aware `read` spike** (plan §6.3), on 4 FRESH anchors (`draw_anchors.py`, never picked). Does a guide's *Eat* section reach the
   plan? This decides whether rung L0 starts with it. Record the result in the plan, then go on.
4. **The arm in the generator, built OFF.** Pass 2 is derived from `APPLE_DEFAULT` (only the feed blocks differ). Tests pin plan §4: provenance,
   pass-2 parity with the control, the record fields. `tools/test_totals.py` is quoted, never added by hand.
5. **Pre-registration check, then the n=12 run** (plan §5), a fresh draw paired against `APPLE_DEFAULT`. `fm-writer --info` and `26B131` before
   and after. **Wiring and provenance first, 12 of 12**, before any row is read.
6. **The read:** choice rows, cost rows, quality rows, then the blind A/B page for the user.

**Likely more than one session.** Steps 1–3 are a sitting; 4–6 another. Close at a step boundary with a handover, not mid-step
([[feedback-session-cost-ceiling]]).

## Stop conditions

- **A null on choice** (plan §5: formulaic queries on ≥ 10 of 12, or deterministic and formulaic across reseeds) ⇒ write the answer up; no n≈30.
- **≥ 3 of 12 games lost to pass 1** ⇒ veto; quote each loss with the query that tripped it before deciding anything.
- A failed row ⇒ take only the rung it names (plan §3) and re-run whole. **The user decides any merge.**

## Not this session

The clue pass (it waits for the probe). The stock close (closed, S176). Running on a phone (the demo is pregenerated). The guesser-eval
(explicit request only).
