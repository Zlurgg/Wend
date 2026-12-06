# S111 — Apple's on-device model vs Bonsai, ten ladder games each

**Two independently-drawn ladder batches**, which is the sanctioned method for a ladder batch (a
fresh random draw; a place-matched replay is for a prompt/feed arm). The comparator is **S110's
batch, the previous session's**, not a corpus median.

| | Bonsai 4B Q1_0 | Apple `SystemLanguageModel` |
|---|---|---|
| when | S110, 2026-09-03 08:24–08:42 | S111, 2026-09-03 18:42–18:50 |
| where | OnePlus CPH2581, Adreno 750 GPU | iPhone 17 Pro simulator, iOS 26.5, on an M3 |
| batch | 10 requested, **10 played** | 10 requested, **8 played** |

Everything except the narrator is the same `commonMain` code, wired by the same
`buildGameSession`. That is the property the whole comparison rests on.

---

## The headline: two of ten games could not run at all

**`CONTEXT WINDOW EXCEEDED`** on **Bilbao** and **Washington, D.C./Shaw** — both dense urban
districts that filled the menu to its `MAX_LISTING_CANDIDATES = 18` ceiling with long descriptions.
Apple's window is 4,096 tokens and our tuned opener feed does not fit inside it at the top of the
distribution.

It is not the line count — **Yurihonjo also fed 18 lines and played fine**. It is total prompt
size, so the failure is at the top tail of a continuous distribution, not at a clean threshold.

**This is a breakpoint-map entry, not a bug.** The feed was tuned on a model with room for it.

## The finding that matters for the game: the leak rails do not transfer

| | Bonsai n=10 | Apple n=8 |
|---|---|---|
| **opener leaks SHIPPED** | **0/10** | **3/8** |
| leak gate fired | 1/10 | 3/8 |
| **…and rescued** | **1/1** | **0/3** |

The three leaks are all the answer's own unit, stated outright:

- **Perth** — "Australia"
- **Miryang** — "South Korea"
- **Falmouth (Massachusetts)** — "Massachusetts, American"

S98's pre-rail Bonsai baseline was **4/10**. Apple's **3/8** is the same rate. **The rails that took
Bonsai from 40% to 0% do nothing on this model** — which is [[feedback-subtract-dont-port-for-new-model]]
stated as a measurement rather than a caution.

37.5pp clears the ~20pp noise floor at this n. It is the one row here that does.

### Why nothing was rescued — and it is structural, not bad luck

**Every retry produced byte-identical text.**

| arm | anchors retried | retries producing DIFFERENT text |
|---|---|---|
| Bonsai | Bouzigues, Oulu | **2 of 2** |
| Apple | Perth, Miryang, Falmouth | **0 of 3** (7 attempts, 3 distinct outputs) |

`GenerationOptions` has no seed and `sampling: .greedy` is deterministic, so attempt *N+1* is the
same generation as attempt *N*. **Every retry mechanism in the engine is inert on this arm** — the
leak retry, the viability retry, and best-of-N alike. They all assume the seed varies the sample.

The same measurement answers the pre-registered **greedy reproduction** row in the affirmative:
same prompt, same output, verified across 3 anchors and 7 attempts.

Miryang's opener, verbatim — the leak, the fed-fact recital and a degenerate template at once:

> Today was a clear day, but it was overcast over the day. I went to Eoreumgol, a valley in **South
> Korea**, where the freezing cold was even in midsummer. I saw the valley, and I felt the cold.
> I went to Cheongdocheon, a stream that flows through Cheongdo County in **North Gyeongsang
> Province**. I saw the stream, and I felt the cold. I went to Pyochungsa Temple… I saw the temple,
> and I felt the cold.

## The opener is half the length and names less

| | Bonsai | Apple |
|---|---|---|
| words, median | **213** | **103** |
| words, min–max | 96–293 | 59–272 |
| ends_clean | 9/10 | **8/8** |
| fed items named, median | **2** | **1** |

Termination is Apple's one clean win. Naming is inside the noise floor at this n; length is not.

## Recitation is worse, not better

| | Bonsai | Apple |
|---|---|---|
| clues lifting ≥6 words | 12/34 (35%) | 9/31 (29%) |
| **longest lift** | **13w** | **40w** |
| median lift | 7w | **13w** |

Fewer clues recite, but the ones that do recite **three times as much**. Three separate 40-word
lifts — effectively copy-paste of the source article:

> "it is located near the western australian museum and state library of western australia and is
> supported and managed by the department of local government sport and cultural industries of the
> government of western australia the current gallery main building"

**The stronger model recites harder.** This is the arm plan's pre-registered hypothesis — that a
larger, safety-tuned model may be WORSE at this task — getting its first supporting evidence.

## Where the two are level, or Apple is ahead

| | Bonsai | Apple |
|---|---|---|
| outcomes | 5 correct / 4 out / 1 gave up | 4 correct / 4 out |
| clues served | 34 (4 dropped) | 31 (2 dropped) |
| welds reaching the player | 2/34 | **0/31** |
| strip residue reaching the player | 0/34 | 0/31 |
| unit image served | 12/13 | 9/12 |
| town image served | 9/22 = 41% | 5/20 = 25% |
| pins refused | 14 | **2** |

The town-image rate follows the naming rate by construction — the channel keys on the item a clue
NAMED — so 25% vs 41% is downstream of "names less", not a separate finding.

## Cost — recorded, NOT compared

| | | |
|---|---|---|
| Bonsai | OnePlus, Adreno 750 GPU | **134 s/game** (10 games in 22.3 min) |
| Apple | iPhone 17 Pro simulator on an M3 | **48 s/game** (8 games in 6.4 min) |

**Do not put these in the same sentence as a conclusion.** One is a phone, the other is a laptop
pretending to be a phone, and it is not established that the simulator even reaches the Neural
Engine. A cost figure for this arm needs a real iPhone.

## What would change the read

- **n≈10 either side.** The leak row clears the noise floor; nothing else here does.
- **Different anchors.** The two batches drew different places, which is correct for a ladder batch
  but leaves place variance in every row.
- **The 2 unrunnable games are not missing data** — they are the arm's most concrete limit, and any
  attempt to fix them by trimming the feed makes the arms non-comparable and must be its own arm.
