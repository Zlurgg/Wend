# S153 kickoff — the prompt anatomy, part 2: the inherited clauses on Apple

> **Seeded at S152** (user: *"make S153 anatomy part 2"*). S152 record:
> [`session-152-anatomy-arms`](session-152-anatomy-arms.md) · the map: [`prompt-anatomy.md`](../notes/prompt-anatomy.md).
>
> **The goal (user, S152):** *"make sure we know why and what our prompts are doing, so we can decide if we need to adjust
> them."* **Why a second session:** of the clauses tested on both models, about half transfer from Bonsai and half do not
> (short-note, invent-ban and the two residual caps flipped; the count, *Keep it tight*, the arc contrast and scoping held).
> The Bonsai evidence says what a clause was FOR, not whether Apple needs it. **Which ones transfer cannot be predicted, only
> measured.** And the prompt has to be settled before the process work (S154), or the batch yield measured there stops being
> a baseline.

## Where S152 left it

*(The process arm and the 15/32 split are in CLAUDE.md's Current state; the per-clause status is in the anatomy §4a.)*
- **Every arm in this session is derived from `-trim`, not from joined-past.**
- **Host:** macOS 27.2.1 (26B131). Read `fm-writer --info` first; **a macOS update is a model change** (S132).

## 1 · The screen — one n=12 pass, every candidate a single removal from `-trim`

**Exclude** the data blocks (menu, pins, weather values); they are feed, not clauses. Also exclude the INVARIANTs (conceit,
leak rule), the measured-load-bearing clauses, and anything a standing rule closed.

| group | clause (anatomy row) | Bonsai evidence |
|---|---|---|
| duplicates (cheap) | system *"one day going by"* (S12) · system *"and finish your sentences"* (S14) · task *"Name the real places you went"* (U16) | each stated again elsewhere |
| untested framing | *"Rules, obey exactly:"* (S8) · the weather instruction line (U9) · *"You are in {country}."* (U1, E2B evidence only) | S70 · S90 round trip · S46 |
| strong Bonsai cost | *"Real specifics from what you were given, no generic scene-setting."* (U15) · *"Close on one detail, then stop —"* (U18's target) · *"Write it in the past."* (U14) · *"Stay to what you were given."* + *"If you weren't given it, leave it out."* (S2 + S6, together as the grounding pair) | naming −15–20pp · inventories + leaks · tense drift · false pins |
| re-tests | the invent-ban's list of nouns (S4) · the scoping rule (S9) | S120 screened them on a prompt with ¶2, before the mask |

That is up to 12 arms plus the control. S152 ran 7 in about 45 minutes of sim time, so split into two passes if it runs
long. Each pass is a fresh draw (`run_ios_arm.sh pass`).

**Build them the S152 way:** each an `OpenerRail` with one part removed. A round-trip test (put the clause back ⇒ `-trim`
byte-exact) and the arm-registry test. **Pin any template change to a pre-change record** (S125): the `-trim` user message
from `docs/test-results/session-152/confirm/arm-seeded-default-joined-past-trim/`. Build the app, install, `cmp` the dylib,
grep the arm names in the binary (`tools.md` → `run_ios_arm.sh`).

## 2 · Pre-register, then read

Write the read before the pass, as S152 did: per arm, its primary row and its guard rows.
- guard rows: picked leaks · `ends_clean` · runaways · `named` (±1) · `story_rows.py` stacks + end frame · °C · meals at a
  non-eatery · bearings
- add per arm: **tense** for U14; **similes/invented documents** for S4; **wrong-town / recitation** for S9; **off-anchor
  pins / invented stops** for S2+S6
- a structural story/list read is mine. The user's blind read is not a gate (user, S152)

**Read the between-arm spread, not one arm against the control** (S152's lesson): *did not eat* swung 0–3 across arms that
all kept the clause, because a one-clause change re-rolls the draw.

## 3 · Confirm, then decide

Arms inert at n=12 go to **one n=30 pass together as a bracket** (S152's `-trim` pattern). Clean ⇒ all go from the process
arm. A regression ⇒ bisect. Arms that moved at n=12 get their own n=30 arm if the call is close. **Nothing is adopted on n=12.**

## 4 · Carried design question — *"how you got there"*

It does two jobs: invented bearings (5 → 1 without it) and holding back the stock close (6 → 11 without it). A fix has to keep
the movement and lose the invention, e.g. a carry wording that names what IS fed (*"why you went, what happened on the
way"*). **Built OFF, pre-registered on both rows**, and only if the screen leaves room. Otherwise carry it.

## Out of it

[`prompt-anatomy.md`](../notes/prompt-anatomy.md) with every inherited clause given an Apple status, and the process arm
updated if a bracket confirms. Plus the transfer table (Bonsai verdict vs Apple verdict per clause) as the reusable answer:
**how much of a small-model prompt survives a model change, and the cheap way to find out.**

## Then S154 — the process work deferred from S152

Unchanged from [`session-152-kickoff`](archive/session-152-kickoff.md) §2–§5, run on the settled prompt:
- the mask gap over the whole corpus, with the fix built OFF
- the one-command post-batch check
- the pass bar written into `web-game-and-site`
- a fresh batch, its yield compared with S150's 14/15
