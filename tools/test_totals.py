#!/usr/bin/env python3
"""The suite totals, added up by the script and not by hand (S115/S120/S126).

    tools/test_totals.py

Reads the JUnit XML under */build/test-results/ and prints what the docs quote. Each line names the
OPERATION as well as the operands, because S126's 777 = 21 + 756 was arithmetically exact and used the
Native count as the shared one. Blind to whether a report is current: read the date beside it.
"""
import datetime
import glob
import os
import xml.etree.ElementTree as ET

suites = {}
cases_by_suite = {}
for path in glob.glob("*/build/test-results/*/TEST-*.xml"):
    parts = path.split(os.sep)
    root = ET.parse(path).getroot()
    suite = suites.setdefault(f"{parts[0]}:{parts[3]}", {"run": 0, "failed": 0, "newest": 0.0})
    suite["run"] += int(root.get("tests", 0)) - int(root.get("skipped", 0))
    suite["failed"] += int(root.get("failures", 0)) + int(root.get("errors", 0))
    suite["newest"] = max(suite["newest"], os.path.getmtime(path))
    cases_by_suite.setdefault(f"{parts[0]}:{parts[3]}", []).extend(
        f"{case.get('classname')}#{case.get('name')}" for case in root.iter("testcase") if case.find("skipped") is None)

for name, suite in sorted(suites.items()):
    date = datetime.datetime.fromtimestamp(suite["newest"]).strftime("%Y-%m-%d %H:%M")
    print(f"{name:35} {suite['run']:5} run  {suite['failed']:3} failed  {date}")


def count(name):
    return suites.get(name, {"run": 0})["run"]


def union(target):
    """A target's `shared` + `game-rules` cases, as a set: the module split must not move the total (S140)."""
    cases = [c for module in ("shared", "game-rules") for c in cases_by_suite.get(f"{module}:{target}", [])]
    if len(cases) != len(set(cases)):
        print(f"WARNING {target}: a case name is in both modules, so this total is not a union")
    return len(set(cases))


app = count("androidApp:testDebugUnitTest")
host = union("testAndroidHostTest")
print(f"\nandroidApp {app} + (shared ∪ game-rules) Android-host {host} = {app + host} (the headline count)")
print(f"Native {union('iosSimulatorArm64Test')} · JVM {union('jvmTest')} · generator {count('generator:test')} · "
      f"js {count('game-rules:jsBrowserTest')} (each separate, never added in)")
