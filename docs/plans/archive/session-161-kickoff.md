# S161 kickoff — step 3: the overall appearance of the game

> **Seeded at S159; moved behind S160's clue read (user).** The clue side is **closed on V1** (S159: own words not adopted on two independent readers; ~1 in 5 V1 clues
> invents a fact, on record as V1's cost). That was step 2 of the road to G3, and its job for this step is done: **the clues' length
> and shape are now fixed**, which is what [`web-game-and-site`](web-game-and-site.md) §0.1 made step 3 wait for. Record:
> [`session-159-invention-confirm`](session-159-invention-confirm.md) § Result. **S160's player read:** *"they look good"* (user), so
> nothing in the clues blocks layout ([`session-160`](../dev-logs/sessions/session-160-the-clue-read.md)).

## The question

**What should the game look like, on the page that will carry the ten?** Everything the player sees, chrome and Pip's text alike:
layout, type, colour, the bubbles, the map, the guess and verdict, the reveal, both themes, and phone width. The text itself is not
in scope. **No word the model wrote changes** ([[feedback-no-rewriting-model-prose]]); layout of it is wanted.

## Inputs, measured

- **Clue shape on V1** (S159 control, 102 paired): median **29** words, max **67**; first person 60 / 102. S155's styling (clue tint,
  3 px accent edge, grouped opener bubbles, prose at 16 / 1.55) was done ahead of order at the user's word. **This step may revise it.**
- **Opener shape:** S154's 15 openers, broken by `wendMessageParagraphs` (S155: bubble count ⌈n/3⌉, verified on all 15).
- **The page:** `web/src/jsMain/resources/` (`index.html`, `style.css`, `game.js`, `record.js`), built by `:web:jsBrowserDistribution`
  and driven by `tools/drive_page.mjs`. `check_web_bundle.py` must still pass after any change (S137/S140).

## Before changing anything

1. **Look first, on FIXED content** (S126: two UI changes passed 791 tests and changed nothing on screen). Screenshot the page as it
   stands on a set of games chosen to span the shapes (a short opener, a long one, a thin clue, a 67-word clue, a wrong-country
   verdict, a win), in **both themes** and at **phone width** (16 px gutter, no horizontal scroll).
2. **The user names what is wrong.** Appearance is the user's call, so write the list from the user's read of the screenshots, not
   from a guess. Ask before designing if the direction is open (a calm postcard? a game board?). **The conceit binds UI text too:**
   Pip really goes, and the page must not headline the guessing.
3. **Write down "done" for this step** before the pass, as §7.1 does for the demo, so step 4's playtest is not also judging the styling.

## Done for step 3 (written S161, before the pass)

**The user's read of the first look** (two S154 games, 13 states, both themes, 390 px): *"dark mode map loses all color
contrast that light has, just becomes a black mass"*, then *"make it more interactive / gamify it now we have the engine"*.
The user picked the presentation half (items 1–4 below). **Items 5–9 change what the game IS, so they are their own
scoped step with their own "done", never folded in here** (user): a share card, visible clue cost (a `game-rules`
change: `wendGameScore` takes no clue count), streak/stats, a passport of countries, an archive.

Done means each of these is **seen on fixed content in both themes at 390 px**, with `check_web_bundle.py` passing:

1. **Dark map:** `liberty` dimmed in dark (`brightness .72`), not OpenFreeMap `dark`; land and sea are distinct colours.
2. **Progress track** Country → Region → Place, labelled from the rung's KIND (S114), cleared rungs marked, a rung Pip
   gave away marked differently from one the player cleared, a visible beat on advancing.
3. **Guesses left at this rung** shown as `GUESSES_PER_RUNG` dots, and refilled on advance.
4. **Past pins carry their band** (the verdict's own emote), so the map is the trail of the narrowing.
5. **The reveal marks Pip's stops** (opener + served clues' landmarks) as dots, **not a route**: the coordinates come in
   menu order, not visit order (`landmarksNamedIn` walks the pool), so a line would claim an order the data lacks.

Not in scope: any word the model wrote, the app.

**Added after the user played five fresh games (S161 batch, `docs/test-results/session-161/`):**

6. **Running out on ANY rung ends the game** (user: *"can still ask for clues after all guesses used, game should end
   and show the place"*). The bench's reveal-and-advance read as an ending and then kept serving clues. **A page rule,
   not a `game-rules` one:** the app keeps reveal-and-advance (S114, share the meaning, not the presentation).
7. **Moving on is the player's choice:** *"Just tell me the country / region"* names the rung and opens the next. No
   score change (user); scoring goes to the mechanics step with clue cost.
8. **The track shows only rungs reached, plus "…"** (user: *"region is a give away … only certain countries have
   regions"*). The reveal shows the whole ladder.
9. **The opener wears the clue's dress** (user: *"I like the clue boxes better than the openers"*): one full-width card
   with the paragraphs spaced inside it, replacing S155's grouped chat bubbles.

## Rules that fire here

- **Verify the pixels against fixed content**, never against a draw that fires half the time (S126).
- **A native front-end is not a 1:1 port** (S114): if the app changes too, share the MEANING of a state, never its presentation.
  **A constant tuned against one front-end's render is wrong on the other** (S126 → S128).
- **A UI label built from a rung's `name` prints the answer** (S114). **Dead-code elimination is not a leak check** (S137): grep the bundle.

## Carried

- **The app's paragraphing on a phone** (S155): it runs `wendMessageParagraphs` and nobody has looked. It needs the user on the
  emulator or handset ([[feedback-harness-driving]]: the user drives, I prep and analyse). The app is parked unless the demo's read
  says an app is worth building, so this is a look, not a port.
- `post_batch_check.py`'s *Siam* false fail. `maskAnswerWords` stays OFF.
- **Next after this: step 4, the playtest**, with "done" written down before playing.
- **Seeded at S160 (user): the brevity arm, its own session after S161, before the playtest.** The user's read of the S159 clues was
  *"they look good"*, then *"both the openers and clues could do more with all the info they are being given"*. Measured: the opener
  is fed ~890 words and 18 menu items and writes **135 words naming 3**; clues are fed ~130–180 words and write **29–34**. The prompts
  ask for exactly that (*"Three stops … Keep it tight"*, *"a sentence or two … Then stop"*).
  - **Opener arm: remove `"Three stops,"` and change nothing else** (user: *"if it doesn't need a hard cap we should let it speak"*). Only REMOVING the element can show what it does
    ([[feedback-removal-establishes-cause]]). **The count is not unearned. S148 tested it on Apple**: dropping it inventoried (`named`
    2 → 10, *"a list read aloud"*, arms A and arc-few, n=12 each). The user also picked Buffalo A, the inventory arm, as the best story.
    That was n=12 on a prompt that has since changed (joined, the S157 feed fix), so a re-test is legitimate. **It is not a rail with no
    evidence behind it.**
  - **Premises checked at S160:**
    - "3 leaves items for the clues": not in the record. S148 made the count a bound on list mode AND a leak control.
    - "Clues are no longer in the opener's pool": **false**. All 84 S159 town clues were fed an item from the opener's own menu. Clues
      are deduped against what the opener NAMED (`alreadyNamed`, `GameSession.kt:563`), so every extra name the opener writes is one
      fewer item for the clues.
  - **S161 play (user): *"all games have the same 3 paragraph opener pattern"*.** All five S161 openers are exactly
    three `\n\n` blocks, one per stop, so the page is not making them; the model is. Pre-register **paragraph shape** as
    a row too (count per opener, and whether every opener has the same one), since the arm could change it either way.
  - **Pre-register both directions:** `named` (leak, *a picture without giving it away*); list mode / runaways / words max (S113:
    *the count does not bind a runaway*; S121: *a deleted cap was doing the stopping*); **town-clue supply after the dedup** (the row
    the arm could buy its win with); the human read on story vs list. n≈30, fresh anchors, paired within the pass.
  - **The clue half** (*"two or three sentences"*) is a separate arm with INVENTION as its risk row (S159: ~1 in 5 already invent). Run it after the
    opener arm, never folded in with it.
