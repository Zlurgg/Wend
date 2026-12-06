# S109 kickoff — the town image, and it is already decided. Paste this to start.

> **S108 shipped the unit channel and it worked.** A flag reached a player once and earned the rung.
> Then a user question found a dead property inside it, and behind that the finding the session is
> named for: the supply figure this arc has designed around was keyed for a surface the channel no
> longer runs on. Read: [`session-108`](../../dev-logs/sessions/session-108-the-channel-and-the-key.md).

---

## 0. The order

**§1 is DESIGNED, not proposed** — the decisions are the user's and the numbers are measured. The
whole spec is [`image-channel`](../image-channel.md) **§S109 (§3b–3e, §4–§8)**; read that, not a
restatement of it here.

1. **Build the town image** (§1). Nothing is open except the code.
2. **Play a game.** Not a batch first: two of the six read rows are player questions and a clue-only
   batch cannot serve a clue to anybody. S106 and S108 are both standing proof that a played game
   finds what batches miss.
3. **Then a batch** against §2's rows.
4. Only then §3.

---

## 1. The town image — build order and the two traps

**The rule, in one line:** a town clue is served **with** the image of the item it named; if it named
nothing, the item it was fed. **59% of clues, zero mismatches**, no cap, no gate, no fallback to
design.

Build in this order — the first item is the one that fails silently:

1. **`RevealedClue` must carry text AND an image.** Its contract is *"exactly one of text/image"*
   (S62) and `ChatThread.toChatItems` checks `image != null` **first**, so a clue with both renders
   the photo and **silently drops the words.** Both halves change together, and a projection test is
   the cheap guard.
2. **Key on the NAMED item.** `namedInOpener` already runs at the town rung for the grounding gate
   (`generateRungClue`, `gateOnNaming`) — it counts how many fed items were named and throws away
   **which**. Recording that is the whole change.
3. **The QID.** `NearPin.qid` for a pin; **`Listing.wikidata`** for a menu listing — fetched and
   recorded since S81 and never read by anything. It is **24% of the supply**.
4. **Two URLs, one asset.** `?width=40` blurred → tap → `?width=640`.
5. **The record**, on the S108 pattern: which item, which QID, which source, revealed or not.

**Trap A — do not blur on the client.** `Modifier.blur` is **API 31+ against `minSdk = 24`**, where it
is a **silent no-op that renders the sharp photograph.** The `?width=40` thumbnail is 837 bytes, reads
as the heavy blur the plan asks for, and keeps the sharp bytes off the device until the player asks.

**Trap B — the reader.** An image row must leave `read_ladder.py`'s clue loop **before `clue_rungs`
and before `clues_served`**, exactly as S108's does, or it is both counted by instruments that cannot
see it and folded into the text channel's denominators.

---

## 2. Its read rows — and two of them need the played game

Recitation, welds, residue, misattribution and the leak scan all take a **string**. None of them can
read this channel; all of them would report a clean pass on a broken one.

| row | computable? |
|---|---|
| **does the blurred state read as a clue, or as a broken thumbnail** | **no — a UI read, and cheap** |
| **does revealing end the game** — the town IS the answer | **no — needs a player** |
| supply against the 59% / 1.29-per-game projection | yes |
| which source answered — pin QID vs `Listing.wikidata` (28% / 24% predicted) | yes |
| did the image match what the clue said | partly — the named item is on disk |
| the ~41% with no image | yes — the rung must serve text exactly as today |

---

## 3. Carried from S108, in the order the evidence supports — AFTER §1 and §2

1. **The arrow-only rung is still PROJECTED.** 0 of 42 rungs silent, so the unit channel's founding
   argument has never had an opportunity. Not fixable by trying harder — it needs the units drawn.
2. **The P94/P158 fallback is UNEXERCISED.** 42/42 answered on P41; Uttarakhand and Yunnan were not
   drawn. A null result still needs a denominator.
3. **Does a flag resolve the unit, and TOO fast?** n=1, and that player knew the answer.
4. **P948 page banner is unbuilt** — 100% at both upper rungs, free off the same entity read, and
   **derivable where a flag is knowledge-gated**. A pre-registered arm, not a change to make on one
   finding.
5. **The clue surface** — S107's §2 list is untouched and still has no counters: the dropped negation
   (seven batches), family-membership becoming co-location, a qualitative claim becoming a quantity,
   a rendered figure altered, the wrong unit noun, the clue narrating Pip.

---

## 4. What S108 settled, so it is not re-derived

| | |
|---|---|
| **the opener image STAYS** | user — it breaks up the wall. The doc's proposed inversion is **rejected** |
| **the image is a PROPERTY of a fed item** | user — so *does it relate to the content* is satisfied by construction. No selection, no cap, no fallback to design |
| **a coverage count is not a selection rule** | `wdt:` flattens rank and qualifiers; Germany's seven flags, the US's 49-star first statement |
| **P237 could never fire** | `wikibase-item` in 62/62 — check a property's **datatype**, not just its coverage |
| **`?width=` is the channel** | without it Commons serves SVG, Coil renders nothing, every text counter says clean |
| **two servable clue slots per rung, not three** | the third miss reveals-and-advances before the clue serves |
| **three supply figures, all correct** | 3.1/5%, 0.98/44%, 2.45/20% — one pool, three keys. Kept with their keying beside them |
| **no headroom in Wikidata** | every other image property moves supply 2.45 → 2.46 |
| **geosearch is town-level** | `KitTea Cat Lounge` → `Arizmendi Bakery bread.jpg` |

**Do not re-open** — the opener image's placement · the 2–3 cap (the rung's two slots are the ceiling)
· which pins get an image (there is no selection) · looking for more Wikidata image properties.

---

## 5. Five rules S108 earned; the trigger is all that belongs in CLAUDE.md

- **A COVERAGE COUNT IS NOT A SELECTION RULE.**
- **CHECK A PROPERTY'S DATATYPE, NOT JUST ITS COVERAGE.**
- **A NEW CHANNEL'S ROWS MUST LEAVE THE OLD READER BEFORE ITS COUNTERS RUN.**
- **AN ANCHOR LABEL IS NOT A GAME IDENTIFIER.**
- **WHEN THE SURFACE MOVES, THE KEY MOVES — AND THE SUPPLY FIGURE WITH IT.**

Derivations in [`lessons.md`](../../notes/lessons.md); instrument caveats in [`tools.md`](../../notes/tools.md).
