# S106 — the playtest that paid for itself in one game

**2026-09-01.** 474 tests green (was 456). Two human-played games, two 10-game ladder batches.

**Nobody had played since S100.** The session was scheduled to build the image channel and instead
spent itself on three defects that two games exposed — each of which had been costing real players
real games while five sessions of clue-only batches reported clean.

---

## The two games

Both `GAVE_UP`. The user's report was three sentences, and every one had a mechanism in the record.

### "the clues don't help to resolve the answer quite often"

The country rung went **0 for 2**. Davenport's was a vacuous restaurant paragraph. San Francisco's
misdirected (below). Iowa's region clue was four sentences of which **three say nothing** — call
centres in urban centres, 70°F in October, agriculture — with the one real Iowa fact (Maid-Rite
loose-meat burgers) buried third, and the player *"knew nothing of Iowa"*.

**Not fixed this session, and it is the deepest of the three.** It is clue *density* at the upper
rungs, not a weld or a leak.

### "if the user clicks out of the country/region… re-orientate the map for them"

Not a nicety — a bug, and it ended the game:

```
17:20:02  GUESS    Oklahoma 1083km  → 3rd region guess, REVEAL-AND-ADVANCE ("it was Iowa")
17:20:28  REFUSED  Tennessee   (outside REGION)
17:21:05  REFUSED  Michigan    (outside REGION)
17:21:28  REFUSED  Arkansas    (outside REGION)
17:21:32  GAVE UP
```

**Told the region and still unable to find it.** `MapGuessSurface` fits the established unit once per
rung and then, by an explicit decision, never fights a pan again — *"the commit-time check already
catches anyone who pans away"*. It does; it just leaves the board where you wandered to. Iowa's frame
existed and was `whole_unit: true`; nothing re-applied it.

That comment names its own escalation — *"if a playtest says the constraint is not legible enough,
clamping is the escalation"* — and the playtest said so. **The user's version is better than the
clamp it proposes**: the gesture stays free and only the refusal moves the camera, which is already a
moment the game speaks.

### "fed the answer? in the clue or was just plain confusing"

Both, in one game.

**Fed the answer.** The town clue named **`San Francisco Opera`** at the anchor
`San Francisco/Civic Center-Tenderloin`. `forbiddenPhrases` splits the label on `/`, so *San
Francisco* **is** a forbidden phrase here — and the scan cleared it, correctly and by design:
`detectLeak` strips handed names before scanning, longest-first, so **the handed name swallowed the
forbidden phrase inside it**. That rule is what lets *Whitstable Castle* clear (S86) and it is right
for an *obscure* name. It is wrong for `<town> + generic noun`, where the player needs no knowledge at
all. They gave up **four seconds** after reading it.

**Confusing.** The country clue: *"The Appalachian Mountains in Georgia feature a range of climates
from subtropical in the south to continental temperate in the north."* The answer was San Francisco.
Its source is a caption:

```
[[File:Craggy Gardens-27527.jpg|thumb|The [[Appalachian Mountains]] in [[Georgia (state)|Georgia]]]]

In short, much of the contiguous U.S. has climates ranging between '''subtropical''' …
```

**The top carried item, observed reaching a player, doing worse than reciting** — it invented geography
and pointed at the wrong state.

---

## What shipped

### The board returns when it bounces you

`LaunchedEffect(fitFrame, refitToken)`, the token a count of `PinRefused` events **derived from the
timeline** rather than held as a second copy of state that can drift from it.

### A fed item whose own name is the answer is the last resort

**Measured before deciding** (`tools/probe_name_hand.py`, 1,044 games / 343 clues with fed items):

| | |
|---|---|
| fed items carrying the **anchor's** own name | 48/526 — **9.1%** |
| fed items carrying only the **country's** name | 87/526 — 16.5% — *free at the town rung by design* |
| clues fed at least one | 44/343 — 12.8% |
| **cases the model wrote it to a player** | **16** |
| **clue pools a blanket drop would empty** | 14/343 — **4.1%** |

⇒ **demote, don't drop.** A silent rung is the worse failure and an anchor whose own name is
unavoidable is a structurally clueless class we already accept. A stable sort sinks these to the back
of their own tier, so they are fed only in the 4.1% where nothing else exists. The predicate routes
through `detectLeak` so **selection and the output scan cannot end up with two answers to one policy
question** — the S81 mistake that reappeared inside one rail at S101.

**Splitting the two classes is what makes the number actionable**: merged, the probe reports 25.7% and
recommends a change that would strip *National Museum of Pakistan* from a town-rung clue in a game
where the country was announced three bubbles earlier.

### A File link becomes its caption, terminated

In `cleanWikitext`, **before** the generic wikilink rules — they consume the `]]` that marks where the
caption ended, which is exactly what CLAUDE.md's carried item means by *"needs a raw-section
extractor"*. Bracket-depth matching, because the real caption holds two nested wikilinks that
`[^\]]*` cannot span. **53 of that article's 65 File links** carry an unterminated caption.

### The scripted miss aims into the established unit

The bearing was `(67°·n + rotation·60°) % 360` — a fan around the answer that knows nothing about
where the unit is. It now aims at the unit's centre, **floored clear of the bullseye**, because aiming
shortens the distance and a scripted guess inside the bullseye manufactures a win (S95's contaminated
batch). The three opening far misses are kept: pre-establishment, so unrefusable, and they are what
exhausts rung 0 and exercises FROZEN and the wrong-country routing.

---

## The batch read (10 games, against S105's ladder batch)

| | S105 | S106 | |
|---|---|---|---|
| fed items naming the anchor | 6/71 — 8.5% | **1/67 — 1.5%** | ✅ |
| …written to a player | 2 | **0** | ✅ |
| guesses/game (median · total) | 8 · 70 | **6 · 60** | ✅ |
| pin refusals | 3 in 2 games | 2 in 1 game | noise at n=10 |
| recitation | 23/40 (58%) | 20/36 (56%) | unchanged, as pre-registered |
| opener naming (median) | 2 | 2 | unchanged |
| strip residue | 3/40 | 7/36 | **not ours** — all `redactKnownPlace` |

**The weld fix has a controlled proof.** Letchworth State Park was fed the *identical* caption from
the *identical* US Climate section, twice, and the clue did not make it the subject: *"Its geography
includes steep mountain ranges and diverse climate zones, from humid subtropical conditions in the
south to temperate…"* **Georgia is gone.**

### The pre-registered check that could not have failed

The row written to verify the weld fix — *image-param residue in anything fed to the model* — came
back **0**, and **S105 came back 0 too**. The 108 openers carrying `thumb|` are all sessions 40–56;
every session from 83 on is zero, because the opener stopped feeding raw article prose and now feeds
structured listings and pins. **A corpus-wide count spanned a dead architecture and was quoted as a
present-tense fact.** See [`lessons.md`](../../notes/lessons.md).

### The two surviving refusals are not the aim's fault

Both Letchworth → Ontario. The obvious next fix — narrow the bearing spread — was **measured before
being made**, and at the distance the script actually used (200 km, `SCRIPT_NEAR_FRACTION`) *every*
spread from −36° to +36° lands in Ontario, **including 0°**: due west of Letchworth is the north shore
of Lake Erie. Aiming at a centroid is not a proof of staying inside a non-convex unit. **No change
made.** The first pass of that probe used 595 km, reported every spread safe, and would have stopped
the investigation.

---

## The finding the batch produced, and the change it did NOT justify

Four served upper-rung clues were fed a caption. **Two confabulated on it:**

- `Cepelinai or "Zeppelins"` → *"the local **airship**, known as a Cepelinai, is commonly used for
  transport and observation."* It is a potato dumpling.
- `Outdoor café in **Yangon**` → *"**The café** serves rice-based dishes…"*, in a game answered by
  Pyin U Lwin — a definite referent invented for a label, in the wrong city.

One recited harmlessly (`Buffalo wings served with celery and blue cheese` — a real fact); one
correctly ignored it (Letchworth). Terminating a caption stops it corrupting its neighbour; it does
not make it prose, because **a caption's meaning lives in a photograph we do not feed**. A survey of
66 captions across eight fed articles found roughly three quarters are labels rather than facts, and
many name a place *inside the unit that is not the answer* — the Georgia failure's whole class.

**`renderFileLinks(dropCaptions = true)` was built, unit-tested, and left switched off.**

> *"We don't make changes on one finding — there are too many possible outcomes for that."* (user)

n=4, one batch. And a second batch then ran on the switched-ON build by accident of timing — the
revert was source-only and never installed — which is how the decision got its other half the same
session.

## The second batch: the cost side, and it is zero

| | batch 1 (kept) | batch 2 (dropped) |
|---|---|---|
| captions reaching a feed | 4 served clues fed one, **2 confabulated** | **0 of 83 available, across 8 articles** |
| clues served / dropped | 36 / 5 | **39 / 4** |
| COUNTRY · REGION · TOWN served | 9 · 3 · 24 | **10 · 5 · 24** |
| grounded | 21/24 | 21/24 |
| recitation | 20/36 (56%), longest 15w | 16/39 (41%), longest 11w |
| welds fed → reached | 3 → 1 | **1 → 0** |
| opener `ends_clean` | 9/10 | **10/10** |

**83 captions available and 0 reaching a feed** is what makes this a test rather than a vacuous green.
**No rung went quiet — the opposite**, which is the cost the n=4 finding could not speak to.

**Recitation and welds are NOT claimable.** Batch 2 is a fresh random draw, so its anchors and
articles differ. ⇒ **shipped**, on the cost being measured at zero against a large denominator.

## What the batch-2 human read found instead — and it is the user's first complaint

Three mechanisms, **none of them captions**, each with a fed slice behind it.

**A value template is deleted like a metadata one, and the model fills the hole.** The US article says
`Temperatures over {{f|100}} sometimes invade the Midwest… with all time records as high as {{f|115}}.`
`RE_TEMPLATE_FLAT` deletes any `{{…}}`, so we fed *"Temperatures over  sometimes invade the Midwest and
Great Plains, with all time records as high as ."* — and the clue invented *"exceeding 90°F"*,
*"105°F or higher"*, *"120°F"*. **74 of 148 templates deleted from the fed sections of 15 articles carry
a number, and `{{f}}` alone is 36**, so this is a structural count and shippable on its own.

**The rotation window can open on a pronoun.** Vianden's slice began *"Typically found served at
outdoor events such as markets or funfairs **they** are absolutely delicious…"*, the antecedent cut off
by `Eat+1`. The clue said *"**The dish** is typically served…"* and **never named the dish**.

**A city's statistic generalised to the unit.** Florida's slice: *"**Miami** is most notable, where
nearly 80% of residents do not speak English as their native language."* The clue: *"**The state** is
home to… nearly 80%…"* Real number, wrong subject — the same shape as San Francisco/Mission's country
clue placing *"coastal areas along the **Mediterranean Sea**"* in the United States.

⇒ **the upper-rung clue's quality problem is much bigger than captions**, and it is exactly what the
player reported first.

**The first of the three shipped the same session**, because it is a structural count rather than a
behaviour seen a few times: across the fed sections of **40 articles, 199 of 387 deleted templates
carry a number**, `{{c}}` ×56 and `{{f}}` ×44 being half. `renderValueTemplates` emits the primary
value and its unit **and stops** — the real templates render both (`{{c|20}}` *is* `20 °C (68 °F)`),
and this very batch produced *"fell between 20°C and 68°F"* from prose of that shape, so handing over
the conversion would trade a hole for a fake range. Currency is excluded on purpose: S102 measured a
clue spending half its words on a forint price list, and a currency symbol is a typed forbidden term
at some rungs. `{{snd}}` is rendered too — deleting it welded the words either side.

**It is unread on a batch.** The check for S107: no invented temperature, and recitation not rising on
the new numbers. **(b) and (c) are one batch each and were not changed on.**

---

## Carried out of this session

- **Captions confabulate when isolated** — pre-registered above, decided at S107.
- **Upper-rung clue DENSITY** — Iowa's three vacuous sentences out of four. Untouched.
- **`redactKnownPlace` residue** is the whole of the strip-residue row (7/36, all `in ,` / `of .` on
  near-pin lines, 0 reaching a player). The carried two-rules-asymmetry item, now with a count.
- **Opener length median 195 → 225, max 307, `ends_clean` 10/10 → 9/10.** Unattributed; length has
  ~20pp between-draw variance at n=10, so it is flagged rather than claimed.
- **The image channel has now slipped two sessions.**

---

## And the context budget, deferred by four sessions, decided here

**69.9 KB auto-loaded → 42.2 KB.** S103's closing note was that the next cut is *a decision about what
stops being loaded, not another prune*, and S104, S105 and S106 all added to it without making that
decision — this session alone took it 58.4 → 69.9 before the decision was made.

**Four categories unloaded, none deleted:**

| | |
|---|---|
| [`docs/notes/session-close.md`](../../notes/session-close.md) | the close checklist, the `@`-import convention, the budget and the prune taxonomy — every instruction in it fires **once, at the end of a session**, so carrying it in every context window was itself the cost the budget exists to stop |
| [`docs/plans/README.md`](../../plans/README.md) | the plans index. A lookup table; CLAUDE.md keeps the four live docs inline |
| the tools list | one line each — what a tool ANSWERS stays loaded, what it is WRONG about was already in `tools.md` |
| the *Next session brief* | three lines. The kickoff is `@`-loaded, so the brief was restating an auto-loaded file — **CLAUDE.md's own duplication test, failed by this session earlier in the day** |

**The main lever was the rules.** 83 of them had drifted to a **242-byte mean** against the section's
own stated convention of *one line and a session citation*. Compressed to roughly a third — which is
**enforcement of the existing rule, not a new cut**: the derivations already live in `lessons.md`, and
the trigger is the half that has to be loaded because it is what makes you stop and go and read.

| | before | after |
|---|---|---|
| CLAUDE.md | 48.2 KB | **27.5** |
| the kickoff | 14.3 KB | **7.7** (S103 set that slot at 9 KB; this session's had grown past it) |
| MEMORY.md | 6.7 KB | 6.7 — untouched, every line is a pointer that earns it |

**Checked rather than claimed:** 71 of 72 triggers and standing obligations verified present across
the loaded-plus-linked set. The 72nd was the check itself using a curly apostrophe.

**Nothing was archived by surface** — S103 found that category nearly empty and archiving by it would
have unloaded live lessons. That trap is now recorded in `session-close.md` so the next cut cannot
fall into it.

**40 KB exactly is not reachable** without unloading something genuinely live. 42.2 is 5% over, and
what remains is the current state, the road, the conceit, the doctrine, the carried list and the rules
that fire — none of it a copy. The S106 kickoff's own analysis had predicted ~47 KB as the realistic
floor; unloading categories rather than pruning beat it.
