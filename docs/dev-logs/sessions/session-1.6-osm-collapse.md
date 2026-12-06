### Session 1.6 — Architecture collapse: tiny-diarist, OSM-everywhere, three modes unified

**Trigger:** asking whether Foursquare was still suitable given a clarified product vision. Three follow-on observations forced an architectural rethink:

1. *Foursquare can't model the activity-chain examples I wanted* (dock → ferry → island). It knows venues, not infrastructure. OSM does — `route=ferry` is a first-class feature class.
2. *Pip can't be a cloud-LLM travel agent on-device.* Small models have effectively no reliable world knowledge. Asking Pip to "recommend a Lisbon café" is a hallucination machine. The honest framing is: Pip is the person *reading the menu in front of them*, not the person who knows Lisbon.
3. *Pip can go anywhere in the world* — once the architecture is "app fetches a menu of real options for a coordinate, LLM picks + narrates," the coordinate source is parametric. Local, Away, and Mystery aren't three different products; they're one mechanic with two parameters (coordinate source, reveal).

**Decision: collapse to one mechanic, swap Foursquare for OSM (Overpass + Nominatim), drop the curated fact-sheet pack.**

What the architecture became:
- One data pipeline: coordinate → OSM Overpass query → preprocess tags to natural-language menu lines → reverse-geocode label via Nominatim → prompt the LLM with persona + menu + profile → Pip picks + narrates.
- Three modes differ only on (a) where the coordinate comes from (user / curated world list) and (b) whether the place name is revealed in the postcard UI.
- The "fact sheets, not free invention" Pattern 1 generalises: the OSM menu IS the fact sheet, applied uniformly to every mode. No curated cities-with-fact-sheets pack anymore — just a thin list of ~30–50 interesting world lat/lng coordinates.
- The Mystery game becomes genuinely fair: clues are the actual OSM features Pip mentions, not authored hints. Pip mentioning "the 28 tram" and "Alfama" effectively reveals Lisbon to a player who knows.
- The "Pip really goes" conceit becomes literally true everywhere, not a stylistic commitment over invented content.

**Why this is the strongest version of the product so far:**
- Honest about small-model capability. Pip is *reading a list*, not *recalling world knowledge*. Hallucinations are bounded by what the OSM query returned.
- Free at v1 scale: OSM Overpass (10k queries/day fair-use) + Nominatim (1 req/sec, cache-able) require no card, no signup. Pricing-induced anxiety gone.
- Open-data positioning is genuinely a better portfolio story than "depends on Foursquare's free credit window."
- The three-mode product simplifies to one prompt path with parameter variation, halving the test surface for Session 2 and beyond.

**Why this is also the LAST major planning shift** before Session 2 measures:
- Architectural axes are now cohesive: LiteRT-LM (Android engine), llama.cpp (iOS engine, deferred), OSM (data), menu-driven picking (mechanic), tiny-diarist (product framing), anywhere-in-world (scope).
- Open questions remaining at this level are *prototype-derivable* — model quality on the menu task, dud rate, hallucination rate, performance numbers, persona expressiveness. None solvable by more planning. All answerable by Session 2.
- User's explicit instruction: "do this round of doc updates and lock it." Further refinement after this comes from data, not speculation.

**Verified externally before deciding (this session):**
- Foursquare current pricing — confirmed 10k free calls then $15/1000 (no longer a 1000/day developer tier). My earlier claim of "1000/day free" was stale and now corrected in docs.
- OSM Overpass fair-use — 10k queries/day on main public instance, free, no key.
- OSM Nominatim — 1 req/sec hard limit, free, no key.

**Docs updated in planning context (this session):**
- `docs/specs/wend-v1.md` — Three modes section restructured around coordinate-source/reveal axes; Adventure data section replaced with unified OSM source; Mystery mode section reframed (clues are real OSM features); Tech stack Foursquare → OSM; Rural fallback updated; suggested build order and open-questions list reflect the new data path
- `docs/notes/on-device-ai-notes.md` — Pattern 1 generalised from "Fact sheets" to "Real menus" with the OSM example as the canonical case
- `docs/handovers/session-2-prototype-llm.md` — goal restated as "can Gemma 3 1B pick from a menu and narrate"; in-scope/out-of-scope reshaped around hand-authored OSM-menu fixtures; new hallucination-rate measurement added
- `docs/plans/archive/session-2-prototype-llm-plan.md` — `Destination` sealed class collapsed into `OsmMenu`; `buildPrompt` now takes a menu, not a destination; mode no longer branches the prompt; scoring updated to track `mentionsMenuItem` as the menu-hallucination signal; status header notes both planning-context pivots; sample matrix recalculated (40 cells, plan still generates 20)
- `CLAUDE.md` — Pattern 1 line updated to "Real menus, not free invention"

**Material worth using in the eventual writeup:**
- The "is Pip a Lisbon expert or a person reading a menu?" mental-model shift. This is the moment the product framing matched the actual model capability. Strong subhead for the technical writeup *and* a Pip-voice postcard for the narrative.
- The collapse from three different data architectures (real-local + fact-sheet-away + fact-sheet-mystery) into one (OSM-menu everywhere). "The moment the product became one product instead of three." Strong design-decision content.
- Genuinely fair Mystery clues — the model isn't being given hints to drop; it's narrating real features that happen to be discriminating. Worth a paragraph.
- The deprecation pivot (Session 1.5) and the architecture collapse (this session) together demonstrate why planning/implementation session separation is worth the discipline — both were caught and resolved before any code was written that would have needed to be rewritten.
- The free-tier story: Foursquare's "free 1000/day developer tier" was already gone by the time I checked; OSM remains genuinely free. Real-world example of how API pricing drifts and how open data is a hedge.

**Lock declared.** Architecture is settled. Next event in this dev log should be Session 2's measurement entry, not another planning shift.
