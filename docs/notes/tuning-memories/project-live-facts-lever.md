---
name: project-live-facts-lever
description: Feed the 1-bit model live/dynamic real facts (date/weekday + live-fetched weather) to replace what it confabulates
metadata: 
  node_type: memory
  type: project
  originSessionId: 5004b789-e5e1-4ec3-a1d5-7d4f7f180c6a
  modified: 2026-08-05T14:26:22.716Z
---

**Forward lever (user idea, S71): exploit the info-sufficiency finding with LIVE facts.** S71-L1 proved Bonsai-4B-Q1_0 (1-bit) *uses in-context facts faithfully* and that this closes the recall-confab — because retrieval-from-context is a lighter capability than recall-from-lossy-weights (1-bit degrades recall/instruction-following ≫ fluency; the ~4B params are the same count as full-precision, just coarsely stored — see [[project-extreme-quant-model-options]]). So the win generalises: **any specific fact we can supply at full precision in-context is one the model no longer has to confabulate.**

The two concrete live facts to feed:
- **The date / weekday this is run** — directly fixes the S68 "weekday bleed" captured-tuning item (Pip invents which day it is).
- **Live-fetched current weather for the location** — we already ground *climate* prose (S58, [[project-climate-weather-axis]]); real current weather is fetchable live and replaces the confabulated-weather axis with truth.

**Why: it's the same mechanism as L1** — supply the fact, don't ask the lossy weights to recall/invent it. **How to apply:** Track-B/data-layer fetch (like the climate axis), fed into `buildItineraryUserMessage`; can be previewed host-side by injecting a real date+weather line into the tune_opener prompt. Watch the same cost side as L1/L2 (leak surface, termination). Ties to [[agentic-retrieval-pcc]] (flavour B) — retrieval as the general form of this.

**BUILT + VALIDATED S77** (host-side `~/StudioProjects/quant-spike/fetch_live.py`, off-repo). Both sources
keyless: **coords** = Wikivoyage `action=query&prop=coordinates&redirects=1` (10/10 anchors; same title path
the app resolves, so it matches the coord Haversine scores against); **weather** = **Open-Meteo**
`/v1/forecast` current + today's daily, `timezone=auto`. Only decode is the **WMO `weather_code` enum** →
its documented condition string — an API enumeration, not authored content ([[feedback-ai-driven-choices]]).
**It works:** v4 had Pip walking home through *"snow falling softly"* at Igls **in August** (confabulated
off the Wikivoyage Climate prose); with live weather fed instead, that became the real showers. Live weather
should **replace** the climate prose, not sit alongside it — feeding both feeds a contradiction.

**The catch — precise figures get RECITED, not felt.** v5 wrote *"the sun hits the Tiber at just above
34°C"* and *"the light from 06:22 to 19:50 made everything glow"*. Clock times and decimals are exactly the
vivid detail 1-bit latches onto ([[project-1bit-vivid-detail-hijack]]), so the fix is **upstream data
curation, not a prompt rail**: drop the clock times, drop redundant percentages, round the temps. Rounding
alone wasn't enough (*"damp chill … even though the temperature stayed steady at 30°C"* — self-contradictory)
⇒ **next lever: drop the numeric temperature entirely, feed the condition word + a coarse warmth word.**
Weekday bleed was not observed once the real date was fed.

## Detail carried in the index (moved here S82)

S71: since 1-bit uses in-context facts faithfully, feed LIVE real facts (date/weekday fixes weekday-bleed; live-fetched weather replaces confabulated weather) — same mechanism as the L1 win, a Track-B data-layer fetch. **BUILT+VALIDATED S77** (keyless Wikivoyage `prop=coordinates` + Open-Meteo; killed the Igls August-snow confab; live weather REPLACES the climate prose). Catch: precise figures get RECITED — drop clock times/decimals upstream, next lever = drop the numeric temp entirely.
