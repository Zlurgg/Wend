# Session 105 — the pick that was a position

**2026-09-01. 456 tests green (was 449). Four batches, 40 games, and the headline finding was killed
by its own control.**

The session ran the ladder batch three sessions of briefs had been asking for, then spent itself on a
user-proposed experiment — *let the model choose which thing best identifies the place* — which
looked like a strong positive and turned out to be an artefact of where items sat on the page. What
survives is a shipping fix the experiment found by accident, and a reusable negative about small-model
selection.

---

## 1. The batch nobody had run since S100

`runLadderBatch` ×10, emulator, CPU. **The rail widening finally fired.** Hungary was drawn (Ózd),
one of the exact two anchors the corpus has that exercise the S102 P36/P38 widening, and its typed
set — `Budapest · forint · Ft · HUF` — is precisely what S102 built it for: that session's leak was
*"the Hungary clue spent over half its 81 words on a price list in forint"*. This batch's Hungary clue
is 61 words with no forint, no Ft, no Budapest. Across all 15 upper rungs, **no typed term reached a
fed slice or a clue.** Three sessions of "green means unexercised" finally resolves to a pass.

**Latency is answered.** COUNTRY clue median 25.8 s, everything below it **0.0 s** (REGION 5/5, TOWN
20/25 instant), against S97's 0/22 and a 33 s median. The first clue of a game costs ~26 s; every
clue after it is free. Pre-generation works.

**A weld "reached a player" and it was a false positive.** The detector fired twice on `sa` in
Daejeon's clue — `Donghak-sa Temple`, a Korean temple name (사 = temple). The rule matches any
standalone two-letter lowercase token and a hyphen satisfies its boundary lookbehind, so
**hyphenated transliterated proper nouns are a false-positive class**. The row held at 0.

The Vilnius `lt` is real but **misclassified**: the feed carries `(lt:Kreivasis kalnas)`, an unstripped
**interwiki language prefix** from raw wikitext. Not a truncation weld — a markup-residue class the
extractor does not strip, and mildly pointed since `lt` is Lithuania's ISO code.

**Three clues served nothing** (Newport → `Rhode Island`, Boston → `Boston`, Ózd → `Ózd`). Two are the
known *an anchor whose own name is unavoidable is structurally clueless* class, which CLAUDE.md
records as **two in twenty games**; this batch is **two in ten**.

---

## 2. Leak by fame: the sitelink threshold dies, and the decision closes

`tools/probe_sitelink_fame.py`. **NOT SEPARABLE.** Overlap band `[32, 52]`; ***Procambarus clarkii***
and **The Hershey Company** sit on **exactly 32** — one settled-good clue term, one settled leak,
indistinguishable on this measure. Kale (52) outranks Hershey, PA (41). A threshold low enough to
catch the quietest leak strips **5 of the 9 good terms**, which also answers step (3) — what it would
cost the feed — without a second probe.

**Two instrument defects, both pushing toward the answer I expected.** The first cut scored
`wbsearchentities` **top hits** and was wrong on half the rows — `poutine` → a 2015 rap song, `Hershey`
→ a surname, `crawfish` → spiny lobsters — and printed NOT SEPARABLE off those numbers: *the right
verdict for the wrong reason*. A hand-pinned QID was then also wrong (`Q207006` is **Wolfram Alpha**).
Only the audit columns caught either.

⇒ **The decision closes.** Link route dead (S104), threshold dead (here), and the user's steer —
*the goal is for the user to get to the answer, not to stump them* — settles the remainder under
**derive, don't hand**. Not a patch: an accepted cost.

---

## 3. The selection arm, and the control that killed it

**The idea (user):** offer the model the town clue's whole ranked menu and ask which item best
identifies the place, instead of the deal choosing for it.

Built as **two generations, not a clause**, specifically so S76's merged *"build around the most
distinctive thing"* failure — over-stripped prose, confabulated specifics — could not recur: stage 1
can only emit a number, so there is nothing in it to confabulate; stage 2 narrates with
`CLUE_TASK_TOWN_V1` byte-identical. Menu widened 2 → 6 while **narration stayed at one item**, so the
S97 tour-dump pressure went down, not up.

**Batch A (unshuffled) looked like a strong positive.** 22/24 parsed, **22/22 chose over our ranking**,
repeatedly rejecting a famous-but-wrong lead — Alcatraz Island for *Castro*-Noe Valley, Saint John for
Jost Van Dyke.

**Batch B (shuffled) killed it.**

```
n=24   mean POSITION on page 0.68   mean RANK in our deal 0.55   (0.50 = no preference)
position {1:1, 2:4, 3:1, 4:6, 5:2, 6:10}      rank {1:1, 2:5, 3:5, 4:4, 5:6, 6:3}
```

**10 of 24 picks took the last item shown** (uniform is 4); the rank histogram is near flat. Unshuffled
our lead always sat at position 1 — the one position it almost never picks — so **a positional habit
read as a judgement about our ranking**. The instrument was checked before the verdict was believed:
the deal's lead reached the last position **twice in 24 menus** while the model picked last **ten
times**, so the shuffle worked *against* the effect.

⇒ **A small model asked to select from an enumerated list is answering a POSITION question.** Any
result from such a prompt is uninterpretable without an order control, and the control is one line. It
also cost a generation per clue — clue wait **0.0 s → 21.9 s** — against the session's biggest known
weakness. **Reverted in full**, on S94's rule about unused hooks for rejected practices.

**Also measured on the way, and not readable as a loss:** grounding fell 74% → 46% under the arm,
because the model shifted item type toward **events and activities** (*Concerts on the Square*,
*Fashion Week*, *Ghost Grappling Competition*), which are naturally **narrated, not named**. The
decisive case scored `named = 0` and was one of the best clues in either arm — *"the Wisconsin Chamber
Orchestra on the lawn adjacent to the State Capitol grounds"*. `named` is a proxy for grounding and
they diverge where naming is unnatural, firing on a new surface.

---

## 4. What the experiment found by accident, and what shipped

**Sitelink rank puts the famous thing furthest away.** Replayed offline over 29 recorded games, the
lead was **not the nearest available pin in 17 of the 19 games that had a choice**:

| anchor | led with | sat unused in the same pool |
|---|---|---|
| San Francisco/**Castro**-Noe | Alcatraz Island 7.4 km (65 sl) | **Pink Triangle Park 0.2 km** |
| **Mykonos** | Delos 7.9 km (80 sl) | **Paraportiani 0.4 km** |
| **Karachi** | Mazar-e-Quaid 3.5 km | **Masjid e Tooba 0.0 km** |
| **Heerlen** | Aachen 13.8 km (143 sl) — another **country** | Kasteel Hoensbroek 6.0 km |
| **Basel** | Goetheanum 9.1 km — another **town** | Dreiländereck 2.5 km |

Not a sort bug — **what sitelinks measure**. Fame rises with distance, because a wider net catches
bigger fish, so *most famous inside the radius* trends toward *somewhere else*. Same finding the
sitelink probe reached from the other side.

**Shipped: the clue lead ranks by distance BAND, then fame.** Pure distance was tried first and is too
blunt at a near tie — it moved Amsterdam's lead from the **Rijksmuseum** (1.2 km, 70 sl) to Natura
Artis Magistra (1.1 km, 30), a hundred metres discarding the most identifying building in the city,
and lost Vilnius the **Vilnia**. **1 km is measured, not asserted**: it keeps every win pure distance
had and recovers the two it lost, while 2 km gives away Karachi's 0.0 km mosque. Scoped to the clue
lead; the opener still feeds the fetcher's order.

**Also shipped: dedup a pin against a listing by QID.** Paris/1st was offered the Louvre **twice** —
`Louvre Museum` (pin) and `Musée du Louvre` (listing). The strings share no token, so no name
normalisation could equate them. A QID *is* identity, so this is a **stricter** test than the name
match, not the containment rule S91 rejected. **Found only because the arm printed the menu it was
offered** — an instrument built for one question finding a defect in another.

---

## 5. The verification batch

Fresh draw ×10 on the shipped ranking. **The pre-registered risk did not materialise**: nearer pins
mention the town far more often, so leak-drops and strip residue were expected to rise — they did not
(**strip residue 6/37 fed, 0 reaching a player**, against 6/34; **3 drops**, against 3 and 6).
Grounding **20/24 (83%)** against 21/25 and 17/23. Welds 0. Latency back to a 0.0 s median.

The leads do their job — Fisherman's Wharf → **Lombard Street 0.8 km**, Visby → **Gotland Museum
0.9 km**, Worcester → **Cathedral of Saint Paul 0.8 km** — and where they still fail (Boston/Jamaica
Plain → Freedom Trail 7.4 km, Toucheng → 12.4 km) **the pool had nothing nearer**. The failure moved
from *we chose the distant famous thing* to *there was nothing else*, which is a supply problem.

**New on the carried list:** the **orphan possessive is back** (2/37 fed, 0 reaching a player) —
Singapore/Orchard's *"located in one of **'s** largest shopping malls"*, the strip removing
*Singapore* and leaving the `'s`; the class S103 fixed, so the fix is incomplete or this is a variant.
**Iwakuni came out `unframed`** — no centre, the board stayed on the globe. And the rotation lead
skewed hard to **Eat 10/13**.

---

## 6. Settled by the user this session

- **Nearest is not guaranteed best, and the model cannot make that call** — confirmed by §3. *"We do
  our best but explicitly don't tune for the edge cases."* ⇒ Madison (Lake Monona → Henry Vilas Zoo)
  and Basel (Goetheanum → Birs) are **left alone**.
- **The end-game tap-fest cannot be eliminated** — we do not have the detail to narrow a player to a
  town. **A finding, not a defect.**
- **Leak by fame: accepted** under *derive, don't hand*.
- **Images arrive revealed by default**; blur-and-click-to-reveal is a later refinement.
- **Rotation is confirmed locked** — settled by reading the library rather than by a device poke:
  `GestureOptions.RotationLocked` in maplibre-compose 0.15.0 sets `isDragRotateTilt`,
  `isTwoFingerRotate`, `isTwoFingerTilt`, `isRotateVelocity` and `isKeyboardRotateTilt` all false, and
  it is wired through `MapOptions` at `MapGuessSurface.kt:139`. **The user's "rotation works" was
  DEVICE ORIENTATION** — the pane resizes into landscape, which separately confirms the S104 crash fix
  under real orientation changes. Two different things, and the distinction mattered.

## 7. Evidence on disk (local — `docs/test-results/` is gitignored)

`session-105/ladder/` (the S100-owed batch) · `select-arm/{baseline,model-pick}/` (place-matched, 10
each, split by their `clue_select_arm` stamp) · `shuffled/` (the control) · `ranking/` (the
verification batch) · `pre-registered.md` and three `findings.md`.
