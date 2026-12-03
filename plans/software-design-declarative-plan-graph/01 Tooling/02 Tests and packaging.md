---
state: implemented
needs: [skill-and-scripts]
touches:
  - flake.nix
  - README.md
  - skills/software-design-declarative-plan-graph/tests/
  - tests/
---

# Tests and packaging

## Desired state

- `nix flake check` passes in `software-design-skills`, running the Babashka `plans` and hook tests, `checks.bats`, and `checks.treefmt`.
- `nix build .#plans` produces a runnable `plans` binary whose dependencies are pinned in the Nix store with zero runtime downloads.
- `nix build .#agent-skill-software-design-declarative-plan-graph` ships `SKILL.md`, `scripts/plans.clj`, `scripts/plans_check_hook.clj`, and `scripts/plans-check-hook.sh`.

## Transition

- Expose `packages.<system>.plans` and `packages.<system>.plans-check-hook` in `flake.nix` with Nix-pinned classpath JARs and `git` for `--stale`.
- Add comprehensive Babashka unit and integration tests in `skills/software-design-declarative-plan-graph/tests/` covering the 6-field schema, body sections, plan-scoped IDs, lifecycle invariants, `--json`, `--stale`, parallel ready waves, status rollups, graph export, directories-first order, and the post-edit hook.
- Wire `checks.plans` into `nix flake check` and list `software-design-declarative-plan-graph` and `plans` in the repository `README.md`.
