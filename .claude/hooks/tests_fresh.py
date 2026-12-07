#!/usr/bin/env python3
"""PreToolUse (Bash): a `git commit` that changes Kotlin needs newer, passing JUnit XML reports.

A floor, not the suites: it proves SOME target ran after the last edit, not all of them. Swift has no
JUnit report, so it is outside the gate. Fails CLOSED: any crash (an unreadable report, bad input)
blocks the commit rather than letting it through.
"""
import glob
import json
import os
import re
import subprocess
import sys
import xml.etree.ElementTree as ET

SOURCE = re.compile(r"\.(kt|kts)$")
REPORTS = "*/build/test-results/*/TEST-*.xml"
GIT_COMMIT = re.compile(r"\bgit(?:\s+-[cC]\s+\S+|\s+--?\S+)*\s+commit\b")


def block(message):
    print(f"Commit blocked: {message}", file=sys.stderr)
    sys.exit(2)


def main():
    command = json.load(sys.stdin).get("tool_input", {}).get("command", "")
    if not GIT_COMMIT.search(command):
        return

    os.chdir(os.environ.get("CLAUDE_PROJECT_DIR", os.getcwd()))
    status = subprocess.run(["git", "status", "--porcelain", "-uall"], capture_output=True, text=True).stdout
    paths = [line[3:].split(" -> ")[-1].strip('"') for line in status.splitlines()]
    changed = [p for p in paths if SOURCE.search(p) and os.path.exists(p)]
    if not changed:
        return

    reports = glob.glob(REPORTS)
    if not reports:
        block("Kotlin changed but no test reports exist. Run the tests first.")
    newest = max(map(os.path.getmtime, reports))
    stale = [p for p in changed if os.path.getmtime(p) > newest]
    if stale:
        block(f"edited after the last test run: {', '.join(stale[:5])}. Run the tests "
              "(with --rerun if Gradle calls them up to date).")
    failed = []
    for report in reports:
        root = ET.parse(report).getroot()
        if int(root.get("failures", 0)) + int(root.get("errors", 0)):
            failed.append(report)
    if failed:
        block(f"{len(failed)} test report(s) contain failures, e.g. {failed[0]}.")


try:
    main()
except SystemExit:
    raise
except Exception as error:  # a guard that crashes must not wave the commit through
    block(f"the test-freshness hook crashed ({type(error).__name__}: {error}). Fix the hook or the reports.")
