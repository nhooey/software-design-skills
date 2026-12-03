---
state: proposed
needs: [consumer-references]
touches:
  - flake.nix
  - plans/
---

# End-to-end checks

## Desired state

- Every affected repository passes `nix flake check`.
- `plans check`, `plans ready`, `plans status`, and `plans graph` exit `0` on domain-first plan trees.
- Cross-repo search for `coding-agent-plans-as-graph` and `plans.py` returns zero active matches outside historical commit logs.

## Transition

- Run `nix flake check` across `software-design-skills`, `coding-agent-skills`, `agent-skills-nixpkgs`, and each updated consumer repository.
- Verify domain-first plans with `plans check`, `plans ready`, `plans status`, and `plans graph`.
- Search across all updated repositories for `coding-agent-plans-as-graph` and `plans.py` to confirm zero dangling references remain.
