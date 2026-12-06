# The big-model control read — what a frontier model does with the same prompt, and what transfers

> **Run 2026-08-18, off-cycle, user-designed.** Not a session; a single probe with a specific question:
> *does watching a much larger model do this job tell us anything actionable about Bonsai?* Answer:
> yes, but almost none of it is about model size. The transferable findings are **data-side and
> prompt-side**, and one of them says a load-bearing S88 result may have measured the wrong thing.
>
> Inputs live in the session scratchpad (`arm-A.md`, `arm-B.md`, `key-and-trace.md`). Source data is
> `quant-spike/out/pin_ab_s88ab.json` — S88's fresh draw of 8, of which 4 were used.

## Method — and its limits, stated first

Three arms over **4 anchors** (Semarang · Rietvlei Nature Reserve · San Diego/Downtown · Igls), drawn
from S88's capture. Spokane was dropped because its name had already appeared in terminal output; three
others were unused.

| arm | writer | input |
|---|---|---|
| **A** | Opus 5, agentic | place name only, then **its own** web searches/fetches (8 calls, traced) |
| **B** | Opus 5, no tools | **byte-identical** `arms.CAT.user_message` + `SYSTEM_V11` + `TASK_V11` |
| **C** | Bonsai-4B-Q1_0 | the same, retrieved verbatim from `arms.CAT.outs[0].text` — **attempt a0 always, no cherry-pick** |

Date and weather held constant across arms. **A vs B isolates retrieval** (same model, different data);
**B vs C isolates model size** (same data, different model). B exists solely because without it "the big
model wrote something better" is uninterpretable — the failure mode [[feedback-verify-the-control-is-held]]
was written for.

**What this is not.** n=4, one player, one pass, first-instinct pins, arms shuffled but the reader was
not blind to the *project*. Everything below is a hypothesis with one probe behind it. The counted
stylistic tells (below) are the exception — those are census over the 8 captured Bonsai texts, not
inference.

## Result 1 — the player resolved on CATEGORY words, not proper nouns

Blind read, guess-the-place: **1 clean hit (San Diego), 2 right-region-wrong-country (Africa; Alps→Swiss),
1 miss (Semarang → "India / Middle East")**.

What the player *used* was the category signal every time — mosque, zebra, fog+lighthouse+coast, alps.
What the player did **not** use:

- **"Great Mosque of Central Java"**, present in plain text in two of three openers. The island is inside
  the building's name. `mosque` fired; `Java` was skimmed.
- **"the hills south-west of Centurion"** (Bonsai, 2α) — a genuine city-name leak, unused, because the
  reader had no map for that name.
- **Bergisel, the Sill, Wipptal, Stubaital, Patscherkofel** (Bonsai, 4α) — five real Tyrolean toponyms;
  the guess was Switzerland.

User's own gloss, and the correct one: *"people don't have perfect knowledge — Java I should have got,
but I know nothing of central African cities so didn't even notice the leak."* The Java miss is a
fast-read lapse and should not be over-read. The Centurion case is not: it is a name that is simply
undecodable to that reader.

**⇒ The rail and the clue are calibrated for two different readers, neither of whom exists.**
`namesTheAnswer` is a string match against the anchor with no model of who is reading, while
[[feedback-answer-leak-definition]] has always defined a leak as *player-relative*. Nothing in the
pipeline is player-relative.

**⇒ Open question this raises, unanswered:** the S85→S89 fetch arc rests on "feed a recognisable named
landmark." S88 measured that Bonsai **names** the fed pin (~3× baseline). Nobody has measured whether
naming it **moves a player**. On this read, 4/4 it did not. One probe. Needs a real one.

## Result 2 — THE PIN RESULT MAY BE PRIMACY, NOT RECOGNISABILITY (highest-value next run)

The pins are **prepended first** in `build_message`. [[project-1bit-vivid-detail-hijack]] already
establishes that the leading section dominates a 1-bit model's output. S88's arms therefore differ in
*two* ways at once — pin present vs absent, **and** what sits at the top of the menu.

**The run:** same anchors, same menu seeds, same sampler — move the pin lines from position 1 to the
middle of "Things you saw and did today" and re-measure `namesTheAnswer` against the pin labels.

- naming **holds** ⇒ the pin is doing real work; CAT is worth building as specced.
- naming **collapses** ⇒ S88 measured list position. The fetch is being tuned against the wrong
  mechanism, and per-category concurrency is a latency fix pointed at the wrong target.

No new fetch code, no new draw, one arm. **Do this before building CAT.**

Corroborating observation (not proof): across the four anchors Bonsai's stop selection is close to
"the top of the menu plus one or two grabby items." At Semarang it used four pins plus two atmospheric
listings, and never touched the **most fact-dense listing in the menu** (Gedung Monod Diephuis & Co —
1882, two street names, the sugar/coffee/copra trade, its current use). Arm B, same menu, built its
middle stop out of exactly that listing.

## Result 3 — the data contradicts the rail, and Bonsai obeys the data

`SYSTEM_V11`: *"If you ate, eat only at the places listed to eat — don't turn another stop into a meal."*

Semarang's menu contains, in the **stops** section:
- `Ngrembel Asri — Do paintball and fishing. There is also a kid's playground & pool also a restaurant serves ikan bakar (grilled fish).`
- `Sam Poo Kong Temple — … and, of course, there's a place to eat.`

**Bonsai ate at Ngrembel Asri in both attempts.** This is not a rule violation to be railed harder; it
is a rail policing data that argues against it — the exact class [[feedback-answer-leak-definition]] and
S85 established (rails must be checked against the data they police).

**Fix is data-side**, in the same place as the S89 town-name strip: either strip food language from
non-eats listings, or promote any listing whose description advertises food into the eats bucket.
Cheap, general, no new rail.

## Result 4 — Bonsai's stylistic tells, counted (census over all 8 captured texts)

These are counts, not impressions.

| tell | count | note |
|---|---|---|
| opener begins **"I walked…"** | **8 / 8** | four anchors × two attempts. S77's opener-echo residual, still live |
| `"the wind carried the scent/hum of X"` | **7**, in 6 of 8 texts | a formula, not a phrase |
| `"like a sentinel / sentry"` | 3 | across two anchors |
| `"holding its breath"` | 3 | a city, a world, and some buildings — three different continents |
| `"X, even though Y"` | 3 | all in one anchor |
| wind figure recited | 1 / 8 | `"the wind—steady at six—"`. Consistent with S77's read; still not worth a rail |

Two structural failures the prompt does not currently address:

- **Time does not advance.** 1β has the sun slipping low at stop 1 and the last of the light at stop 2;
  3γ closes on *"the sun had just begun to rise"* after a morning. `TASK_V11` asks for "one day going by"
  and gets three independent arrivals. Arm B's day-arc came entirely from **connective tissue**
  ("…until it passed" · "the old quarter after that" · "at the end of the afternoon"), which Bonsai never
  produces. **Candidate fix is data-side, not a rail:** feed the stops in a plausible day order, or tag
  them with a time of day. Do NOT add a "make time pass" instruction — S77 showed a scripted arc
  instruction homogenises the close ([[project-directives-do-double-duty]]).
- **The ban list reads as exhaustive.** `SYSTEM_V11` bans "dishes, signs, notices, dates, addresses,
  prices, or history". Ungrounded **smells** are the single commonest invention (sandalwood, woodsmoke,
  old books, turpentine, coconut oil) and are not on the list. The move is **not** to extend the
  enumeration — S86 got `ends_clean 48%→77%` and inscriptions 10→3 by *subtracting* rails. The
  hypothesis worth testing is that a short general statement outperforms a long enumeration, because
  the enumeration licenses everything it omits. Single-variable A/B, cheap.

## Result 5 — the welds are unchanged, and one is a hard correctness failure

The S76/S77/S78 convergence (prose blobs where discrete facts were needed) reproduces exactly:

- **Dug Der Festival drumming audible today** — a festival held one week before Ramadan, welded into the
  present scene from a listing.
- **the reserve's 21 km trail relocated into Faerie Glen** — two listings fused.
- **`"the call of a yellow fish — sharp, sudden"`** — a species lifted off the *angling* line and turned
  into a bird. The cleanest single instance of the weld mechanism yet captured.
- **a red fox in South Africa** — confabulated fauna, and a factual error a player could catch.
- **a skier, in August, at 18 °C, in the rain** (Igls). **This one matters:** S77 fixed the Igls
  August-snow confab by feeding live weather and the real date. Both are being fed. It still happened.
  The live-facts lever ([[project-live-facts-lever]]) displaces a *recited* wrong fact but does not
  suppress a *scene* the model associates with the place.

## What Arm A (agentic retrieval) actually bought — and what it cost

**Bought: corpus, not parameters.** The agentic arm found material the pipeline structurally cannot
reach, because it is not in the Wikivoyage listing set:

- **Lawang Sewu is absent from Semarang's fed menu entirely** — the most recognisable building in the
  city. (Fetched: 1904–07, ~600 windows, twin 7,000 L water towers, a basement kept deliberately
  part-flooded to cool the building by evaporation, its 1942–45 use, the stained glass.)
- The Gang Lombok lumpia stall — one recipe since the 1800s, a Fujian merchant and a local cook, the
  bamboo matchsticked and boiled with salt and sugar to kill the *pesing* smell.
- Rietvlei has **exactly one cheetah**, a female.
- Old Point Loma Lighthouse was decommissioned **because fog obscured it** — which couples directly to
  the day's fed weather. That coupling is only reachable by fetching *the place*, not *the listing*.

**Cost, and it is the important half: Arm A made Semarang HARDER to guess.** Holding the leak rail, it
wrote "the old railway headquarters, the one everybody calls the thousand doors" instead of *Lawang
Sewu* — obfuscating the one name a player could have worked with. That is the mush
[[feedback-answer-leak-definition]] warns against, produced by a *careful* writer following the rules.

**⇒ The leak rail and the guessability of the game are in direct tension, and the rail currently wins.**
"Derive, don't hand" needs something nameable to derive *from*.

## Ranked, for whoever picks this up

1. **Pin position A/B** (Result 2). Cheapest, and it gates whether CAT is worth building.
2. **Food-language strip from non-eats listings** (Result 3). Data-side, general, sits alongside the
   S89 town-name strip.
3. **Ban-list subtraction A/B** (Result 4). Enumeration → short general statement. Fits the S86 grain.
4. **Day-order or time-of-day tagging of fed stops** (Result 4). Data-side; resist the prompt version.
5. **Does naming a pin move a player?** (Result 1). The real question, and the expensive one — it is the
   guesser-eval, which is **explicit-request-only** ([[feedback-guesser-eval-explicit]]).

## What NOT to conclude

- **Not "use a bigger model."** Off the table on device, and the read does not support it anyway: the
  frontier model's advantage was *sources*, and its best-written arm was its least guessable.
- **Not "Bonsai is worse than we thought."** On identical input it produced the right shape, obeyed the
  three-stop structure, and — at San Diego, where most of the good menu items are booby-trapped with the
  city's name (`Maritime Museum of San Diego`, `San Diego Padres`, `San Diego Civic Theatre`) — **routed
  around every one of them.** That is better discipline than v11's own text licenses, since the rule
  "a place's own name is never off limits" explicitly permits them.
- **Not a measurement of anything.** n=4, one reader. The counted tells in Result 4 are the only numbers
  here that are census rather than anecdote.
