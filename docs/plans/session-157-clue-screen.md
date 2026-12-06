# S157 — the clue screen: pre-registration (written before the batch)

> Kickoff: [`session-157-kickoff`](archive/session-157-kickoff.md) step 2. Map: [`clue-prompt-anatomy.md`](../notes/clue-prompt-anatomy.md) §5.
> **Runs on the S157 feed** (`4868d20`: every splitter on `rungSentences`), so **no pre-S157 batch is a baseline** — the control
> is re-run here.

## The arms (only the clue SYSTEM prompt varies; `ClueRail`)

| arm (`wend-gen --arm`) | clue system prompt |
|---|---|
| `seeded-default-joined-past-trim-onway` (**control**) | `CLUE_SYSTEM_V1`, byte-exact |
| `…-clue-noground` | −CS2 −CS4 composed: *"Stay to what you were given below."* and *"; never invent dishes, signs, prices, or history"* gone. CS3 becomes *"Name real things."* — its *"from it"* pointed at CS2's object |
| `…-clue-ownwords` | V1 + *"Tell it in your own words, keeping names as given."* (50 chars, end of the system prompt) |
| `…-clue-placebo` | V1 + *"It goes in the notebook along with all the others."* (50 chars, same slot) |

**Pairing.** One fresh capture of 12 anchors (`wend-gen --n 12` on the control), then each subject replays that
`ab-anchors.json` with the control's `itinerary-context.json` copied in, so the opener's input is frozen. The process arm is
seeded, so **the opener must come back byte-identical across all four arms** — that is the control row, read first; any
anchor whose opener differs is dropped from the paired read and named. **New at S157: a seeded arm seeds its clues too**
(`stableSeedFor(anchor|clue|rung|handed items)`); before, every clue was an independent draw. Upper-rung articles are
still fetched live per arm (long-TTL, near-equal, not guaranteed): a clue whose `fed_slice` differs from the control's is
not paired and is named.

**What the seed does and does not buy.** Same seed, same prompt ⇒ same clue; same seed, one clause changed ⇒ a re-rolled
draw (S152: *a one-clause change re-rolls the draw*). So **read the between-arm SPREAD, with the placebo as the floor**:
an effect counts only where `ownwords` (or `noground`) moves a row clearly past where `placebo` moved it from the control.

## Rows — fixed before the batch

**Primary, the user's bar (S156), human read, blind to arm:**
1. **voice** — is it Pip (first person, something done or met), or the article reworded? per clue: Pip / mixed / article.
2. **fact value** — something a player can reason from, or a registry number / date string / nothing? per clue: useful / weak / none.

**Pre-registered RISK row — the row a win could be bought with:** **wrong or invented facts** (human read, each clue against
its `fed_slice`): a fact not in the feed, or the feed's fact changed. For `ownwords` specifically, a paraphrase that changes
a fact; for `noground`, invention returning once the grounding duplicates are gone.

**Counters (`post_batch_check.py`, reported, not targets):** named (TOWN), thin, unit named, guardrail, length (median/max
words), *"I saw"* openings, first person, recited ≥6 (reported only — recitation is not a target, user S156).

**Verdicts, decided now:**
- `ownwords` **works** if voice and fact value both improve over control by more than placebo's spread, and invented facts
  do not rise (≤ placebo + 1 at n≈36 clues). It then becomes a separate OPENER arm later (user), on its own bar.
- `noground` is **adopted as a removal** only if invented facts do not rise and nothing else gets worse (a removal must
  cost nothing; S153 veto: thinner clues fail it). Otherwise CS2/CS4 stay, now evidenced on Apple.
- **n=12 steers.** Nothing here concludes; a winner goes to an n≈30 confirm on fresh anchors.

## The word mask (`maskAnswerWords`, built OFF at S154) — settled on this batch

Run `MaskWordsCorpusRead` over the control's records after the batch: per game, count WRONG covers (a word covered that is
not the answer's) and SENTENCE-INITIAL covers. Keep it OFF if any wrong cover lands on a served clue or opener; propose ON
only at zero wrong covers.

## Host

`fm-writer --info` recorded before the batch (S132: a host OS update is a model change).

---

## Result (n=12, a STEER) — written after the batch and the blind read

**Run:** `docs/test-results/session-157/screen/` (local), `f8731d3`, host 26B131, 15:28–16:27. 12/12 records on every arm.
**Control row: the opener byte-identical on all four arms, 12/12.** 44 clues pair across all four (COUNTRY 9, REGION 3, TOWN
32); 7 do not — a TOWN clue that leaked on every attempt in one arm is dropped and the pools re-deal.

**Blind read** (a fresh subagent, no key, no counters; letters shuffled per row, `random.Random(157)`), 176 clues:

| arm | voice P / M / A | value U / W / N | **invented** | paired vs control (worse / better) | mean rank | ranked 1st | above control |
|---|---|---|---|---|---|---|---|
| control | 22 / 7 / 15 | 40 / 4 / 0 | **10** | — | 2.27 | 8 | — |
| −CS2 −CS4 | 18 / 12 / 14 | 42 / 2 / 0 | **28** | 20 / 2 | 3.30 | 6 | 10/44 |
| **own words** | **27** / 2 / 15 | 40 / 4 / 0 | **4** | 2 / 8 | **1.68** | **24** | **31/44** |
| placebo | 12 / 7 / 25 | 40 / 4 / 0 | **16** | 8 / 2 | 2.75 | 6 | 15/44 |

Invention by rung — control C2/R0/T8 · noground C5/R1/T22 · ownwords C1/R1/T2 · placebo C2/R1/T13. The reader's kinds: eyewitness
detail made up (*"guides stood with sticks in hand"*), facts welded across listings (the Flint Trail's clay onto Upheaval Dome),
small swaps (School St for Fisk St ×3).

**Counters over the same 44** (reported): first person 26 / 19 / 29 / 13 · *"I saw"* 23 / 14 / 26 / 9 · recited ≥6 **27 / 20 / 34 /
30** · TOWN named nothing 9 / 4 / 8 / 7 · max words 54 / 50 / 69 / 57 · clue rows refused for leaking 9 / 4 / 10 / 9 (noground's
drop is Nara's and Valletta's demonym, n=2). Flags flat: answer words 1 / 2 / 2 / 1 (Bangkok/Siam in all four; Nara unserved ×2).

### Verdicts, against the rows registered above

- **−CS2 −CS4: REJECTED — the duplicated grounding is load-bearing on Apple.** Invention 10 → 28, worse on 20 rows and better on 2,
  far past placebo's 16. Its lower recitation (20) and fewer empty TOWN clues are the win **bought with invention**, exactly the
  risk row. CS2/CS4 move from INHERITED to REMOVED-LB (composed).
- **own words: the strongest arm on every human row but one, and it does NOT meet the bar as written.** Voice P 22 → 27 against
  placebo's move to 12; invention 10 → 4 (2 worse / 8 better) against placebo's 16; ranked above the control in 31 of 44 and first
  in 24. **But fact value is flat (40 / 40 U)** — the row is saturated on every arm, so it cannot separate anything, and the
  registered bar said *both* axes. Recitation rose (27 → 34), which is not a target (user, S156). **One reader**, and two human reads
  disagree on ~2 of 12 (S118); the invention gap (4 vs 10 vs 16) is wider than that.
  ⇒ **A steer, not a conclusion: it earns the n≈30 confirm on fresh anchors** (control · own words · placebo), with the fact-value row
  re-cut so it can discriminate (useful vs weak is not separating at 40/44).
- **The placebo is not neutral**: voice A 15 → 25 and invention 10 → 16 from *"It goes in the notebook along with all the others."*
  (S118/S119: no clause is neutral). A confirm should bracket with a second placebo.

### The word mask

Over this batch `maskAnswerWords` covers in one game only — Bangkok/Siam Square, *"Siam"* (*"Siam Paragon"*, opener). No ordinary
word is covered. Whether *Siam* is the answer's word is S138's district rule (the answer is Bangkok): **the user's call**; stays OFF.
