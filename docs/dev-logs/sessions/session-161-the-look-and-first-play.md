# S161 — the look, and the first play (2026-11-20)

> Kickoff: [`session-161-kickoff`](../../plans/archive/session-161-kickoff.md). **Done:** step 3's presentation half, seen on
> fixed content in both themes at 390 px, then five fresh games generated, played by the user, and four changes made from that play
> (`2bbbab8`). **"Done" was written in the kickoff before the pass**, and the play's additions were appended to it as items 6–9.
> **914 tests** (29 `androidApp` + 885 Android-host), **870 Native, 868 JVM, 15 `generator`, 121 js**. **No suite ran this
> session:** no Kotlin changed, and every date is S158–S160's (`shared:jvmTest` 19 Nov, `shared` host and Native and `generator`
> 18 Nov, `game-rules` and `androidApp` 17 Nov). `check_web_bundle.py` **PASS** on every build.
> Next: [`session-162-kickoff`](../../plans/archive/session-162-kickoff.md), the no-count opener arm.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"whats our next session"* | the S161 kickoff summarised |
| 2 | *"yes"* | §1 the first look: two S154 games, 13 states, both themes |
| 3 | *"dark mode map loses all color contrast that light has just becomes a black mass"* · *"a way of making it more interactive / gamifying … ideas?"* | §2 four map styles rendered side by side; nine ideas in three tiers |
| 4 | *"dimmed liberty, and do 1-4 now"* · *"5-9 are good ideas but should be scoped and done properly as they are more changes rather than just ui"* | §3 the pass; 5–9 seeded as their own step |
| 5 | *"lets create 5 fresh games and play them (web version)"* | §4 the batch |
| 6 | the play: clues after guesses ran out (*"see game 2"*), give up a rung, region chip a give-away, *"all games have the same 3 paragraph opener pattern"*, *"I like the appearence of the clue boxes better than the openers"* | §5 |
| 7 | *"what was allowed was asking for clues - so the game ends but I can keep getting clues"* · skip: *"No score change now"* | §5 the rule change |
| 8 | *"commit it"* | `2bbbab8` |
| 9 | `/close-session` | this close |

## 1 · The first look

S154's export (15 games) spans the shapes: Port Fairy, the shortest opener at 90 words, and Quito, the longest at 226 words with
the longest clue at 55 words. **The kickoff's 67-word clue is not in any playable export**; it is in S159's records only. Shots came
from `drive_page.mjs` at 390 px with `WEND_SCHEME` set, laid out on a local contact sheet (light | dark). Every state landed, and
the console was clean apart from tile noise.

## 2 · The user's read, and the options put

- **Dark map:** OpenFreeMap `dark` draws land and sea in nearly the same black. Rendered on the same two states:
  - `fiord`: navy and slate, still low contrast.
  - `liberty` undimmed: full contrast, but it glares.
  - `liberty` at `brightness .72 saturate .85` on the canvas only: keeps the terrain and the blue sea.
  - A custom recolour: not rendered.
  **User: dimmed liberty.**
- **Gamifying, in three tiers:**
  1. Display of state the engine already has: a rung track, guesses-left dots, pins that carry their band, Pip's stops at the reveal.
  2. New page mechanics: a share card, visible clue cost (a `game-rules` change; `wendGameScore` takes no clue count),
     streak and stats.
  3. After the playtest: a passport, an archive.

  **User: 1–4 now; 5–9 as their own scoped step** (`web-game-and-site` §0.1).

## 3 · The pass, and what the pixels caught

Each defect below was invisible to the build and showed only on screen or in review:

- **An advancing pin wore 🧊 under *"✅ Right — Australia!"*.** An advance is re-banded at the NEW rung's span, so its band
  contradicts the line the player read. Fix: the pin takes the advance line's own leading emote. The fresh reviewer then found the
  last-rung advance says 🎉, not ✅; taking the emote from the line covers both.
- **Pip's stops sat under the answer marker** at reveal zoom, because they are within a few km of it, so the caption *"stops are on
  the map"* pointed at nothing. It became a button that frames them.
- **The stops are dots, not a route:** `landmarksNamedIn` walks the fed pool, so the coordinates come in menu order, not visit
  order. A line would claim an order the data does not have.
- **The collapsed sheet clipped the give-up link.** This was already true at 9.5rem; the reviewer's arithmetic named it and the
  screenshot confirmed it.
- **The stops framing could not cross ±180** (S125's rule). Fixed by reading the code; no fixture crosses the seam, so it is unseen
  on pixels.
- **Not fixed:** the track rebuilds each render under `aria-live`, so a screen reader likely re-reads it.

## 4 · Five fresh games

`fm-writer --info` → **AVAILABLE, macOS 27.2.1 (26B131)**, the same build as S154. `wend-gen --n 5` on DEFAULT, under `caffeinate`,
14:06 → 14:10, **exit 0, 5 of 5**:

| day | place |
|---|---|
| 1 | Höfn |
| 2 | Chicago/Bronzeville |
| 3 | Montreal/Old Montreal |
| 4 | Chicago/Southwest Side |
| 5 | Lake Alfred |

Two Chicagos came from the draw.

`post_batch_check`: **counter FAILs 2/5, both resolved on reading.**
- **Lake Alfred:** *"Lake Echo"* matched the answer word *Lake*, a false positive.
- **Höfn:** the town is never named, and the counter matched *"Humar**höfn**in"* (Icelandic for "lobster harbour", a
  restaurant). That is Gyenesdiás's shape from S154, ruled a pass there because it takes knowledge to resolve. **Ruled a pass
  after the close (user: *"thats fine its a good clue"*)**, so the counter's FAIL on day 1 is a false fail, like *Siam*.
- **Old Montreal** is a stack (*"Pub Saint Pierre — The air was sharp…"*, each paragraph led by a name). It is the model's text, so
  it was left.

Exported 1–5 into `docs/test-results/session-161/g3/` (gitignored), bundle check PASS, served on `127.0.0.1:8745`.

## 5 · The play, and the changes from it

- **"Can still ask for clues after all guesses used."** It was not reproducible after the game itself ended, at 390 px or (with
  the new `WEND_VIEWPORT`) 1280 px: the last rung ends cleanly. What the user hit was **reveal-and-advance**: three misses on Country
  or Region, Pip *"gives you that one"*, which reads as the end, then the guesses refill and the clues continue. **The page's rule
  now: three misses on ANY rung end the game.** The app keeps reveal-and-advance (S114: share the meaning, not the presentation).
- **Give up a rung:** *"Just tell me the country / region"* → *"🗺️ Fair enough — I was in United States."*, then the next
  rung opens. It is marked dashed on the track, at no score cost (user).
- **The track shows only rungs reached, plus "…"** (user: a REGION chip says the country is big enough before the player knows
  it). The reveal shows the whole ladder.
- **The opener wears the clue's dress:** one full-width card, paragraphs spaced inside it. This replaces S155's grouped bubbles.
- **The three-paragraph pattern is the model's:** all five openers are exactly three `\n\n` blocks, one per stop. It goes to
  S162 as a pre-registered row.

## What this session got wrong

- **The first emote design used the band and assumed it matched the bubble.** It did not on any advance. The screenshot caught
  🧊, and the reviewer caught 🎉. *A pin "wearing the verdict's emote" has to take it from the verdict the player read, not from the
  number underneath it.*
- **The "stops on the map" caption was written before the camera was checked.** The pass's own screenshot showed the dots hidden.
- **The user's clue report was taken first as a bug in the end state.** Two driven runs proved the end state sound before the
  reading changed to the rule itself. That cost one round of questions, and the second answer was still ambiguous. The change
  shipped on an interpretation stated out loud (*"correct me if I've read the first one wrong"*), not on a confirmed one.
