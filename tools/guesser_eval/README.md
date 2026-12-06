# guesser-eval runner (thread E, Session 18 Step C)

Offline instrument that makes "is it guessable?" a measurable signal. It runs a
**knowledge-stratified guesser spread** — a *ceiling* (well-travelled) tier and a
*global-median* Geoguessr-casual tier — over the openers in a batch JSON, then an
**LLM judge** grades each guess against per-anchor ground truth on a graded
**country → region → town** ladder. The metric is the **ceiling-vs-median spread
per rung** plus the **G1/G2/G3** distribution of how the median reached the
country — *not* raw correctness (Step B showed the country rung saturates on a
distinctive corpus; the discrimination lives at the finer rungs).

Background: `docs/handovers/session-18-guesser-eval-runner.md` (SETTLED + Sequence),
`docs/dev-logs/sessions/session-18-step-ab-country-guesser.md` (what Step B found),
`docs/test-results/session-18-stepb-guesser-prompts.md` (prompt provenance).

## Run

```bash
# offline plumbing/scoring check — no API key, no `anthropic` package needed
python -m guesser_eval docs/test-results/session-18-multicountry-openers-20260622-1537.json --mock

# real run (needs ANTHROPIC_API_KEY + `pip install anthropic`)
python -m guesser_eval <batch>.json
python -m guesser_eval <batch>.json --judge-model claude-sonnet-4-6   # cheaper judge
python -m guesser_eval <batch>.json --limit 4 --concurrency 4         # quick partial
```

Results are written to `docs/test-results/<batch_id>-guessereval[-mock].json`
(gitignored) with a per-cell record (both tiers' guesses, graded ladder, spread,
G-bucket) and the rolled-up summary. The printed summary is the spread table.

Defaults: guesser + judge = `claude-opus-4-8` (override with `--model` /
`--judge-model`); guessers use adaptive thinking, the judge does not.

## Layout

- `prompts.py` — the two guesser personas + judge + output schemas (the
  load-bearing, versioned artefact; `PROMPTS_VERSION` is stamped into output).
- `corpus.py` — batch loading + the per-anchor ground-truth ladder keys (grading
  config; safe to hardcode).
- `scoring.py` — pure, dependency-free ladder grading + bucketing + aggregation.
- `llm.py` — Anthropic client wrapper + offline mock.
- `runner.py` / `__main__.py` — orchestration + CLI.
- `test_scoring.py` — `python test_scoring.py` (no pytest needed) guards the core.

## Scope notes

- v1 is **opener-only**. Progressive-clue scoring (reveal clue cells one at a
  time, re-ask each tier, measure clues-to-solve) is the next cut — the S13b
  recorder JSONs carry the clue cells.
- Adding distinctive countries to the corpus (Step D) is a `corpus.GROUND_TRUTH`
  addition + an anchor in `MultiCountryAnchors.corpus` + one device batch.
