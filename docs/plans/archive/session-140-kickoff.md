# S140 kickoff — THE `game-rules` SPLIT AND js(IR)

> **The plan is [`web-generator-kmp`](web-generator-kmp.md) §3a–§3b — build it as written.** S139's record:
> [`session-139`](../dev-logs/sessions/session-139-the-generator.md).
> **Scope: the split and the js(IR) target. Not the polygon test, the exporter or the page** (S141–S143).

## 0 · Settled — do not re-derive

- **`game-rules` on js(IR), not wasm** (user, S138). `wasmJs` and `webMain` leave `shared` in this step.
- **The split is a MOVE:** whole files, same filenames, same packages, only `internal` → public where §3a lists.
- **`wend-gen` exists and passes** (S139). It must still compile and still write a record after the split.

## 1 · Build

§3a, then §3b. The easy ones to lose:

1. **`LadderTest` splits and both halves keep the class name**, or the set-diff cannot line up.
2. **`export(projects.gameRules)` on the iOS framework.** Gradle's tests cannot see it; only the iOS app build can.
3. **`game-rules` needs the serialization plugin and `withHostTest`.**
4. **`tools/test_totals.py` joins a new module's suite to no named total until it is added**, so the 824 / 783 /
   780 headline would drop by whatever moved. Add `game-rules` to the sums **as a set-checked union**, not by hand.
5. **`tools/check_web_bundle.py` is new** and must find its controls, so a broken instrument cannot read as a pass.

**Capture the BEFORE first:** the per-target test-case name sets, and an F4 fake-writer game. Both are needed for
§3a's pass conditions, and the second cannot be taken once the move has started.

**Exit:** §3a's three passes and §3b's four, read from the output. **The wasmJs suite ends here, on purpose.**
A new `expect` then owes three actuals, not four: update CLAUDE.md's line.

## 2 · Carried, not this session

The mask's head-word miss (S139 §4: the review gate rejects them, no fix chosen) · `wend-gen`'s `git_commit`
caveat (`tools.md`) · macOS 27 deprecations (app and `fm-writer` together, by differential) · the grapheme vs
UTF-16 cap (note only) · the off-anchor stop (only if the user asks) · §3f's count (S142).
