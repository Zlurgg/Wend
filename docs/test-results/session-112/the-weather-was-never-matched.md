# S112 — every "place-matched" A/B since S81 has had a drifting input

Found while checking the S112 arms' own premise, and it reaches back further than this session.

## What was measured

Two arms were run over the same 20 captured anchors, **an hour apart, under identical rails** — the
only intended difference was the generation cap. If the replay is matched, the anchors the cap cannot
have touched must come back byte-identical.

They did not. **17 of 20 prompts differed**, and the diff is always the same block:

```
Munich/Maxvorstadt   - 23°C now, feels like 22°C      → + 24°C now, feels like 23°C
Awashima             - partly cloudy / overcast over the day → + overcast
Padang Bai           - 28°C now, feels like 31°C      → + 28°C now, feels like 30°C
```

`renderLiveBlock` — today's real weather, fetched per run from Open-Meteo, moving with wall-clock
time.

## What it costs

**The determinism itself is fine, and that is the useful half of the result.** Munich's prompt
differed by one degree and the generated text is **byte-identical** — greedy decoding is doing exactly
what S111 said. The problem is not the model, it is the input.

But a one-degree change is not always inert:

| | |
|---|---|
| prompts that differed | **17/20** |
| generated text that differed | Awashima, Padang Bai and others — most of them |
| **leak-row flips under identical rails** | **2 in each direction** (`Seattle`, `La Tuque` appeared; `New Orleans` disappeared) |

So the live block puts a **±2/20 ≈ ±10pp wobble on the leak row on its own.** That is under the ~20pp
noise floor a Bonsai arm has to clear, which is why it has never been visible — but this arm's whole
economy is that it has **no** noise floor. A paired comparison whose input drifts is not paired, and
the exactness that justifies reading a single anchor flip is exactly what the drift destroys.

## How far back it goes

S86 found the same class of defect one stage earlier and fixed half of it:

> a replay of the SAME anchor fed a DIFFERENT menu every time — **0 of 9 anchors matched** across the
> S86 v9/v11 arms, and 0 of 10 across S83/S84's arm A vs arm C. Every "place-matched A/B" this arc has
> run was place-matched but not menu-matched.

The fix was to derive the menu seed from the resolved article title, and it worked. **The weather was
added at S81 and never got the same treatment.** So every place-matched A/B since — S83/S84's
`FeedArm`, S90's `PinPlacement` gate, S86's own v9/v11 — was run with one input still moving. Their
conclusions rested on gaps wider than a degree of temperature, so this does not overturn them; it
means none of them were as tight as they read.

## The fix

`GameSession.frozenLive`. The **first** arm of a replay records what it fetched, keyed by anchor, into
`live-facts.json`; every later arm is fed the same block. Off outside a replay — a real game must show
the player today's real weather, which is load-bearing for the conceit: Pip really went, today.

The condition is `fixed != null` rather than a new flag, because a replay over a captured anchor list
**is** the thing trying to hold its inputs still.

## The control that proves it worked

`no-retries` must come back **20/20 byte-identical to `baseline`**. The retries vary only the seed,
and a seedless greedy backend cannot use it, so under a genuinely matched input the two arms are the
same generation twice. Anything less than 20/20 means something is still drifting — and now there is
only one candidate left, so the row is diagnostic rather than merely reassuring.

## Standing rules this earns

- **A PLACE-MATCHED REPLAY IS NOT INPUT-MATCHED** — enumerate every channel that moves with wall-clock
  time, not just the one that moved last time (S86 fixed the menu; the weather sat unfixed for 31
  sessions).
- **A CONTROL ARM'S JOB IS TO COME BACK IDENTICAL** — if an arm that changes nothing observable still
  produces different text, stop and find the moving input before reading any other row.
- **THE TIGHTER THE METHOD, THE SMALLER THE DRIFT IT CANNOT TOLERATE** — a ±10pp input wobble is
  invisible under a 20pp noise floor and fatal to a paired design.
