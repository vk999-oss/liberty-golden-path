#!/usr/bin/env bash
# Deploys to a throwaway cluster with the strictest pod security level, then restarts under load.
set -euo pipefail
cd "$(dirname "$0")/.."

cluster=golden-path
ns=cutoff
k() { kubectl --context "kind-$cluster" -n "$ns" "$@"; }
diagnose() { k get pods,events || true; k logs deploy/cutoff-service --tail 50 || true; }

clusters="$(kind get clusters 2>/dev/null)"
grep -qx "$cluster" <<<"$clusters" || kind create cluster --name "$cluster" --wait 120s
kind load docker-image cutoff-service:dev --name "$cluster"

kubectl --context "kind-$cluster" create namespace "$ns" --dry-run=client -o yaml \
  | kubectl --context "kind-$cluster" apply -f -
kubectl --context "kind-$cluster" label namespace "$ns" --overwrite pod-security.kubernetes.io/enforce=restricted

trap diagnose ERR
helm --kube-context "kind-$cluster" -n "$ns" upgrade --install cutoff-service charts/liberty-service \
  -f deploy/cutoff-service/values-kind.yaml --wait --timeout 4m
helm --kube-context "kind-$cluster" -n "$ns" test cutoff-service

echo "Restarting every pod while requests are running"
k delete job rollout-load --ignore-not-found
k apply -f test/kind/load-job.yaml
k wait --for=condition=ready pod -l job-name=rollout-load --timeout=60s
k rollout restart deployment/cutoff-service
k rollout status deployment/cutoff-service --timeout=110s

for _ in $(seq 40); do
  [ "$(k get job rollout-load -o jsonpath='{.status.succeeded}')" = 1 ] && break
  [ -z "$(k get job rollout-load -o jsonpath='{.status.failed}')" ] || break
  sleep 5
done
k logs job/rollout-load --tail 5
[ "$(k get job rollout-load -o jsonpath='{.status.succeeded}')" = 1 ]
echo "PASS: no failed requests during the restart"
