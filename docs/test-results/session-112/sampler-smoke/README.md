# S112 close — a two-game smoke test of the sampled arm

**n=2. Nothing here is a rate.** Run to check that `ArmRails.sampled` reaches the narrator and that a
sampled generation works at all — a compile-verified port is verified against the one failure that
cannot occur (S104).

It worked, and it found something S113 needed before it pre-registered a prediction.

```
Newcastle (NSW)   1,726w   worst sentence repeat = 52
   "...I then took a taxi to the suspension espresso, where I saw the coffee. I then took a taxi to
    Glee Coffee Roasters, where I saw the coffee. I then took a taxi to the suspension espresso..."
Churchill           143w   worst sentence repeat = 1
```

**A 52× loop survived `.random(top: 20)` at temperature 0.5.** Top-k does not help when the
distribution is peaked enough that the attractor still dominates the sampled twenty.

**And Apple exposes no repetition penalty** — `GenerationOptions` offers `sampling`, `temperature` and
`maximumResponseTokens`, and that is the whole surface. A breakpoint-map entry: on this platform the
usual anti-repetition lever does not exist.

So S113 pre-registers a **direction** (loops fall) rather than an elimination, and carries a ladder:
sampler → temperature → the prompt template that seeds the loop.
