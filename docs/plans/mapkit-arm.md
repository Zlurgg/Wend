# The MapKit arm, built OFF (S186, branch `agentic-day`)

> Kickoff: [`session-186-kickoff`](session-186-kickoff.md). The shape is the user's (S185, [`mapkit-step0`](mapkit-step0.md)): **the model
> plans from the list, the harness fetches the detail.** Arm `agentic-mapkit` = the S175 bench control + `agenticDay` + `agenticList`.
> Code: `shared/.../game/ListDay.kt`, `tools/fm-writer` (`harness` requests, `tools: "none"`). **Built, tested, OFF; the user decides any merge.**

## What the arm does

1. **The list (harness, no model).** `fm-writer` `harness` calls, one fetch each, recorded verbatim on `opener_cell.agentic.list.calls`:
   `mapkit_reverse` at the jittered pin, then `mapkit_search` "things to do" and "restaurant" at 5 km, `regionPriority = .required`. A
   search with **fewer places than the list feeds** (10 sights, 6 eats) is re-run once at 15 km and the longer answer kept (the S185 rule
   on the count, never a list of places). A MapKit throttle is a HARNESS FAULT and stops the batch.
2. **Pass 1, no tools** (`tools: "none"`, `DayOut`, three stops, one to eat or drink). The system line is `PLANNER_SYSTEM`'s first sentence;
   the user line is the S185 spike's, with the place named because there is no `where()` to call:
   *"Plan me a day out at {lat}, {lng} ({where}) for today, {date}: three places to go there, one of them somewhere to eat or drink."*
   then *"Places near there, with how far away they are:"* / *"Somewhere to eat:"*, each line `- Name (category), 1.2 km east`.
   `{where}` is MapKit's city-with-context, else the reverse geocode's own name (a park pin). Kotlin computes every km and direction.
3. **Detail (harness).** Each stop is matched to its list line (exact name, then one inside the other); its slot is recorded. Then:
   - **Wikipedia first:** `wiki_search` on the list name; the first result **within 1 km of the stop's MapKit coordinates**, with an intro,
     that is not the town's own article. Measured on Paris: MapKit says *Notre-Dame Cathedral*, the article is *Notre-Dame de Paris*
     (0.0 km), so a name match would miss the most famous stop; *Au Vieux Paris* searched to *Jardin de Tivoli* at 2.9 km, rejected.
   - **The web only on a miss:** `web_search` "{name}, {city}", the first result naming the stop. An off-list stop goes straight here.
   - The text is fed as main feeds a near-pin's intro: debris sentences dropped whole, from the sentence naming the stop, the listing cap.
4. **No figure reaches pass 2** (S173): the list's km stay in pass 1, and every sentence of the planner's `what` holding a digit is dropped
   whole before it is fed as *"You planned:"*; a `what` with nothing left feeds no plan line. Counted (`what_figures_dropped`).
5. **Pass 2 is main's writer, unchanged**, fed the three stops as the agentic arm feeds them (menu and pins replaced). Clues: the game's own.

**Not built:** replay of pass 1 (no tools, so no transcript; MapKit was deterministic on Paris at S185) — `--replay-plans` is refused on
this arm. Research. Pairwise distances between stops (not fed).

## Pre-registered (before the batch)

Paired with main (`seeded-default-joined-past-trim-onway-onefigure-nofigure`) on a **fresh n=12** drawn by the arm's own run, main run on
the copied `ab-anchors.json` + `itinerary-context.json` (checked byte-identical). n=12 steers.

| row | kind | bar |
|---|---|---|
| **Wrong-town vetoes** (the user's S184 definition: a named destination far enough that pinning it misses the anchor; neighbours are flavour) | **primary** | **≤ 1/12** on the arm |
| Recognisable stops named | guard | read by eye, the pair within the batch |
| Food stop present | guard | the arm not below main |
| **Games lost** (the spike's failure) | guard | ≤ 1/12, and named |
| Cost per game | guard | credits (detail fallback only) and wall clock, from the records |
| **A figure in the opener** | guard | the arm not above main (main's own rate is the baseline, counted on this batch) |
| **Position** | row | each stop's list slot (`see1`…`eat6`); S163/S169 predict the top; a count, not a bar |
| Off-list stops / undetailed stops / source mix (Wikipedia vs web) | row | counted from the record |
| The stock close | row | counted on both arms (S173) |

**Readers:** the user's, plus fresh blind subagents (vary the model). **Split by the variable** (S184): one pair per anchor, the arm vs main,
order randomised, the key kept apart; nothing the arms share is shown (they share no plan here, so the pair is the read).

## Review and smoke run (S186, before the batch)

**Adversarial review** (fresh subagent on the diff + this doc): no blocker; acted on four. A Wikipedia hit must also share a word of the
stop's name (not a category or town word), so a café beside the Eiffel Tower cannot be fed the tower; a list match by containment needs
the contained name to carry half the longer one's words (*Parc* ⊄ *Parc de la Villette Cafe*); only MapKit's `placemarkNotFound` is an
empty list, any other MapKit error is a HARNESS FAULT; a widened search keeps the near places on top and only fills after them.
**Carried, not fixed:** spelled-out distances (*"a few hundred metres"*) pass the `what` check (digits only); a web snippet that only
mentions the stop is accepted; two stops can resolve to one list line (not deduped); the blank-`what` rule also applies to `agentic-day`.

**Smoke** (Bromo + Paris from S184, a look, run twice: before and after the fixes; 3 credits each): 2/2 games, no figure in either opener.
Paris fed *Notre-Dame de Paris* (0.0 km from MapKit's *Notre-Dame Cathedral*) and *Sainte-Chapelle* from Wikipedia, *Au Vieux Paris d'Arcole*
from the web; slots `see1, see4, eat2`. Bromo widened its sights (5 km → 15 km); slots `see3, eat2, see5`, two of three undetailed.
**The first run found web markup reaching pass 2** (`# Au Vieux Paris d'Arcole Share ##`, `#Malang #IndonesiaTravel`): stripped at the
fetch (marks and hashtags only, words kept; an entity is text to the model, S123). The planner copied the list's *"(park)"* into a stop name
once (*Taman Ranu Pani (park)*); the containment match took it, and pass 2 is fed MapKit's own name.
