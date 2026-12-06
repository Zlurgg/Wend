# S143 kickoff — THE PAGE

> **The plan is [`web-generator-kmp`](web-generator-kmp.md) §3d and §3e's page copy, with
> [`web-game-and-site`](web-game-and-site.md) §6.1, §6.2, §6.4; §3g's S143 row is the exit.**
> S142's record: [`session-142`](../dev-logs/sessions/session-142-the-exporter.md).
> **Scope: the page in `web/`, over the compiled `game-rules` bundle. Not recording (S144) or the batch (S145).**

## 0 · Settled — do not re-derive

- **The rules are built and exported** (S141): `wendIsInside`, the four deferred calls, `wendRefusedPin` (win discs
  first), `wendPinRefusalMessage`. Each ladder step's `polygon` goes in as parsed, in a third parallel array.
- **The game JSON is final for S143** (S142): `answer.name` and the TOWN rung's `name` are the city; polygons at a
  0.01° error bound; the answer is proven inside its own polygon. **Polygons come from Nominatim** (user, S142).
- **No bundler, no import map, no `.map`** (S140); build with `jsBrowserDistribution`, then `check_web_bundle.py`.
- **Port the MEANING of a state, never the app's presentation** (S114).

## 1 · Build, settling each unknown before building on it

1. **MapLibre GL JS:** web-check the current release, pin the exact version, write it in the plan (§3d's table).
2. **The clue cap:** read `GameSession` for a cap separate from what the game JSON holds; port it or say there is none,
   in the plan either way.
3. **The page:** §6.2's states over the bundle; the TOWN rung's question and advance line are the PAGE's copy, asking for
   the place (§3e); the win line never says *"exactly where I went"* (site plan §2.3); the refusal needs no place label.
4. **The input:** a real export. Re-make F7's with
   `tools/export_web_game.py docs/test-results/session-137/f7/game-20261107-155251-london-covent-garden.json --id 1 --out <dir>`
   (one Nominatim call plus three Commons images).

**Two things S142 found that the page must handle:** `sources` names the district (attribution keeps the raw title), so
**it is shown only after the reveal**; Commons serves photos at **960 px**, not 640 (one is 455 KB): size them on the page.

**Exit:** the page plays a real F7 export to the reveal on a phone-sized viewport, **looked at, not inferred** (S115);
MapLibre's version and the clue cap answered in the plan.

## 2 · Carried, not this session

The national-park win area (user, S142: not now; the first batch's pins decide) · `Rome/Vatican` reads *Rome* in
*Vatican City* (the review gate's) · the mask's head-word miss (S139 §4: the review gate rejects them) · `wend-gen`'s
`git_commit` caveat · macOS 27 deprecations (app and `fm-writer` together, by differential) · the grapheme vs UTF-16
cap (note only) · the off-anchor stop (only if the user asks) · what writes `review.json` (S145).
