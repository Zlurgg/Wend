---
name: project-clues-are-country-level
description: "S68 finding — E2B clues resolve to country/region only, not town; the town-hunt is geometry (arrow+warmth), and clues' real home is responsive-hint-on-guess"
metadata: 
  node_type: memory
  type: project
  originSessionId: b7310896-de4b-491a-b6b6-9ecfe2fccb61
---

> **⚠️ STALE — checked S82.** This memory records: *E2B clues resolve to country/region only, never town*. **What is true now:** The premise was **overturned on Bonsai**: S76 proved all three ladder tiers — country, region AND town — produce real clues, with zero leaks. This memory measured **E2B**, whose clue path was deleted in S80. Retained as the origin of the responsive-hint-on-guess idea, which became the ladder.


S68 interactive playtest (~18 games) exercised the post-win "town-narrower" clues at last and found they
**do not narrow the town**. E2B clues resolve to **country/region level at best**, and **hard-leak the exact
town at worst** (Chipping Norton ARCHITECT literally said "Chipping Norton", `anchor_leak=true`; Lake Alfred
FORAGER "Taste of Florida Café" = state-level). Never a graded town-narrower.

**Why:** this overturns the S65 restructure premise (lift the pre-win leak rails → the freed lens clues
become post-win town-narrowers). On E2B they can't — a clue is either too coarse (country/region) or blurts
the name. The town-hunt actually runs on the **arrow + warmth band (geometry)**, not clues
([[e2b-voice-not-referee]] — geometry owns direction/closeness; the model only voices).

**How to apply:** don't design clues as town-narrowers on E2B. Clues' real home is a **responsive
hint-on-guess** (S69, [[responsive-clue-on-miss]]-style: keep the geometry verdict, add a bounded ≤3 model
hint of where Pip went). For Track-B, inherit this DECISION (town-hunt = geometry; clues = responsive), not
the bench's post-win clue gating. Related: S68 also split clue-unlock onto `countryReached` (a giant's
right-country/wrong-state guess opens clues mid-hunt) — but that just gets the country-level clue into play
sooner; it doesn't make the clue narrow the town.

## Detail carried in the index (moved here S82)

E2B clues resolve to country/region only (or hard-leak the town), NOT town-narrowers; overturns the S65 restructure premise. Town-hunt = geometry (arrow+warmth); clues' home = responsive-hint-on-guess (S69).
