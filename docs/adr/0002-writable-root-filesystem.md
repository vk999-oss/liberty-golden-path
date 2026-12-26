# 2. Keep the root filesystem writable for now

**Status:** accepted, revisit

## Context
A read-only root filesystem is safer. Liberty writes to its output directory, which also holds the class cache created at build time. Mounting an empty volume there would hide the cache and slow startup.

## Decision
Keep the filesystem writable. Rely on a non-root user, no capabilities, no privilege escalation and the default seccomp profile.

## Consequences
- An attacker inside the container could change files until it restarts.
- Next step: measure startup with the cache moved outside the output directory, then turn on the read-only setting.
