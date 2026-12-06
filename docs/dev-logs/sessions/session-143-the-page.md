# S143 — THE PAGE: A REAL GAME PLAYS TO THE REVEAL, AND THE FALLBACK LINE IS NOW THE VERDICT

> The plan is [`web-generator-kmp`](../../plans/web-generator-kmp.md) §3d/§3e, whose *Results (S143)* subsection carries
> the detail; this file is the record. Next: [`session-144-kickoff`](../../plans/session-144-kickoff.md), recording.

---

## 1 · What was built

- **The page**, `web/src/jsMain/resources/` (`index.html`, `game.js`, `style.css`), copied beside `web.js` by
  `jsBrowserDistribution`. `game.js` holds the states, the map and the page's copy; **every rule is a `wend*` call**, in
  `GameSession.resolveGuess`'s order: score → refusal (win discs first) → `failureAltitude` → advance →
  `describedAltitude` → `rebandedAt` → message → reveal-and-advance or end → serve a clue.
- **MapLibre GL JS `6.16.0`**, ESM from jsDelivr (v6 has no UMD), `modulepreload` + sha384 for the main module and CSS.
  The map is north-up and rotation-locked, as the app's is, so the verdict's `↑` points along a geographic bearing.
- **`game-rules`:** `buildAdvanceMessage(…, lastAsk = LAST_RUNG_ASK)`. The app's string is byte-identical, pinned by a
  new `LadderTest` case. **Facade:** `wendAdvanceMessage` takes the page's line; `wendBearingDegrees` is new.
- **`check_web_bundle.py`:** the bare `Pip` probe now applies to `web.js` only, because the page's own copy names the
  character. The persona display names are still probed everywhere. Read both ways (planted → exit 1; no `web.js` →
  BROKEN INSTRUMENT).

## 2 · The exit, read from the output

```
androidApp:testDebugUnitTest           29 run    0 failed  2026-11-10 13:12
game-rules:iosSimulatorArm64Test      107 run    0 failed  2026-11-10 13:12
game-rules:jsBrowserTest              107 run    0 failed  2026-11-10 13:06
game-rules:jvmTest                    107 run    0 failed  2026-11-10 13:06
game-rules:testAndroidHostTest        107 run    0 failed  2026-11-10 13:12
generator:test                         14 run    0 failed  2026-11-10 13:12
shared:iosSimulatorArm64Test          697 run    0 failed  2026-11-10 13:12
shared:jvmTest                        694 run    0 failed  2026-11-10 13:12
shared:testAndroidHostTest            709 run    0 failed  2026-11-10 13:12

androidApp 29 + (shared ∪ game-rules) Android-host 816 = 845 (the headline count)
Native 804 · JVM 801 · generator 14 · js 107 (each separate, never added in)
```

**Every suite ran this session, after the last Kotlin change.** Only JS, CSS and docs changed after 13:12.
`check_web_bundle.py` on the final build: 0/233 probes, 0/31 rail/persona, 0 banned, no map, 47/47 controls, 66 KB.

**§3g's S143 row:**

| exit | read |
|---|---|
| MapLibre's version in the plan | **`6.16.0`**. npm `latest` is 6.17.0 (3 days old); 6.16.0 is the newest over two weeks. ESM only; the cross-origin worker is wrapped in a blob `import` by MapLibre itself (read in its source) and carries no hash |
| the clue cap in the plan | **There is one: `GUESSES_PER_RUNG` = 3 per rung** (`clueCeilingAtRung`, `clueOnDemand` on the default arm), reset on every advance. Every guess that leaves the game open serves the next clue at the rung now stood on, and *Ask Pip* serves one without spending a guess. Ported as `min(3, JSON length)`; the JSON never holds more than 3 today |
| a real F7 export to the reveal, phone-sized, looked at | Headless Chrome over CDP at 390×844, real mouse events, the re-made F7 export (`London`, 12.1 KB). **Every state read off a screenshot:** today; a clue; a country miss with the arrow and the covered flag; the earned advance framed on the UK; the refusal; a town miss; the win; the given rung → out of guesses with the path line; give-up |

## 3 · Found only by looking (S114/S115, again)

| defect | fix |
|---|---|
| A 12rem gap in every clue bubble (`flex-basis` acting vertically in a column) | `flex: none` on clue text |
| The reveal squeezed the thread, so the win line fell out of view | the reveal joins the thread, scrolled with the ending line above it |
| On give-up the answer marker was centred under the sheet | `flyTo` gets the sheet padding |
| *(the driver's own)* it clicked *Guess* before placing the pin, so each guess landed a step late | step order fixed; caught on screen, not in the page |

## 4 · The review (fresh agent, code + `GameSession`, not this account)

| finding | outcome |
|---|---|
| The path waited on `load` after `isStyleLoaded()`, which is false while tiles load; `load` fires once | **Fixed:** a ready flag |
| A refused pin could be committed again and again (the app's `canCommit` needs `guessPin != committedPin`) | **Fixed:** held, the button reads *"Move the pin"* |
| **The bench's fallback lines break S123 when they ARE the verdict.** A wrong country could read *"So warm! You're almost right on me."* The app tells the model the ladder first; on the page the fallback is every line | **Fixed:** every miss leads with the page's categorical ladder line (*Not this country.* …), as site plan §2.3 requires |
| The reveal said *"I went to"* for every ending | **Fixed:** `RevealCopy`'s four headlines, plus a landmark-win line. **That line is unexercised**: F7's landmarks all sit inside its bullseye |
| The reveal frames the closest pin; the app frames the last one | **Kept**, deliberately: it pairs with the *closest guess* line |

## 5 · The page's copy, the user's to change

- The last rung: *"Which place?"*, and an advance onto it ends *"Now — which place was I in?"*
- A win: *"🎯  You found me!"*. The reveal: *"Your closest guess was ~N from where I was."*
- A miss leads with *"Not this country."* / *"Right country, not this region."* / *"Right country, not the place yet."*
- A refused pin: *"Move the pin"*.

## 6 · Carried

- **Not done:**
  - The day-number unlock (§5): the page reads `?day=N` and defaults to 1.
  - The share line and the *anything to add?* box (§7, S144).
  - 2–3 copy variants per band (§2.3).
  - A real phone and Safari: this was Chrome's mobile emulation.
- **MapLibre from a CDN vs vendored:** the user's call before the public copy.
- **The CDP driver was saved at the close as `tools/drive_page.mjs`**, with its caveats in `tools.md`.
