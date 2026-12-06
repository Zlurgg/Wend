# Session 125 — the loop nobody could count, and three arms come home

> **The merge session, and it merged three.** `path`, `askpip` and `mask` are in `ArmRails.DEFAULT`;
> the arm table went **46 → 29 names**; and the biggest finding was a defect running at ~10% for
> fourteen sessions that **no instrument could see**. **786 tests** (21 `androidApp`, 765 shared),
> **756 on Kotlin/Native**. Seven commits.

**Baseline verified before anything moved:** 758 tests (21 + 737), 0 failures, 729 Native, XML mtimes
fresh — executed, not an all-`UP-TO-DATE` pass reporting S124.

---

## 1 · THE REVEAL FRAMED AN ANTIMERIDIAN PAIR THE LONG WAY ROUND

Found while checking whether `path`'s pre-registered rows were even readable. The iOS reveal built
its camera from raw `min`/`max` of the two longitudes:

```
guess −170°, answer +170°   (a ~2,200 km miss)
padLng = max(340 × 0.3, 1) = 102
west = −272        east = 272        → a 544° span, both edges illegal
```

`frameTheReveal` never checked `isUsable` either — that guard exists only in `fit` — so the nonsense
bound went straight to MapLibre. The player is shown most of the globe and reads a near-miss as being
wrong by a planet, which is the same failure the pad floor was written to prevent at the other end.

**Not a rare shape.** The S123 Mangshi/New Orleans pair — the near-antipodal reveal `path` exists to
explain — **is itself a crossing**: 98.36°E against 90.07°W is 188.43° apart the ordinary way, so the
short way is 171.57° across the Pacific. The reveal that had to carry the explanation was the one
being mis-framed.

`revealBounds` states it once in `commonMain`, and `east` is allowed past 180 on purpose — that is how
a crossing bound is expressed. `GeoBounds` could not be reused: its `isUsable` requires `east <= 180`.
**The control row is the first test** — every non-crossing pair comes back byte-identical, differenced
against a transcription of the old Swift rather than a paraphrase of it.

**Android frames the reveal differently** (centres on the answer at region zoom) and is untouched.
Allowed under S114, but it means `path` is readable on iOS and largely off-screen on Android.

## 2 · THE CLEAN-UP, AND TWO KICKOFF PREMISES THAT DID NOT SURVIVE

**A record does not store the arm's NAME.** It stores the resolved field values, and there is no
`arm_label` key anywhere in the corpus. So a deleted name **orphans no number** — every record stays
fully readable. What a deletion breaks is a doc that says *"run `-arm seeded-passedpins`"*: the
**re-run**, not the **read**. That is why an archive of `copy(...)` lines was the whole mitigation.

**And `ArmRails.label` does not bloat.** It appends only fields that are SET:

| arm | label | length |
|---|---|---|
| `baseline` | `v11 greedy` | 10 |
| `default` | `v11_no_short_note sampled rotate` | 32 |
| `seeded-rotate-leakrank` | `v11_no_short_note sampled rotate seeded leakrank` | 48 |

48 characters is the worst case, so **deleting an `ArmRails` field buys nothing** — and it would move
the record schema. The field clean-up was dropped and said so.

**14 arms removed** on one rule: *named in NO result* — no session file, no `docs/test-results` entry.
A kickoff mention does not count, because a kickoff proposes an arm and a session file reports one.
Two groups were also **structurally unable to answer the question they were built for**: an unseeded
arm cannot answer a prompt question at all (S113 run 5). Archived with their definitions in
[`arm-archive`](../../notes/arm-archive.md).

## 3 · THE LOOP NOBODY COULD COUNT — the session's real finding

A playtest lost **2 of 4 games** to an opener repeating itself. The corpus says that was an unlucky
draw off a standing rate; **the standing rate is the finding.**

**The instrument was blind.** `looping` (`worstSentenceRepeat >= 3`) has been computed in the opener
pick key **since S113** and was never serialised, so no batch reader could count it.

**The rate, fresh n=29 on `default`:**

| | |
|---|---|
| runaway >600 words | **2/29 (7%)** |
| a sentence repeated 3+ times | **3/29 (10%)** |
| shipped with a non-empty leak | 9/29 (31%) |
| **only ONE attempt** | **15/29** |
| worst case | **one sentence 82 times in 1,750 words** |

**Per session across the whole Apple corpus the repeat rate is 5–20% and FLAT from S111 to S125.** It
did not get worse. It was never visible.

### Why the existing gates cannot catch it

There are two, and a runaway passes both.

- **Washington D.C.** shipped 1,750 words on **one attempt**: leaked nothing, named 5 fed items. Neither
  gate had anything to say, so nothing asked for a second attempt.
- **Copenhagen** — the gate *did* fire and threw the better one away:

```
[0]* 1198w  ends=False  leaked=['Copenhagen','Denmark','Danish']  named=17  worstRepeat=4
[1]   151w  ends=True   leaked=['Copenhagen','Danish']            named=0   worstRepeat=2
```

The leak gate takes only a **perfectly clean** retry (S121), so the 1,198-word original shipped.

`looping` is in the pick key but only as a **ranking** term — and with 15 of 29 openers on one
attempt, every ranking term is inert.

### The fix is a TRIM, not a third gate

Apple exposes **no repetition penalty**, so there is no generation-side lever at all, and **a retry is
just another sample** (S122) which loops at the same rate. The trim is deterministic and costs no
generation.

**And the tail is safe to drop — measured, not argued.** Words before the first repetition:

| anchor | total | clean head | worst |
|---|---|---|---|
| Washington D.C. | 1,750 | **377** | 82 |
| Copenhagen | 1,198 | **724** | 4 |
| Sallandse | 1,846 | **288** | 36 |
| Munga-Thirri | 2,700 | **129** | 153 |

**The corpus median opener is 138 words.** Every one is a normal opener with a broken tail welded on.

**Read offline over 1,769 Apple openers**, running the real Kotlin function rather than a second copy
of the policy: **inert 87%, fires 12%**, after-trim median 155 words. *A deterministic transform needs
no batch* — spending a run to learn the output of a pure function is strictly worse than computing it
on the corpus already held.

### The pre-registered risk row fired, and it changed the design

**41 of 214 firings leave under 60 words.** Read correctly: in those the loop starts early and there
was never more than 60 words of content — the trim **exposes** a thin opener rather than causing one.
But it revealed the real flaw: **the gates judged the RAW text while the player sees the TRIMMED
text.** So the trim moved **above** both gates, and the existing viability gate now catches the
degenerate cases and buys a retry. **No third gate** — the machinery already existed; this stops it
being lied to.

## 4 · THE PLAYTEST — third launch lucky

The first two attempts ran on **`default`**, because launching from the icon drops `-arm` (S123 hit
this on 10 of 10 records). **The badge that exists to prevent exactly this was truncated to `v11_…`,
which is also what `default` shows** — an instrument that cannot separate the two arms it watches.
`ArmRails.switches` now renders the switch tokens, or the arm's own name for `default`/`baseline`.

**Both arms passed**, arm verified on every record first:

- **`path`** — *"arrow looks fine"* (user).
- **`askpip`** — *"definitely worth keeping in"*, with the reason that makes it safe: *the shape of it
  is just what would be given for a failed guess, so it is a different way of getting the same
  result.* That is exactly what the code does — it re-times a queued clue and generates nothing.

### And three defects the playtest surfaced

**(a) The game did not end cleanly.** S124 hoisted `spentAfter` so the verdict would KNOW it was the
last guess, and told the model so. Necessary, not sufficient — the game ended on:

> *"Well, you were close, but not quite there."* — at **857 km**

after *"I've been trying to keep my distance from you… I'm sure you'll find me eventually"* — Pip as a
hider, which the conceit forbids outright. **The message that ends the game is a statement of fact,
not a piece of voice**, and every other terminal surface here is already deterministic and reads
correctly for that reason. The last guess is **no longer asked of the model at all**.

**(b) White flags had no edge** and bled into the thread background. A hairline `.separator` stroke.

**(c) San Francisco/SoMa leaked** — and it is the mask's argument:

```
[0]* 316w  leaked=['San Francisco', 'SoMa']   ← SHIPPED
[1]  215w  leaked=['San Francisco']            ← discarded
```

Attempt 1 is strictly better by the severity order — a district is finer than the town — and was
discarded because the gate accepts only a perfectly clean retry. **S121's 42-of-43 rule, live.**

## 5 · THE MERGE (user)

**`path`, `askpip` and `mask` into `ArmRails.DEFAULT`.**

The mask was the user's call and the reasoning is the SoMa game: the strip **removed the town from
the fed prose**, leaving *"which sailed between and various Asian Pacific ports"* and *"the entry to
Bay"* for the model to copy to screen — **and left it standing in a handed item name** three lines
later where `detectLeak` is blind. **The excision paid the full cost and bought nothing.**

Under the mask the feed's `forbidden` list is **empty**: the article arrives whole and the terms are
covered at the projection. **And the cover reaches inside a handed name** — `Rochester Institute of
Technology` → `███ Institute of Technology`, on a record already in the corpus. **Nothing is
hardcoded**: every term is derived per anchor from its own label plus P131 / P1549 / P37 / P1705.

**Known at merge:** S123's 30 games, 0 rail misses; 13 of 30 recorded masked openers carry a coherent
block. **Not known: a covered CLUE had never once been served (0 of 48), so the clue side shipped
UNREAD.** And unlike the other two, **the mask moves generation** — every pre-S125 number was taken
with the strip on.

### The merge split a name in two

`seeded-rotate-no-short-note` was doing two jobs: S120's **closed** prose arm and the **live** bench
control for the default. They were identical only while the default happened to equal that composite,
and the merge broke the coincidence **silently** — the default gained rails and its own control did
not. The prose arm keeps its name; the control is now **`seeded-default`** = `DEFAULT.copy(seed)`,
**derived rather than rebuilt**, so it tracks by construction.

`ArmLabelStabilityTest` — written one commit earlier from labels **printed before** the refactor —
is what caught it, by failing the moment the merge moved the default's label.

---

## What this session did NOT do

- **`seam` still has zero reads of any kind**, and **`looptrim`'s gate interaction is unread**.
- **`leakSeverityGate` is still OFF** despite its first in-play case tonight.
- **The empty clue** (~35% of served rows) was diagnosed at S125 but nothing was built.
- **No Apple number has ever run on a phone.**
