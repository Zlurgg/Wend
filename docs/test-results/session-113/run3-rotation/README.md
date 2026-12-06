# S113 run 3 — rotate the opener's task cell. **No improvement; if anything worse.**

`pass 12 … sampled sampled-rotate` · fresh anchors, paired within · both arms sampled at t=0.5.
`OpenerAngle.WEATHER_V11` held constant against `rotating()` — round-robin over the cells this menu
can answer. **Built at S90 and never run on this arm** until now.

## The control failed, and the failure was the instrument's

`user msg identical` read **0/12** on the first read. Per S112's rule, nothing else was read until
the moving input was found — and it was **the arm's own variable**. `OpenerAngle` varies the opener's
**task line, which lives in the user message**, so an angle arm moves the user message by design.
The fetch was byte-perfect on all twelve games.

A control row that cannot tell an arm's variable from a drifting input cries wolf, and the next
reader learns to ignore it. So the row was split where the arm actually varies:

| row | run 1 (decoder) | run 3 (angle) | means |
|---|---|---|---|
| **`feed identical`** | **12/12** | **12/12** | **the drift check — must be n/n on every arm** |
| `system identical` | 12/12 | 12/12 | a prompt-rail arm moves this |
| `task identical` | 12/12 | **0/12** | an angle arm moves this |
| `angles used` | 1 vs 1 | **1 vs 5** | the rotation genuinely cycled all five cells |

`angles used` is the check that the arm did the thing it says — `OpenerRecord.openerAngle` is stamped
per game, so *"we ran a rotation"* is verifiable rather than asserted.

## The result

| row | sampled | sampled-rotate |
|---|---|---|
| games that RUN | 12/12 | 12/12 |
| RUNAWAY | **0** | **1** |
| worst sentence repeat | 4 | 14 |
| `ends_clean` | 12/12 | 11/12 |
| openers leaking | 2/12 | **5/12** |
| words, median | 112.5 | 119.5 |
| words, max | 195 | 1,632 |
| fed items named, median | 2.0 | 3.0 |

**Rotation does not fix the runaway and moves the leak the wrong way.** Nothing here is significant
at n=12 and no claim is made that rotation *hurts* — the honest statement is that **the built answer
to a constant tic produced no signal in the good direction on this model**, and the session's third
lever is spent.

[[project-rotate-gated-cells]] earned its place on Bonsai. This is the second lesson this session
declined to inherit on measurement rather than on principle — which is the branch's whole method.

## The control arm is the cleanest batch of the session

`sampled` came back **0 runaways, max 195 words, 12/12 `ends_clean`**. Across three draws the
sampled arm's runaway row reads **1/12, 2/12, 0/12** — that spread is the between-draw noise this
session's n=12 passes are reading against, and it is why a 3/12 → 1/12 move means nothing.
