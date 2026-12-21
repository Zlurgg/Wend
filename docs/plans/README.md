# Plans — what each doc is for, and whether it is live

**Read on demand. Not auto-loaded** (S106) — this is a lookup table, and a lookup table carried in
every context window is the shape CLAUDE.md's own prune taxonomy calls *detail only needed on demand*.

CLAUDE.md keeps only the **live** ones inline. Everything below is here.

**Nothing in this file is ever "NEXT"** — the *Next session brief* in CLAUDE.md is for that, and a
kickoff marked NEXT is how this index went stale twice.

---

## Live (S134 — the project is the web game, the blog, and the method behind them)

| doc | what it is |
|---|---|
| [`project-goals`](project-goals.md) | **S192, live (user).** What "finished" looks like: the web game live on Pages with the repo page built around it, the results and the three routes laid out, and what is worth carving out. Goals 4–7 were decided the same session: the blog on Pages, a portfolio framing, then stop. Each goal gets its own kickoff. |
| [`results-writeup`](results-writeup.md) | **S193, live, signed off (user).** Goal 2's plan: the readers, the verdict page's skeleton (`docs/deliverable/README.md`), the routes table with a source for every cell, Parts 1–3 (refresh 1, fold 2, archive 3), and four implementation sessions with checkable done-conditions. **All four done (S194–S197);** goal 2 closes with the README link, goal 1e. |
| [`session-148-kickoff`](session-148-kickoff.md) | **`@`-loaded.** Apple tuning for story around the facts; the batch follows at S149 on the winner. |
| [`map-camera-parity`](map-camera-parity.md) | **S146, partly done (S147: the tap zoom matches).** The apps' camera moves against the page's: the user names the moment, both screenshotted, each difference judged. |
| [`session-147-kickoff`](archive/session-147-kickoff.md) | **done** — the camera's tap zoom matched; tuning moved ahead of the batch (user). |
| [`session-146-kickoff`](archive/session-146-kickoff.md) | **done** — the user played; a scale bar added, the camera planned. |
| [`session-145-kickoff`](archive/session-145-kickoff.md) | **done** — today's percentile and the note box; clues out of the score. |
| [`session-144-kickoff`](archive/session-144-kickoff.md) | **done** — recording on Firestore, opt-in; a score out of 100. |
| [`session-143b-kickoff`](archive/session-143b-kickoff.md) | **done** — three fresh games played locally; launch card and dark theme added. |
| [`session-143-kickoff`](archive/session-143-kickoff.md) | **done** — the page built and played to the reveal. |
| [`session-142-kickoff`](archive/session-142-kickoff.md) | **done** — the exporter: the city as the answer, a 0.01° error bound. |
| [`session-141-kickoff`](archive/session-141-kickoff.md) | **done** — the polygon rules and the pin refusal built. |
| [`session-140-kickoff`](archive/session-140-kickoff.md) | **done** — `game-rules` split out, js(IR) and the `web` module built. |
| [`session-139-kickoff`](archive/session-139-kickoff.md) | **done** — `wend-gen` built, the mask's misses counted. |
| [`session-138-kickoff`](archive/session-138-kickoff.md) | **done** — the web plan; became `web-generator-kmp` §2–§3. |
| [`session-137-kickoff`](archive/session-137-kickoff.md) | **done** — the feasibility checks F1–F7; results in `web-generator-kmp` §1. |
| [`session-136b-bonsai-rerun-kickoff`](session-136b-bonsai-rerun-kickoff.md) | parallel to S136 — Bonsai on its own opener rail. |
| [`session-136-kickoff`](archive/session-136-kickoff.md) | **done** — the Mac path; became the harness decision. |
| [`session-135-kickoff`](session-135-kickoff.md) | **done** — The read: tally blind, then open the key, then apply §2.2. |
| [`session-134-kickoff`](session-134-kickoff.md) | **done** — the tidy-up and the read file. |
| [`web-generator-kmp`](web-generator-kmp.md) | **S136, live.** The batch generator and the web page as KMP targets (`jvm()` + web) on the one shared backend; step 1 is the feasibility check (F1–F7). Supersedes the sim harness and §6.1/§6.3's JS port in `web-game-and-site`. |
| [`web-game-and-site`](web-game-and-site.md) | **THE plan** (S131, built from S132): what a game is as data, the three-way blind read and its pre-registered decision rule (§2.2, rewritten S134 before the read), the review gate, the daily unlock and batches of 10 (§5), the page, the demo's record and its stop criteria (§7.1), the blog, the public repo. |

## Parked — re-open only if the demo's read says an app is worth building

| doc | what it holds |
|---|---|
| [`mapkit-step0`](mapkit-step0.md) | **2026-12-09 (S185).** MapKit as the place source: runs from a bare CLI, free, ~50 calls/min per executable, region-bounded search with the famous places first; no hours, transit ETA only in some regions, licensing open for the public demo. Yes for the bench arm. |
| [`mapkit-arm`](mapkit-arm.md) | **2026-12-10 (S186).** The MapKit arm built OFF (`agentic-mapkit`): a MapKit list, pass 1 with no tools, the harness fetching each stop's detail. Paired n=12: wrong town 0/12 (main 3/12), blind reads 9 of 12 to the arm; position-picked from the top; every defect via the web fallback. S187 (re-scoped): its lessons on open data, off the wiki. |
| [`agentic-open`](agentic-open.md) | **2026-12-11 (S187, user).** The MapKit lessons on open data: answer = the pin's nearest settlement, near-pins within 5 km, `-planner` vs `-position`, food by research bounded by OSM; paired n=12 on anchors vs main + coverage n=12 on free land pins; story-first rubric, wrong town its own veto. **Read (S187): main preferred 8 and 9 of 11; coverage 3 of 12 games, 0 playable; a real food pick 3 of 11.** |
| [`pin-variety`](pin-variety.md) | **2026-12-14 (S188, user).** A moved search centre per game (a random geotagged listing of the article; the answer does not move): main's menu ordered nearest-first from it, `agentic-open -position`'s sights fetched at it; step 0 no-model input overlap, then n=12 × 3 centres vs controls at the fixed pin; overlap primary, wrong town and mush guarded. **Built OFF (S188); step 0 run. Step 1 (S189): overlap 0.38 → 0.25, but the story read went to the fixed pin (7–5, 9–3): stays OFF.** |
| [`agentic-seam`](agentic-seam.md) | **2026-12-14 (S189, user).** The branch merged as a fast-forward, every arm OFF: drop the web planner and `-planner`, put `agentic-mapkit` and `agentic-open-position` behind one `DayFeed` seam (shaped for an iOS MapKit / Android alternative travel-style arm), differential on S189's frozen inputs. **Built S190** (`f600fb9` drop, `4296fd9` seam), main and the open arm byte-identical by differential, MapKit by replay; **the fast-forward is S191's, the user's call** ([`session-191-kickoff`](archive/session-191-kickoff.md)); **fast-forwarded and pushed S191** (`main` at `cb270ab`). Findings: [`agentic-day-findings`](../notes/agentic-day-findings.md). |
| [`planner-feasibility`](planner-feasibility.md) | **2026-12-08 (S183, user).** Is there an app beside the game: a time-aware, doable day out from a pin, on device. The bar flips (invented stops fail), Tavily cannot ship (MapKit is the lead), "doable" is checkable by code. Re-opens after S185. |
| [`session-roadmap`](session-roadmap.md) | the old main line (run store + backfill, its measured sizes and cadence decisions), the closed exploration branch, the bench/app break. **History, not order** (S134 banner). |
| [`android-on-device-fork`](android-on-device-fork.md) | S125: why the Android platform model is untestable on an emulator, and the Device Streaming route to a real Pixel 9. |
| [`track-b-clean-build`](track-b-clean-build.md) | the product build seeded by the bench; E2B-framed, re-based S75/S78, **not re-read since**. |
| [`test-2-ladder-build`](test-2-ladder-build.md) | the 5-phase ladder build order; **Phase 4 holds the single copy of the S68 bench debts**. |
| [`image-channel`](image-channel.md) | both supply questions answered S103; its retrieval trap is unchanged. |
| [`session-93-the-clue-surface`](session-93-the-clue-surface.md) | its session map and the Track-B / write-up split table. |

## Done — kept for their reasoning

| doc | what it settled |
|---|---|
| [`clue-selection-arm`](clue-selection-arm.md) | the S105 arm, its shuffle control and why it was reverted. Kept for the negative result. |
| [`bonsai-pipeline-rebase`](bonsai-pipeline-rebase.md) | un-`@`-ed S99. The model-swap plan and the clue-ladder goal; **its tier table is superseded in its mechanics**. |
| [`track-b-clean-build`](track-b-clean-build.md) | activates at step 5 of the road; re-based S75/S78 and **not re-read since**. |
| [`e2b-vs-bonsai-workflow-map`](e2b-vs-bonsai-workflow-map.md) | the stage-by-stage reasoning; §5 records the continent answer. |
| [`agentic-retrieval-pcc`](agentic-retrieval-pcc.md) | the multi-source data layer spec; its gate was answered S78. |
| [`on-device-bring-up`](on-device-bring-up.md) | S72–74 results. |
| [`big-model-control-read`](big-model-control-read.md) | its Result 2 was the S90 gate. |
| [`extreme-quant-model-spike`](extreme-quant-model-spike.md) | the quantisation spike. |
| [`wend-product-vision`](wend-product-vision.md) | product framing. |
| [`game-screen-redesign`](game-screen-redesign.md) | built S62. |
| [`pip-personas-and-forms`](pip-personas-and-forms.md) | the appetite × form crew (S28-close). |

## Done kickoffs and reads — archived to [`archive/`](archive/) at S134

Every `session-*` plan from S2 to S133 (63 files): kickoffs, pre-registrations and per-session plans.
**Each one's outcome is in the matching session file** — read `docs/dev-logs/sessions/session-NNN-*.md`,
not the kickoff, because a kickoff records what a session *intended*. Two worth knowing by name:
[`session-130-kickoff`](archive/session-130-kickoff.md) §2 is the full route option list (O1–O7) with
costs, and [`session-128-kickoff`](archive/session-128-kickoff.md) §1 is a worked example of a
symbol-grep audit naming a real symptom with the wrong cause.

**The rest of this folder** (spikes, arms and passes not listed above) is done bench work, kept for its
reasoning; find the one you need through [`arc-map.md`](../dev-logs/arc-map.md).
