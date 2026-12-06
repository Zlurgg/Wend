# S117 — the near-pin channel, counted across the corpus

**Why this exists.** The S117 decoder read found 3 of 12 games narrating the wrong place, identically
across all three arms. *Do not change on one finding* and *a corpus-wide count can describe a dead
architecture* — so: count it, and break it down.

**Denominator, checked first.** 1,616 game records on disk; **697 carry fed near-pins** (the channel
starts at S88), **2,115 fed pins**. Sessions 89–117.

## 1. The distance figure is exact and it reframes the anecdote

`km` is recorded per pin, so this needs no parsing.

| | |
|---|---|
| radius | 15 km (hard — 0 pins above it) |
| median pin distance | **7.0 km** |
| pins > 10 km | 721/2115 = **34%** |
| **games whose farthest fed pin is > 10 km** | **410/603 = 68%** |
| games whose farthest fed pin is > 12 km | 300/603 = **50%** |
| median *farthest* pin, per game | **12.0 km** |

**Eastleigh's Port of Southampton is 7.8 km — below the median farthest pin.** So the failure that
produced *"I spent the day in Southampton"* is not a tail case. It is the ordinary case.

## 2. …and the distance is NOT the defect. The FRAMING is.

The near-pin channel is built for the **clue ladder**, where *fame rises with distance* is a standing
rule and the clue lead deliberately ranks by distance band. A famous landmark 12 km away is a **good
clue**.

The opener then folds those same pins into **"Things you saw and did today"** (`Prompts.kt`), and
**the pin lift is primacy** — they go FIRST, so the model builds the day around them. A 12 km pin is
correct as a clue and wrong as a lunch stop, and nothing in the prompt tells the model which it is.

That is the mechanism behind all three broken games, and it is a **feed/framing** defect that no
prompt wording and no decoder can reach:

- **Eastleigh** — 3 of 4 pins are Southampton (7.1–7.8 km) ⇒ a Southampton day.
- **San Francisco** — Pink Triangle Park (Castro) and **Lake Merritt, in Oakland, 12.7–14.9 km across
  a bay** ⇒ the model narrated *walking* between them.
- **Chicago/Far SE Side** — Fountain of Time (Hyde Park) and White City, 11.4 km.

## 3. The taxonomy admits things that are not visitable

`category` is a **curated 8-value taxonomy**, not raw Wikidata: landform, park/protected area, body of
water, religious building, monument, museum, archaeological site, tourist attraction. It has **no
liveness test and no visitability test**, and things land in an allowed bucket:

- **Every shipwreck is an `archaeological site`.** Exact count on a label-prefix match
  (`SS|MV|M/V|HMS|USS|RMS|MS|HMAS|SMS`): **42 of 2,115 fed pins = 2.0%** — `SS City of Rio de Janeiro`,
  `USS Philadelphia`, `SS Ayrfield`, `HMS Sirius`, `HMS Endeavour`, `HMS Lutine`, `M/V Material
  Service`. **A lower bound**: a wreck without a naval prefix is not caught by this.
- **`White City` is a `tourist attraction`** — an amusement park demolished in 1934. The baseline arm
  narrated *"I saw the Ferris wheel"*; the seeded arm *"the old rides still looked cool"*.

Wikidata is right in both cases — a wreck *is* an archaeological site — and the mapping is what is
wrong. **Geo-located is not visitable-today.**

## 4. An instrument that FAILED, recorded rather than published

I tried to measure *"what fraction of pins are in a different town"* using the code's own signal:
`NearPin.redactedFor` strips the anchor's name, so a same-place pin leaves residue (`"a museum in ,
England"`) while a different-town pin keeps its own name.

**It does not work, and validating it in both directions is what showed that** (S102/S103: *a new
instrument is an unread instrument*). It counts as "a different town": `Marin County` (a county),
`Franconia` (a region), `Nada-ku` (a ward of the anchor itself), `Thailand` (a country), and the bare
word `District`. Excluding every rung of the game's own ladder fixed some (`Hungary`, `British
Columbia`) and left the rest.

**So there is no different-town rate in this document**, and the 42% / 72% the broken version produced
should not be quoted from anywhere. The distance figures in §1 stand on their own and need no parsing.

## 5. What this changes

- The 3-of-12 observation is **structural, not anecdotal** — but the number that carries it is the
  distance distribution, not a town count.
- The fix direction is **not "shrink the radius"**: that would break the clue ladder, which is what the
  channel was built for. It is that the **opener must not present a 12 km pin as a stop on today's
  walk**.
- **A whole class of harness blindness**: a wrong-place opener records `leaked: []`, `ends_clean`,
  `named 0`. Every counter is green.
