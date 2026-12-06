# S92 — the voice, and the enumerated ban

> Follows [`session-91`](../../dev-logs/sessions/session-91-the-wind-and-the-verb.md). The user's framing
> for the arc is unchanged: **we are not optimising for CPU speed** — the axis is *does each opener
> read well and give real clues to the location.*
>
> S91 settled the **structure** (close, wind, dedup) and confirmed it on unseen anchors. What is left
> is what S91 measured and deliberately did not touch: **the voice**. Ten openers still read as one
> voice, and now we know the two mechanisms that make them do it.

## The rules this session inherits

- **Only removal establishes cause** ([[feedback-removal-establishes-cause]]). The scaffold contains
  its own words in every prompt, so a presence test shows correlation and nothing else.
- **One variable per arm.** S91 lost an arm to this and had to re-run it: changing *"Close on
  something you saw"* → *"End on one detail"* moved the object AND the verb, and only the re-run
  showed the verb was carrying the entire +57% length. An arm that cannot attribute its own result is
  not an arm.
- **Fresh anchors per arm, both sides on that draw** (user, S91). Never inherit a baseline from an
  earlier draw. The only exception is a comparison whose whole point is holding the menu fixed across
  three variants — say so explicitly when you take it.
- **Seeds are drawn per game**, so menu-matched is not sample-matched. Do not read a 10-anchor
  difference on a noisy axis (leaks especially: 0, 5, 1, 2, 2, 4 across six near-identical batches).

## 1. THE SIMILE ENGINE — the lever is shape, and the measurement says so

**177 similes across 60 openers, 3.0 each, one per ~2.9 sentences, in 59 of 60.** S91 answered the
gating question:

| where it sits | share |
|---|---|
| trailing clause (after the last comma, unbroken to the full stop) | **72%** |
| mid-sentence (commas both sides) | 20% |
| main clause | **7%** |

**93% require a comma in front of them** — they hang off the spine rather than forming it, and that
holds inside all three families (appositive `like a…` 47%, other 33%, sensory-verb 20%).

**Do not start with a ban.** S86 measured the last prohibition ignored 27/60, and S91's own evidence
is that structure moves this model where vocabulary does not (the rotating start moved `walk` 9/10 →
3/10 after no word-level edit ever could).

**The arm: constrain sentence shape, name no similes.** Something in the register of *"Short
sentences — one thing in each."* added to the task, and nothing else changed. It is a positive
target, which is the form that has repeatedly bitten where bans did not.

- Similes fall ⇒ they were riding a shape we can control, and the cheapest voice lever is length.
- Similes hold but migrate into main clauses ⇒ the position measurement was descriptive only, and the
  engine is deeper than syntax. Say so and stop; do not iterate a shape instruction three times.
- **Watch what else the constraint does** ([[project-directives-do-double-duty]]) — short sentences
  could cost the naming that lives in trailing appositives (*"…, the Marble House, where…"*), and
  clue density is the game.

## 2. THE ENUMERATED BAN — the strongest single hypothesis in the carry list

The system prompt says: *"Do not invent anything else: no made-up dishes, **signs**, **notices**,
**dates**, addresses, **prices**, or history."*

The openers invent, in order of appearance: **signs** (*a sign that said "Crawford Co-op, 1909"*),
**notices/playbills** (*"Summer Revue: August 20"*), **dates** (*"a cold April day"* on 20 August,
*"the second day of September"*), **prices** (*M$6*, *Rp120*, *$98*), and **history** (*"the dates of
the 1968 protests"*).

**That is the ban's own list, in the ban's own order.** S86 found exactly this shape once already —
the country rail naming the term it forbade, and a `French` leak traced to the rail itself
([[feedback-prompts-instruct-not-explain]]) — and S90's rotation rule is the same principle: *a list
of nouns handed to this model is a list of nouns it will use.*

**The arm: remove the enumeration, keep the rule.** *"Do not invent anything else. If you weren't
given it, leave it out."* One clause, nothing else touched.

- Invented signage/prices/dates fall ⇒ we have been prompting for the failure we were policing, and
  it is the single cheapest quality win available.
- They hold ⇒ the enumeration is inert, the invention is the 1-bit floor S77 suspected, and the ban
  can be shortened anyway for the prompt budget.

Count before and after: invented **signs**, **quoted documents**, **prices**, **clock times** and
**dates contradicting the fed date** — five counters, one arm.

## 3. THE THIN OPENER — a gate failure, not a "best of"

Not a prompt problem. **Washington D.C./East End: 75 words, one stop, one place named, off an 18-item
menu. San Diego: 58, 231 and 44 words across three closes on the identical menu** — a 5× swing from
the seed alone. Roughly **3–4 in 50** are too thin to play, and no counter flags them (`clean` and
`ends_clean` both pass).

`ITINERARY_ATTEMPTS = 1` is settled and this does **not** re-open it: S89 measured best-of-3 costing
~68 s of ~102 s to rescue 2 openers in 19. The proposal is narrower and matches the user's own rule
from that session — ***we cannot code for "best", only gate failure***:

**Retry once, only on a viability gate** — under ~100 words, or fewer than two named places. On the
S91 evidence that fires ~3 times in 50, so it costs ~6% of a batch's latency rather than 67%, and it
is a *failure* test rather than a quality ranking.

Decide the thresholds from the recorded distribution before implementing, not from the two cases that
prompted it.

## 4. Queued, cheaper

- **`the air (was) thick with…` opens a paragraph in 25% of all recorded openers** (3/10 on the S91
  confirmation draw). Not in our scaffold, so by S91's own logic it is the model's register and only a
  structural lever will move it — most likely the same one as §1. **Count it as a secondary metric on
  the §1 arm before giving it an arm of its own.**
- **The leak rail is blind to states and regions** — *"the first real Texas brew"*, *"in Clinton,
  Arkansas"*. Measure how often a first-level admin division is handed over before deciding whether
  it belongs in the flag; the user's line is that exposure is acceptable and mush is the enemy, so
  this may be a **counter**, not a rail ([[feedback-answer-leak-definition]]).
- **False geography with real names** — *"La Lombarda in the heart of Glasgow"* on an Aberdeen game,
  the sea on landlocked Bangkok/Ratchadaphisek. Worse than a leak, because a player can chase it.
  Needs a count across the 50 S91 records before it is worth a mechanism.
- **The `Name — ` header format**, 4 in 50 — the fed menu's line shape returning as prose. Cheap test:
  does §1's shape constraint or a different menu bullet character move it?
- **More rotation cells**, still unspent and still better-backed than the two rarest in use:
  `landform` 24/40, `religious building` 19/40, `museum` 17/40. **A cell arrives with the channel that
  gates it, or it does not arrive.**

## Running it — the mechanics, so a fresh context doesn't rediscover them

**The user drives the device; you prep, monitor, pull and analyse** ([[feedback-harness-driving]]).
Never `adb input tap` the harness.

- `adb` is at `~/Library/Android/sdk/platform-tools/adb` — it is on the user's `PATH` via `~/.zshenv`,
  but this harness's shell keeps a pre-captured env, so **call it by absolute path**.
- Build and install: `./gradlew :androidApp:installDebug`. Tests: `./gradlew :androidApp:testDebugUnitTest`
  (the summary line lies about counts when tasks are up to date — read
  `androidApp/build/test-results/testDebugUnitTest/*.xml` and sum the `failures` attributes).
- Dev tools are behind a **hidden long-press at the top-start corner** of the game screen.
- **One arm = two batches**: capture fresh anchors, run one side, pull + clear, flip the constant,
  reinstall, run the other side. Order doesn't matter; running the already-installed arm first saves a
  build.
- Buttons: **"Capture 10 random anchors (A/B)"** then **"Replay — rotating angles (S90 #2)"** for a
  menu-matched pair. **"Run batch — rotating angles (×10, random)"** draws fresh instead.
- Records land at `/sdcard/Android/data/uk.co.zlurgg/files/game-sessions/`. Pull each `game-*.json`
  into `docs/test-results/session-92/<arm>/`, pull `ab-anchors.json` alongside, then **delete the
  `game-*.json` off the device and keep `ab-anchors.json`** ([[feedback-clear-device-records-after-pull]]).
- A batch is ~2 min/game on the emulator CPU tier. **If the laptop sleeps the emulator suspends** and
  the batch stalls silently — the tell is `time of day goes back` in logcat. `caffeinate -dimsu -t <sec>`
  while a batch runs.
- Waiting: an `until` loop on the record count, `run_in_background: true`. Don't poll in the foreground.

**The analysis was ad-hoc Python over the pulled JSON and was not kept** — it is ~30 lines and worth
rewriting per question rather than maintaining. The opener is at
`opener_cell.attempts[picked_attempt_index].text`; the axes are the app's own `pick_key`
(`clean`, `ends_clean`, `named`, `menu_size`, `words`, `leaked`) and **must not be recomputed** —
`leaked` derives from that anchor's country, demonyms and native label, and a second implementation
would quietly diverge. What S91 computed, if you want the same numbers: stops = blank-line-separated
paragraphs; similes = `\blike\b` minus `(i|we|you|they|would) like`; the arm is provable from
`opener_cell.user_message`, which carries the fed block and task verbatim.

**Before trusting any A/B, diff the two arms' `user_message` line by line** and confirm the only
differences are the arm plus live-weather drift ([[feedback-verify-the-control-is-held]]). S91 caught
one anchor where the baseline had no weather block at all and its pin set differed — it was excluded
from that read rather than averaged in.

## Do not re-litigate

The **close** (`Close on one detail…` — the verb is load-bearing) · the **wind bullet** (out; wind is
the model's register at 7/10 with nothing fed) · the **pin dedup** (exact match only — containment
would delete *Golden Gate, Vladimir*) · **feeding 2–3 pins instead of six** (the fetch's median is 3;
there is no tail to trim) · `ITINERARY_ATTEMPTS = 1` as a *quality* mechanism · the pin lift is
**primacy** · *"most room to the one that mattered"* is **inert** · **don't optimise for CPU**.

## Carried, unresolved

**False pins** (relocated listings, welds) · **the extent problem** (Valletta fed Simar Nature
Reserve, in Mġarr; Paris/9th fed an arboretum 15 km out) · **does naming a pin move a PLAYER** — still
the real question and still explicit-request-only ([[feedback-guesser-eval-explicit]]) · the
**leak-rail vs guessability tension**.
