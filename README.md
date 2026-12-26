# Liberty Golden Path

[![ci](https://github.com/vk999-oss/liberty-golden-path/actions/workflows/ci.yml/badge.svg)](https://github.com/vk999-oss/liberty-golden-path/actions/workflows/ci.yml)

A platform team's paved road for Java services: one hardened Open Liberty image and one Helm chart that run unchanged on **Red Hat OpenShift** and **Amazon EKS**.

An application team brings a WAR, a three-line server file and a short values file. The platform supplies the rest.

```mermaid
flowchart LR
  A[Open Liberty image] --> B[Golden image<br/>platform team]
  B --> C[Application image<br/>app team]
  C --> D[Smoke test<br/>as a random user]
  D --> E[Vulnerability scan]
  E --> F[Test cluster<br/>restart under load]
```

## Try it

Needs Docker, Java 21 and Maven.

```
make smoke       # build both images, run as a random user, check the API
make kind-test   # also needs kind, kubectl and Helm
make help        # everything else
```

## What the pipeline proves

| Claim | How it is tested |
|---|---|
| Runs as any user ID, as OpenShift requires | `scripts/smoke.sh` starts it as user 1000650000 with no capabilities |
| Meets the strictest Kubernetes pod security level | `scripts/kind-test.sh` deploys to a namespace that enforces `restricted` |
| Restarts without failed requests | A job calls the service while every pod is replaced; one failure fails the build |
| No critical vulnerability that already has a fix | Grype scan on every change and every Monday |
| Only `main` can push images to AWS | Terraform test of the IAM trust policy, using a mock provider |
| Manifests are valid for both platforms | kubeconform on the OpenShift, EKS and test values |

## Layout

| Path | Owner | Contents |
|---|---|---|
| `images/liberty` | Platform | Golden image: features, JSON logging, health, metrics |
| `charts/liberty-service` | Platform | Deployment, probes, disruption budget, network policy, Route or Ingress |
| `infra/aws` | Platform | ECR repositories and keyless GitHub sign-in |
| `app` | Application | Sample service: which business day will a payment be processed on? |
| `deploy/cutoff-service` | Application | Settings for each platform |

Start with [onboarding a service](docs/onboarding.md), then the [runbook](docs/runbook.md). Design choices are in [docs/adr](docs/adr).

## Limits

- Tested on a local Kubernetes cluster. The OpenShift behavior is imitated with a random user ID, not run on a real OpenShift cluster.
- The Route schema is not validated, because it is not part of upstream Kubernetes.
- Terraform is tested with a mock provider and has not been applied to an AWS account here.
- Images are built and tested but not yet published to a registry.
- The payment cutoff rules and holidays are simplified examples.

Built with the help of AI tools. Not affiliated with IBM, Red Hat or AWS.
