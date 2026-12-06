# S155 kickoff — the format and appearance of the text

> **Seeded at S154** (user: *"what I think needs improving is the format and appearance of the text — a blob of text isn't
> that nice to read and doesn't make for a good game — that is a separate session as I don't think that's a model issue"*).
> S154 record: [`session-154`](../dev-logs/sessions/session-154-the-process-work.md). The process is settled for now: one
> batch ran end to end at **15/15** on the written bar ([`web-game-and-site`](web-game-and-site.md) §4.1).
> **This is step 1 of the road to G3** ([`web-game-and-site`](web-game-and-site.md) §0.1): text format, then the clue
> prompts, then the game's overall appearance, then the playtest.

## The question

**Make Pip's text good to read, on the page the player uses, without changing a word of it.** Every S154 opener is one
paragraph (92–226 words), and S150's read called single blocks *"a hard read"* three times. **Layout, never words:** the
user does not want model output edited (S154, [[feedback-no-rewriting-model-prose]]), so a transform may move WHERE words sit
(paragraph breaks, spacing, typography), never WHICH words are shown. The mask is the only exception, and it is policy.

## What S154 found before the session ended

- **The page splits only on blank lines** — `web/src/jsMain/resources/game.js:394`, `game.opener.split(/\n\s*\n/)`. A
  single-paragraph opener renders as one bubble.
- **The app already has the other half:** `messageParagraphs` (`ChatItems.kt:318`) splits on a blank line, else (clues only)
  on single newlines, else **chunks by sentence, `SENTENCES_PER_PARAGRAPH = 3`**, with `SENTENCE_BOUNDARY` a lookbehind on
  `.!?` before a capital. So the page is missing a rule the app has had since S99. *A native front-end is not a 1:1 port*
  (S114), but the MEANING of a state is shared, so start by asking whether the page should get the same meaning.
- **Do not ask the model for paragraphs.** The paragraphed openers were the list-like ones (S151), so a prompt fix risks
  the list shape coming back. That is why this is a display session.

## Constraints already on the record

- **A display transform is recorded beside the raw** (S115/S123), or the reader cannot tell what the player saw.
- **A display transform sits above the gates that judge it** (S125); a split moves no words, so the gates are untouched, but
  say so.
- **`SENTENCE_BOUNDARY` and a dotted abbreviation:** S154's SF clue was cut at *"part of U."* by the clue slicer (S107's
  rule, still live there). A sentence splitter on the page meets the same *U.S.* / *St.* / *D.C.* cases; check them.
- **Verify the pixels against FIXED content** (S126: two UI changes compiled, passed 791 tests and changed nothing on screen).
  The fixed content is S154's 15 staged games, `docs/test-results/session-154/g3/games/` (local): serve them as S154 did
  (`jsBrowserDistribution`, copy the dist and `games/` into one dir, `python3 -m http.server 8743 --bind 127.0.0.1`), and
  screenshot with `tools/drive_page.mjs`. **Re-export only if the game format changes.**
- **Both surfaces:** the web page first (it is the demo), then whether the app's 3-sentence chunk reads well on a phone.
  Clues get the same look (they run 1–3 sentences; S99 paragraphed them on the app).

## Carried, not for S155 unless the formatting runs short

- **The word mask** (`maskAnswerWords`, arm `seeded-default-joined-past-trim-onway-words`) is built and OFF: +116 answer
  words covered in 58 of 930 games, 19 wrong covers in 17 (`Falls` ×11). Adopting it needs a read with the pre-registered
  risk row: wrong covers per game, and sentence-initial covers (`Road`, `Near`, `Square`, `Hill` labels).
- **The clue slicer's dotted-abbreviation cut** (*"part of U."*), one instance in 15 games.
- **A fused answer** (*Gyenes* + *Diás* → Gyenesdiás): passed by the user, invisible to every counter. Note only.
- **From S153:** the `-trim2` system-half bisect, and a U18 rewording that keeps the focus job without the stock close (end
  frame 6/15 in S154's batch, the same 40% as S153).

**Host:** macOS 27.2.1 (26B131) through S148–S154. A display session needs no model, but read `fm-writer --info` if a batch runs.
