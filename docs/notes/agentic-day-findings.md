# The `agentic-day` branch: what it found (S177–S189)

> Written S189, for the merge (the user decides it; S188's call: **most of it kept OFF and separate from main's method so it can be
> built on**; MapKit kept as an iOS idea). Branch cut at S178; main has nothing the branch lacks, so a merge is a fast-forward.
> Evidence lives in the plan docs this summarises: [`agentic-day-probe`](../plans/agentic-day-probe.md) (S177–S184),
> [`mapkit-step0`](../plans/mapkit-step0.md) / [`mapkit-arm`](../plans/mapkit-arm.md) (S185–S186),
> [`agentic-open`](../plans/agentic-open.md) (S187), [`pin-variety`](../plans/pin-variety.md) (S188–S189). Every number here is
> quoted from those; n=12 throughout, so each answer **steers**, none concludes.

## The question, and the answer

**Can Apple's on-device model, given tools or a list instead of main's Wikivoyage menu, build a better day out for Pip?**

**Not better; about as good where the input is good, and worse where it is not.** Every arm was paired against main's Apple
default on fresh anchors, and main won or tied the story read each time except once (MapKit, which cannot ship to the web game).
What the arms showed is where a day's quality comes from: **the input, and its order — not the agent.** The model plans from the
top of whatever list it is handed, invents when the list is empty, and has no sense of distance unless the input carries it.

| arm (session) | what it was | vs main, blind story read | wrong town (arm / main) | the finding |
|---|---|---|---|---|
| `agentic-day` (+`-research`) (S178–S184) | the model plans a day from the place name with web search, fetch, `where()`; optional research pass per stop | readers 8–4 and 10–2 to main; 5–4 without vetoes; the user: not definite | **3/12** / 0 | about as good, not better, and **it reaches**: the vetoes trace to no sense of distance (an admin name widening a query, a source placing sights outside the city, a park pin resolving to the province). Research added nothing visible (5–3–2, 5–4–1). |
| MapKit list (S185–S186) | a region-bounded `MKLocalSearch` list, pass 1 with no tools, the harness fetches each stop's detail | **9 of 12 to the arm** on both readers | **0/12** / 3/12 | the one win, and not attributable: 28 of 36 stops were MapKit's top two sights and top restaurant; every arm defect came through the web fallback. **MapKit cannot feed the web game** (licensing). |
| `agentic-open` (S187) | Wikidata near-pins + OSM-bounded food research inside 5 km; `-planner` and `-position` | 8 and 9 of 11 to main | 1 (a stop invented off an empty list) / 0 | open data off the wiki loses where the wiki is; on random land pins 3 of 12 made a game and **none was playable** (mostly hamlets with nothing inside 5 km). |
| `pin-variety` (S188–S189) | a moved search centre per game: main's menu ordered nearest-first, the open arm's sights at the centre | main 7–5 and 9–3 to the **fixed** pin | 1 / 1 (Edelény, a district article) | variety bought with the story: main's stop overlap 0.38 → 0.25, but nearest-first trades the landmark head for a shop or café (Hiroshima: *Costco*, *Round One*). The sampler alone already varies a game (0.38, not ~1.0). |

## What carries (arm-independent; the evidence is in the plan docs)

1. **A list tool is a list: the agent is the list's order** (S177 2b, 16 of 16; S186, 28 of 36 stops from the top three; S187, the
   planner planned `see1, see2, eat1` wherever it had a choice). An agent given a ranked list adds nothing a position picker does not.
2. **Given nothing, it invents** (S187: 6 off-list stops, all on the 3 empty lists; its one wrong-town veto was one of them). An
   empty list is where a planner's defects come from, so list size is the row to read first.
3. **Wrong town is an input limit, not a knowledge one** (S184): the model reaches 15–300 km when the query, the source or the
   geocode widens. A list bounded by distance removed it (MapKit 0/12); main's own 0–3/12 is a draw property of its fame-ranked
   near-pins (S186), and S189's far centre on a district article repeats it.
4. **The food stop is the hard stop** (S178: made up 7 of 8; S181: 0 of 8 named; S187: research a real local pick 3 of 11, with 3
   false name joins on generic OSM names *City*, *Central*, *The Mission*). Main's article listings remain the best food source we have.
5. **Ordering is the lever on main's feed, and fame is what it must keep** (S169/S170, again at S189): the model plans from the head;
   any reorder that pushes the article's landmarks down reads as mush.
6. **Main is a stronger baseline than it looks:** title-seeded menu, sampled writer, fame-ranked near-pins. It won the story read
   against all four directions except the one source (MapKit) we cannot use on the web.

**Methodology found on the way** (rules already in CLAUDE.md, derivations in `lessons.md`): a blind read leaks through any stage the
arms share, so split it by the variable (S184); a request string is not the instrument — the schema forced three stops under an
*open* line (S181); guard a count from both sides — the open count "won" by planning one stop (S181); a control row's job is to come
back identical (S189: 28 of 36 open-arm rows byte-identical, so the pair isolated the sights).

## What a merge brings into main

**Defaults untouched:** no change to `APPLE_DEFAULT` or `ArmRails.DEFAULT`; every arm is a switch that is OFF on both routes, and
`pinCentre` off is pinned byte-identical by a test.

**The one change on main's own path:** `rungSentences` no longer ends a sentence at a list number (*"…October. 2."*, `UpperRung.kt`,
S183). Corpus diff at the time: 20 of 15,691 descriptions moved, 4 dangling list numbers gone, 0 new fragments. Everything else
(`properNames`'s weekday fix included) is inside the agentic code. The near-pin query also returns each pin's coordinates (`?loc`);
ranking unchanged.

**The OFF arms and their code, after S190** (`shared/…/game/agentic/`: `DayFeed.kt`, `AgenticDay.kt`, `ListDay.kt`, `OpenDay.kt`;
`harness`: `OpenData.kt` (it carries the coverage pin's `OpenPin`, which `Anchor` holds, so it stays out of `agentic`),
`OverpassClient.kt`, `ReverseGeocoder.kt`, `PinVariety.kt`): `agentic-mapkit`, `agentic-open-position`, `pin-centre`,
`agentic-open-position-pin-centre`. **They meet main at one point:** `GameSession(dayFeed: DayFeed? = null)`, built by
`dayFeedFor(rails, …)` in `buildGameSession`; null is main, and `GameSession` reads no `ArmRails.agentic*` flag. The two touchpoints
outside it are main's own: `WikivoyageFetcher` refuses a coverage pin and orders from a centre when `pinCentre` is on
(`menuOrdersFromCentre`, on the factory side in `GameEngine`).

**Tools:** `fm-writer` gained pass 1 (tools: web / wiki / none), `research`, `replay`, and one-shot `harness` fetches (MapKit, wiki,
web); `tools/mapkit-probe/`; `tools/draw_land_pins.py` (ocean mask, then Nominatim); `wend-gen` subcommands `settle-pins`,
`vary-pins`, `pin-probe`, plus `--pair-with` and `--credit-ceiling`. (`plan-spike`, `stop-distance`, `hit-count` and
`--replay-plans` were dropped with the web planner at S190; `fm-writer`'s `web`/`wiki` sets and `replay` are kept, unused.)

**Cost of the probe:** Tavily is the only billed input; the account read **290 of 1,000** after S189 (December). MapKit is free
(~50 calls a minute per executable). Nothing else is billed.

## Decided (user, S189)

1. **Merge as a fast-forward, every arm OFF.**
2. **One seam:** the arms move behind one `DayFeed` so main's method reads without them.
3. **Keep warm a travel-style arm on both platforms:** iOS on MapKit's list (`agentic-mapkit`), Android the same arm with an
   alternative place source (unchosen). The planner-as-product question stays parked.
4. **Drop before the merge:** the web planner (`agentic-day`, `agentic-day-research`) and `agentic-open-planner`.

The work is planned in [`agentic-seam`](../plans/agentic-seam.md) and **built at S190**: decision 4 dropped the three arms
(`f600fb9`), decision 2 put the rest behind `DayFeed` (`4296fd9`), and decision 3's shape is the list arm's `PlaceSource` (`list`,
`detail`): `MapKitPlaceSource` holds the MapKit specifics, so an Android source is a second implementation, not a fork. Exonerated
by differential: 12 rows each of main and `agentic-open-position` on S189's frozen inputs, byte-identical after each step; the
MapKit arm by replaying the pre-refactor smoke game's own recorded calls and plan (`ListDayReplay`), byte-identical, since the
live smoke after moved with MapKit itself (`docs/test-results/session-190/`). Pin variety stays OFF; if it comes
back, the read points at ordering within fame, not nearest-first, and a centre cap for district-sized articles. Neither is earned.
