# S133 — THE THREE ARMS: ONE COUNTRY EACH, A STRONG ARM DEALT AGAINST THE WRONG OPENER, AND TWO PERMISSION BITS

> **G1's generation is done: 15 games × 3 arms, one country per place.** **823 tests** (29 `androidApp`
> + 794 shared), **782 on Native** (unchanged — the three new reads are JVM host reads). Next:
> [`session-134-kickoff`](../../plans/session-134-kickoff.md).

---

## 1 · Commits

| commit | what |
|---|---|
| `fix(android)` | `SessionRecorder` makes every record readable by others on write and sweeps the existing ones at start-up; a blob that exists and cannot be read is LOGGED, not folded into *absent* |
| `feat(s133)` | the strong arm: `tools/generate_strong_arm.py`, `tools/redeal_strong_arm.py`, and three host reads over the shared module — `WinDiscsRead`, `TownRedealRead`, `EmphasisStripRead` |
| *(close)* | the close docs |

**The arm data is NOT in git** — `docs/test-results/` is ignored, as S132's was. It lives at
`docs/test-results/session-133/g1/` on this machine: `ab-anchors.json`, `arm-apple/`, `arm-bonsai/`,
`arm-strong/` (with `calls.jsonl`, every prompt and response), and `arm-apple-replacements/` (the
four-game run). **S132's `g1/` is untouched** and is the record of the set before the swap.

## 2 · The anchors: one country each (user)

S132's 15 held **USA ×3, Canada ×2, Australia ×2** — *"there aren't enough for that to be a good idea"*
(user). **Kept the FIRST of each country in draw order, dropped the later repeats** (Kununurra, Walnut
Creek, La Tuque, Chicago/Wicker Park), and replaced each **in its own slot** from two fresh `capture`
draws (12 + 8) on the simulator, walking them in order and taking the first place whose country was not
already in the set. Never picked. The pool is heavy on US/Canada/Australia, hence two draws; Kumamoto
was skipped because Sendai had already taken Japan.

| # | role | anchor | # | role | anchor |
|---|---|---|---|---|---|
| 1 | blog | Rome/Old Rome (Italy) | 9 | game | Hamilton (Ontario) (Canada) |
| 2 | blog | Dorrigo National Park (Australia) | 10 | game | **Oulu** (Finland) · *was La Tuque* |
| 3 | blog | Angkor Archaeological Park (Cambodia) | 11 | game | Paris/7th arrondissement (France) |
| 4 | blog | **Melilla** (Spain) · *was Kununurra* | 12 | game | **San Miguel de Allende** (Mexico) · *was Chicago* |
| 5 | blog | Chapel Hill (US) | 13 | game | Zalaszentgrót (Hungary) |
| 6 | game | **Sendai** (Japan) · *was Walnut Creek* | 14 | game | Cebu City (Philippines) |
| 7 | game | Arequipa (Peru) | 15 | game | Oxford (UK) |
| 8 | game | Putrajaya (Malaysia) | | | |

**Melilla is now a BLOG anchor** — the replacement takes its predecessor's role.

## 3 · Apple

The 11 kept are S132's records. The 4 new ran on the same iOS 27.1 simulator in one `generate` over a
4-anchor list (**4/4, rails identical to S132's**), and their frozen fetches were merged into one
15-entry `itinerary-context.json`. **The guardrail threw on 4 TOWN clue attempts** (`ObjCErrorException:
The model's safety guardrails were triggered`) — the fail-closed behaviour the verdict already
describes; a row to read, not a fix.

## 4 · Bonsai — on the EMULATOR, and the two permission bits

User call: the emulator (`Wend_Bonsai`, CPU) rather than the handset — *"just slower"*. **15/15, 0
failures, backend `CPU`, 14:21 → 17:44** (the first game ~50 min, the rest 5–35). Not a cost figure for
Bonsai: emulator CPU (S109/S110).

**Matched on: the frozen fetch (`itinerary-context.json` byte-identical to Apple's), the menu, the system
prompt, every rail.** **Not matched on: the opener ANGLE line**, which differs in **13 of 15** — `ROTATE`
keys on a run-order counter, and Apple's arm was two runs. One line of the user message; the read's
notes must say it. The strong arm uses Apple's prompts, so it shares Apple's angles.

**What it cost to get the records off, in order:**
1. **`monkey -c LAUNCHER` started the S73 spike, not the game.** The app has TWO launcher activities;
   `BonsaiSpikeActivity` autoruns a 10-place CPU benchmark. Launch `.game.WendActivity` by name.
2. **The harness corner is a LONG-press** on an invisible 56.dp hotspot (S128) — a click does nothing.
3. **GENERATE failed with a bare *"Something went wrong."*** I had made `game-sessions/` with
   `adb shell mkdir`, so it was `shell`-owned `2770` and the app's user could not enter it. `readBlob`
   swallowed the failure as *absent*. Fixed on the device with `chmod 777`.
4. **…and that chmod cleared the directory's SETGID bit.** Files in `Android/data/<pkg>` inherit the
   directory's `ext_data_rw` group — which adb's shell is in — *only through setgid*. Without it every
   record took the app's PRIVATE group (`660`) and `pull_records.sh` was denied all 15, with no root on
   a Play Store image (`adbd cannot run as root in production builds`) and `run-as` blocked by FUSE on
   every mount path. **Released by the app itself:** `SessionRecorder` now `setReadable(true, false)`s
   every file it writes and sweeps the directory at construction; reinstalled (not uninstalled — that
   deletes `Android/data`), launched once, pulled 15.

**One defect, my own, twice.** Both permission failures came from making the directory from the shell.
The fix makes the records robust to whoever made the directory.

## 5 · The strong arm

**How it runs:** every Apple prompt is its own `claude -p` call — Apple's exact system prompt
(`--system-prompt`), `--tools ""`, `--strict-mcp-config`, `--setting-sources ""`,
`--no-session-persistence`, from a scratch directory so no CLAUDE.md is in reach. **592 input tokens on
the test call: the system prompt and nothing else.** This is *more* faithful than writing in-session:
Apple's clue generation never sees the opener, and neither does this. Model `claude-opus-5-5`. One
generation per prompt; no retry, gate, trim or mask. `CLUE_SYSTEM_V1` is read out of the Kotlin source,
not retyped.

**81 generations** — 15 openers + 66 clues; the 17 image-only rows carry over unchanged. Apple's
auto-play (guesses, outcome, verdicts, device, model) is cleared from the copied record so it claims
nothing it did not do.

### 5.1 · The clues were dealt against APPLE's opener — and that bit hard

The kickoff named it; the count made it a fix. **`WinDiscsRead`'s overlap column** asks, for every clue,
which of its FED items the record's opener names — the dealer's own question (`namedInOpener`, as in
`dealTownCluePools`). **Apple: 0**, by construction — the control. **Strong: 12 clues in 9 of 15
games, and 11 of the 12 wrote about the very thing the opener had already described** (a string check
said 10; it missed *"the cross planted by Magellan's expedition"*). Every one would read as a dull,
repeated clue — **a defect pushing AGAINST the strong arm, i.e. toward the comfortable answer**.

**`TownRedealRead` re-runs the REAL dealer** on the host — the record's own pins, menu, ladder and the
frozen place context, `alreadyNamed = opener`, rendered by `clueUserMessageFor`. **Validated first: over
Apple it reproduces 45 of 45 recorded pre-generated TOWN slices byte for byte.**

**Re-dealt against the strong openers it moved 31 of 45 slices across 13 games** — not 9. An item
Apple's opener had named comes back and shifts every slice after it, so Arequipa, Paris and Oulu
changed all three slices with no repeat in any. **"Re-deal only the broken games" would have matched
nothing**, so all 15 were re-dealt: the strong arm's town clues are now dealt against ITS opener, the
way the pipeline deals any arm. **33 regenerated** (31 changed + 2 that survived but moved position);
the two INLINE town rows (Oxford, San Miguel) were dropped — they exist only because Apple's gate
dropped a pre-generated clue during Apple's auto-play, a path an ungated arm never reaches.
**Overlap after: 0.**

**So the strong arm's town clues no longer share Apple's exact inputs** — same place, same pool, same
dealer, dealt against its own opener. The read's notes say so.

### 5.2 · Win discs

`WinDiscsRead` runs the REAL `landmarksNamedIn` over `picked_items`. **Validated in both directions on
Apple: 72 of 72 recorded lists reproduced, 35 of them non-empty (56 discs)** — a function returning
nothing would have passed on an all-empty corpus, so that was checked. Strong: 62 discs merged.

### 5.3 · Two things the read would have shown, and the user's call on each

- **Markdown is a tell in a blind read.** `**Monday**` headed two openers, `*titles*` in two clues. The
  app strips emphasis from every on-device text before display, so **`EmphasisStripRead` runs the REAL
  `stripMarkdownEmphasis`**: 4 texts changed, the raw kept beside as `raw_text`, win discs unchanged,
  zero asterisks in any displayed text. Two openers still begin with a bare `Monday` line — what the app
  would show for the same output, so it stays. *(My recommendation; the user answered the mask question
  and not this one — say if the asterisks should come back.)*
- **Two strong openers name the answer** through a handed name — *Oxford University Museum of Natural
  History*, *Coffee House Oulu*, *Oulu Castle*: exactly what the mask covers on the device arms. **User:
  (a), keep the plan** — the strong arm ships UNMASKED and the read marks them *broken*. That is an
  honest result: unrailed, the strong model leaks. If it wins, its shipped games need the mask anyway.

## 6 · What I would want the next reader to know

- **The angle mismatch (Bonsai vs Apple/strong, 13 of 15) and the re-deal (strong vs Apple, 31 of 45
  town slices) are both input differences the blind read inherits.** Neither is a defect; both belong
  in the read's notes beside *"the strong arm is unmasked"*.
- **`export_web_game.py` accepts a strong record** (Oxford exported to the scratchpad, 17.6 KB).
- **Apple's guardrail threw 4 TOWN attempts** on the replacements; the strong arm wrote every one of
  those slices.

**Carried:** the fixture, the export of all three arms, `blind-read.md`, then the page (S134); the
~900 s Apple stall, unread; the S132 carried list otherwise unchanged.
