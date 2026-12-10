# S185 kickoff: MapKit as step 0, what it costs, then a planner that knows where things are (branch `agentic-day`)

> Last session: S184 ran the paired n=12 (agentic vs agentic + research vs main, same anchors, same frozen context). Records in the
> ignored `docs/test-results/session-184/paired/` (reads: `read1-*.md`, `read2-*.md`, keys beside them). **The user decides any merge.**

## Where S184 left it

- **Research adds nothing visible** (read 1, two blind readers: 5–3–2 and 5–4–1 at n=10) for ~3 credits a game and 2 replay losses.
- **Agentic vs main (read 2): the prose is a split, the plan is not.** Two readers 8–4 and 10–2 to main; without the vetoes 5–4. **The one
  clear row: 3 of 12 agentic openers carry a wrong-town beat, main 0.** The user's read: split, not definite.
- **The comparison is how the day's data is fed, not the prose** (user, S184): the writer is the same. Main's Wikipedia pins are ordered
  near-first; agentic gets more famous places but reaches further.
- **Why it reaches (diagnosed on the three vetoes): the planner has no sense of distance.** It gets coordinates only; `where()` is its only
  name. Paris: `where()` said *Ile-de-France* and its query fetched region guides (Versailles, Provins). Fortaleza: Frommers says the
  attractions are *outside the city* (Jericoacoara, Canoa Quebrada), and it believed it. Bromo: a park pin resolves to *East Java*, so it
  never knew it was at Bromo. **Not a knowledge limit; an input one.**
- **Wrong town defined (user, S184):** a separately named destination far enough away that pinning it misses the anchor; a neighbour inside
  the area is flavour. In the kickoff rows and [[feedback-recognisable-beats-realistic-route]].
- Debris reaches the writer through pass 1's page grab (a blog's table of contents, Yerevan; a street address, Mexico City). One each.

## The architecture the user wants (S184)

1. **Pin drop** → **MapKit: places around the pin**, with where they are (km and bearing from the pin, and from each other).
2. **Pass 1, the model plans a day out** from that list: places and their relation to the user and to each other. Tools stay
   available for detail; distance is now given, not guessed.
3. **Pass 2, Pip writes the game's story** from the plan (main's writer, unchanged, so the comparison stays the data, not the prose).

## Step 0 — integrate MapKit and say what it costs (before any batch)

Web-check current Apple docs first ([[feedback-verify-current-standards]]); nothing below is verified.
- **Does it run where the generator runs?** `fm-writer` is a macOS Swift process; MapKit's `MKLocalPointsOfInterestRequest` /
  `MKLocalSearch` near a coordinate, by category, and `MKDirections` ETAs — on macOS 27, from a CLI, with no app bundle or entitlement?
- **Cost:** money (free on-device? any quota), **throttling** (per-process request limits, what a 12-game batch and a 3-stop day spend),
  latency per call, and engineering (a `places` tool in `fm-writer` plus a Kotlin twin, or a pre-fetch in `wend-gen`).
- **Coverage:** POIs returned per pin across the drawn anchors (rural, park, non-Western). Bromo and Parral are the hard cases from S184.
- **Open questions from [`planner-feasibility`](planner-feasibility.md) §3:** opening hours exposed? transit steps or only an ETA?
- **What it replaces:** Tavily search (credits, a public-repo licensing issue) and Nominatim for `stop-distance` (≈half unresolved).

**Output of step 0:** a short cost table and a yes/no on "MapKit as the place source". Only then build the arm.

## Then (if step 0 says yes) — the arm, built OFF, pre-registered

- **Primary row:** wrong-town vetoes 3/12 → ≤ 1/12 on a fresh n=12, paired with main on the same frozen context.
- **Guard the other side:** recognisable stops named (the thing agentic gains: never buy locality with mush), food stop present, games
  lost, cost per game. **Readers:** the user's, plus fresh blind subagents per read (vary the model).
- **Carry, do not act:** a finer `where()` (nearest named place, not the province) fixes Bromo on its own and the free-pin future needs it;
  a "within reach" prompt line only beside a real distance input (the cap is text, not a stop). The time-sized day
  ([`planner-feasibility`](planner-feasibility.md) §7) sits on top of distances, later.

## Not this session

Clues. The research pass (no visible gain). Free land pins / the coverage probe. The guesser-eval (explicit request only).
