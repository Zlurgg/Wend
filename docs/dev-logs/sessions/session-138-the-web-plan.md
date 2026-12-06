# S138 — THE WEB PLAN: THE PAGE GETS ITS OWN MODULE, AND THE ANSWER IS THE PLACE

> **Planning only — no code changed.** Tests not re-run: **824** (29 `androidApp` + 795 shared
> Android-host), **783 on Native**, **780 JVM**, **779 wasmJs**, as S137 left them. The plan is
> [`web-generator-kmp`](../../plans/web-generator-kmp.md) §0, §2, §3 — **that is the record; this file
> is the index.** Next: [`session-139-kickoff`](../../plans/archive/session-139-kickoff.md) — build the generator.

---

## 1 · Decided

| # | decision | whose | the one line |
|---|---|---|---|
| 1 | **F7's read: OK** | user | *"game seems fine"*. London/Covent Garden, Apple on the host. |
| 2 | **A `game-rules` module** holds what the page calls | user | Removes wasm's kept consts and js(IR)'s regex failures by structure. Boundary taken from the page's call list (§3.0). |
| 3 | **js(IR), not wasm** | user | JetBrains' guidance for shared logic under a web-native UI; 18 KB against 99 KB + a 196 KB loader. **Reverses S137's working default.** |
| 4 | **Module layout** | user, on the docs | Entry point per app (`generator/`, `web/`) over logic-only modules. `wasmJs` leaves `shared` at the split. |
| 5 | **js-joda needs no fix** | checked | No `game-rules` source imports ktor or `kotlinx.datetime`; it reached the wasm classpath only under ktor. Proved at the build by `check_web_bundle.py`. |
| 6 | **The answer is the place, not the district** | user | `London`, not `Covent Garden`. Display only: the win was already city-scale (24.6 km for the UK). |
| 7 | **Pin refusal on the page** | user | Win discs first, then a free refusal. Open water is refused once a unit is established, where the app allows it. |
| 8 | **TOWN-rung wording** | user | The bench keeps *"exactly"*; the page asks for the place. |

## 2 · What the data said about decision 6

- **191 of 869** distinct anchors in the records are `/` titles. 172 resolve to the city; **15 keep the
  district** because the city is already a rung above (Singapore 6, São Paulo 4, Hong Kong 4, Macau 1); 3
  old spaced labels are unchanged; 1 (`Miyoshi (Tokushima)/Iya Valley`) goes to the review gate.
- **The 50 park-type anchors have no `/`** and do not change.
- **It closes the district half of the off-anchor stop** (Big Ben is in London). A small town whose stops
  drift to the next town is untouched and still unsized.
- **Open, counted at S141 (§3f):** sprawling cities and big parks, where a disc on the article's point may
  miss a correct reading. Kakadu is ~20,000 km² against a ~2,000 km² disc.
- **Corrected in the session:** I proposed a new `answer_name` field before reading the exporter.
  `answer.name` already existed; A is an edit to `display_name()`. The comment in `scoreGuess` saying the
  25 km radius applies over ~28,000 km² is stale: it is 250,000 km².

## 3 · The review (fresh agent, code against plan)

**Eight defects, all verified, all fixed in the plan.** Nothing was compiled.

- **Split:** a fifth `internal` (`FRAME_SPAN_MULTIPLE`); `LadderTest` cannot move whole; the serialization
  plugin and `withHostTest` were missing.
- **Call list:** `buildAdvanceMessage` and `outsideEstablishedUnit` were missing — the second became decision 7.
- **Generator:** `FmWriterNarrator` cannot be seen from `jvmTest` once lifted; flat timeouts would kill
  `--n 15`; `BATCH_DONE` cannot see 14 of 15; a stale `ab-anchors.json` would replay as a fresh draw; the
  exit diff was unattainable as written.
- **Exporter:** polygon simplification can drop an island answer's ring, so it now asserts the answer is
  inside its own polygon.

## 4 · Order

S139 the generator · S140 split and js(IR) · S141 page, exporter, the count · S142 first batch and review.
