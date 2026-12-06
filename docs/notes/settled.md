# Settled — the parameters and mechanics that are DECIDED

**Unloaded from CLAUDE.md at the S125 close** under the fourth prune shape: *detail only needed on
demand*. Every line here is a question that is **closed**. You need it when you are about to change
one of these things — not at a session start, and not in every context window.

**A line here is not a rule.** The standing rules in CLAUDE.md are triggers that must fire unprompted;
these are answers to look up. That difference is why one set stays loaded and this one does not.

---

## The parameters

the opener prompt's **naming and voice** (S92; length was S99's) ·
`ITINERARY_ATTEMPTS = 1`, `VERDICT_ATTEMPTS = 1`, `CLUE_GENERATIONS_MAX = 2` — **best-of-N is a ranker
and we only gate failure** · dedup by OUTPUT at the opener↔clue boundary (S57/S98) · point-in-polygon
is **Track-B** · **no `sqrt(area)` multiple exists** (S96/S96b; the square survives only for a
*missing* box) · **Wikidata P625 as the country centre** · a whole-unit frame does not leak (they were
just told the unit) · **fit-on-advance** (plus a re-fit on refusal, S106) · the simile lever · the
enumerated ban · the close, the wind bullet, the pin dedup · the leak lives in the **menu** · the pin
lift is **primacy** · **don't optimise for CPU** · **no continent rung** until the `IsPartOf` walk ·
**the 2–3 image cap is dead twice over** — measured away on the opener keying (S103) and the town
rung's own **two servable slots** are the ceiling (S108) · **captions dropped at the upper rungs**
(S106, two batches) · **the unit image fires at the rung's SECOND miss**, text first (S108) · **the town image rides WITH the clue's text**, keyed on the item it NAMED, **else the fed item only when ONE was dealt** (S109).


## Settled by the road (S75/S76)

**Carried in:** the verdict stays **short and geometric** (S76) · native-language phrases are a **DATA**
want ([[project-linguist-signs-data-not-prompt]]) · **the noise floor** — under ~20pp at n=10 is
nothing. **The clue-ladder goal is SETTLED** (S75): clues at the failure's altitude, 3-guess reset per
rung, arrow every rung, reveal-and-advance, town = how-close-then-end
([`bonsai-pipeline-rebase`](../plans/bonsai-pipeline-rebase.md), **tier table superseded**).


## Settled by the planned-day trial (S163–S173, closed into `main` at S174)

The trial and every number: [`planned-day-trial`](../plans/planned-day-trial.md). The arms stay built, OFF and reproducible by name.
- **A recognisable place beats a realistic route** (user, S171) — never buy distance with fame; **loops and route logic are accepted** (user,
  S172: *"the model didn't prove able to do this, all it did was limit our stops"*). **The only distance failure that vetoes is a beat in
  the wrong town** (S165). Closes feed-order (fame veto, S171) and the plan-then-write arm (never built: the plan call picks by slot, S169).
- **Reach stays OFF** (user, S167 → S174): *"it's meant to fit any random place."* It fixed broken games at n=15 but cost 35% pinless
  openers and fed more fame through a smaller hold-back.
- **Food stops: the defect is a day built from generics**, not food (user, S172). 0 of 30 reach days; a named local place with a local
  dish is good material. Closed, no arm.
- **Masked leaks are accepted** (user, S172): the fame left over is clue material; the player just gets no free name.
- **How it went and reactions are not a prompt lever on Apple** (S165/S166, three nulls). Events come from the feed.
- **Recited weather: feed no figure** (S173, kept by the user: *"you'd just say the weather"*). **In `APPLE_DEFAULT` since S175**
  (user): the benefit was measured on reach (°C 4 → 0 at n≈30), and the cost on the default itself, n=12 paired, with no veto tripped (end frame 6 → 4).
  **A made-up weather condition is accepted** (user, S175: *"it adds flavor, not ideal but accepted"*). Overcast fed, *"the rain came down"* written:
  2 vs 1 at S175. Bonsai's default still feeds the figure.
- **Pins are already split for the clues on the default** (`splitOpenerPins`, S98): the far famous landmarks reach TOWN clues without reach.

---

**Related:** the derivations are in [`lessons.md`](lessons.md) · what is still OPEN is in
[`carried.md`](carried.md) · what each plan doc is for is in [`plans/README.md`](../plans/README.md).
