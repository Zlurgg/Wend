# S171 — a recognisable place beats a realistic route: feed-order read at n=12 and n=30, not merged (2026-11-27, branch `planned-day`)

> Kickoff: [`session-171-kickoff`](../../plans/archive/session-171-kickoff.md). Pre-registrations: [`session-170-feed-order`](../../plans/session-170-feed-order.md)
> (the n=12, with its §Result) and [`session-171-feed-order-confirm`](../../plans/session-171-feed-order-confirm.md) (the n=30, with its §Result).
> Host: `fm-writer` rebuilt in the scratchpad, macOS 27.2.1 (Build 26B131), the same build as S164–S170.
>
> **Done:**
> - **Re-ran the n=12 from scratch, per the handover.** S170's partial folder held control 12 and feed-order 5, with the run killed by the session.
>   The user: *"follow exactly lets keep it clean contained in this session."*
> - **The n=12 steered toward feed-order.** The pre-registered co-op row tripped, and **the user redefined it** as *foothold* before the n=30.
> - **Ran the paired n=30 on a fresh draw, read blind by the user.** Pages A/B were shuffled per day, and I held my read and the counters until
>   the user had read.
> - **Two vetoes tripped:** fame 12 → 8, and *interesting day* worse 11 vs better 5. The user's blind read: *"I'm not sure I can pick a better of the 2 sides."*
> - **The user's call:** a recognisable place beats a realistic route. **Feed-order isn't merged, the plan arm stays unbuilt, and reach stays the trial's arm.**
> - Seeded [`agentic-day-probe`](../../plans/agentic-day-probe.md), the user's separate-session idea.
>
> **Commits:** `39f0b6c` (the n=12 read, the n=30 pre-registration, the agentic seed), `752c859` (the n=30 read and the decision), and this close.
> **Tests: none ran this session (no code).** Per `tools/test_totals.py`, the latest totals are S170's (`2026-11-26 19:45–19:46`): **952**
> (29 `androidApp` + 923 Android-host), **908 Native, 906 JVM, 15 `generator`**, **js 129** (`2026-11-25 11:54`, S165).
>
> Next: [`session-172-kickoff`](../../plans/session-172-kickoff.md). The user chooses: close the trial, or plan the agentic probe.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"we left last session running a batch … confirm what it is"* | counted: control 12/12 (one draw), feed-order 5/12, killed at game 6 |
| 2 | *"follow exactly lets keep it clean contained in this session and not mix things up"* | deleted the folder and re-ran both arms (§1) |
| 3 | *"when we talk about co-op we are just using that as an example of a non distinct activity / landmark … that gives no identifiable info?"* | yes; the pre-registered row was a category proxy, re-scored (§2) |
| 4 | *"its about having a interesting sounding day out in a mystery place that leaves the user with clues … I went to the Louvre and after got a coffee at a cafe (… a generic chain) then thats fine · lets make sure we aren't hardcoding anything as exceptions · we aren't meant to account for all possibilities"* | the *foothold* and *interesting day* rows, read by eye with no lists (§2) |
| 5 | *"original idea was to drop a map pin and then allow an agentic model to create the day out for itself … worth a quick test … (a separate session)"* | `agentic-day-probe.md`, a seed and not a plan (§5) |
| 6 | *"yes commit and start the n30"* | `39f0b6c`, then the batch (§3) |
| 7 | *"map loaded very slowly and is much more zoomed out than usual whats changed there"* | nothing on our side (§4) |
| 8 | *"both sides have better and worse ones — I'm not sure I can pick a better of the 2 sides · whats your read"* | my read (§3) |
| 9 | *"making places more recognisable at the potential cost of someone going hang on you can't get from x to y in a day is the correct call"* | the decision, recorded in the plan and in memory (§3) |

## 1 · The n=12, re-run clean

The kickoff said control was at 11 of 12 and the handover said 6 of 12. Both were snapshots: control had actually finished (12/12, one
`wend-gen` process, one draw). Feed-order died at game 6 with `fm-writer exited (code null)`, a signal, at 23:37 when the session closed.
I said the handover's "delete and re-run both" protects only a partial control, and offered to keep it. **The user chose the letter of the
handover.** Both arms re-ran in ~22 minutes, 12/12 each. Wiring was clean on 12 of 12, and the order moved on all 12.

**The read:** every primary row passed. `maxkm` 3.3 → 2.0, `far` 2 → 0, and *planned* was better on 6, worse on 1. Fame held at 7 vs 7.
**The co-op row as pre-registered** (the first stop is a shop or service) **went 2 → 5, a trip at exactly +3.** It hung on one call: whether
Ballarat's farmers market counts as a shop.

## 2 · The co-op row measured the wrong thing

S167's worry was *"I went to the co-op … rather than I saw the Eiffel Tower"*: a day that gives the player nothing to start from. S170
turned it into a category, and a category misses in both directions. Taüll Orgànics names the village and Maxima is a Baltic chain, yet both
count as shops. Hollywood Tavern, Pizzería Girasoles and Peetri Toll are generic, yet none is a shop. **Re-scored on the user's meaning,
after the batch, and said so in the record:** a generic first stop came out 8 vs 7, and footholdless openers 0 vs 0.

**The user then stated the opener's job** (§4 of the table), and that became two read rows, pre-registered before the n=30:
- **foothold:** does the day give at least one thing to start guessing from?
- **interesting day:** is the day carried by generic stops? Read paired, side by side.

There's no list of chains or categories, in code or rubric. The rubric doesn't try to cover every case. Narrowing the place down is the
clues' job.

## 3 · The n=30, blind

30/30 per arm on a fresh draw. Wiring was clean on 30 of 30, with the order unmoved on 2 (Bendemeer and New York City, whose openers are
identical). I exported both arms with `export_web_game.py` to pages A/B, with the arm shuffled per day (`SystemRandom`, 18 days with
feed-order on A). `check_web_bundle.py` PASS. I held the counters in a file and wrote my read to `confirm/my-read.md` before the user's read.

| row | control | feed-order |
|---|---|---|
| `maxkm` median | 2.4 | 1.9 ✅ (lower 12, higher 9) |
| `far` | 6 | 4 ✅ |
| *planned* (my read) | | better 9, worse 1 ✅ |
| **fame: openers naming ≥ 1 pin** | **12** | **8 ⚠** (pins named 20/42 → 11/42) |
| foothold | 0 footholdless | 0 |
| **interesting day** (my read) | | **worse 11, better 5 ⚠** |

**The pins are what made the day interesting.** The sort cost Bathhouse Row, the goat races, Pura Ulun Danu Bratan, Alcatraz and the Cable
Car Museum, and the Star-Spangled trail. **The user's blind read couldn't pick a side.** Both reads say the nearer day isn't a better game.
**The decision** (user): recognisability is worth the occasional *"you can't get from x to y in a day"*. **The only distance failure that
vetoes stays the wrong-town beat (S165);** the control had one (Dehradun → the Mussoorie road).

**Instrument gap, again:** `looping` read 0 on both arms. By eye, St Davids visits the bookshop four times and Harbin repeats two stops on
feed-order, and Montevideo goes to the cathedral three times on control. S167 recorded the same gap.

## 4 · The map

The user reported the map loading slowly and starting further out than usual. **Nothing changed on our side:** the page shell is
byte-identical to S167's and to `main`, and the start camera (`[0,25]`, zoom 0.6) has been the same since 10 Nov. On a wide window, zoom
0.6 shows the world twice. OpenFreeMap's style now points at `backup_planet` (a 20261122 build), which looks like a failover on their side.
Tiles took about 0.1 s when I timed them. I changed nothing.

## 5 · The agentic probe (a seed)

The user's original idea was to drop a pin and let an agentic model build the day itself. That's the parked road's never-run **agentic
A/B (sourcing vs selection)**. It's reachable now on the host harness, because Foundation Models has tool calling. **It's recorded only as
a question and what its planning session owes**, in [`agentic-day-probe`](../../plans/agentic-day-probe.md).
