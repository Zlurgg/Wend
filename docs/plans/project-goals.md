# The project's goals: what "finished" looks like (S192)

> **Set at S192 (2026-12-17, user).** After `agentic-day` merged (S191) nothing was queued, so the user set the goals
> that the rest of the investigation works toward. Goals 1–3 are the user's. Goals 4–7 were proposed in the same
> session and the user decided each of them the same day (see the section on goals 4–7).
>
> **This is a goals doc, not a session order.** Each goal gets its own kickoff when it is picked up. The CLAUDE.md
> *Next session brief* says which one is next.

---

## Where things stand (read from the record at S192, not assumed)

- **The page exists and plays.** It was built at S143, recording on Firestore was added at S144, the percentile and the
  note box at S145, the user's first play was S146, and the look plus the second play were S161. Every game so far was a
  local fixture or a fresh batch. **`site/` holds only a README**: nothing has been exported and nothing is live at
  `zlurgg.github.io/Wend`.
- **The writer is Apple** (S136b). The opener process reads 15/15 on the §4.1 bar (S154). **The clue side closed on V1**
  (S159/S160).
- **`docs/deliverable/` Parts 1–3 were written in the early arc.** They predate the Apple verdict, *rails must be
  earned*, the web writer decision and the agentic probe.
- **The repo README opens with "This is an investigation, not a product"**, and the game is the last bullet.

---

## Goal 1 · The web game live on GitHub Pages, and the repo page built around it (user)

**Done when:** a stranger who opens `github.com/Zlurgg/Wend` sees the game first, clicks through, and plays today's game
at `zlurgg.github.io/Wend`. Results are stored as they play (opt-in, S144).

The road comes from [`web-game-and-site`](web-game-and-site.md) §0.1. Steps 1–2 and the presentation half of step 3 are
done.

| step | what | notes |
|---|---|---|
| 1a | **The game-mechanics step, scoped** | Seeded at S161: share card, visible clue cost, streak and stats, a passport of countries, an archive of days. Its own kickoff decides which of these must land **before** the playtest and which can follow launch. |
| 1b | **The playtest, with "done" written down first** | What counts as broken, how many broken games are allowed, and who plays (§0.1 step 4). |
| 1c | **G3: generate, review and export the first 10** | Generate on the final process, review against §4.1, export with the field allowlist (§1), and grep the bundle for prompt and persona strings. |
| 1d | **G5: go live** | Day 1 = the start date. The Pages workflow is already in place (upload only). Check that Firestore rules and quota fit the Spark plan, since the project spends nothing. |
| 1e | **The repo page** | Rewrite the README to lead with the game: a **Play** link, a screenshot or GIF, then one paragraph on what it was built to find out, then the findings (goal 2). Set the GitHub repo description, website link and topics. |

**Not part of this goal:** batches after the first 10. They follow on the cadence in §5.

---

## Goal 2 · The investigation's results and the three routes laid out on the repo (user)

**Done when:** one page answers the original question, *how far can a small on-device model carry a narrative
product?*, and a reader can follow any claim on it down to the evidence.

1. **A one-page verdict** (new; it is the top of `docs/deliverable/`): the answer, where each model tier breaks, and
   "what works instead" where it does not.
2. **The three routes side by side**, with the same rows for each:

   | route | runs on | status | what it produced | cost/speed | verdict |
   |---|---|---|---|---|---|
   | Apple `SystemLanguageModel` | iOS 26+ / macOS with Apple Intelligence | works; the web writer | | 5.4 s per opener on the M3 (S136) | |
   | Bonsai (llama.cpp, JNI) | Android; older iOS | works; 9 of 15 broken on the writer read (S136b) | | ~120 s per run on device GPU (S110) | |
   | Android on-device (ML Kit/AICore) | — | blocked on hardware (S110) | | | |
   | *reference: strong model* | in-session | the G1 three-way read (S133/S135) | | | |

   The blanks get filled from the route docs (the Apple verdict, `carried.md`, `on-device-ai-notes.md`, S110). **No
   figure enters this table from memory**: each cell cites a session (*a figure that enters at a planning doc gets
   laundered into the deliverable*).
3. **Refresh Parts 1–3**: the methodology (fold in `methodology-principles.md` and the arm-independent standing rules),
   the breakpoint map (add the Apple tier and the agentic findings), and the planning part (S13.3, seeding the product
   build).
4. **Link it from the README** (goal 1e).

---

## Goal 3 · What is worth carving out (user)

**Done when:** each candidate below has a decision with a reason: **carve out**, **write up only**, or **leave it**.
Do this after goal 2, because the write-ups show what holds up.

**Lessons for AI work** (likely the most valuable; an article, a guide or a Claude Code skill):
- *The model narrates, code referees*: geometry decides the score and the model only writes.
- *Rails must be earned*: a prompt starts with nothing and gains a rule only on measured output.
- The standing rules as an **evaluation-hygiene field guide** for any LLM project: 137 of 144 are arm-independent.
- What is known about Apple's on-device model: it picks from the top of a list (S169), its guardrail is an output, and
  the simulator's model changes with the host OS. Practical write-ups on FoundationModels are scarce.

**Tools** (check what already exists before calling any of them new):
- `tools/fm-writer`: Apple's FoundationModels from the command line on a Mac.
- The pipeline from a place to a grounded narrative: Wikivoyage, Wikipedia, Nominatim and MapKit to the model.
- The way the project is run with Claude Code: CLAUDE.md, the session close, hooks that fail closed, 190+ sessions. A
  case study or template for long AI-assisted research.

**App ideas:**
- *Where Pip Went* as a daily game (goal 1 tests it).
- A planner for a day out from a pin ([`planner-feasibility`](planner-feasibility.md), parked).
- A travel journal or postcard app, or geography for children.
- Other games built on *the model narrates, code referees*.

---

## Goals 4–7: proposed by Claude, decided by the user at S192

4. **Player data: no separate goal** (user). It comes naturally once the game is out. The web game, the repo and the
   blog are one thing. Recording is already in place (S144). Read the results whenever there are enough of them; there
   is no pre-registered read and no day-10 gate.
5. **The blog: kept, posted on Pages beside the game** (user). It lives at `zlurgg.github.io/Wend` with the game, and
   any other platform links to it later. Its hook is a small model against a strong one, which needs the S135 caveat:
   this compares the pipeline with its rails against the same inputs without them.
6. **The end: kept, and kept simple** (user). *"This was done to see what could be achieved; we don't want to invest
   any more time in this work with no clear gains from continuing it."* **Once goals 1, 2, 3 and 5 are done, the
   investigation stops.** There is no formal freeze or handoff process, and no new experiments unless one has a clear
   gain.
7. **The portfolio: kept** (user). It is for job applications, and to show the work done since going self-employed. It
   shapes how goals 1e, 2 and 5 are written: the README and the blog should make the skills and the results easy to
   see for someone hiring.

---

## Suggested order

1. **Goal 2, steps 1–2**: the verdict and the routes table. It is mostly reading, cheap, and it feeds the README.
2. **Goal 1**: 1a → 1b → 1c → 1d, with 1e last, once there is a live link and a verdict to point to. This is the long
   one.
3. **Goal 5**, the blog on Pages, once the game is live.
4. **Goal 3** last: the write-ups will have shown what is worth taking.
5. **Then stop** (goal 6).

**Rules that still hold:** no default changes without the trial path (*do not change on one finding*), the guesser-eval
runs on explicit request only, no spending, and work is on `main`.
