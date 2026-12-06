# S136 kickoff — APPLE AS THE WEB WRITER: THE MAC PATH, THEN THE REVIEW

> **The plan is [`web-game-and-site`](../web-game-and-site.md)**; §2.2 carries the S135 supersession —
> **the web writer is an on-device model, Apple or Bonsai, and the read put Apple ahead.** S135's record:
> [`session-135`](../../dev-logs/sessions/session-135-the-read.md). **S136b runs IN PARALLEL on this
> machine** ([`session-136b-bonsai-rerun-kickoff`](../session-136b-bonsai-rerun-kickoff.md)) — Bonsai on its
> own opener rail. **This session owns CLAUDE.md**; S136b writes only its own session file and arc-map row.

## 0 · What S135 settled — do not re-derive

- **Combined broken** (game-spoiling ∪ fact-confirmed against each writer's own fed text,
  `session-133/g1/fact-check.md`): **strong 3 · Apple 4 · Bonsai 10 (7 strict)**. Good (judge): 12 / 0 / 0.
- **Apple's errors are mostly RETRIEVAL** — off-anchor stops the fetch supplied (Verrières arboretum
  ~15 km from the 7th; Parsonage Moor ~8 km from Oxford); `read-quality.txt`: *openers naming a pin
  > 5 km away 8/15*. Bonsai's are INVENTED (fusing two fed items).
- **Apple's game-spoiling 3:** 2B and 14A hand the town through a name the mask did not cover (*Dorrigo
  Rainforest Centre*, *Santo Niño de Cebú*); 11A is the arboretum.
- **No on-device version was judged good.** The review read (§3) is where *not broken but not good* gets
  a human verdict.
- **The decision waits on S136b only if Bonsai comes back > 2 clear of Apple** (≤ 1 combined broken of
  15). Otherwise Apple stands. Pre-registered at S135.

## 1 · Step zero — does Apple's model still run natively on THIS Mac?

S110 proved it on macOS 26.6 (`tools/fm-probe/README.md`: `avail.swift`, `replay.swift`, 6.4 s for one
opener). **macOS 27.2 has since broken the iOS 26.5 simulator's model** (S132,
[[project-apple-sim-runtime]]), so re-run `avail` and one `replay` from a `session-133/g1/arm-apple`
record before planning anything on it. Read the result, not the exit code.

## 2 · The harness — decide, with the user, which of two

| | how | cost | risk |
|---|---|---|---|
| **a · the simulator as the harness** | `tools/run_ios_arm.sh generate` on the iOS 27.1 "iPhone Duo" sim (`WEND_SIM`) — worked at S133 | none; it exists | a host OS update moved the model once (S132) |
| **b · Mac-native** | `shared` gains a `macosArm64()` target; a Swift CLI links it and conforms `AppleNarrator` as the iOS app does | a build target + a CLI | `shared` has never built for macOS; the iOS app's Swift narrator must compile there |

The user's framing (S135): *the app and the web game are different paths to the same game* — the web
path is a **batch generator**, the app is the bench. **(b) is that path built properly; (a) is that path
today.** Recommend: (a) for the first batch if step zero passes, (b) planned only if (a) breaks or a
batch needs it. Either way **Bonsai's route (llama.cpp on the Mac) should fit the same seam** — keep the
generator the only thing that varies (S111).

## 3 · The review read (G3) — the user, Apple's 15, as the player will see them

Masked, with images, per §4 of the plan. Per game: **ships / fix / drop**. The pass rate is a blog
result. Fold in S135's fact-check — 11A and 15C are already confirmed broken, 2B and 14A leak.

## 4 · Then

- **The off-anchor stop (retrieval radius) is the one defect worth a look before a batch** — check
  [`carried.md`](../../notes/carried.md) first; it is a fetch fix, not a writer one, and it touches every
  arm. **Do not change on one finding** — size it on the corpus first.
- The fixture (a fresh draw, not one of the 15 nor S132's four dropped), then the page (G4).
