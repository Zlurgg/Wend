# S177 kickoff: plan the agentic day probe (a planning session, on `main`)

> Last session: [`session-176`](../dev-logs/sessions/session-176-the-stock-close-accepted.md). The stock close was attempted and accepted, both arms OFF (user).
> The order since S172: the trial's close → **the agentic probe on its own branch** → the clue pass ([`web-game-and-site`](web-game-and-site.md) §0.1).

## The question

[`agentic-day-probe`](agentic-day-probe.md) holds it: **can Apple's on-device model build more of the day itself, with less handed to it, by asking
for what it wants through Foundation Models tool calling?** The feed grew to help a small model. This is the parked road's agentic A/B (sourcing vs
selection), which never ran. **This session plans; it writes no probe code** ([[feedback-session-separation]]).

## What the plan owes (write it to `docs/plans/agentic-day-probe.md`)

1. **Read first:** [`the verdict`](../notes/apple-foundation-model-verdict.md) on the decoder surface, the context size and the guardrail.
   `tools/fm-writer/fm-writer.swift`, to see how a tool-calling call would sit beside today's one-shot. And `tuning-rules.md` whole.
2. **Check the API is real on `26B131`** before designing round it. `Tool` conformance in a host process, how many calls fit the context, and what
   a refusal looks like. *A package-presence check is not a capability check* (S110), and only a runtime call answers. A tiny spike in the
   scratchpad is fine. Verify the current FoundationModels docs ([[feedback-verify-current-standards]]).
3. **Decide what is given and what is offered.** The pin alone, the pin + place name, or between. Tools must be **the fetches the harness makes today**
   (Wikivoyage listings, WDQS near-pins, weather), so the variable is *who chooses*, not *what exists*. The model never referees, and the guess stays a
   map pin + Haversine.
4. **Pre-register, paired against `APPLE_DEFAULT`** on a fresh draw: the quality rows (the S176 veto set, with the close as a row and not a target) **and
   the cost rows**: calls per game, latency, failures and refusals, context exhaustion. Plus a wiring check that the arm's tools return the same items
   the default was fed.
5. **The branch:** cut from `main` at the start of the build session. It's the third throwaway branch (CLAUDE.md). Name it in the plan.

## Not this session

No arm, no batch. The clue pass waits for the probe. The stock close is closed (S176) and is not reopened.
