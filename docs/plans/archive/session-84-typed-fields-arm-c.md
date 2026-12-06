# Session 84 — arm C: what typed structure is actually worth its tokens

> Written S83-close. **Ordering note:** the clue design previously planned as S84
> ([`session-84-clue-design`](session-84-clue-design.md)) shifts one slot — the user's call at S83
> close was to expand on the typed-fields result while it is warm. The clue design is unchanged and
> unblocked; nothing here depends on it, and nothing there depends on this.
>
> Outcome this builds on: [`session-83`](../../dev-logs/sessions/session-83-the-read.md).

## Where S83 left it

Arm B (`address` + `hours` as discrete sub-facts) was **rejected**, on the criterion the S83 plan
registered in advance — *"a wash that raises prefill is not a wash."* But it was not rejected because
typed structure failed. Read carefully, the result splits:

- **The fabrication gains were in the right direction** — ungrounded numbers 5→3, ungrounded propers
  8→6, stops named 2.1→3.0. Small counts at n=30; suggestive, not significant.
- **Recitation — the failure the arm was built to detect — did NOT occur.** The fed addresses were
  used as places Pip walked past (*"I walked past Gallows Hill Lane"*), which is the S83 plan's own
  definition of *not* recitation.
- **The costs were carried almost entirely by `address`:** +23% prompt tokens, +45% attempt latency
  (38.6 s → 55.9 s), 9/30 candidates pushed into the 400-token ceiling, and all four instances of the
  town name reaching Pip's voice via a street (`Fox Glacier Access Rd`, `Jl Raya, Amed`).

⇒ The question S83 could not answer: **is it typed structure that costs, or is it `address`
specifically?** Arm B confounded them.

## Arm C — `hours` only

Single variable against the S83 arm-A baseline, same instrument, fresh anchors.

`hours` is the field that motivated the whole arm in the first place. S82's Deventer opener dropped an
explicit *"during some parts of the year"* out of the prose it was narrating, then wrote a frozen ice
rink against a fed 25 °C. Opening season lives in `hours`, so the real question is:

> **Does a condition survive as a TYPED FIELD when it demonstrably gets dropped from prose?**

Why this is the cheap arm: on the S83 draw `address` is 62% coverage and `hours` 25%, and address is
disproportionately token-expensive (street names and abbreviations fragment badly — a per-field
character estimate predicted ~101 tokens for address+hours, the measured delta was **297**). Dropping
address should remove most of the cost and all four street-name leaks.

**Score on:** the S79 fabrication counters, the S83 contradiction counter, prompt tokens, attempt
latency, cap-hits. **Not on naming** — report only, ~20pp noise floor.

**Be willing to reject again.** If `hours` costs tokens and changes nothing measurable, that is a
clean negative result and typed-field feeding is done as a lever for the opener.

## The three things worth adding while the instrument is warm

**1. A second draw of arm A — measure OUR noise floor, not S77's.**
Every "inside the noise floor" judgement in S83 leans on ~20pp measured *host-side* on different
infrastructure. One more baseline batch on fresh random anchors gives the between-draw variance of
*this* pipeline directly. Cheap (the baseline-batch button), and it makes every future A/B's
significance claim honest rather than inherited. Arguably the highest value-per-minute item here.

**2. `alt=` (native script) — its own gate, deliberately kept out of S83.**
33% coverage, ~18 tok/anchor — cheap. But it has an unmeasured prerequisite: **does Bonsai render
Thai / Cyrillic / Korean / Japanese faithfully at 1-bit, or garble it?** That is a host-side check
that needs no A/B at all — feed a handful of non-Latin `alt` values and read the output. Run the gate
first; only if it passes does an arm make sense. Ties to [[project-linguist-signs-data-not-prompt]].

**3. Raise `OPENER_MAX_TOKENS`? — measure, don't assume.**
13 of 14 non-terminating S83 candidates stopped at exactly 400 tokens. The app matches the harness
here, so it is not a port gap — but it does mean `ends_clean` partly measures "ran out of budget".
Worth knowing what the model does with 600, on arm A, once: does it finish, or does it ramble? This
bears on whether `ends_clean` is even the right termination metric.

## Explicitly NOT in this session

- **The rail audit.** Its own session. S83 handed it a strong input — best-of-3 rescued an unusable
  first roll in **1/10** games, chose attempt 0 in 4/10, and preferred later attempts on the
  noise-floor naming tiebreak in the rest; the cheaper shape is generate-one-then-retry-on-failure
  (~43 s vs 116 s), at the cost of order-dependence. Do not action it here.
  **Added S84-planning — the weather rail is a candidate:** `renderLiveBlock` still emits *"Let the
  weather be something you felt at one stop, not recited"* (`LiveFacts.kt:116`), but S77 concluded the
  recitation fix was on the **data** side — condition-first, rounded, no clock times, no percentages,
  no decimals — and that rail was never subtracted to see whether it is still earning its tokens.
  S83 measured recited weather figures **0/10** with it in place, which is consistent with either
  explanation. It is a rail, not a feed, so it does not belong in arm C. Check what else it holds up
  before pulling ([[project-directives-do-double-duty]]) — note the block's two halves already gate
  independently precisely because an empty slot at 1-bit gets filled. Do **not** conflate it with
  **contradicts-fed-weather** (1/30, Zhuhai's "heavy coat" against a fed 30 °C): that is an adherence
  failure against correct typed data the rail says nothing about, and no typed field fixes it.
- **Shipped-N.** 116 s of loading screen is a product decision, not a measurement one.
- **The clue design** — [`session-84-clue-design`](session-84-clue-design.md), next slot.

## The runs — one capture buys all three reads

Capture fresh anchors **once**, then replay three times against that same set, so every comparison
is place-matched:

| run | what it answers |
|---|---|
| **arm A @ 400** | against S83's arm A ⇒ the **between-draw noise floor of our own pipeline** |
| **arm C @ 400** | place-matched against the row above ⇒ **the arm-C decision** |
| **arm A @ 600** | place-matched, `OPENER_MAX_TOKENS` as the single variable ⇒ **the ceiling question** |

~20 min of device time each at S83's 38.6 s/attempt × 3 attempts × 10 anchors.

Read them with **separate `-o` files, one invocation per draw**, or with `--by-dir` — the noise-floor
comparison is two arm-A draws, which is precisely the merge trap above.

The `@600` run needs a rebuild, and `ab-anchors.json` lives in external app data. `adb install -r`
preserves it, but **pull the anchor file before rebuilding** rather than trusting that.

## Runnable when

A written read: the arm-C decision with its n and its criterion, the measured noise floor of our own
pipeline, the `alt=` rendering gate answered yes/no, and each finding separated into *measured* versus
*inferred*.

## Carried instrument notes

- ~~`read_s83.py` generalises — a new arm needs a new enum value and nothing else.~~ **Checked at
  S84 planning; half wrong, and the wrong half is silent.** The arm SPLIT does generalise (`by_arm`
  at `:349` is a dict on the stamped string, and every table plus the per-anchor human read loops over
  it), so add `C_HOURS_ONLY` to `FeedArm` and a third dev-dialog button as planned. But three things
  need doing in the reader, two of which fail without erroring:
  - **`:430` hard-gates the decision paragraph to exactly A+B** — `len(sums) == 2 and "A_DESCRIPTION"
    in sums and "B_TYPED_FIELDS" in sums`. With A+C it prints **nothing, silently**, and that block
    is where the token delta and the registered criterion (*"a wash that raises prefill is not a
    wash"*) live. Generalise it to any arm against `A_DESCRIPTION`.
  - **Hours recitation is unmeasured.** `fed_addresses` (`:81`) and `recited` (`:86`) key on `address`
    only, so arm C scores 0 by construction — vacuous, not clean. A recited opening time is a
    *grounded* number, so `ungrounded_numbers` misses it too. Arm C's question fails two ways —
    *ignored* or *recited* — and the second is currently unobservable. Add a `fed_hours` haystack.
  - **The noise-floor draw has a merge trap.** `load()` (`:54`) flattens all dirs and groups on
    `feed_arm` alone, so S83's arm A and the new arm A — both stamped `A_DESCRIPTION` — get
    **averaged into one bucket**, the opposite of between-draw variance. No code fix: run the script
    once per directory and diff. Written down because the obvious invocation returns a wrong answer
    that looks right.
  - Cosmetic: an `ARM_LABEL` entry, the hardcoded "S83" title, and the `"%d fed addresses"` line at
    `:472` wanting a fed-hours counterpart.

  **DONE at S84 setup, and the self-test against S83's own records found TWO MORE instrument bugs**
  — same class as the three S83 caught mid-read, both of which would have produced a false figure:
  - **Latency was being read off the PICKED attempt.** The pick key ranks on `-words` and generation
    time scales with tokens generated, so picked-only latency is selected *on a correlate of the
    thing being measured*. Read that way S83's arm-B delta comes out **+33%**; over all candidates
    it is **+45%**, which is the figure S83 recorded by hand. Now computed over all candidates, and
    the instrument reproduces 38.6 → 55.9 s exactly.
  - **The recitation haystack came off the recorded MENU, not the built message.** S81 un-flattened
    `Listing` so typed fields ride every record regardless of arm — so arm A, which feeds no hours
    at all, scored `0/10` for hours recitation. Indistinguishable from a clean result; actually a
    measurement of nothing. The haystack is now parsed from `user_message`, so it is empty exactly
    when the arm fed nothing and the table prints **`n/a`** rather than a flattering zero.

  **A free retro-finding from the self-test:** re-read with the new counter, **S83's arm B did not
  recite the fed hours either — 0/9.** Recitation was already known not to have happened for
  addresses; it did not happen for hours. That is arm C's prior, measured rather than assumed.
- **Report all-candidate figures when comparing to the harness**, picked-only when describing what a
  player reads. Never mix them (S83 nearly did).
- **Never compare naming as a percentage** across feed widths — the v9 tuning read's denominator is 4,
  the app's is ~18. Counts only.
- The device needs `WEND_USER_AGENT` intact; without a compliant contact string Wikimedia drops us to
  the lowest rate-limit bucket and the anchor picker falls back to **curated** anchors, silently
  breaking the fresh-draw rule.
