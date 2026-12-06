# S118 — the CONCLUSIVE pass. `seeded` vs `seeded-passedpins`, n=30 paired

Fresh 30-anchor draw, never the n=12 list. Read against
[`the pre-registration`](../../../plans/archive/session-118-prereg-pinframing.md) and its addendum.
**The two draws are judged independently, not pooled** — this pass asks *"does n=12 reproduce?"*

## The pairing is as tight as this harness can make it

| control | result |
|---|---|
| `feed−menu identical` | **30/30** |
| `system identical` | **30/30** |
| `task identical` | **30/30** |
| **first-attempt seed identical** | **30/30** — `stableSeedFor(label)`, so same anchor ⇒ same seed |
| `menu identical` / `identical to baseline` | **3/30** — exactly the three anchors fed **no pins** |
| arm rails in every record | `sampled=true, deterministic_seed=true, t=0.5, TOP_K, V11`, differing only in `pin_framing` |

Churchill, Gjoa Haven and Tarra-Bulga were fed no pins and came back **byte-identical on both arms**.
The unit test's *"no pins ⇒ the arms are identical"* is the observed behaviour, three times.

So each pair differs by **29 characters of heading**, at a matched seed, over a frozen fetch.

## THE PRE-REGISTERED ROWS

Read the non-runaway column first: **a runaway names a median 8 fed items against 2** (S113), so the
control's eight runaways inflate every naming row. Excluding them is the fair comparison, and it is
what makes the two draws comparable at all.

| row (22 non-runaway games) | `seeded` | `passedpins` | n=12 draw |
|---|---|---|---|
| **named a pin >5 km** | 11/22 (50%) | **4/22 (18%)** | 50% → 18% **replicates** |
| openers naming ANY pin | 15/22 (68%) | 7/22 (32%) | 75% → 27% **replicates** |
| **COST · pins named, total** | 23 | **10** (−57%) | 16 → 4 (−75%) **replicates** |
| menu items named, total | 53 | **64** (median 2→3) | 31 → 40 **replicates** |
| frame 3x+ | 4/22 | 1/22 | 3/12 → 1/11 |

**Every pre-registered row reproduced on an independent draw.** Prediction was right on the target
and on the direction of the cost; wrong on its size — the cost is **smaller** at n=30 (−57%) than the
n=12 draw suggested (−75%).

**All 30 games:** `named a pin >5 km` 14/30 → 7/30; `worst frame` **115 → 6**.

## THE UNPREDICTED RESULT — eight runaways to zero

| | `seeded` | `passedpins` |
|---|---|---|
| RUNAWAY (>600w AND rep 3x+) | **8/30** | **0/30** |
| words, max | **1,719** | 309 |
| worst sentence repeat | **30** | 2 |
| `ends_clean` | 24/30 | **30/30** |
| seconds, all attempts | 469 | 231 |

**This was not predicted and it is the largest effect in the pass.** Same seed, same fetch, 29
characters of heading, and Bedugul goes from 1,719 words to 219; Concord from 1,716 to 69.

**Is the arm suppressing runaways, or merely re-rolling the sample?** A prompt change under sampling
is a different trajectory, so any perturbation re-rolls. But re-rolling predicts the *rate* survives:
at the control's 8/30 = 27%, `passedpins` returning **0/30** has probability ≈ 0.733³⁰ ≈ **1 in
10,000**. It is suppression, not luck.

**The mechanism is coherent but the specific wording is UNTESTED.** S113 established *a runaway is
list mode*. Under `STOPS` the model sees one undifferentiated block of ~21 bullets and enumerates it —
the runaways name n8–n15 fed items against n2–n5 for the arm. `PASSED` splits that block with a
heading. **A placebo arm — a semantically empty 29-character heading — would separate "the framing
works" from "any structural break in the list works", and it has not been run.** Do not claim the
words are load-bearing.

**Caveat on the draws.** `seeded` produced 0 runaways at n=12 twice (S117's draw and S118's) and 8/30
here, on comparable inputs (prompt chars median 6,405 / 6,080 / 6,750; menu 17/18/18). That is
anchor-correlated failure (methodology #6) and it means **the n=12 draws under-estimated the runaway
rate**, not that anything changed.

## The human read — all 30 pairs, four axes

| | good | flawed | broken |
|---|---|---|---|
| `seeded` | 5 | 13 | **12** |
| `seeded-passedpins` | **11** | 18 | **1** |

**Broken collapses 12 → 1**, replicating n=12's 6 → 0.

**The n=12 read said the arm "creates no good openers". At n=30 it does** — 5 → 11. Treat that shift
with suspicion: it is a different draw *and* a different sitting of the same grader, and grader drift
between sessions is not measurable here. **The broken count is the robust half of this read.**

**Conversions worth naming:**
- **Ölgii** — a 1,175-word runaway becomes the best opener in the batch: the Central Square, the Altai
  Craft cooperative's Kazakh embroidery, the mosque, the **Altai Kazakh Eagle Festival**, kokpar.
- **Bedugul** — the runaway is also a *wrong-place* day, writing surf and cliffs for an inland
  mountain-lake town. The arm writes the Bali Botanical Gardens, the Bedugul market, Munduk Waterfall.
- **London/Hampstead** — `seeded` spends the day at **Big Ben**, 7 km away in Westminster. The arm
  writes Hampstead Parish Church, the village haberdashery, the Camden Arts Centre.
- **London/Soho** — `seeded` opens at Westminster Abbey then enumerates *"Then I went to…"* eight
  times through the menu. The arm writes Soho Square, Soho Theatre, Berwick Street Market.
- **Ann Arbor** — `seeded` goes to the Ypsilanti Water Tower, a different city, and repeats *"I'm
  surprised it doesn't fall over"* twice.
- **Livermore** — `seeded` goes to *"Cornerstone Fellowship in Brentwood"* and the **San Francisco**
  Premium Outlets, 60 km away.

## WHAT THE ARM MADE WORSE — the honest column

- **Suwon.** `seeded` is a genuinely good opener built on **Hwaseong Fortress**, the UNESCO site that
  is the single most recognisable thing in Suwon. The arm drops it for a flat six-place list. **This
  is the cost row made concrete**: the pin channel is the recognisable-landmark supply, and losing it
  loses the guess.
- **Alice Springs.** The arm introduces a *new* wrong-place error the control did not make — the
  Henbury Meteorites Conservation Reserve, **~145 km away** — sourced from the menu, not a pin. The
  framing does not police the menu.
- **Munich/Maxvorstadt** — *"I went to the Bavarian capital, Bavaria"*: `Bavaria` is a statue, and the
  arm turned it into a city.
- **Figueres** — the arm asserts the Santa Maria Basilica is *"in Figueres"*; it is a 9 km pin. The
  control named it without claiming where it was. **A framing that says "passed" can still produce a
  false location claim.**
- **Rome/Old Rome** — *"I walked through the Trevi Fountain"*, and *"I walked through"* three times.

**The heading steers vocabulary.** *"I walked past the Far Ings National Nature Reserve"* (Hull),
*"I walked past Pink Triangle Park"* (Fisherman's Wharf) — the model adopts the heading's verb. That
is the mechanism working, and it is also why a pin that should have been visited can end up merely
passed.

## A defect neither arm's counters see

`seeded`'s Concord opener begins **"That's a great idea! Here it is:"** — a chat-assistant preamble in
Pip's voice. It scores `ends_clean`, no leak, and nothing in this harness looks for it.

## VERDICT

**The target row concluded**: the arm halves the wrong-place rate, replicated on two independent
draws at n=12 and n=30, at matched seeds. **Broken games collapse 12 → 1.** It also eliminates the
list-mode runaway, 8 → 0, which was not what it was built for.

**The cost is real and smaller than feared** (−57% pin naming, not −75%), and **menu naming rises** —
the model spends the day at the anchor's own venues. But Suwon shows what the cost buys and what it
sells: the recognisable landmark is the guess.

**Still OFF, and the reason is now specific rather than cautious.** Two things must happen first:
1. **The placebo arm** — a semantically empty heading of the same length. Without it, "the framing
   works" and "splitting the list works" are the same measurement.
2. **The split** — close pins stay stops, distant ones are passed — which is what would keep Hwaseong
   Fortress while still losing Big Ben. That needs a distance constant whose job is
   *"is this pin in the same settlement as the anchor"*, and nothing answers that yet.
