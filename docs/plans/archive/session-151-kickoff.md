# S151 kickoff — the G3 read: play the 15, give verdicts, export the ten

> S150 confirmed **`seeded-default-joined-past`** at n=30 (end frame 17 → 9, structure held; picked leaks 4 → 7 read as
> the retry's draw, the user's call) and generated the batch on it: `wend-gen --arm seeded-default-joined-past --n 15`,
> exit 0, all 15 exported, none held. Record: [`session-150`](../dev-logs/sessions/session-150-the-confirm-past.md).
> **The user's order:** *load the game and do the checks first, then make the decisions while the context is fresh.*

## 1 · Load the game (first, before reading anything else)

```sh
./gradlew :web:jsBrowserDistribution
python3 tools/check_web_bundle.py web/build/dist/js/productionExecutable     # PASS, 49/49
D=<scratchpad>/g3 && mkdir -p $D && cp web/build/dist/js/productionExecutable/* $D/ \
  && cp -R docs/test-results/session-150/g3/games $D/
python3 -m http.server 8743 --bind 127.0.0.1 -d $D     # background
```

`http://127.0.0.1:8743/?day=1` … `?day=15`. These are the SAME 15 exports (gitignored, local). Re-export only if the
page's game format changed since `828c4e3`. **Do not print anchor names before the user has played** — the S150 session
file names them; it is the answer key.

## 2 · The checks — the user's read

Each day as the player sees it (masked, with images), against [`web-game-and-site`](web-game-and-site.md) §2.2's
*broken* list: wrong landmark, loop, a leak that resolves the place without knowledge, a refusal shipping as voice.
My proposals (S150 file, "My read") sit beside the user's, never in front of them: **0 broken**; flagged days **1** (the
`Name —` stack), **5** (the *"because"* template), **7** (203 w, returns to its first stop), **12** (garbled TOWN clue).

## 3 · The decisions

- **Per game:** `review.json` in `Wend` (anchor, verdict, reason) — never to the public repo; its counts go to the blog.
- **Does day 1's stack fail it?** If so, 011 joins the ten.
- **Does the stock register grate across ten?** (*"the weight of"* 6/15, *silence* 7/15, `I walked/stood…` 14/15.) Only
  a batch-level check or an attention rotation could move it (S149 row 4); the call is the user's.
- **Export** the first 10 that pass, renumbered `001`–`010`, with `tools/export_web_game.py --id NNN --out <public repo>`.

## Carried

The badge omits the rail (`switches`); the clue cycle; camera parity and the S145 note row. **Host is macOS 27.2.1
(26B131)** — read `fm-writer --info` before any generation.
