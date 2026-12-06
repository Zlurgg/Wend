# S136b — BONSAI ON ITS OWN RAIL: 9 BROKEN, NOT FEWER, AND A COUNTER THAT NEVER STARTS AT ZERO

> **Ran in parallel with S136.** Kickoff: [`session-136b-bonsai-rerun-kickoff`](../../plans/session-136b-bonsai-rerun-kickoff.md).
> **The answer: restoring Bonsai's own opener rail (`V11`) does NOT cut its broken count — 9 of 15
> (7 strict), against 7 for S133's Bonsai and 3 for Apple in the same judge sitting. Apple stands as the
> web writer.** **824 tests** (29 `androidApp` + 795 shared). CLAUDE.md untouched — the main line owns it.

---

## 1 · Commits

| commit | what |
|---|---|
| `feat(s136b)` | `default-v11` in `armRailsNamed` (`DEFAULT.copy(openerRail = V11)`, one variable, test-pinned); Android takes a launch-time arm, `--es arm <name>` on `.game.WendActivity`, read once, an unknown name fatal, the unnamed launch still `armRailsNamed(null)` |
| `docs(s136b)` | this file and the arc-map row |

**Data, not in git** (`docs/test-results/` is ignored): `docs/test-results/session-136b/` —
`arm-bonsai-v11/` (15 records + the frozen inputs), `export-bonsai-v11/`, `blind-read.md` +
`.reveal.json` (Apple · Bonsai S133 · Bonsai v11, 45 versions), `judge-read.md`, `judge-four-axes.md`,
`fact-check.md`.

## 2 · The run

Emulator `Wend_Bonsai`, **backend CPU** (read from the log line, not inferred), launched
`am start -n uk.co.zlurgg/.game.WendActivity --es arm default-v11` → `playing arm 'default-v11': v11
sampled rotate mask path askpip`. The user pressed GENERATE. **15/15, 0 failures, 13:40 → 00:33**
(emulator clock; not a cost figure).

**The frozen inputs were byte-identical** to S133's Bonsai run (`ab-anchors.json`,
`itinerary-context.json`, `cmp` on the device copies before the run), and after it every record matched
S133's on `menu`, `near_pins` and every rail except `opener_rail`.

**My error at the pull:** the user said *"all 15 done"* while Oxford was still writing its record
(the batch was in its last scripted ladder). `pull_records.sh` took 14 and cleared; the 15th was written
a minute later and pulled separately. **Nothing was lost** — the clear removes only files present at
that moment — but a "done" read off the screen is not a completion condition (CLAUDE.md's *key on what
is written*): check the count is 15 before pulling.

## 3 · The control did NOT hold on the angle — and neither run started at zero

The pre-registered matching was *run order matches S133's, so the angle matches*. **It differs in 14 of
15.** The pick is `viable[counter mod n]` (`BonsaiPrompts.OpenerAngle.rotating`); solving each run's
angles for the counter gives a clean fit for both:

- **S133's Bonsai run started at counter = 2** (all 14 non-PLAIN games fit `index = position + 2`);
- **this run started at 1** (all 14 fit `position + 1`).

`rotationCounter` is process-scoped, but **something on the launch path consumes one before GENERATE is
pressed** — most likely the played game the game screen opens, which takes `rotationCounter++`
(`GameSession.kt:1239`). S133 consumed two. I assumed a fresh process means zero and did not check it
before the run. **For any future paired Android run: the rotation's start is NOT controlled by run
order** — either record the counter on the record or add a launch extra that sets it.

**Also not matched:** Sendai's rung chain degraded on this run (`chain_degraded`, TOWN-only ladder) —
the chain is a live reverse-geocode, not part of the frozen fetch. One game.

**User call:** read this batch now with the angle named as a confound (not re-run matched first) — the
decision row needed ≤ 1 broken, so a confound could not flip a result well above it.

## 4 · The read

Two fresh blind subagents over `blind-read.md`, three writers shuffled per place. **The S134 judge
prompts were not saved**; these were rebuilt from the bar quoted in S134's `judge-read.md` header and
`reading-results` §1 — same criteria, not the same prompt, and a different sitting. Then the key, then a
fact-check subagent on every flagged v11 version against its own record's `user_message`/`fed_slice`.

| writer | judge-read broken | four-axes broken | judge union | fact-check (v11 only) | good (judge-read) |
|---|---|---|---|---|---|
| Apple | 3 (2B 11A 14A) | 3 | **3** | — | 2 (3B 7A) |
| Bonsai S133 (`V11_NO_SHORT_NOTE`) | 6 | 5 | **7** | — (S135: 10, 7 strict) | 0 |
| **Bonsai v11** | 9 | 6 | **9** | **7 confirmed + 2 borderline, 0 cleared** | 0 |

**v11 combined: 9 (7 strict).** Pre-registered decision row: Bonsai replaces Apple only at ≤ 1. **It is
nowhere near — Apple stands.** The S133 Bonsai arm reads 7 here and 11 under S134's judge: judge-sitting
noise is ~4 on this arm, which is why the comparison is made inside one sitting.

**What kind of errors (fact-check):**
- **Invented, still** — 4B (Melilla's Art Nouveau becomes *"concrete and steel, flat roofs"*), 7B (a tour
  line fused with a 7 km horse ride into a bus to Colca Canyon), 9C (*"HMCS Haida at the Vancouver
  Maritime Museum"* — nothing fed a location; 3,300 km west), borderlines 6A and 13A (*"Ferenc Deák
  drinking from the well"*).
- **Retrieval (source-inherited)** — 11C (the Verrières arboretum, the same off-anchor stop that broke
  Apple's 11A) and 15C (Parsonage Moor, North Leigh) — plus invented fusions on top.
- **Leaks the mask missed** — 2C (*"Dorrigo Rainforest Centre"*) and 14C (*"Santo Niño de Cebú"*, the
  accented form) — **the same two names that broke Apple's 2B and 14A.** Writer-independent: a mask
  defect, not a writer one.

**The row the fix could buy its win with** (pre-registered): v11 openers are shorter — median **226 → 197**
words, min 142 → 79; `named` 38 → 33 across 15. **Not mush:** the two thin ones (12A 95 words, 14C 79)
are short and specific. So the rail did what it says on prose length and did nothing for invention.

## 5 · The blog result

**On a 1-bit 4B model, the anti-florid paragraph shortens the prose ~13% and does not reduce invented
facts** — 9 broken with it, 7 without, in one judge sitting, n=15, one unseeded draw each (*one draw is
not a band*; the difference is inside the noise, the direction is not a win). Invention is the model, not
the register.

## 6 · Optional: the first host number for Bonsai

**Bonsai-4B-Q1_0 on this Mac (M3, Metal, mainline Homebrew `llama-cli` b10150): one opener in 10.6 s
wall** — S133's Rome prompt (923-char system, 6,626-char user), 400-token cap, Bonsai's sampler
(T 0.5, top-k 20, top-p 0.9); prompt 339 tok/s, generation 66 tok/s, 1.0 s user CPU (so on the GPU).
Mainline llama.cpp loads Q1_0 — no fork needed. Apple's native figure (S136) is 5.4 s.

## 7 · Handed to the main line

- **Apple stands as the web writer** (S135's pre-registered rule; Bonsai v11 9 broken, needed ≤ 1).
- **Two mask misses broke BOTH writers** — *Dorrigo Rainforest Centre* and *Santo Niño de **Cebú*** (an
  accented answer term). A mask fix, independent of writer; size it on the corpus first.
- **The Verrières/Parsonage Moor off-anchor stops broke both writers too** — the retrieval-radius item
  S136's kickoff already carries.
- **The Android angle counter is not reset by a fresh launch** (§3) — any future paired run needs it
  recorded or set.
- Emulator left with an empty `game-sessions/` (frozen inputs kept, as `pull_records.sh` intends).
