#!/usr/bin/env bash
# Run instrumentation and preserve its real exit status in one shell process.
set -uo pipefail

DIAGNOSTICS_DIR="$RUNNER_TEMP/emulator-diagnostics"
REPORT_DIR="app/build/outputs/androidTest-results/connected/debug"
HTML_REPORT="app/build/reports/androidTests/connected/debug/index.html"
mkdir -p "$DIAGNOSTICS_DIR"

adb devices -l > "$DIAGNOSTICS_DIR/adb-before.txt" 2>&1 || true
adb shell getprop > "$DIAGNOSTICS_DIR/getprop.txt" 2>&1 || true

if gradle connectedDebugAndroidTest --stacktrace > "$DIAGNOSTICS_DIR/instrumentation.log" 2>&1; then
  TEST_EXIT=0
else
  TEST_EXIT=$?
fi

cat "$DIAGNOSTICS_DIR/instrumentation.log"
# These are diagnostic snapshots only. Device shutdown/offline after the test
# command is not a test failure and must not override the Gradle result.
adb devices -l > "$DIAGNOSTICS_DIR/adb-after.txt" 2>&1 || true
adb logcat -d -t 12000 > "$DIAGNOSTICS_DIR/logcat.txt" 2>&1 || true
adb shell dumpsys activity > "$DIAGNOSTICS_DIR/activity.txt" 2>&1 || true
adb shell dumpsys window > "$DIAGNOSTICS_DIR/window.txt" 2>&1 || true
printf 'Instrumentation command exit code: %s\n' "$TEST_EXIT" | tee "$DIAGNOSTICS_DIR/test-exit-code.txt"

if [ "$TEST_EXIT" -ne 0 ]; then
  echo "Instrumentation Gradle command failed with exit code $TEST_EXIT." >&2
  exit "$TEST_EXIT"
fi

# A successful Gradle process is necessary but not sufficient: require a
# readable, non-empty XML report and the HTML report, with no failed,
# errored, or skipped tests.
python3 - "$REPORT_DIR" "$HTML_REPORT" <<'PY'
import glob
import os
import sys
import xml.etree.ElementTree as ET

report_dir, html_report = sys.argv[1:]
reports = sorted(glob.glob(os.path.join(report_dir, "TEST-*.xml")))
if not reports:
    raise SystemExit(f"Instrumentation verification failed: no XML reports found in {report_dir}")
if not os.path.isfile(html_report) or os.path.getsize(html_report) == 0:
    raise SystemExit(f"Instrumentation verification failed: missing or empty HTML report {html_report}")

tests = failures = errors = skipped = 0
for path in reports:
    try:
        root = ET.parse(path).getroot()
    except (ET.ParseError, OSError) as exc:
        raise SystemExit(f"Instrumentation verification failed: unreadable report {path}: {exc}")
    suites = [root] if root.tag == "testsuite" else list(root.iter("testsuite"))
    for suite in suites:
        tests += int(suite.attrib.get("tests", 0))
        failures += int(suite.attrib.get("failures", 0))
        errors += int(suite.attrib.get("errors", 0))
        skipped += int(suite.attrib.get("skipped", 0))

print(f"Instrumentation XML: {len(reports)} report(s), {tests} tests, {failures} failures, {errors} errors, {skipped} skipped.")
if tests <= 0:
    raise SystemExit("Instrumentation verification failed: XML reports contain no executed tests.")
if failures or errors or skipped:
    raise SystemExit("Instrumentation verification failed: reports contain failures, errors, or skipped tests.")
PY

echo "Instrumentation verification passed: Gradle exit code 0 and test reports validated."
