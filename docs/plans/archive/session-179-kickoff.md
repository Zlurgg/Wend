# S179 kickoff: the agentic arm in the generator, OFF (branch `agentic-day`)

> Last session: S178 built pass 1 in `fm-writer` and, on the user's question, gave it the open web. **The plan is
> [`agentic-day-probe`](agentic-day-probe.md); read §1b (the web tools), §2d–2e (the spikes) and §4–5 (provenance, pre-registration) first.**
> Record: [`session-178`](../dev-logs/sessions/session-178-the-model-picks-its-own-sources.md). Still on `agentic-day`; nothing edits a default,
> `settled.md` or `lessons.md` until the user's read. **The user decides any merge.**

## The order (one step at a time)

1. **`source ~/.zshrc` before any web run.** The harness's shell does not carry `TAVILY_API_KEY`; without it every game ends
   `HARNESS FAULT — TAVILY_API_KEY not set` (by design). Check it as set/not set only; never print it. Credits so far: **11 of 1,000** (December). The account holds only an email (user, S178):
   at the limit searches stop, which ends the batch as a harness fault; credits reset on the 1st.
2. **The arm in the generator, built OFF** (plan step 4):
   - The generator builds the planner request: pin = the game's jittered coordinates, the place's local date, **`where_text` from the game's own
     reverse geocode** (the label the game scores, not a second lookup), **`weather_text` in words from `LiveFacts`** (no figure, S173), `tools: "web"`, cap 8.
   - **Pass 2 is derived from `APPLE_DEFAULT`**: same system prompt, seed, angle, task lines, decoder; only the feed blocks differ (S111/S125). The feed is
     the three stops, each with text **from a tool output** (the planner's `what` is fed as Pip's plan, not as a fact; §4).
   - **The record:** every tool call verbatim, the plan, credits, the pass-2 `user_message`, and the clue reserve (pages fetched but not planned).
   - **Tests pin §4:** provenance (an unprovenanced stop is counted, never hidden), pass-2 parity with the control, the record fields, a harness fault
     ending the batch. `tools/test_totals.py` is quoted, never added by hand.
   - **An open question to put to the user before the run, not to fix:** fetched pages carry listing debris (☏ numbers, hours, coordinates). The
     control's feed never had it, and S173 says a fed figure gets recited. Pre-register it as a row, or ask.
3. **Stop at the step boundary** if the build runs long ([[feedback-session-cost-ceiling]]). Step 5 (pre-registration check + the paired n=12) and 6
   (the read) follow.

## Shapes S178 saw, for the n=12 to count (not to tune on)

The first query copied `where()` 7 of 8 (the null-on-choice row). The food stop was made up 7 of 8 and real 1 of 1 when it searched for food (the food and
unprovenanced rows). Rauma and Miryang lost to the guardrail on fetched content (the loss veto, ≥ 3 of 12).

## Not this session

The clue pass. The stock close (closed, S176). Running on a phone. The guesser-eval (explicit request only). The wiki tool set (kept as the S177/S178
instrument, not an arm).
