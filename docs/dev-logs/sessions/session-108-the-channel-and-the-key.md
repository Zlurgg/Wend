# S108 — the channel, and the key

**2026-09-02.** Built the image channel, which had slipped four sessions. It shipped, met a player
once, and worked. Then a question from the user — *are we putting images at all levels?* — turned up
a defect in what had just shipped, and behind it the finding the session is named for: **the supply
figure this whole arc has been designing around is measured on a denominator the channel no longer
runs on.**

**506 tests** (was 485). One device batch (30 clue-only games), three played games, four host-side
probes, two new tools.

---

## 1. The unit channel shipped — and the pick is not a lookup

**`UnitImage.kt`, `UpperRungFetcher.unitImage`, `GameState.rungImage`.** At the COUNTRY and REGION
rungs, an image that is distinctive of the unit — a flag — served as a clue. It costs no model call,
so it has none of the generation defects S100–S107 spent themselves on, and by our own leak rule
([[feedback-answer-leak-definition]]) recognising a flag **is** knowledge: the same class as
Louisiana crawfish or poutine.

### The trap S103's probe could not see

S103 measured *whether* a unit has a flag and answered **94% at admin-1**. It asked SPARQL, and
`wdt:P41` is the **truthy** predicate — it flattens rank and qualifiers away and returns one row per
value. That is the right shape for a coverage count and the wrong shape for a **selection** rule:

> **Q183 (Germany) carries SEVEN P41 statements.** One is `preferred` — the current flag. Six carry
> P582 (end time), and one of those is **`Flag of Germany (1935-1945).svg`**.

`tools/probe_unit_flag.py` measured the pick over the **86 corpus units that resolve**. Three get a
different flag from a first-statement read than from the rank + historical filter — and one is the
**United States at 98 draws**, whose first statement is the 49-star `Flag of the United States
(1959–1960).svg`. So without the filter, roughly a third of games fly a wrong flag and one country
flies a swastika.

**The filter is the one the app already had.** `SUBNATIONAL_QUALIFIERS` — P1001, P518, **P582** — was
written for the official-language rail at S51 and is reused unchanged, because *a former flag is a
former value* is the same fact P582 already encodes for a former language. After it the pick is
unique for **83 of 86**; the exception is Novgorod Oblast, which carries its own flag twice, and the
survivor count goes on the record so a read can see the rule **choosing** rather than resolving.

### The width parameter is the whole channel

Most flags on Commons are SVG and Coil has no SVG decoder wired up. `Special:FilePath` serves the
original bytes — `image/svg+xml` — unless `?width=` is given, in which case it serves a rasterised
PNG. **Without the width this channel fails silently and completely**: an empty bubble, a Coil error
in a log nobody reads, and every text counter reporting a clean pass because none of them has
anything to scan. The probe checked all **161 picked files: 161 rasterise.**

### Verified against the live path, not only against fakes

The unit test suite runs on hand-built statement shapes. Separately, sixteen Wikivoyage articles were
put through the app's own resolve — `pageWikidataId` on the article → the place's own Wikidata item →
the pick — and **14 of 16 yielded an image**. `Washington (state)` resolves to **Q1223**, the state,
which is the disambiguation class S103's name-based probe had to hedge (*Tierra del Fuego* matches an
archipelago). Three picks were eyeballed: US, Canada, Australia — all the correct current flags,
despite two of them being named `(Pantone)` and `(converted)`.

## 2. Placement, and the empty slot nobody had noticed

The kickoff asked for the flag *"instead of the text clue some of the time"*. Reading the code
changed the question:

> **An upper rung serves at most ONE clue.** `buildUpperRungCluePool` returns one pool and then
> refuses to regenerate (`alreadyServed`), so a rung with three guesses in it speaks **once** and is
> silent for the other two misses.

So nothing has to be displaced. The rule shipped is the plan's own two recommended shapes, unioned —
the **degrade path** (a rung with no article queues no text clue, so the image is its first and only
one) and **by guess index** (where the article cleared, the image is the second clue, matching the
high-resolution-so-late argument). The plan's third shape — displacing a working text clue by seed —
is the one it calls weakest, and nothing does it.

Mechanically it is one line: the per-rung queue is a FIFO, so pushing the image after the text clues
**is** "text first, image last".

**The correction that came later:** there are **two** servable slots per rung, not three. On the
third miss `resolveGuess` runs `revealAndAdvance` (or `endGame` at the last rung) **before**
`serveRungClueIfDue`. So the flag's entire value window is the rung's last guess — it either converts
a would-be *revealed* advance into an *earned* one, or it changes nothing, because the rung was about
to be conceded anyway.

## 3. The batch: 42/42, and the channel's own argument got no opportunity

30 clue-only games, 42 upper rungs.

| | |
|---|---|
| supply on the shipping path | **42/42**, all on P41; the pick unique 42/42 |
| the text channel | **undisturbed** — 42 text clues, denominators of 42 not 84, recitation 52% (inside S107's 55–60% band), welds 0, residue 2/42, leaks 0 |
| **rungs that were silent** | **0 of 42** |

That last row is the finding. The case for building this channel was *"it speaks where the rung is
silent"* — S100's 5-of-27 thin admin-1 units. **Every rung that got a flag already had a text clue.**
So the arrow-only argument remains **projected, not observed**, and now with 42 rungs of evidence
that it is rare in this corpus rather than merely untested. What the channel did, 42 times out of 42,
was add the game's highest-resolution clue to a rung that already spoke — which is the *"resolves it
too fast"* risk with nothing diluting it.

### Two instrument defects, found by the first real batch

- **The repeat detector could not tell two games apart.** It printed *"the same file served twice in
  one game: Bangkok/Yaowarat and Phahurat"*. The batch drew that anchor **twice** —
  `anchorPicker.pick` only avoids the immediately-previous label — and the key was the anchor
  **label**, which is not a game identifier. Re-keyed on `session_id`; the placement join had the
  same latent fault.
- **`clue index` printed `{None: 42}`.** A clue-only batch serves nothing to anybody, so a dict of
  Nones read as a measured distribution of a field that was never written. It says UNREAD now and
  names the played game as what fills it.

And one thing the reader now refuses to claim: **the P94/P237 fallback is UNEXERCISED, not proven.**
All 42 answered on P41, and *"no P94 row"* is what a working fallback and a broken one both look like
on disk (S106).

## 4. The played games — the first flag to reach a player

Three games, two records. The third was abandoned, so it never reached disk; its evidence is a
logcat slice in `docs/test-results/session-108/played/`.

| game | ladder | what happened | flag reached the player? |
|---|---|---|---|
| Pyeongtaek | C→T | one country miss, then guess 2 **cleared** the country | no |
| Bouzigues | C→T | **BULLSEYE on guess 1** | no — no clue of any kind |
| Emmaville | C→R→T | deliberately missed twice at COUNTRY | **YES** |

```
15:03:26  Guess 6: FROZEN 10203 km   rung=0/2 COUNTRY   spent 2/3
15:03:28  PostcardImage: loaded: .../Flag%20of%20Australia%20(converted).svg?width=640
15:03:36  Guess 7: COLD 1744 km      ADVANCED → 1
```

Two seconds after the second country miss the flag rendered, and **the next guess earned the rung**.
Read it as **n=1 with the player knowing the answer** — what is confirmed is the *ladder mechanics*,
not that a flag teaches anybody anything. The load-bearing half is that **`?width=` rasterised for
Coil on the real client**, which was the channel's silent-failure risk.

The other two games are the placement's real cost rather than a defect: the flag needs **two misses at
one rung**, and both cleared the country faster. Over the 12 human-played games in the whole corpus,
10 would have reached it.

## 5. The defect the user's question found

*"What about clues inside of countries or other images not flags?"*

Answering it properly meant enumerating **every image-valued property by DATATYPE** on the corpus's
86 unit entities, rather than asking which have a value. That found the third rung of the degrade
chain shipped that morning to be dead code:

> **P237 is `wikibase-item` in 62 of 62 corpus cases.** Germany's is Q133018 — an item *describing*
> the seal, not a file. A string read of it is always null, so `P41 → P94 → P237` was really
> `P41 → P94 → nothing`, wearing three rungs.

Replaced with **P158 seal image**, which carries a filename and is on 58% of admin-1 units. **It
buys no coverage** — the third rung rescues 0 either way, because P94 already reaches everything —
so this is a rung that *can* fire replacing one that cannot, and the doc says so rather than showing
a green number. **The batch could not have caught it**: all 42 answered on P41, so the fallback was
never exercised.

The same enumeration disqualified most of the rest. **P242 locator map (100%/96%)** and the relief,
detail, satellite and nighttime images are the unit's **outline** — not leak-by-fame, which we
accept, but *the answer as a diagram*. **P1766 place name sign** is a photograph of a sign bearing
the name. **P443 pronunciation audio** is someone saying it.

**The one that survives is P948 page banner, at 100% of both COUNTRY and REGION** — a wide
characteristic photo (Thailand's is Railay Beach: limestone karst, longtail boats, turquoise water).
It is a different *kind* of clue from a flag, and the difference is exactly this batch's weakness: a
flag is **knowledge-gated** — you know it or you don't, and Iowa's would not have saved the S106
player — where a banner is **derivable**. Left unbuilt: one finding, and the flag had not met a
player yet.

## 6. The town rung, and the key that moved three times

The user then settled two things:

1. **The opener image STAYS** — *"it breaks up the text that's otherwise just a wall."* That
   **rejects** the inversion `image-channel.md` proposed. Its criticisms of that photo still stand as
   description — most-resolving, identical every game, says *town* rather than *what Pip did* — they
   are **outweighed** by a layout job nothing else is doing.
2. **The new imagery goes on the TOWN rung**, blurred to reveal.

And the moment the surface moves, the **key** moves with it. S103's *mean 0.98, 44% zero* is keyed on
what the **opener named**, because at S93 the image was going in the opener. Keyed on what a **town
clue is fed** it is **mean 2.45, 20% zero** — and the difference is structural, not a kinder draw:

- **it is not just pins.** A clue is dealt menu listings too, and a `Listing` carries a `wikidata`
  id. **24% of fed items are listings with a QID** — a quarter of the supply a pin-only measurement
  could not see;
- **it is what the opener did NOT name.** `dealTownCluePools` partitions *away* from what the opener
  spent, so the clue pool is the **complement** of the set S103 counted.

⇒ **`image-channel.md`'s decision 1 flips back**: the 2–3 cap is a live budget and the no-image path
is an edge case. Three figures are now in circulation and **all three are correct** — the supply never
changed, the key did, and they are recorded in one table with their keying beside each so it is not
re-litigated a fourth time.

### The reframe that dissolves the channel's design problems (user)

> *"If a clue / activity comes with an image we should use it — isn't that the kind of natural
> connection between image + activity that we were looking for the model ideally to make, given for
> free?"*

**The image is a PROPERTY OF A FED ITEM, not a channel with a selection problem.** The clue is
written about fed items, so *"does the image relate to the content"* — the original Test-2 item this
whole doc grew out of — is satisfied **by construction rather than by a rule**. That dissolves three
open questions at once: which pins get one (no selection exists), the 2–3 cap (the rung serves two
clues, so the ceiling is already two), and the zero-image fallback (the clue is text, as today).

### The one real choice, and splitting it changed the answer

A clue is dealt two items and writes about one. The 15-point fed-vs-named gap is **two different
things and only one is a defect**:

| | clues | | |
|---|---|---|---|
| **A** | 135 (**50%**) | named an item that has an image | perfect |
| **B** | 23 (**8%**) | named **nothing** the string test could see, but was fed an image | **no mismatch possible** |
| **C** | 15 (**5%**) | named the **other** fed item | **the only true mismatch** |

**B is not a failure, it is `namedInOpener` being a string test** — S99 measured the same thing at the
country rung, where St. Christoph's clue *used* German without ever writing the word and scored
`named = 0`.

⇒ **the rule: the named item's image; if the clue named nothing, the fed item's.** 59% coverage,
**zero** mismatches, against 65%/15 for *fed* and 50%/0 for *named* alone.

### Two things closed so they do not come back

- **No headroom left in Wikidata.** Every image-valued property on the 226 town-clue QIDs — interior,
  aerial, panorama, banner, nighttime — moves supply from **2.45 to 2.46**. They all sit on items
  that already have P18.
- **Commons geosearch is a TOWN-level source, not an item-level one.** 70% of the QID-less listings
  carry lat/lng and 65% have a photo within 250 m — but it returns *what is near the coordinate*:
  `KitTea Cat Lounge` → `Arizmendi Bakery bread.jpg`, `Purcell Tower` → `Bus, Burma.jpg`. Paired with
  a clue naming the venue that is a mismatch **we** manufactured, on our side of the line, which no
  rail of ours would flag.

### And do not blur on the client

`Modifier.blur` is **API 31+ against `minSdk = 24`**, where it is a **silent no-op that renders the
sharp photograph** — the worst available failure and no counter would catch it. Ask Commons instead:
`?width=40` returns an **837-byte** JPEG that reads as a heavy blur (biome, palette, built-vs-wild —
the doc's own requirement), and reveal swaps to `?width=640`. That also retires the doc's *"settled,
don't re-litigate"* concession that **the sharp bytes are on the device**: with this, they are not,
until the player asks.

---

## What is carried

- **The arrow-only case is still PROJECTED** — 0 of 42 rungs silent, so the channel's founding
  argument has never had an opportunity.
- **The P94/P158 fallback is UNEXERCISED** — 42/42 answered on P41; Uttarakhand and Yunnan were not
  drawn.
- **Does a flag resolve the unit, and does it resolve it TOO FAST** — n=1, and that one player knew
  the answer. Both are player questions.
- **P948 page banner is unbuilt** — 100% supply at both rungs, free off the same entity read, and
  derivable where a flag is knowledge-gated. A pre-registered arm, not a change to make now.
- **The flag speaks only to a player who is struggling** — two misses at one rung, and 57% of games
  have a single upper rung.
