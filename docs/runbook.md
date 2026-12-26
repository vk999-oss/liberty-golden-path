# Runbook

Replace `NS` with the namespace.

| Symptom | Check | Likely cause |
|---|---|---|
| Pods never become ready | `kubectl -n NS exec deploy/cutoff-service -- curl -s localhost:9080/health/ready` | Invalid setting. The response names it. |
| Rollout is stuck | `kubectl -n NS rollout status deploy/cutoff-service` | New pods are not ready. Old pods keep serving, so users are not affected. |
| `CreateContainerConfigError` | `kubectl -n NS describe pod` | Missing Secret or ConfigMap |
| `OOMKilled` restarts | `kubectl -n NS describe pod` | Raise the memory limit. The heap is 65% of it. |
| Timeouts only through the load balancer | `kubectl -n NS describe networkpolicy` | The load balancer's address is not in `networkPolicy.extraFrom` |

## Roll back

```
helm -n NS history cutoff-service
helm -n NS rollback cutoff-service REVISION --wait
```

## Patch the base image

1. Change `LIBERTY_TAG` in `images/liberty/Dockerfile` in a pull request.
2. Let the pipeline pass, then rebuild every application image from the new golden image.
3. Roll out to the least critical service first.
