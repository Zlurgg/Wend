# S132 — THE GENERATION RUN: THREE FACTS, ONE MODE, TWO HOLES, AND A MODEL THAT MOVED UNDER US

> **Built the bench side of G1 and ran its Apple arm.** **820 tests** (29 `androidApp` + 791 shared),
> **782 on Native**, iOS builds. Six commits on `main`, one new public repo. Next:
> [`session-133-kickoff`](../../plans/archive/session-133-kickoff.md).

---

## 1 · Commits

| commit | what |
|---|---|
| `539caad` | `build(deps)`: AGP 9.4.1 → 9.5.0 (found uncommitted at open; kept on the user's call, verified 782 + 29) |
| `2a64b99` | `feat`: `generateCapturedLadders` — whole games over `ab-anchors.json`, fetch frozen, prefetch joined; iOS `-generate`, `run_ios_arm.sh generate`, an Android button |
| `39fae2e` | `fix`: an unserved clue is recorded with its mask; every opener and clue records `named_landmarks` |
| `26773fe` | `feat`: `tools/export_web_game.py` and `tools/blind_read.py` |
| *(close)* | the default simulator moved in `run_ios_arm.sh` / `read_mask.py`; the close docs |

**Public repo:** `Zlurgg/where-pip-went` (user confirmed the name) — README, MIT, `.nojekyll`, author
`Zlurgg <zlurgg.marq@gmail.com>`. **Pages is off**; there is nothing to serve yet.

## 2 · Step zero — the three facts, read from the S128 records (19 games, both platforms)

1. **Clue coverage: the records hold every clue GENERATED, and a bullseye stops the generating.** The
   prefetch writes every rung up front and `endGame` writes the queue's leftovers as `served = false`
   with their text — so S131's worry (*only the clues the auto-player asked for*) was wrong. The
   pipeline's maximum is **COUNTRY 1 text + flag, REGION 1 text + image, TOWN 3 text**. Every
   out-of-guesses game had all of it; **5 of 10 won games held 2 TOWN of 3**, because `endGame` cancels
   the prefetch mid-slice (Miryang's last clue landed 2 s before the end).
2. **The clue prompts need no rebuild.** `GameSession.kt:2350` is `fedSlice = userMsg`: `fed_slice` IS
   the whole user message (79 of 79 text rows carry it, heading on top, task at the bottom; the 25
   without are unit images). The system prompt is the constant `CLUE_SYSTEM_V1`, unchanged since the
   batch, and `AppleNarrator` passes both verbatim. **S131's "clue prompts are not serialised" was a
   planning claim nobody had read against the writer.**
3. **Android can replay a list — of OPENERS. So can iOS, and neither can replay a GAME.**
   `replayCapturedBatch` generates openers only; `runLadderBatch` draws its own anchors on both
   platforms (deliberately, S94). **Three arms over one place was impossible as the bench stood.** And
   `draw_anchors.py` writes the quant-spike prompt shape, not the app's `Anchor` list, so the app's own
   `-capture` (also a random draw) is what G1 uses.

So the plan's *one bench change* became one MODE doing two things: play a handed list, and finish the
prefetch before play.

## 3 · The mode

`generateCapturedLadders()` → `runLadders(fixed = anchors, completeLadder = true)`. The plain ladder
now also resets `frozenContext` on entry, so an earlier replay in the process cannot freeze a fresh
draw. **Five tests; the first pins the truncation on the PLAIN ladder** so the fix is not tested against
a defect the fixture cannot produce.

## 4 · The capture

`run_ios_arm.sh capture 15`, before which every file in the simulator's records directory was checked
against `docs/test-results` by hash: all saved except a 1.5 KB `ABANDONED_PRE_OPENER` stub
(`norfolk-island`, 27 Oct), copied to `session-132/sim-leftover/`.

| # | role | anchor | # | role | anchor |
|---|---|---|---|---|---|
| 1 | blog | Rome/Old Rome | 9 | game | Hamilton (Ontario) |
| 2 | blog | Dorrigo National Park | 10 | game | La Tuque |
| 3 | blog | Angkor Archaeological Park | 11 | game | Paris/7th arrondissement |
| 4 | blog | Kununurra | 12 | game | Chicago/Wicker Park |
| 5 | blog | Chapel Hill | 13 | game | Zalaszentgrót |
| 6 | game | Walnut Creek | 14 | game | Cebu City |
| 7 | game | Arequipa | 15 | game | Oxford |
| 8 | game | Putrajaya | | | |

Lopsided — five US/Canada candidates, both Australian anchors in the blog set — and honest, so it
stands. Arequipa was also an S128 draw.

## 5 · THE APPLE ARM FAILED 15 OF 15, AND IT WAS THE HOST OS

On the S111 device (iPhone 17 Pro, **iOS 26.5**): **0 games** — 13 `GenerationError -1` and 2
`unsupportedLanguageOrLocale` (Putrajaya, Zalaszentgrót), prompts 3.3–7.9k chars. The system log named
the `-1`: **`HostInferenceProvider … promptTemplateNotFound`** on every call. **The simulator runs no model
of its own; it forwards to the host's**, and the host had moved to **macOS 27.2 / Xcode 27.1** since
S128 (the user confirmed both updates). The **iOS 27.1** runtime — which accepts only the "iPhone Duo"
device type — wrote a clean 616-char Ames opener first try.

**What that makes the Apple arm:** the macOS-27.2 host model, almost certainly not the one behind the
verdict's numbers. Written to the verdict as §0c and to [`lessons.md`](../../notes/lessons.md). The
failed batch is kept as `g1/arm-apple-ios26.5-FAILED/`; its frozen fetch was complete (every place was
fetched before generation failed) and was reused, so the 27.1 runs met the same context.

## 6 · Two holes, found by starting the export

- **An unserved clue had no mask.** The leftovers' writer set `text` and not `masked_text` — since
  S123. Every reader so far counted those rows as supply; the web game is the first to SERVE them.
  Fixed through the same `hiddenAtRung` the served writer uses; **both tests fail with the field
  commented out.**
- **The win area was on no row.** It is every located menu item named in the opener or a revealed
  clue, by `namedInOpener` — a string rule with a fold that the page would otherwise have to port.
  `named_landmarks` now records it per text from `landmarksNamedIn`, **deduplicated because the
  opener's pool is `stops + stops`** (the first test run caught each landmark twice).

Plus one fact that needed no code: **the upper rungs' source is Wikivoyage**, and `fed_items` already
holds the article title there, so attribution is on disk.

## 7 · The Apple arm, twice

**Pre-fix (`arm-apple-premask`, 15/15):** no runaways, no repeated paragraph, openers 81–146 words,
masks visible in 5. Clues: TOWN 36 served, 25/36 grounded; **15 drops, all `LEAKED→LEAKED`**; 11 kept
after naming nothing; 9 of 91 pins wrong-country, every one voiced at COUNTRY. **Not exportable** —
the unserved rows lack the mask.

**On the fixed build (`arm-apple`): 15/15, 0 failures, 8 won and 7 out of guesses.** **59 of 59
text clue rows carry `masked_text` and `named_landmarks`**, served or not, and every opener records its
landmarks (0–6). No runaways, no repeated paragraph; openers 46–158 words (**Putrajaya's 46** is the
one to read, not to count — a length row is blind both ways). TOWN 34 served, 23/34 grounded, 7
generated and never reached; **14 drops, all `LEAKED→LEAKED`**; 9 of 91 pins wrong-country, all voiced
at COUNTRY. **7 of 8 wins carry all 3 TOWN clues; Oxford holds 1, and its other two are genuine drops**
(every attempt leaked *Oxford*), not truncation. 18:41 → 19:40 — an hour, because of the stall below.

**A ~900 s stall on single generations**, new this session: Angkor's opener took 905,084 ms and one of
its TOWN clues 900,814 ms; every other call 1–8 s. Two near-identical values look like a timeout and
retry inside host inference; the log does not say. The run went from a minute a game to an hour.

## 8 · The export and the read

`export_web_game.py` dry-run on S128 Matsue (`--legacy-ok`): the polygon simplified to 18.8 KB and
matched the rung's `jp`; three images copied under hash names with Commons credits; sources resolved
to Wikivoyage + Wikipedia. **It surfaced one more thing the plan assumed:** the ladder's TOWN `name`
is the raw Wikivoyage title (`Rome/Old Rome`), and the app's reveal prints it raw too — so the display
name (`Old Rome, Rome`) is formatted in the export as UI copy. `blind_read.py` was run on two exported
games and renders as the plan asks. Every deviation from the app is listed in
[`tools.md`](../../notes/tools.md).

## 9 · Not done

The Bonsai arm, the strong arm (two design questions open — see the kickoff), the fixture, the 45
exports and the blind read, and the page (steps 6–8).
