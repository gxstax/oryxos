#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
APP_JAR="${ORYXOS_APP_JAR:-$ROOT_DIR/oryxos-boot/target/oryxos-boot-0.1.0-SNAPSHOT.jar}"
PORT="${ORYXOS_SMOKE_PORT:-18080}"
BASE_URL="http://127.0.0.1:$PORT"
LOG_FILE="$(mktemp -t oryxos-smoke.XXXXXX.log)"
APP_PID=""

cleanup() {
  local exit_code=$?
  if [[ -n "$APP_PID" ]] && kill -0 "$APP_PID" 2>/dev/null; then
    kill -TERM "$APP_PID" 2>/dev/null || true
    wait "$APP_PID" 2>/dev/null || true
  fi
  if [[ $exit_code -ne 0 ]]; then
    printf '\nOryxOS smoke-test log:\n' >&2
    command cat "$LOG_FILE" >&2 || true
  fi
  rm -f "$LOG_FILE"
  return "$exit_code"
}
trap cleanup EXIT

if [[ ! -f "$APP_JAR" ]]; then
  printf 'Application JAR not found: %s\n' "$APP_JAR" >&2
  exit 1
fi

java -jar "$APP_JAR" --server.port="$PORT" >"$LOG_FILE" 2>&1 &
APP_PID=$!

for _ in {1..40}; do
  if curl --fail --silent "$BASE_URL/actuator/health" >/dev/null; then
    break
  fi
  if ! kill -0 "$APP_PID" 2>/dev/null; then
    printf 'Application exited before becoming ready.\n' >&2
    exit 1
  fi
  sleep 1
done

curl --fail --silent "$BASE_URL/actuator/health" | grep --quiet '"status":"UP"'
curl --fail --silent "$BASE_URL/actuator/health/liveness" | grep --quiet '"status":"UP"'
curl --fail --silent "$BASE_URL/actuator/health/readiness" | grep --quiet '"status":"UP"'
curl --fail --silent "$BASE_URL/actuator/prometheus" | grep --quiet 'jvm_'
curl --fail --silent "$BASE_URL/api/v1/health" | grep --quiet '"status":"UP"'
curl --fail --silent "$BASE_URL/api/v1/info" | grep --quiet '"name":"oryxos"'
curl --fail --silent "$BASE_URL/v3/api-docs" | grep --quiet 'getSystemHealth'
curl --fail --location --silent "$BASE_URL/swagger-ui.html" | grep --quiet 'Swagger UI'

printf 'OryxOS foundation smoke test passed on port %s.\n' "$PORT"
