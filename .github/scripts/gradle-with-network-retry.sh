#!/usr/bin/env bash
# Retry only transient dependency/network failures. Real build and test failures
# fail immediately so retries cannot hide a source-code regression.
set -uo pipefail

max_attempts=4
attempt=1
last_status=1

while (( attempt <= max_attempts )); do
  log_file="$(mktemp)"
  echo "Gradle attempt ${attempt}/${max_attempts}: gradle $*"
  gradle "$@" 2>&1 | tee "$log_file"
  last_status=${PIPESTATUS[0]}

  if (( last_status == 0 )); then
    rm -f "$log_file"
    exit 0
  fi

  if ! grep -Eiq 'HTTP[^[:cntrl:]]*(429|5[0-9][0-9])|Too Many Requests|Could not (GET|HEAD|POST)|Connection reset|Read timed out|Connect timed out|Temporary failure in name resolution|UnknownHostException' "$log_file"; then
    echo "Gradle failed for a non-transient reason; not retrying."
    rm -f "$log_file"
    exit "$last_status"
  fi

  if (( attempt == max_attempts )); then
    echo "Gradle dependency/network failure persisted after ${max_attempts} attempts."
    rm -f "$log_file"
    exit "$last_status"
  fi

  delay=$(( attempt * 20 ))
  echo "::warning::Transient dependency/network failure detected. Retrying in ${delay}s."
  rm -f "$log_file"
  sleep "$delay"
  attempt=$(( attempt + 1 ))
done

exit "$last_status"
