#!/usr/bin/env python3
"""PreToolUse (Bash): refuse commands this project has decided must never run unattended."""
import json
import re
import sys

# (regex over the whole command, the reason Claude reads). Each one is tied to a real incident or rule.
FORBIDDEN = [
    (r"\brm\b[^\n;&|]*game-sessions",
     "device records are only cleared by tools/pull_records.sh, as the tail of a verified pull."),
]

try:
    command = json.load(sys.stdin).get("tool_input", {}).get("command", "")
except Exception as error:  # fail closed: an unreadable call is not a permitted one
    print(f"Blocked: the command guard could not read the call ({error}).", file=sys.stderr)
    sys.exit(2)
for pattern, reason in FORBIDDEN:
    if re.search(pattern, command):
        print(f"Blocked by project rule: {reason}", file=sys.stderr)
        sys.exit(2)
