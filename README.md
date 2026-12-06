# Wend — what can a small on-device AI actually write?

> **History:** this repository starts from a snapshot of a private one (2026-12-06). Commit hashes cited in
> `docs/` from before the snapshot commit refer to that private history and will not resolve here.

This is an **investigation**, not a product. The question is how far a small, fully on-device language model
can carry a narrative product. That means models that run on a phone or laptop with no server: Apple's
on-device foundation model and llama.cpp-class open models. **The deliverable is the answers**: a reusable
methodology, a map of where each model tier breaks, and the evidence behind both. The app is the test bench.

## The test bench: verbal Geoguessr

**Pip** goes somewhere in the world each day and writes about the trip. You read the writeup, drop a pin where
you think Pip went, and ask for clues if you are stuck. The model writes in Pip's voice from retrieved
Wikivoyage and Wikipedia text. **It never referees**: the guess is scored by geometry (Haversine distance and
admin boundaries), and the model only narrates.

Two ground rules shape most of the decisions in `docs/`:
- *Derive, don't hand* — working the answer out from a named thing is the game, so an occasional easy game is
  fine and vague mush is the enemy.
- *A rail must be earned* — no prompt rule or filter goes in unless this model's measured output needs it.

It ships as:
- an **Android app** (Bonsai via llama.cpp, GPU-first on Adreno OpenCL);
- an **iOS app** (Apple `SystemLanguageModel`);
- a **web game, *Where Pip Went***: games generated on a Mac with Apple's model, played in the browser, and
  served from [`site/`](site/) at <https://zlurgg.github.io/Wend/> (not launched yet).

## Where to read

| if you want | read |
|---|---|
| the framing and the research questions | [`docs/investigation.md`](docs/investigation.md) |
| the findings, written up (Parts 1–3, from the early arc) | [`docs/deliverable/`](docs/deliverable/) |
| what is known about Apple's on-device model | [`docs/notes/apple-foundation-model-verdict.md`](docs/notes/apple-foundation-model-verdict.md) |
| the evaluation-hygiene principles | [`docs/notes/methodology-principles.md`](docs/notes/methodology-principles.md) |
| the evidence behind every standing rule | [`docs/notes/lessons.md`](docs/notes/lessons.md) |
| one row per session (180+), to find which one answers a question | [`docs/dev-logs/arc-map.md`](docs/dev-logs/arc-map.md) |
| the raw records each claim was read from | [`docs/test-results/`](docs/test-results/) |

The work is done with Claude Code, session by session. [`CLAUDE.md`](CLAUDE.md) is the working brief it reads at
the start of each session: the current state, the standing rules and the next session's plan.

## Layout

| path | what |
|---|---|
| `shared/` | KMP core: the data layer (Wikivoyage, Wikipedia, Nominatim), prompts and arms, the game loop, the narrators |
| `game-rules/` | scoring, rungs and boundaries; shared by the apps and compiled to JS for the web page |
| `androidApp/`, `iosApp/` | the Compose Android app; the SwiftUI iOS app, with `AppleNarrator` in Swift |
| `generator/` | `wend-gen`, the host batch generator (JVM on `shared`), writing through `tools/fm-writer` |
| `web/` | the web page's js(IR) entry point and its HTML, CSS and JS; the Firestore rules in `web/firebase/` |
| `site/` | the published web game (output only) |
| `tools/` | probes, readers and counters for batches; [`docs/notes/tools.md`](docs/notes/tools.md) says what each is wrong about |

## Building

- Android: `./gradlew :androidApp:assembleDebug`. For the GPU build, add `-PwendOpencl` and check the reported backend on device, because failure is silent.
- iOS: open [`iosApp/`](iosApp) in Xcode. You need iOS 26+ with Apple Intelligence for the on-device model.
- Generator: `./gradlew :generator:installDist`, then `generator/build/install/wend-gen/bin/wend-gen` (usage in `docs/notes/tools.md`).
- Tests: `./gradlew :shared:testAndroidHostTest`, `./gradlew :shared:iosSimulatorArm64Test`; `tools/test_totals.py` prints the suite totals.

## Licence

Code: MIT ([`LICENSE`](LICENSE)). Generated text, game data and records: CC BY-SA 4.0, because they derive from
Wikivoyage and Wikipedia; map boundaries are OpenStreetMap (ODbL). See [`LICENSE-CONTENT.md`](LICENSE-CONTENT.md).
