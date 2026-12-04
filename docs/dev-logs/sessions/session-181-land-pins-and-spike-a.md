# S181 — the land-pin drawer and spike A, pass 1 only (2026-12-04, `agentic-day`)

> Kickoff: [`session-181-kickoff`](../../plans/session-181-kickoff.md). Plan: [`agentic-day-probe`](../../plans/agentic-day-probe.md) §1d–§1f.

## 0 · Pre-registration (written and committed BEFORE any point was drawn or planned)

**The run.** 4 fresh anchors (`draw_anchors.py`) + 4 land pins (`tools/draw_land_pins.py`) × seeds {778422, 143342} × {three, open}
= **32 plans, pass 1 only, no writer**, through `wend-gen plan-spike` (the game's own geocodes, forecast, date and `agentic-day` decoder;
only the user line varies). Pairs: same point, same seed, prompt differs.

**The read, per stop, by eye (one reader: a shape, not a rate):** **real & right town** / **real elsewhere** / **invented** / **generic**
(a category, not a place: *"Local Diner"*, *"Restaurants in Pest"*). The town is the anchor's for an anchor; for a land pin it is the place
`where()` names (its locality, or its region when it has none), since that is all the planner was told. Plus **fame** (recognisable, S171),
**food stop named** (a named real place), and on the open prompt the **stop count**.

**Open count is chosen over three unless it shows a cost.** Leaving the number out is the default (§1e: *rails must be earned*), so a tie
goes to open. Open is **rejected** if any of:
1. its **invented + generic** share of stops is more than **10 points** above three's, over the 16 pairs;
2. **the row it could buy its win with — more stops ⇒ more invented ones:** of the stops past the third in open plans, **more than half**
   are invented or generic;
3. **list, not story:** more than **4 of 16** open plans have **over 6 stops**;
4. it loses more plans (no plan / error) than three does;
5. food stop named in **fewer** open plans than three plans.

Reported beside it, not gating: credits, calls and tokens per plan; the median open stop count (if it is 3, open and three are the same
request in practice, and open still wins the tie on the default).

**Land pins: descriptive, no gate** (they feed S185's answer rule): what `where()` said, which town the plan is in, how far that is from
the pin, and whether it found anything real. The population band is the drawer's rule, fixed in its docstring before the draw.

**`where()` count (deterministic, anchors only):** the zoom-8 locality at the anchor's coordinate ≠ the anchor's town, how often (n = 4:
a count, not a rate).
