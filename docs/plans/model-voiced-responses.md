# Model-voiced responses — do the hardcoded Bonsai-era strings still earn their place?

> **Proposed by the user, S116, explicitly deferred: "THIS WOULD BE A SEPARATE SESSION (NEXT)."**
>
> *"we do some hardcoding of responses for bonsai — with the stronger (on paper) foundational model,
> do we need them? is it worth testing letting the model handle its response to the users guesses and
> failures / successes etc. goal as always to get as much from the model as possible as it's the game
> engine."*

## The framing, and why it is the right one

This is [[feedback-subtract-dont-port-for-new-model]] applied to **copy** rather than to prompts:
*the old model's compensation rails can actively hinder the new one.* Every hardcoded string on the
response path was written for a 1-bit model that could not be trusted to produce it, and none of them
has been re-asked since `AppleNarrator` arrived at S110. **A constant is a rail too** (user, S112).

The stated goal — *get as much from the model as possible, it's the game engine* — is the
investigation's own question pointed at a surface nobody has pointed it at yet.

## The line that must not move, and it is not a model-strength question

**Geometry decides; the model narrates** ([[e2b-voice-not-referee]]). That axiom is not a claim that
the model is too weak to referee — it is that a model computing a Haversine is strictly worse than a
Haversine, at any model strength. So the session splits the surface in two and only one half is open:

- **DECIDING** — which band, which rung, won or lost, how far, which direction. Closed. Host-side.
- **SAYING** — the words wrapped around those facts. **Open, and that is the whole session.**

A test that blurs the two will produce S115's *"you've got it right on the money"* at 100 km and read
as evidence against the model when it is evidence about the harness.

## What is actually hardcoded today

| surface | where | note |
|---|---|---|
| `DistanceBand.verdict` ×6 | `GuessScoring.kt` | **Cannot be removed** — it is the timeout/failure fallback for `voiceMiss`. A model-voiced path still needs it. |
| `buildExactWinMessage()` | `GameSession.kt:4192` | The bullseye line. |
| `buildAdvanceMessage()` | `GameSession.kt:4207` | The rung-cleared line. |
| pin-refusal copy | `GameSession.kt`, `resolveGuess` | *"That's {where} — I didn't leave {unit}."* |
| `RevealCopy` headlines ×4 | `RevealCopy.kt` | **Three of them were written in S116**, hours before this was proposed. |
| `errorCopy` per `ErrorKind` | `RevealCopy.kt` | Probably stays: an error surface that needs a model call to say a model failed is a circular dependency. |

Already model-voiced: **`voiceMiss`** — and it is worth starting from the fact that **the one surface
already handed to the model is the one the playtest found failing, twice and in two different ways.**

## The evidence that already exists, and it cuts both ways

- **S115:** a WARM, 100 km, `matched:false` guess drew *"you've got it right on the money"* — the model
  refereeing against the geometry printed beside it.
- **S116:** COLD at 2,136 km drew *"I didn't expect it to be so cold"*; HOT at 30 km drew *"like
  stepping into a sauna, but with a different kind of heat"* — the model reading the band word as
  **literal weather**, and colliding with the opener's real drizzle. It said nothing about proximity
  at all.

**Neither is settled as a capability finding.** Both are equally consistent with a prompt that hands
the model a band NAME and not a band MEANING — and *a surface with no facts cannot be fixed by prompt*
(S76) has a converse nobody has tested here: a surface that was never handed the facts has not been
given the chance to fail. **Read the verdict prompt before concluding anything about the model.**

## What the session should do

1. **Get the base rate first.** §1b already owes one: how often does a verdict contradict its own
   geometry? `runLadderBatch` produces verdicts by the dozen and `tools/read_ladder.py` reads them.
   One instance is one instance ([[feedback-no-change-on-one-finding]]) — and note S116 already
   killed one suspected defect this way (byte-identical verdicts: **0 in 325 same-band pairs**).
2. **Read the verdict prompt before touching it.** Does it hand the band, the distance, the rung? Is
   the model asked to *narrate* them or to *judge*?
3. **Then subtract, one surface at a time**, arms as usual — the hardcoded string is the control arm
   and it is free, because it is what ships today.
4. **Keep a host-side rail on the OUTPUT regardless of the result.** The band is known host-side, so a
   verdict whose text claims correctness at a non-BULLSEYE band can be rejected or replaced with
   `DistanceBand.verdict`. That rail is worth having whether or not the copy is model-voiced, and it
   is cheap — it is §1b's own recommendation.

## What would make it a clear negative, which is a real outcome here

If the model cannot say *"you're close but not there"* without either claiming the win or losing the
proximity signal, then the hardcoded strings are not Bonsai compensations — they are the surface
working — and that is a finding about **what small on-device models can carry in a narrative product**,
which is the deliverable ([[project-feasibility-investigation]]). Write it up either way.

## Do not

- **Do not fold this into a prompt-tuning pass on the opener or the clues.** Different surface,
  different failure modes, and bundling would confound both.
- **Do not touch the Bonsai arm.** The question is *what the stronger model makes unnecessary*, so
  Bonsai's arm is the baseline and it stays as it is.
