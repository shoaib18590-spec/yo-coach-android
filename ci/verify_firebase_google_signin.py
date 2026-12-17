#!/usr/bin/env python3
"""Non-blocking audit of the Android Firebase Google sign-in configuration."""
import json
import os
import sys
from pathlib import Path

config_path = Path(sys.argv[1] if len(sys.argv) > 1 else "app/google-services.json")
expected_sha1 = os.environ.get("YOCOACH_CI_DEBUG_SHA1", "").replace(":", "").upper()

def normalise(value):
    return str(value or "").replace(":", "").replace(" ", "").upper()

def write_report(lines):
    report = "\n".join(lines) + "\n"
    print(report, end="")
    summary = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary:
        with open(summary, "a", encoding="utf-8") as output:
            output.write("\n## Firebase Google sign-in configuration\n\n")
            output.write(report)

try:
    data = json.loads(config_path.read_text(encoding="utf-8"))
except (OSError, json.JSONDecodeError) as exc:
    write_report([f"- Status: BLOCKED", f"- Could not read {config_path}: {exc}"])
    raise SystemExit(0)

project = data.get("project_info", {}).get("project_id", "(missing project id)")
clients = data.get("client", [])
package = "com.yocoach.android"
android_client = next(
    (item for item in clients
     if item.get("client_info", {}).get("android_client_info", {}).get("package_name") == package),
    None,
)
oauth = android_client.get("oauth_client", []) if android_client else []
web_clients = [
    item.get("client_id") for item in oauth
    if item.get("client_type") == 3 and item.get("client_id")
]
android_fingerprints = {
    normalise(item.get("android_info", {}).get("certificate_hash"))
    for item in oauth if item.get("client_type") == 1
}
has_ci_fingerprint = bool(expected_sha1 and expected_sha1 in android_fingerprints)

lines = [
    f"- Firebase project: {project}",
    f"- Android application ID: {package}",
    f"- Android app entry: {'present' if android_client else 'MISSING'}",
    f"- OAuth web client: {'present' if web_clients else 'MISSING'}",
    f"- This CI debug SHA-1 registered: {'yes' if has_ci_fingerprint else 'no'}",
]
if expected_sha1:
    lines.append(f"- CI debug SHA-1 to register if needed: `{expected_sha1}`")
if android_client and web_clients and has_ci_fingerprint:
    lines.insert(0, "- Status: READY for CI-signed Google sign-in verification")
else:
    lines.insert(0, "- Status: ACTION REQUIRED before live Google sign-in can be verified")
    if not android_client:
        lines.append("- Fix: add the Android app with application ID `com.yocoach.android` in Firebase.")
    if not has_ci_fingerprint:
        lines.append("- Fix: add the CI debug SHA-1 above under Firebase Project settings → Your apps → SHA certificate fingerprints.")
    if not web_clients:
        lines.append("- Fix: after registering the SHA-1 and confirming Google is enabled under Authentication → Sign-in method, download the updated `google-services.json`; it must contain a web OAuth client.")
write_report(lines)
