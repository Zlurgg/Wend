# S135 — THE READ: THE WRITER DECIDED ON THE PRODUCT, THE READ FACT-CHECKED, AND APPLE AHEAD OF BONSAI

> **One tool change, no app code.** **823 tests** (29 `androidApp` + 794 shared), **782 on Native**,
> unchanged; `guesser_eval/test_scoring.py` 9/9. Next: [`session-136-kickoff`](../../plans/archive/session-136-kickoff.md)
> (Apple, the main line) and, in parallel, [`session-136b-bonsai-rerun-kickoff`](../../plans/session-136b-bonsai-rerun-kickoff.md).

---

## 1 · Commits

| commit | what |
|---|---|
| *(close)* `feat(s135)` | `guesser_eval --cli --export` |
| *(close)* `docs(s135)` | the supersession of §2.2, the close, both S136 kickoffs |

## 2 · The order the read actually took

1. **`guesser_eval` built and run first, blind** (user: *"do the judge reads while I do my own read"* —
   both judge files already existed from S134, so the build was the remaining instrument). `--cli`:
   each guess and grade is its own isolated `claude -p` call (no API key, no spend; the shape of
   `generate_strong_arm.py`). `--export`: reads a web-game export, truth from each game's own `answer`.
   180 calls, `claude-opus-5-5`, 45/45 clean. Results held, labelled by writer, until the key.
2. **The user read place 1** (1A broken, 1B good, 1C not good — after discussion; free lines read whole).
   **The user asked for place 1's key; held** — the letters reshuffle per place, but the key teaches each
   writer's style, and places 2–15 would have been read half-unblinded. User: *"fair, keep it blind."*
3. **The user split the read:** *"you'll have to fact check them for being broken for me — if it's just a
   geographic or fact issue then I might not catch it."* Agreed: the user marks what reads well and makes
   sense; facts come from an instrument, checked against the source.
4. **The writer was decided on the PRODUCT, before the key** (§3). The read's job changed, so plan **B**:
   stop the user's blind read at place 1, set the judges side by side, open the key, fact-check.
5. **Side by side, written blind** (`g1/judges-side-by-side.md`) — then the key — then the fact-check.

## 3 · The decision: the web writer is an ON-DEVICE model (user)

*"it should be the small model … it's a story — small model generation of a game (no one doubts that a
larger model can do these things and the game isn't novel enough to be worth having on its own) …
otherwise we aren't demoing the product just the game."* Then: *"we can use apple foundation or bonsai,
both count as on device models … if apple is truly better than bonsai worth considering."*

- **§2.2 is superseded, not rewritten** — the pre-registered rule stays as the record, unapplied.
- **Known when decided:** the S134 judge's per-writer totals (Bonsai 11 broken). Recorded in §2.2.
- **And the user's framing that the app and the web game are different PATHS to the same game:** the web
  path is a batch generator that needs no app; the app is the bench. Planned at S136.
- **My error, corrected the same session:** I wrote into §2.2 that Apple needs the simulator. S110 had
  already run Apple's model natively on the Mac (`tools/fm-probe/`). Removed; re-check on macOS 27.2.

## 4 · The result

**The two judges** (S134, blind subagents): `judge-read` broken **18/45**, four-axes **9/45**; four-axes'
9 are a subset of judge-read's; the 9 extra are all wrong-fact calls. **After the key:**

| writer | judge-read broken | four-axes broken | fact-confirmed | **combined** | good (judge-read) |
|---|---|---|---|---|---|
| strong | 3 | 3 | — | **3** | 12 |
| Apple | 4 | 3 | 11A 15C (6A cleared) | **4** | 0 |
| Bonsai | 11 | 3 | 10 (13C cleared; 2A 6C 7B borderline) | **10** (7 strict) | 0 |

**Fact-check** (`g1/fact-check.md`): two subagents, the 14 flagged versions, each claim checked against
its own record's `user_message`/`fed_slice` and world knowledge.
- **Bonsai INVENTS** — almost every error is two fed items fused into one false claim (the Appian Way
  beside the Pantheon; a Halloween crowd in Civil War uniform at Bennett Place) or one fed sentence
  misread (*"from a 45° angle, looks like the ideal postcard"* → a bridge leaning at 45°), plus outright
  inventions (saguaros and desert tortoises in San Miguel de Allende).
- **Apple's are mostly RETRIEVAL** — off-anchor stops the fetch supplied (Verrières arboretum ~15 km out
  of the 7th; Parsonage Moor ~8 km out of Oxford). Apple's game-spoiling 2B/14A hand the town through a
  name the mask did not cover.
- **Strong's 3 are game-spoiling only:** the two known unmasked handed names (Oxford, Oulu) and a loop.
- **Limits:** only FLAGGED versions were checked; the judges are the strong writer's family — that
  flatters strong, and is even between Apple and Bonsai.

**Apple vs Bonsai: 4 vs 7–10 — Apple clear by more than the read's noise even on Bonsai's strict count.**

## 5 · Was Bonsai always this broken? (an Explore pass over S69–S133)

- **Invention is on record from S69** and was accepted as the 1-bit floor (S70, S77). S92's 12% genuine
  invention is the closest number — **but no earlier session counted broken-by-wrong-fact or checked
  against the WORLD** rather than the feed. 10/15 has no like-for-like baseline: neither a regression
  nor ruled out.
- **S133 did not run Bonsai's tuned setup** — its records say `opener_rail: V11_NO_SHORT_NOTE`, Apple's
  default since S121 (S128 moved Android onto it), which drops the anti-florid paragraph Bonsai was tuned
  with at S111. **That is S136b's question.**

## 6 · `guesser_eval` on the 45 — VALID, and it cannot separate these writers

Apple and Bonsai came back identical on every summary number. **Checked before believing it:** the
inputs differ (different `key_cues` per writer, one of 15 town guesses differs). It converges because
every writer names local landmarks: **ceiling town 13/15 for all three**; median town only for Rome and
Paris (strong 5/15 — it names more famous sights). **All three writers hit the intended difficulty —
solvable with knowledge, not without — and the instrument is flat across writers at n=15.** First real
run of the instrument; recorded in [`tools.md`](../../notes/tools.md).

## 7 · Carried

- **Retrieval radius** — off-anchor stops supply Apple's fact errors; S136 checks `carried.md` and sizes
  it before touching it.
- **The mask missed two handed names** (2B, 14A) — check `carried.md` / the mask's term set at S136.
- **Is "not broken but not good" a game worth shipping?** The G3 review read answers it (S136 §3).
