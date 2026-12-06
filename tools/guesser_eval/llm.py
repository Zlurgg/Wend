"""Thin LLM client for the guesser tiers + the judge, plus an offline mock.

Real calls use the official Anthropic Python SDK's structured-output helper
(`messages.parse(output_format=PydanticModel)`), which validates the response
against the schema and retries on mismatch at the SDK layer. Guessers get
adaptive thinking (they reason); the judge is a mechanical synonym match, so it
runs without thinking to stay cheap.

The mock implements the same interface with no network — used by `--mock` to
exercise the full pipeline (and the scoring/aggregation) offline. It never sees
ground truth in the guess step, so a mock run produces a realistic "model only
ever guesses UK" spread rather than fabricated correctness.
"""

import json
import re
import subprocess
import tempfile
import time

import prompts


class AnthropicClient:
    """Wraps the Anthropic SDK. Import is lazy so `--mock` needs no SDK/key."""

    def __init__(self, guesser_model, judge_model, max_tokens=2000):
        import anthropic  # lazy: only needed for real runs

        self._client = anthropic.Anthropic()  # reads ANTHROPIC_API_KEY from env
        self.guesser_model = guesser_model
        self.judge_model = judge_model
        self.max_tokens = max_tokens

    def guess(self, tier, opener):
        resp = self._client.messages.parse(
            model=self.guesser_model,
            max_tokens=self.max_tokens,
            thinking={"type": "adaptive"},
            system=prompts.GUESSER_SYSTEM[tier],
            messages=[{"role": "user", "content": prompts.guesser_user(opener)}],
            output_format=prompts.GuessResult,
        )
        return resp.parsed_output

    def judge(self, guess, truth):
        resp = self._client.messages.parse(
            model=self.judge_model,
            max_tokens=self.max_tokens,
            system=prompts.JUDGE_SYSTEM,
            messages=[{"role": "user", "content": prompts.judge_user(guess, truth)}],
            output_format=prompts.JudgeVerdict,
        )
        return resp.parsed_output


class ClaudeCliClient:
    """S135: each guess and each grade is its own isolated `claude -p` call — no API key, no spend.

    The shape of `tools/generate_strong_arm.py`: no tools, no MCP, no settings, no session, run from a
    scratch directory so no CLAUDE.md is in reach. `claude -p` has no structured-output helper, so the
    schema is spelled out in the user message and the reply is parsed as JSON; a reply that will not
    parse is a FAILED call and is retried, never repaired.
    """

    def __init__(self, guesser_model, judge_model, *_, **__):
        self.guesser_model = guesser_model
        self.judge_model = judge_model
        self._workdir = tempfile.mkdtemp(prefix="guesser-eval-")

    def _call(self, model, system, user, schema_fields):
        user = (user + "\n\nReply with ONE JSON object and nothing else, with exactly these keys: "
                + ", ".join(schema_fields) + ". Use null for an empty optional field.")
        cmd = ["claude", "-p", "--model", model, "--system-prompt", system, "--tools", "",
               "--strict-mcp-config", "--setting-sources", "", "--no-session-persistence",
               "--output-format", "json", user]
        last = None
        for attempt in range(3):
            p = subprocess.run(cmd, cwd=self._workdir, capture_output=True, text=True, timeout=600)
            try:
                d = json.loads(p.stdout)
                m = re.search(r"\{.*\}", d.get("result") or "", re.S)
                if not d.get("is_error") and m:
                    return json.loads(m.group(0))
                last = d.get("result")
            except json.JSONDecodeError:
                last = (p.stdout + p.stderr)[-500:]
            time.sleep(5 * (attempt + 1))
        raise RuntimeError(f"claude -p failed 3 times: {last}")

    def guess(self, tier, opener):
        d = self._call(self.guesser_model, prompts.GUESSER_SYSTEM[tier], prompts.guesser_user(opener),
                       prompts.GUESS_FIELDS)
        return prompts.GuessResult(**{k: d.get(k) for k in prompts.GUESS_FIELDS})

    def judge(self, guess, truth):
        d = self._call(self.judge_model, prompts.JUDGE_SYSTEM, prompts.judge_user(guess, truth),
                       prompts.JUDGE_FIELDS)
        return prompts.JudgeVerdict(**{k: d.get(k) for k in prompts.JUDGE_FIELDS})


class MockClient:
    """Deterministic offline stand-in. Plumbing/scoring exercise only."""

    def __init__(self, *_, **__):
        self.guesser_model = "mock"
        self.judge_model = "mock"

    def guess(self, tier, opener):
        # The mock can't read the note; it always reaches for the UK via culture.
        # That yields a real "foreign anchors -> mush" path through the scorer.
        return prompts.GuessResult(
            country="United Kingdom",
            confidence="low",
            region=None,
            town=None,
            key_cues="(mock) English-language narration",
            reached_by="triangulated",
            if_names_stripped_country="United Kingdom",
        )

    def judge(self, guess, truth):
        # Tolerant-ish offline match: country by normalised alias, region/town by
        # case-insensitive substring either direction.
        return prompts.JudgeVerdict(
            country_correct=_country_match(guess.country, truth["country"]),
            region_correct=_loose_match(guess.region, truth["region"]),
            town_correct=_loose_match(guess.town, truth["town"]),
            note="(mock) offline deterministic match",
        )


_UK_ALIASES = {
    "uk", "united kingdom", "britain", "great britain", "england",
    "scotland", "wales", "northern ireland",
}


def _norm(s):
    return (s or "").strip().lower()


def _country_match(guess, truth):
    g, t = _norm(guess), _norm(truth)
    if not g:
        return False
    if t in _UK_ALIASES:
        return g in _UK_ALIASES
    return g == t or g in t or t in g


def _loose_match(guess, truth):
    g, t = _norm(guess), _norm(truth)
    if not g or not t:
        return False
    return g == t or g in t or t in g


def build_client(mock, guesser_model, judge_model, max_tokens, cli=False):
    if mock:
        return MockClient()
    if cli:
        return ClaudeCliClient(guesser_model, judge_model)
    return AnthropicClient(guesser_model, judge_model, max_tokens)
