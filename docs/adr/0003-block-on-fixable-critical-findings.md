# 3. Fail builds only on fixable critical vulnerabilities

**Status:** accepted

## Context
Blocking on every finding stops delivery for problems nobody can fix yet, and teams learn to bypass the check.

## Decision
Fail when a critical vulnerability has a fix available. Report everything else.

## Consequences
- A failed build always has an action: update and rebuild.
- High findings still need a regular review, because they do not stop a build.
