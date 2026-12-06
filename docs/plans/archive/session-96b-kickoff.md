# S96b kickoff — paste this to start

> **S96 part 2.** S96 decided and built all four of S95's findings; it ran long and stopped before the
> device. Nothing below is a decision — the decisions are made. This is **verification, then the town
> clue**. Session file: [`session-96`](../../dev-logs/sessions/session-96-the-camera-and-the-four-findings.md).

---

## State at handoff

**341 tests green** (was 318 at S95). Debug APK builds (`-PwendOpencl`). `tools/read_ladder.py` runs
against the S95 batches and reports pre-S96 records as **UNREAD, not clean**. Nothing committed.

Four things changed, all on the game path:

| what | where |
|---|---|
| the camera frames the **whole established unit** (its own box; `sqrt(area)` square only when that box wraps the antimeridian; centre-only; globe) | `Ladder.kt` `rungFrame` / `establishedFrame`, `MapGuessSurface.kt` |
| the **bullseye scales** with the country — `min(25, max(5, 0.05 × sqrt(area)))` | `GuessScoring.kt` `bullseyeRadiusKm` |
| **zoom-8 fallback** on the answer's geocode, geometry stripped | `GameSession.kt` `lookupAnswerPoint` |
| the batch script scales to the **established unit** | `GameSession.kt` `scriptedMidRangeKm` |

Records now carry a per-rung `centre_lat` / `centre_lng` / `span_km` / `frame{south,north,west,east,whole_unit}`
and a game-level `chain_degraded`.

## Do this first: the camera, on a real game (~10 min)

**Still the only thing S95 and S96 have both left unverified.** Everything else has a test; nobody has
watched the map move.

It is now interpretable, which it was not before — a globe-framing bug would have looked identical to a
camera that never fired. Two new instruments:

- **logcat** prints, once the chain resolves: `frame the whole unit — …` / `frame the BULK only (its
  box wraps the antimeridian) — …` / `frame (lat, lng) centre-only` / `frame none — stays on the globe`
- **the record** carries the same, per rung.

Play one game:

1. Pin somewhere absurd ×3 → reveal-and-advance, country given away.
2. **Watch.** Does the board visibly shrink to fit that country — *all* of it?
3. Pin just over a land border → should bounce with *"I didn't leave X"*, cost no guess, show **no
   distance, band or arrow**.
4. Pin inside, ~15% of √area away → should read WARM.

**Draw anything except the USA or France** — those two are the antimeridian fallback, so they frame the
bulk and are the least informative check. Anything else in the corpus frames whole.

## Then: a ladder batch, read for the new fields

`runLadderBatch(10)`, pull with `tools/pull_records.sh` (**never a bare `rm` on `game-sessions/`**),
read with `tools/read_ladder.py`. What is new to look at:

- `CAMERA whole-unit / bulk-only / centre-only / unframed` — expect **almost all whole-unit**, with
  bulk-only only on US and French games.
- **`GAVE_UP` should be gone.** It was 2 of 10 at S95 (Vianden, Lijiang) and the script now scales to
  the established unit. If it is not gone, the scaling is not reaching the script.
- **`chain_degraded`** — was 1 in 10 (Baku). Expect ~0; anything left is a hole zoom 8 does not fill.
- **the per-game bullseye line**, printed whenever it scaled below 25 km.
- Pre-registered risk, unchanged from S95: guesses/game median and wins should **not** move. The
  bullseye shrinking in small countries makes those games *harder*, not easier; a jump in wins means
  the script is manufacturing them again.

## Then S97's own job — the town clue

Unchanged. **`BonsaiPrompts` has no clue prompt at all** (S93 audit); the pool is (menu items the opener
did not name) ∪ (near-pins it did not name), reachable via `OpenerInfo.nearPins` and the top-level
`namedInOpener`; the one line to replace is the stub in `GameSession.serveRungClueIfDue`. **One attempt
with a failure gate — not best-of-N.**

## Carried into this session

- **An overseas answer under a globe-spanning country is off screen** (Réunion under France; 1 of 17
  units in the corpus). Inherent — the frame is answer-agnostic, and consulting the answer to fix it
  *is* the leak. Confirm it reads as "zoom out", not as broken, if a French game comes up.
- **The bands still scale to the country, not the region** (S94's caveat — a town hunt inside Texas is
  measured against the whole USA). Fixed by the S99 upper-rung fetch; deliberately untouched, because
  it moves what every band means.

## Do not re-litigate

Everything on the S96 list in CLAUDE.md, and in particular: **a square frame sized to `sqrt(area)`**
(measured clipping Atacama, Hokkaido and every island of Palau) · **Wikidata P625 as the country
centre** (it is the capital in a small country — Palau's *is* the answer) · **worrying that a
whole-unit frame leaks** (the player was just told the unit) · the retry on Baku (the hole is
deterministic at coarse zoom) · `ITINERARY_ATTEMPTS = 1` and `VERDICT_ATTEMPTS = 1` · the opener prompt.
