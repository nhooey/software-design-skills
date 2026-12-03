---
title: End-to-end checks
state: proposed
kind: transition
part-of: ownership-and-cutover
needs: [consumer-references]
touches: [flake.nix, plans/]
---

# End-to-end checks

Confirm end-to-end that all affected repositories build, canonical nested plans pass `plans`, and no stale references remain.

## Preconditions

- `consumer-references` is implemented across all affected skill collections and consumer repositories.

## Transition

- Run `nix flake check` across all affected repositories:
  - `software-design-skills`
  - `coding-agent-skills`
  - `agent-skills-nixpkgs`
  - Each updated consumer repository
- Verify canonical nested plans (using `desired-state`, `observed-state`, and `transition`) with:
  - `plans check`
  - `plans ready`
  - `plans status`
- Search across all updated repositories for `coding-agent-plans-as-graph` and `plans.py` to confirm zero dangling references remain outside historical commit logs.

## Postconditions

- Every affected repository's `nix flake check` exits `0`.
- `plans check` and `plans status` exit `0` on canonical nested plan trees.
- Cross-repo search for `coding-agent-plans-as-graph` and `plans.py` returns zero active matches.
