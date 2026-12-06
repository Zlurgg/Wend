"""Guesser-eval runner (thread E, Session 18 Step C).

Offline tool that runs knowledge-stratified guessers (ceiling + global-median)
over the openers in a batch JSON, then grades each guess against per-anchor
ground truth on a graded country -> region -> town ladder via an LLM judge.

The metric is the ceiling-vs-median SPREAD per ladder rung, not raw correctness
(Step B showed the country rung saturates on a distinctive corpus; the
discrimination lives at the finer rungs). See
docs/handovers/session-18-guesser-eval-runner.md.

Modules:
  prompts.py  - versioned guesser + judge prompts and the output schemas (the
                load-bearing artefact; keep changes here, versioned).
  corpus.py   - load a batch JSON, extract the picked opener per cell, and the
                per-anchor ground-truth ladder keys (grading config).
  scoring.py  - pure, dependency-free ladder grading + bucketing + aggregation
                (the tested core; no anthropic/pydantic imports).
  llm.py      - thin Anthropic client wrapper + an offline mock.
  runner.py   - orchestration: guess -> judge -> score -> aggregate.
  __main__.py - CLI (python -m guesser_eval ...).
"""
