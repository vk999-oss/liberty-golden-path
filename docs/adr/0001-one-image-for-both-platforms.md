# 1. One image for OpenShift and EKS

**Status:** accepted

## Context
OpenShift runs containers as a random user ID in group 0. EKS uses the ID in the image. Separate images would double the patching work and could behave differently.

## Decision
Build one image that works as any user ID, by giving group 0 write access. The chart never sets a user ID by default. Platform differences live only in values files.

## Consequences
- One image to scan, patch and approve.
- Every pipeline run must test with a random user ID, or a file permission mistake would appear only on OpenShift.
