#!/usr/bin/env bash
# Runs the image the way OpenShift would: random user ID, group 0, no capabilities. Then checks behavior.
set -euo pipefail

image="${1:-cutoff-service:dev}"
uid=1000650000
name="smoke-$$"
body="$(mktemp)"

cleanup() { docker rm -f "$name" >/dev/null 2>&1 || true; rm -f "$body"; }
trap cleanup EXIT
fail() { echo "FAIL: $*" >&2; docker logs --tail 40 "$name" >&2 || true; exit 1; }

docker run -d --name "$name" --user "$uid:0" --cap-drop ALL \
  --security-opt no-new-privileges --memory 512m -p 127.0.0.1::9080 "$image" >/dev/null
base="http://$(docker port "$name" 9080/tcp | head -n1)"

for _ in $(seq 60); do
  curl -fsS "$base/health/ready" >/dev/null 2>&1 && break
  sleep 1
done
curl -fsS "$base/health/ready" >/dev/null || fail "not ready after 60 seconds"

[ "$(docker exec "$name" id -u)" = "$uid" ] || fail "container is not using the random user ID"

curl -fsS "$base/api/cutoff?submittedAt=2026-03-06T23:00:00Z" >"$body" || fail "API call failed"
grep -q '"processingDate":"2026-03-09"' "$body" || fail "unexpected answer: $(cat "$body")"

status="$(curl -s -o "$body" -w '%{http_code}' "$base/api/cutoff?submittedAt=tomorrow")"
[ "$status" = 400 ] || fail "bad input returned $status, expected 400"

curl -fsS "$base/metrics" >"$body" || fail "metrics endpoint failed"
[ -s "$body" ] || fail "metrics endpoint is empty"

docker stop --time 30 "$name" >/dev/null
code="$(docker inspect -f '{{.State.ExitCode}}' "$name")"
[ "$code" != 137 ] || fail "did not stop within 30 seconds of SIGTERM"

echo "PASS: $image"
