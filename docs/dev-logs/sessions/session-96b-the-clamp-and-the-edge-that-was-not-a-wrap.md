# Session 96b — the clamp, and the edge that was not a wrap

> S96 part 2: the on-device camera check S96 ran out of session to do, and what it found. Kickoff:
> [`session-96b-kickoff`](../../plans/archive/session-96b-kickoff.md). Session it continues:
> [`session-96`](session-96-the-camera-and-the-four-findings.md).
>
> **344 tests green** (was 341 at handoff). Everything ran on the emulator's CPU tier — which does not
> matter here, because every measurement in this session is geometry, and geometry is device-independent.
>
> Evidence: `docs/test-results/session-96b/` — four hand-played games, a ten-game ladder batch with its
> read, and the 26-country box probe with its script and raw data.

---

## The headline: the artefact test was looking at the wrong axis

S96 decided that a country's own bounding box is the camera's frame, rejected only when it is an
*artefact* rather than a description, and defined artefact as **`east − west ≥ 300°`** — a box so wide
it must be an antimeridian wrap. That test is correct about what it tests. It is also blind to half
the problem, and ten minutes with a real device found the half it was blind to.

**Fourth game of the check, Norway:**

```
Ladder for Trondheim: COUNTRY(Norway) → TOWN(Trondheim) — country area 385207 km²,
frame the whole unit — GeoBounds(south=-54.654, north=81.028, west=-9.685, east=34.689)
```

It reported **whole unit**, and it framed **pole to pole**. The box runs from Bouvet Island at 54°S in
the South Atlantic to Svalbard at 81°N — 135.7° of latitude, **15,061 km tall**, **187× the country's
own area**, against a mainland that is 13° of it. Norway occupied about a tenth of the screen height.

Its width is **44.4°**. Perfectly honest. A longitude test could never see it.

**The four games, in full:**

| game | frame | verdict |
|---|---|---|
| Adelaide (Australia) | whole unit, 46.2° × 96.0° | inflated, not caught |
| Omaha (USA) | bulk only — the square fallback | correct |
| Munich (Germany) | whole unit, 7.8° × 9.2° | **the rule working**, 1.6× its area |
| **Trondheim (Norway)** | **whole unit, 135.7° × 44.4°** | **pole to pole** |

Germany is the case that shows the design is right; Norway is the case that shows the *test* was wrong.

---

## The probe: one absolute number separates a country from its territories

Before picking a fix — S96's own hardest-won rule, which went 3-for-4 against its kickoff — 26
countries were reverse-geocoded at the same coarse zoom the camera's own lookup uses, and each box
edge measured from the centroid that same call returns.

| country | worst edge | what is out there |
|---|---:|---|
| New Zealand | 29,254 km | the Chathams, east of the dateline |
| United States | 23,922 | the Aleutians |
| France | 13,748 | French Polynesia |
| Russia | 13,182 | Chukotka |
| **Norway** | **12,855** | **Bouvet Island** |
| Australia | 6,300 | Heard Island |
| **Netherlands** | **5,159** | **Bonaire** |
| Chile | 3,620 | Easter Island |
| — the gap — | | |
| **China** | **3,239** | nothing. China is that wide. |
| Canada · Brazil · Indonesia | 2,565–2,989 | real |
| South Africa · Portugal | 2,001–2,038 | Prince Edward, the Azores |
| India · Japan · Ecuador | 1,425–1,923 | real, real, Galápagos |
| Spain … Luxembourg | ≤1,320 | real |

Every artefact is **≥3,620 km** and every honest extent **≤3,239 km**.

**Three things the probe found that no game had:**

- **The Netherlands has been broken the whole time.** 77° wide, 5,159 km west to Bonaire, for a country
  ~300 km across. No game had drawn it.
- **The wrap set is four countries, not two.** New Zealand (358.4°) and Russia (360°) join the USA and
  France. CLAUDE.md named two.
- **Australia's box was never honest.** CLAUDE.md recorded "Australia's 96° and China's 61° are honest".
  China's is. Australia's is 6,300 km of Heard Island — and the *same file* three paragraphs earlier
  listed Australia's 9,015 km E–W as evidence of an artefact. A contradiction inside one document,
  which is the failure mode the workflow notes already warn about.

**Why an absolute distance and not a multiple of `sqrt(area)`.** Because no multiple exists: to contain
itself Germany needs ~0.8× and **Palau ~14×**, Palau being 466 km² of land scattered over a 590 km
archipelago. In absolute km they never compete — Palau's worst edge is **336 km**, far under any clamp.
This is the same fact that killed the `sqrt(area)` square at S96, arriving from the other direction.

---

## The build: clamp, don't reject

```kotlin
private fun GeoBounds.clampedAround(centre: GeoPoint): GeoBounds {
    val limit = frameBox(centre.lat, centre.lng, MAX_FRAME_EDGE_KM * 2.0)
    return GeoBounds(south = max(south, limit.south), north = min(north, limit.north),
                     west  = max(west,  limit.west),  east  = min(east,  limit.east))
}
private const val MAX_FRAME_EDGE_KM = 3_400.0   // mid-gap: 3,239 (China) … 3,620 (Chile)
```

**Clamping beats rejecting because it keeps the *shape*, and shape is exactly what a square gets wrong.**
Chile clamped keeps its whole 4,300 km ribbon and loses only Easter Island; Chile rejected-to-a-square
stops 1,700 km short of Atacama. The `1.8 × sqrt(area)` square survives only for a box that is
**missing**, which was always its honest job.

It also subsumes the wrap case for free — a wrapped box has enormous edges by definition — so the
300° test is deleted rather than supplemented.

### What it knowingly does not fix

- **Norway stays loose.** Svalbard is genuinely Norway and genuinely playable (Longyearbyen), 2,206 km
  north, so any clamp that keeps it leaves as much empty sea to the south: ~5,700 km tall against a
  1,460 km mainland. Bounded, not fitted.
- **Australia keeps two artefact edges.** Heard Island west (6,300 km) clamps; **Macquarie south at
  3,391 and Norfolk east at 3,373 survive**, 9 km and 27 km under the threshold. Lowering the constant
  does not rescue them — the clamp pulls an edge back *to* R, so 3,391 → 3,300 moves the frame 91 km.
  Cutting Macquarie needs R ≈ 2,100, mainland Australia's own southern reach, which would take 1,100 km
  off China. **⇒ the ranking in the probe is per COUNTRY, not per EDGE**, and the first batch is what
  made that distinction concrete.
- **Three sub-threshold artefacts are structurally unreachable** — the Azores (2,001), Prince Edward
  (2,038), the Galápagos (1,425) all sit *below* China's honest 3,239. Taiwan joins them at ~1,473 km
  (Taiping Island in the Spratlys), and is the worst of the set.
- **The USA is slightly looser than before** — the clamp gives it 3,400 km on every edge where S96's
  square gave 2,822. A known, accepted cost of one uniform rule.

**All of this was accepted explicitly (user):** the frame is a hint, the country is *named in the chat
beside it*, and the worst a loose frame costs is **a wasted guess and a clue round to re-point the
player**. The same argument already covered the Réunion-under-France residual; this session generalised
it. It is what stopped the tuning.

---

## The batch: every pre-registered check passed

Ten games, scripted auto-player, fresh random draw.

| | S95 | S96b | |
|---|---|---|---|
| `GAVE_UP` | 2/10 | **0** | the script scaling reached the script |
| `chain_degraded` | 1/10 (Baku) | **0** | the zoom-8 fallback holds |
| camera fired | unmeasurable | **10/10** | no centre-only, no unframed |
| **guesses/game median** | **6** | **6** | unchanged |
| **wins** | **5/10** | **5/10** | unchanged |

The last two are the pre-registered risk carried from S95, and the reason a whole S95 batch was thrown
away: the bullseye shrinking in small countries makes those games *harder*, so a jump in wins would
have meant the harness was manufacturing them again. Neither moved.

**The bullseye scaling is visible and visibly costs something.** Alishan won on a **9.5 km** bullseye
(Taiwan, 36,193 km²); Budaörs reached 30 km twice against a **15.2 km** one (Hungary, 93,011 km²) and
ran out. That is the intended trade, observed.

**Camera: `whole-unit 5 · bulk-only 5 · centre-only 0 · unframed 0`.** The kickoff predicted bulk-only
"on US and French games only" and got five — Australia, USA ×2, Russia, France. **That is the fix, not
a miss**: Australia would have framed whole under the old test. Russia clamped from a 360° box to a
sane `41.2…82.1N, 26.1…169.4E`.

**The refusal path was finally exercised.** Four refusals, all in Staraya Russa, all correct — Belarus,
Latvia, Sweden, Finland, each pinned after Russia was established. The hand-played games never hit it.

**One harness limit for the S98 playtest, not a bug.** The scripted player oscillates at the town rung
— Budaörs 30 → 57 → **30**, Paris 51 → 152 → **51**, San Francisco 67 → 199 → **67** — re-pinning its
first guess as its third. So `OUT_OF_GUESSES` at the town rung is partly an artefact of the script
rather than a read on difficulty.

---

## The reader was reporting a clean result on data it could not read

`read_ladder.py` scored two records as `centre-only`. They were **26-August records** written before the
frame field existed, left on the device from S96's own run. The reader had an `unframeable` bucket for
exactly this and it did not fire, because the discriminator was `centre_lat` — a key those records
carry.

**The honest discriminator is the `frame` key itself.** A build with the feature always writes it,
explicitly `null` when the camera had nothing to fit; a build without it omits the key entirely. So the
two states *are* distinguishable on disk with no schema change, and the reader was simply asking the
wrong question. Fixed; both records now read `UNREAD, not absent`, and the CAMERA tally is honest.

This is the second time in three sessions that this reader has been the thing that caught — or nearly
missed — a result. It is worth the maintenance.

---

## Standing rules this session earned

- **A threshold that separates a corpus by each item's WORST case does not separate every case.**
  Australia's worst edge clamped and two others survived under it. The ranking was per country; the
  behaviour is per edge.
- **A test is blind along every axis it does not measure.** `east − west ≥ 300°` is a true statement
  about wraps and says nothing about latitude, which is where Norway's problem was. The fix was not a
  better threshold on the same axis but a measure that has no axis at all — distance from the centre.
- **Bounding is not fitting, and bounding may be enough.** The clamp does not make Norway's or the
  Netherlands' frame good. It makes them finite. Given that the country is named in the chat, finite
  is the requirement and good was never the requirement — which is what let this stop.

## Carried

- **Nobody has watched the clamped frame render.** The batch proves the camera fired and what box it
  received; the original bug was found by a human looking at a map, and no human has looked at a map
  since the fix. One Norway game would close it.
- **The Réunion residual is unchanged** — France's clamped frame reaches 16.0°N, so an overseas answer
  under a globe-spanning country is still off screen. Inherent: consulting the answer to fix it *is*
  the leak.
- **The bands still scale to the country, not the region** (S94's caveat) — fixed by the S99 upper-rung
  fetch, deliberately untouched because it moves what every band means.
