# S185 — MapKit as step 0: free, bounded, and too much for the planner to look up (2026-12-09, `agentic-day`)

> Kickoff: [`session-185-kickoff`](../../plans/archive/session-185-kickoff.md). Output: [`mapkit-step0`](../../plans/mapkit-step0.md) (the cost
> table, the coverage, the spike, the arm's shape).
>
> **Done:** step 0 measured on the 12 S184 anchors; a spike feeding S184's planner a MapKit list; the arm's shape decided by the user.
> **No game code changed;** added `tools/mapkit-probe/` (three Swift probes). **52 Tavily credits** (the spike); the account not read.
>
> **Tests:** none ran (no code under test). `tools/test_totals.py`, every suite dated S183:
> ```
> androidApp:testDebugUnitTest           29 run    0 failed  2026-12-08 12:37
> game-rules:testAndroidHostTest        129 run    0 failed  2026-12-08 11:58
> generator:test                         35 run    0 failed  2026-12-08 15:58
> shared:iosSimulatorArm64Test          842 run    0 failed  2026-12-08 16:04
> shared:jvmTest                        840 run    0 failed  2026-12-08 15:58
> shared:testAndroidHostTest            857 run    0 failed  2026-12-08 15:58
>
> androidApp 29 + (shared ∪ game-rules) Android-host 986 = 1015 (the headline count)
> Native 842 · JVM 840 · generator 35 · js 0 (each separate, never added in)
> ```
>
> Next: [`session-186-kickoff`](../../plans/archive/session-186-kickoff.md): **build the MapKit arm OFF: plan from the list, harness fetches the detail.**

## Step 0 (raw in the ignored `docs/test-results/session-185/mapkit/`)

macOS 27.2.1 (26B131), Swift 6.4, a bare `swiftc` binary: **MapKit runs with no bundle, entitlement or key.**

- **The useful call is `MKLocalSearch` with a query and `regionPriority = .required`:** "things to do" gave 25 on 11/12 anchors at 5 km, the
  famous places first (Notre-Dame, Templo Mayor, Qaitbay, Poblet Monastery, Museo Francisco Villa); "restaurant" 25 on 12/12. Bromo: 3 at
  5 km, 25 at 15 km with the crater, Penanjakan and Bukit Cinta. **The region bounds the results, so S184's three wrong towns can't come back.**
- **`MKLocalPointsOfInterestRequest` is not usable:** the ~50 nearest within ~100 m (ATMs, hairdressers), and it failed on Bromo.
- **`MKReverseGeocodingRequest` names the pin finely** on 12/12 (Bromo → *Bromo Tengger Semeru National Park*, Paris → *Paris*): the finer
  `where()` the kickoff carried, for free.
- **Throttle: 50 calls, then `loadingThrottled`;** recovered 42 s after the first refusal, then 31 more ⇒ about 50 a minute, rolling. Keyed
  on the **executable**: a fresh run of the throttled binary stayed refused, a differently named one started clean. A game needs 3–4 calls.
- **Latency:** reverse 120–190 ms, search 240–980 ms, ETA 65–520 ms. **Deterministic:** Paris repeated came back identical.
- **Gaps:** no opening hours (no public API); transit gives an ETA only, on 5/12, and `calculate()` for transit fails everywhere (no
  steps); Yerevan has no directions at all.
- **Licensing:** the Apple Maps terms bar storing map data beyond temporary caching, and derived databases. The user: **parked; see if it
  works first.** Tavily has the same shape (the rights are the pages' owners'), and crediting covers neither.

**Verdict: yes, MapKit as the bench arm's place source.**

## The spike (raw in the ignored `docs/test-results/session-185/spike/`)

S184's 12 agentic pass-1 requests, unchanged (seeds, decoder, `where()`, weather, web tools, cap 8), with the MapKit list appended to the
user line (top 10 "things to do" + top 6 "restaurant", *"- Name (category), 0.3 km south"*). A look on the S184 anchors, not a read.

| | S184 agentic | + MapKit list |
|---|---|---|
| wrong town | 3 of 12 | **0 of 7** returned |
| lost | 0 | **5 of 12**, context window (8,192) |

**Why it lost games:** 16 named places to look up, and **the cap is text, so it does not stop the session**: 85 calls on Dunedin, mostly
one page re-fetched, until the window filled. Also seen: plans off the top of the list (Paris items 1 and 3, Alexandria 1 and 2); distance
figures copied into the plan (*"located 0.2 km southeast"*); one-word plans (*"landmark"*); Ixtapa's *Parque Lineal* researched as one in
Nuevo León.

## The user's calls (S185)

- **Licensing waits** until the arm works ("lets see if it even works 1st").
- **Three stops is not the limit** (the user asked); the window is, and the open lookups filled it.
- **The arm's shape:** the model plans from the MapKit list with **no lookup tools**; the harness fetches detail for the three stops it
  chose; pass 2 is main's writer, unchanged; distances never reach pass 2. Built next session.

## Rule added

- **A cap that answers in text is not a cap** (tuning-rules; derivation in `lessons.md`).

## Carried

- From S184: the Tokyo `REPLAY MISMATCH` printing identical lists; pass 1's page grab feeding page structure and addresses.
- The position effect on a MapKit list (MapKit's relevance order becomes the plan): a row on the arm, not a fix.
- Pairwise distances between places (the S184 architecture asks for them): not fed in the spike; the S186 build decides.
