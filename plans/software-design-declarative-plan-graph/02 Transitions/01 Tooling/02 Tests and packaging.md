---
title: Tests and packaging
state: proposed
kind: transition
part-of: format-and-cli
needs: [skill-and-scripts]
touches:
  [
    flake.nix,
    README.md,
    skills/software-design-declarative-plan-graph/tests/,
    tests/,
  ]
---

# Tests and packaging

Add the Babashka test suite for `plans.clj` and `plans_check_hook.clj`, expose `packages.<system>.plans` and the skill through `software-design-skills`'s flake outputs, and wire the tests into `nix flake check`.

## Preconditions

- `skill-and-scripts` is implemented, with `skills/software-design-declarative-plan-graph/SKILL.md`, `scripts/plans.clj`, and `scripts/plans_check_hook.clj` in place.

## Transition

- Expose `packages.<system>.plans` in `flake.nix` as a Nix-wrapped Babashka CLI with `metosin/malli` and `com.stuartsierra/dependency` pinned on its classpath through Nix (no `:deps` in `bb.edn` and zero runtime downloads), and ship `software-design-skills`'s own self-contained post-edit hook wrapper invoking `packages.<system>.plans`.
- Port and expand the unit and integration tests under `skills/software-design-declarative-plan-graph/tests/`:
  - `plans` commands and traversal:
    - `check`, `ready`, and `status`
    - Nested directories, signpost names, zero-padded names, and explicit `id`
  - `plans` validation and graph checks:
    - Directories-first indexing guard
    - `desired-state`, `observed-state`, and `transition` kinds
    - `observed-at` and `observed-commit` staleness validation
    - Malli schema error reporting
    - `com.stuartsierra/dependency` cycle detection and transitive dependency queries
  - Post-edit hook tests for `plans_check_hook.clj`
- Add a Babashka check derivation in `flake.nix` so `nix flake check` runs the `plans` and hook test suites against the Nix-pinned classpath alongside `checks.bats` and `checks.treefmt`.
- Ensure `skills/software-design-declarative-plan-graph/scripts/` is packaged by `agent-skill-flake` with executable permissions preserved.
- List `software-design-declarative-plan-graph` in the repository's top-level `README.md`.

## Postconditions

- `nix flake check` passes in `software-design-skills`:
  - Babashka `plans` and hook tests
  - `checks.bats`
  - `checks.treefmt`
- `nix build .#plans` produces a runnable `plans` binary whose classpath is pinned in the Nix store and requires no network access at runtime.
- `software-design-skills` ships its self-contained post-edit hook wrapper wired to `packages.<system>.plans`.
- `nix build .#agent-skill-software-design-declarative-plan-graph` produces a store path containing:
  - `SKILL.md`
  - `scripts/plans.clj`
  - `scripts/plans_check_hook.clj`
