# MapKit as the place source: step 0 (S185, branch `agentic-day`)

> The kickoff's step 0 ([`session-185-kickoff`](archive/session-185-kickoff.md)): does MapKit run where the generator runs, what it costs,
> what it covers. Probe: [`tools/mapkit-probe/`](../../tools/mapkit-probe/) (`mkprobe`, `burst`, `recover`). Raw output in the
> ignored `docs/test-results/session-185/mapkit/`. macOS 27.2.1 (26B131), Swift 6.4, run on the 12 S184 anchors.

## Verdict: yes for the bench arm, with four limits

MapKit runs from a bare `swiftc` binary (no app bundle, entitlement or key) and answers the S184 diagnosis directly: the search is
**bounded by the region you give it**, so Ijen, Trowulan and Jericoacoara can't come back; every result has coordinates, so km and
bearing come free; and reverse geocoding names the pin finely (Bromo comes back as *Bromo Tengger Semeru National Park*, Paris as
*Paris*, not *Ile-de-France*).

## Cost table

| row | measured |
|---|---|
| **Money** | none: no key, no account, no quota page |
| **Throttle** | **50 calls, then `loadingThrottled` (GEOError −3)**; recovered 42 s after the first refusal, then 31 more went through ⇒ a rolling window of about **50 per minute**. Keyed on the **executable**, not the run: a fresh `burst` process stayed throttled while a differently named binary started clean |
| **Latency** | reverse geocode 120–190 ms · search 240–980 ms · ETA 65–520 ms (all well under the writer's decode time) |
| **Per game** | 1 reverse + 2 searches (`things to do`, `restaurant`) + 1 wider retry where sparse ≈ **3–4 calls**; distances between places from coordinates (no call); ETAs optional, 2–3 a day. A 12-game batch ≈ 70 calls over 15+ min ⇒ **never near the limit** |
| **Determinism** | Paris repeated: both searches came back **identical** in order and content (replay stays an option, not a necessity) |
| **Engineering** | Swift inside `fm-writer`, the same process as the planner: a pre-fetch to feed pass 1 or a `places` tool, ~100 lines. **No Kotlin twin is needed for the bench**; the iOS app would call the same API |

## Coverage (12 anchors, 5 km radius)

| call | result |
|---|---|
| `MKLocalSearch` "things to do", `regionPriority = .required` | **25 results on 11/12**, the famous ones first: Notre-Dame and Sainte-Chapelle; Templo Mayor and Palacio Nacional; Qaitbay and Kom El Shoqafa; Poblet Monastery; Museo Francisco Villa (Parral). **Bromo: 3 at 5 km, 25 at 15 km**, including the crater, Penanjakan and Bukit Cinta |
| "restaurant" | 25 on 12/12, named local places (El Cardenal, Dolmama, Warung Nasi Gunung Semeru), with the odd McDonald's |
| `MKLocalPointsOfInterestRequest` (category, near a point) | **Not usable:** returns the ~50 nearest within ~100 m (ATMs, translators, hairdressers) and **failed outright on Bromo** (code 4). Use the text search |
| Reverse geocode (`MKReverseGeocodingRequest`) | 12/12: a park, square or street name, with *city, region, country* |
| ETA walk / drive | 11/12; **Yerevan: no directions at all** (code 4) |
| ETA transit | 5/12 (Dunedin, Tokyo, Paris, Mexico City, Shimonoseki; Poblet returned a walking-length figure) |

## The four limits

1. **No opening hours.** No public property on `MKMapItem` (an Apple DTS answer, March 2026); `planner-feasibility` §3's fallback
   applies: "doable" means distances and walk/drive times, and "probably open".
2. **Transit gives an ETA only, and only in some regions.** `calculate()` for transit fails everywhere (code 5): no steps.
3. **A fixed radius is wrong for rural pins.** 5 km is right for a city and gives Bromo 3 results. Widen the radius when the first
   search comes back sparse. That's a rule on the result count, not a list of places.
4. **Licensing (not legal advice).** The Apple Maps Service terms bar storing map data beyond temporary performance caching, and bar
   derived databases. Running it **at play time in an iOS app** is the intended use. The **bench** keeps tool calls verbatim in records
   for replay, and the **public demo** publishes stories built from that data: the same kind of question Tavily raised, smaller but
   not zero. **The user decides** before anything from this arm reaches the public site.

## The spike: does a MapKit list fix the reach? (S185, a look, not a read)

S184's 12 agentic pass-1 requests, unchanged (same seeds, decoder, `where()`, weather, web tools, cap 8), with the MapKit list appended
to the user line: the top 10 "things to do" and the top 6 "restaurant" results, each as *"- Name (category), 0.3 km south"*, at 5 km
(Bromo at 15 km). Records in the ignored `docs/test-results/session-185/spike/`. 52 Tavily credits.

- **Wrong town: 0 of the 7 plans that came back** (S184's arm: 3 of 12). Every stop is on the list and within ~1 km.
- **Lost: 5 of 12 to the context window** (Bromo, Dunedin, Fortaleza, Mexico City, Poblet; S184's pass 1 lost 0). The list gives the
  model 16 things to look up, it looks up each one, and **the cap doesn't stop it**: the cap's answer is text, so it keeps calling (85
  calls on Dunedin, mostly the same page re-fetched) until the 8,192-token window is full.
- **Position:** the plans come off the top of the list (Paris items 1, 3 and food 2; Alexandria 1, 2; Shimonoseki 1, 3), as S163/S169
  predicted.
- **Defects the arm would carry:** a figure from the list recited into the plan (*"located 0.2 km southeast"*: Yerevan, Ixtapa),
  which becomes Pip's *"You planned:"* line (S173); one-word plans (*"landmark"*, *"Eat"*); a stop researched in the wrong town
  (Ixtapa's *Parque Lineal* looked up as one in Escobedo, Nuevo León).

## The arm's shape (decided, user, S185)

**The model plans from the list alone; the harness fetches the detail.** Pass 1 gets the MapKit list (names, categories, km and
direction) and **no lookup tools**, so its window holds only the prompt and the list. The harness then fetches detail for the three
stops it chose (Wikipedia as main does, or a web lookup), and pass 2 (main's writer, unchanged) writes from that. Three stops stay:
the count wasn't the cause, the open lookups were. **Distances never reach pass 2:** a figure in a fed block gets recited (S173), and
the spike's plans already copied *"0.2 km southeast"*. Build it OFF and pre-register it per the kickoff (primary: wrong town ≤ 1/12
paired with main on a fresh n=12; guards: recognisable stops, food stop, lost games, cost), and name the position effect below as a
row. **Next session (S186).**

## A design risk for the arm (not step 0's to settle)

The architecture feeds pass 1 a list. Two standing rules apply to that: **a tool that returns a list is a list** (S177), and **on Apple
the order of the feed plans the day, from the top** (S163/S169). MapKit's order is relevance, so a position-picking planner would plan
*Notre-Dame, Point Zéro, Tour Saint-Jacques*: famous and close, but MapKit's choice, not the model's. That might be acceptable (the
primary row is wrong town, and position picking off a bounded list can't produce one), but the arm should name this, and keep the
order control in mind, before the batch.
