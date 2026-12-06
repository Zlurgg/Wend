# S162 — the no-count opener arm: pre-registration

> Written **before the batch** (S162, user: *"write the pre-registration"*). The arm is built and OFF at `df49a11`. The result goes
> at the bottom, under its own heading, after the batch **and** the human read.

## The premise, corrected

The kickoff said *derived from DEFAULT, pair with DEFAULT*, on the belief that the shipping prompt was "since joined". **It is not.**
`ArmRails.DEFAULT` is still `V11_NO_SHORT_NOTE` with `TaskStory.SLOTS`, so it says *"three stops, two or three sentences each"* in both
halves. The process arm since S153 is `seeded-default-joined-past-trim-onway`, chosen by `--arm` rather than by moving the default
(S149, user). **S161's five games ran on DEFAULT** (`wend-gen --n 5`, no `--arm`).

Every recorded opener, split on `\n\s*\n`. These are the model's own paragraphs:

| arm | openers | 1 block | 3 blocks |
|---|---|---|---|
| DEFAULT (`V11_NO_SHORT_NOTE`, S140–S161) | 75 | 4 | **70** |
| process arm (`…-trim-onway`, S153–S159) | 345 | **245** | 80 |

**So most of what the user saw is the per-stop quota**, which is S148's finding (*a per-item quota is a template; the count is the
bound*), on an arm the process does not use. **The page adds to it.** With no blank line in the text, `messageParagraphs` splits every
3 sentences, so a one-block 124-word opener still **shows** as 2 or 3 paragraphs. Here is an approximation of the shown count (a
Python sentence split, not the real function):

| batch | shown paragraphs |
|---|---|
| S161 DEFAULT (n=5) | 3: **5** |
| S159 control, process arm (n=30) | 2: 15 · 3: 13 · 4: 2 |
| S153 process arm (n=30) | 1: 2 · 2: 18 · 3: 9 · 4: 1 |

⇒ **The arm is built on the process arm, and the control is the process arm.** Removing "Three stops," from DEFAULT would also leave
*"two or three sentences each"* with nothing for "each" to refer to. **Whether the page should generate on the process arm is a
separate decision**, the user's, and it does not wait on this read.

## The arm

| arm (`wend-gen --arm`) | system close | task head |
|---|---|---|
| `seeded-default-joined-past-trim-onway` (**control**) | *"Three stops, one day going by. Keep it tight and finish your sentences."* | *"Write it now — three stops, {emphasis}, as one day going by…"* |
| `seeded-default-joined-past-trim-onway-nocount` | *"One day going by. Keep it tight and finish your sentences."* | *"Write it now — {emphasis}, as one day going by…"* |

The count, and nothing else. *"Keep it tight"* (length) and *"finish your sentences"* (termination) keep their own clauses, so a
runaway here is the count's job showing (S121: *a deleted cap was doing the stopping*), not a second removal's. `StoryArmsTest` holds
the round trip on every rotation cell and pins the control's task and close to a S159 record measured before the change.

## The run

- `fm-writer --info` first (S154–S161: 26B131). **A different build is a model change** (S132). Record it, and don't compare across it.
- **Control:** one fresh `wend-gen --n 30 --arm seeded-default-joined-past-trim-onway`. It draws its own anchors (fresh per pass,
  [[feedback-fresh-anchors-each-pass]]). **Arm:** replays that `ab-anchors.json` with the control's `itinerary-context.json` copied in.
  Out: `docs/test-results/session-162/{control,nocount}/`.
- About **27–34 min per arm, ~1 h in all**, run under `caffeinate -is -w <runner pid>` with the lid open. Both arms are seeded, so the
  pair shares the seed, and the prompt is the only difference.
- `post_batch_check.py` on both, then `story_rows.py control nocount`.

## Before any row: wiring and control

Both gate the read. If one fails, the rows are not read.

1. **Feed identical 30/30** (the menu, the pins and the weather block in `user_message`, minus the task line). **System** differs only by
   `Three stops, one day` → `One day`, and **task** only by `— three stops, ` → `— `, on every game. Diff the RECORDED prompts. Don't
   trust the test ([[feedback-verify-the-control-is-held]]).
2. **The control lands in its own band** (S153/S154/S159 draws of the same arm): `named` median 2–3, `ends_clean` ≥ 29/30, 0 runaways,
   3-block openers 0–10/30, short town supply ≤ 1/30. Outside it, find the moving input first (S112: *a control arm's job is to come
   back identical*).

## The rows: both directions, thresholds fixed now

All rows are **paired by anchor**. Report the flip table (control→arm, arm→control) beside every count (S112: *a rate and a set are
different findings*). Exclude runaways from every naming row before reading it (S113 → S118).

### What the arm is meant to move: the shape (S161, user)

| row | instrument | control band | reads as moved |
|---|---|---|---|
| model paragraphs per opener (`\n\s*\n` blocks) | `story_rows` paras/opener + the per-opener count | 3 blocks 4–10/30 between draws | arm 3-block ≤ control − 4, net paired |
| **shown** paragraphs per opener | `tools/shown_paragraphs.mjs` (the page's own function) | **S162 rule:** S159 control shown 1:3 2:10 3:13 4:2 5:1 6:1 | reported paired; no threshold (see below) |
| **every opener the same shape** | modal share of shown count, same tool | **13/30** (S159 control, S162 rule) · **5/5** (S161 DEFAULT) | arm modal share ≥ 25/30 is a **new fixed shape**. That's a FAIL of this row even if the count changed. |

**The display split changed before this batch** (S162, user: 1–4 sentences per bubble, weighted to 2–3, seeded by the text). It is
display only and applies to both arms, so the arm comparison is unaffected. But the shown COUNT barely moved (S159 control modal
15/30 → 13/30): an ~8-sentence opener still averages about three bubbles, and the variety is in the bubble SIZES. So on one-block
openers, the shown row now mostly measures length. The arm's shape effect is read on **model blocks** and on the modal-share veto.

**The between-draw spread on 3-block openers is 4/30 to 10/30 on ONE arm**, so this row only reads paired, and n=30 is the minimum
(S107: *one draw is not a band*).

### What the arm could buy its win with: vetoes

Any one of these, and the arm is **not adopted**, whatever the shape and the read say.

| # | row | instrument | control band | **veto** |
|---|---|---|---|---|
| V1 | `named`, the leak and the inventory ([[feedback-opener-picture-not-answers]]) | `pick_key.named` | median 2–3; ≥ 6 named in 0–2/30 | arm median ≥ control + 2, **or** openers naming ≥ 6 exceed control by ≥ 5. S148's no-count arms: median **8–10**, ≥ 6 in **10/12** |
| V2 | leaks | `pick_key.leaked` non-empty | 1–2/30 | arm ≥ control + 3 |
| V3 | runaways and list mode (S113: *the count does not bind a runaway*) | `words` > 600, `looping`, `ends_clean` | 0 · 0 · 30/30 | **≥ 2** runaways or looping openers on anchors where the control has none, **or** `ends_clean` < 29/30. One runaway is read as a shortlist, not counted. |
| V4 | the stack | `story_rows` heading + inline, name-led | name-led over 1–2 anchors | name-led or heading over **≥ 3 more anchors** than control |
| V5 | **town-clue supply after the dedup**, the row the win could be bought with (`alreadyNamed`, `GameSession.kt:563`) | games with a pregenerated TOWN slice short of 2 fed items, or fewer than 3 slices | 0–1/30 per draw (S154 1/15 · S157 1 anchor · S158 1 anchor · S159 0) | arm − control ≥ **3** games |
| V6 | thinness, the user's bar (S153) | the human read | — | any opener the read calls bare names (*"Naas River / Bimberi Peak / …"*) |

**Reported, no threshold** (each is blind in a direction that matters here): `words` median and max (S121/S122: *a length row is
blind in both directions*; S148's no-slots ran +45 words and that was the inventory, not the story), end frame, home close, bearing,
°C, recitation, served town clues with text.

### The human read: the benefit half

Blind A/B per anchor (`tools/blind_read.py`, arm order shuffled). Two questions, the kickoff's:

1. **Story or list?** ([[feedback-list-vs-story-5050]]: a rising `named` can still be a loss.)
2. **Does it do more with what it's given?** (user, S160: fed ~890 words and 18 items, wrote 135 words naming 3.)

**Quote the BROKEN count, not `good`** (S118: two reads of one batch disagree on ~2 of 12). **Claude's sealed read goes first, then the
user's.** Claude's read is one reader: a second subagent on the same rubric is the same reader (S158/S159).

## The decision rule, fixed now

- **Adopt into the process arm** only if wiring and control pass, **no veto fires**, and the human read favours the arm, or ties with
  the shape row moved. The benefit half cannot ship on counts (S106).
- **Not adopted, but the read says "it speaks more" and V1 or V5 fires:** that's the S148 result again on the newer prompt. Record it
  and stop. Don't tune the count into a softer word: *"a few stops"* was S148's arc-few, and it inventoried too.
- **Shape unmoved, nothing else either:** the count is inert on the process arm, and the 3-block quarter is the place or the draw.
  Then S151's repeat seeds on frozen inputs are the next tool, not another clause.
- **Whatever the result, DEFAULT is unmoved by this arm.** Moving the page's batches to the process arm is the user's separate call.

## Instrument: built and validated (S162)

**`tools/shown_paragraphs.mjs`** calls the built bundle's `wendMessageParagraphs`, the real rule rather than a port. **Validated both
ways:** S161's five read 3:5 (known answer). On the S161 bundle (the old rule) it reproduces the old counts exactly (S159 control
2:15 3:13 4:2, matching the Python approximation above). A text of 3 or fewer sentences reads 1 (`ParagraphsTest`). **Rebuild the
bundle first** (`./gradlew :web:jsBrowserDistribution`): a stale build reports the old rule.

The clue half (*"two or three sentences"*) is its own arm, run after this one and never folded into it (kickoff).

---

## Result (n=30): NOT ADOPTED. V1 and V5 fire, which is the S148 inventory again.

**Run:** `e0bacf4`, host 26B131 (same build as S154–S161), on AC under `caffeinate`. Control 10:56 → 11:24, no-count 11:24 → 11:51,
**30/30 on both, exit 0.** Records in `docs/test-results/session-162/{control,nocount}/` (local, gitignored).

**Wiring: clean.** 30 paired anchors, none unpaired. Feed identical **30/30**. The system prompt differs only by the count on
**30/30**, the task the same on **30/30**, and the seed is the same on **30/30**. The control log's errors are Wikidata near-pin category timeouts
(San Francisco/Mission, Sopron, Melilla, Coyoacán) plus two Jakarta clue retries, and the frozen feed is identical on both arms anyway.

**Control: in band** on every gate row: `named` median 3, `ends_clean` 30/30, 0 runaways, 3 blocks 3/30, short supply 1/30. **Leaks
4/30 sit above V2's 1–2 band.** That's not a gate row, but it's noted. It is the control's draw, and the arm is paired against it.

| row | control | no-count | flips (ctl-only, arm-only) | pre-registered | verdict |
|---|---|---|---|---|---|
| **V1** `named` median | 3.0 | **5.5** | paired diff median +3, max **+14** | arm ≥ ctl + 2 | **FIRES** |
| **V1** openers naming ≥ 6 | 0 | **15** | (0, 15) | exceed ctl by ≥ 5 | **FIRES** |
| V2 leaks | 4 | 5 | (0, 1) | ≥ ctl + 3 | holds |
| V3 runaways / looping / `ends_clean` | 0 / 0 / 30 | 0 / 0 / 30 | — | ≥ 2, or < 29 | holds |
| V4 name-led / heading | 0 anchors | 2 anchors | — | ≥ 3 more anchors | holds (+2) |
| **V5** short or empty town supply | 1 | **6** | (0, **5**) | arm − ctl ≥ 3 | **FIRES** |
| model 3-block openers | 3 | 0 | (3, 0) | net ≥ 4 | not reached (net 3) |
| model block histogram | 1:27 3:3 | 1:28 **6:1 10:1** | — | — | two openers stack a block per stop |
| shown bubbles (S162 rule) | 1:4 2:12 3:13 4:1 | 1:1 2:4 3:9 4:3 5:4 6:6 7:1 9:1 10:1 | — | modal ≥ 25/30 = fixed shape | no fixed shape (modal 9/30); the spread is **length** |
| words median / max (reported) | 123.5 / 196 | 166 / 253 | paired median +45.5 | — | S148's no-slots ran +45 too |
| `post_batch_check` counter FAILS | 4/30 | 3/30 | — | — | — |
| town clue text rows | 84 | 77 | — | — | the dedup took 7 |

**What the vetoes look like on the page.** Düsseldorf goes from 1 named to **15**: *"I passed Wilhelm-Marx-Haus… I saw Schadow-Arkaden…
I reached Kirmes… I entered Kaufhof an der Kö… I stood at Burgplatz…"*, one menu item per clause, which is 15 of the 18 fed.
Filadelfia goes from 4 to **17** and leaves the town rung with **no clue material at all** (supply `[0, 0, 0]`), and Neuland `[0, 0, 1]`.
Bouzigues stacks one paragraph per item. **That is a list read aloud, and the player gets fewer clues for it.** It's the
S148 result on the newer prompt, and in the same shape (S148: `named` 2 → 10, ≥ 6 in 10/12).

**Decision, by the rule fixed before the batch:** a veto fired, so **not adopted, whatever the human read says.** `"Three stops"`
stays. It is **load-bearing as the bound on how much of the menu the opener spends**, now measured twice (S148, S162) on two prompts.
The arm stays in the code, OFF and reproducible. **Per the rule, it is not tuned into a softer count** (*"a few stops"* was S148's
arc-few, and it inventoried too).

**What the user's complaint was, in the end:** the identical three-paragraph shape came from DEFAULT's per-stop quota plus the page's
fixed 3-sentence split. The process arm already removes the first (3 blocks in 3/30 here), and S162's seeded 1–4 split removes the
second. **The count was never the cause of the shape. It is the cause of the restraint.**

**Human read:** it can't overturn a veto. It's still worth doing for the user's other question, *"does it do more with what it's
given"*, and the honest answer from the counts is *yes, by naming more of it*. Whether any of the longer no-veto openers read better
is a question for the clue-half arm's kickoff, not a reason to re-open this one.
