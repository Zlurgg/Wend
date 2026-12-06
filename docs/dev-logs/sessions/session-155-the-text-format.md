# S155 — the format and appearance of the text (2026-11-17)

> Kickoff: [`session-155-kickoff`](../../plans/archive/session-155-kickoff.md). **Done:** the web page breaks Pip's text by
> the app's rule, now one function in `game-rules` (`8cab3e5`), and the page's text styling (`4a50181`). **No model ran.
> No word is added, dropped or altered.**
> **897 tests** (29 `androidApp` + 868 Android-host, `shared` ∪ `game-rules`), **855 on Native, 852 JVM**, 15 `generator`,
> **121 js**. Every suite ran today. Bundle check **PASS** (0/254 probes, 50/50 controls).
> Screenshots (local, not kept): the scratchpad, on S154's 15 staged games (`docs/test-results/session-154/g3/games/`).
> Next: [`session-156-kickoff`](../../plans/archive/session-156-kickoff.md) — **the clue prompts, part 1: extend the instrument**.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"next session"* | The S155 kickoff: §1–§3 below, `8cab3e5`. |
| 2 | *"looks better, move on"* | Committed; the styling pass, §4, `4a50181`. |

## 1 · The data before the fix

**All 15 S154 openers are one block**, 4–14 sentences, **zero newlines**, so the page (`game.opener.split(/\n\s*\n/)`) drew
each as a single bubble of 90–226 words. The baseline screenshot showed exactly that. The app's `messageParagraphs` had been
chunking such text 3 sentences at a time since S99. Abbreviations: **one** in an opener, game 006's *"walked back to St.
Thomas Church"*, which `SENTENCE_BOUNDARY` cut after *"St."*. In clues: `U.S.` (004), `No. 152` and `No. 34` (005). `No.`
before a digit is never a boundary because the lookahead wants a capital.

## 2 · The change: one rule, in `game-rules`

`messageParagraphs` moved from `shared/…/ChatItems.kt` to `game-rules/…/Paragraphs.kt`, the module the page's js bundle is
built from, and is exported as `wendMessageParagraphs`. The page uses it for the opener (single newlines off) and for each
clue (on), and a clue's picture rides in its last bubble. Each paragraph is its own bubble, as in the app (S62). **Same
meaning, own presentation** (S114).

Three behaviour changes, on both surfaces:
- **No sentence ends on an abbreviation token**: `[A-Z][a-z]?.` or a dotted acronym (`St.`, `U.`, `U.S.`, `D.C.`). Pieces are
  re-joined after the split rather than using a wider lookbehind, so all four regex engines agree. The token is the trailing
  run of letters and dots, so `to⏎St.`, `‘St.` and `coast—St.` all read `St.`. **When it is wrong, it errs one way only**: a
  real sentence ending *"the River Po."* joins the next, so one paragraph is a sentence longer.
- **Balanced chunks**: 4 sentences draw as 2+2 (was 3+1) and 7 as 3+2+2 (was 3+3+1). 4 of the 15 openers ended on a lone
  sentence. Without an abbreviation the count is ⌈n/3⌉ either way, so **balancing alone never moves the app's photo slot.**
- **Whitespace spelled out** (`[ \t\n\r  ]`, never `\s`): on js, `\s` matches U+00A0, and on the JVM and Native it
  does not. Since S123 decodes `&nbsp;` at the fetch, the same opener could have broken differently on the page and in the
  app.

`capForDisplay`'s within-paragraph fallback uses the same `splitSentences`, so it cannot cut at `St.` either. The S121 cap
cases in `DisplayCapTest` are unchanged.

## 3 · What the checks found

- **A js-only defect behind a green JVM run:** Kotlin/JS `Regex.matches` takes the first alternative's match at index 0 and
  checks that it spans the input, without backtracking into the second alternative. So `U.S.` failed only on js. It is now
  an anchored pattern with `containsMatchIn`. Nothing else in `game-rules` or `web` calls `matches` or `matchEntire`. *This
  is S111's engine rule, found on the fourth engine: game-rules runs its tests on js, and that is the only reason it showed.*
- **Fresh-subagent review** (no hard defect; it confirmed no word is lost and the index arithmetic is right) found three
  softer ones, all fixed:
  1. **"the count is unchanged" was false with an abbreviation**: a rejoin lowers n, so *"I woke early. I walked to St.
     Thomas Church. I went home."* was 2 paragraphs and is now 1, and the app's photo moves. The KDoc and test now say so.
     It only happens where the old break was a cut name.
  2. **the `\s` engine difference** above.
  3. **the abbreviation token missed** a newline, a curly quote, a dash and NBSP before it.
- **Pixels, on fixed content** (S126): all 15 games screenshotted at 390×844. **Bubble counts 2·3·2·2·3·3·2·2·5·2·2·2·3·2·2**
  match ⌈n/3⌉ from the sentence counts measured before the change (006: 8 raw → 7 after the `St.` join → 3). `St. Thomas`
  is whole on screen. A served clue draws one bubble.
- **Clues are unchanged in practice:** all 60 clue texts in the batch are 1–3 sentences with no newline, so each is one
  bubble under both rules.

## 4 · The styling

Presentation only, in `style.css`. **Clue bubbles** get a tint (`--clue`, light and dark) and a 3 px accent edge, because
after the split they were indistinguishable from opener bubbles. **Consecutive opener bubbles** sit 4 px apart and share
their inner corners, so they read as one message. **Pip's prose** is 16 px / 1.55, up from the chrome's 15 / 1.45. Both
themes were screenshotted on game 4, before and after a clue.

**Out of the plan's order, said once:** `web-game-and-site` §0.1 put typography in step 3, *"so they are not done twice."*
The user asked for it on seeing step 1 (*"move on"*). Step 3 may still revise it once the clues' length and shape are known.

## 5 · Not done, carried

- **The app on a phone:** it runs the new function (balanced chunks, abbreviation join), and nobody has looked at it. It
  needs the user on the emulator or handset.
- **The clue slicer's *"part of U."*** is a different splitter (`UpperRung.kt`'s `RUNG_SENTENCE_BOUNDARY`), so it belongs to
  step 2.
- **No record field for the split.** *A display transform is recorded beside the raw* (S115/S123) exists because the mask
  changes WORDS, and the reader cannot see the change. A split changes none, and the breaks are a pure function of the raw
  text, run by the same Kotlin on both surfaces. The raw is the whole record of what was read. *The justification's scope
  is part of the rule* (S109).
