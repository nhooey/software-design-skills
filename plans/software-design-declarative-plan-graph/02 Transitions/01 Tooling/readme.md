# Tooling

This group delivers the complete `software-design-declarative-plan-graph` skill, its bidirectional reference in `software-design-declarative-reconciliation`, and its Babashka tooling in this repository so downstream repositories have a tested, installable package to switch to.

The work is split into authoring the skill and pure-functional Babashka scripts first, then wiring the Babashka test suite, hook checks, and flake package into `nix flake check`.

## Boundaries and decisions

- **Declarative State and Transitions:** the skill and validator support strictly the single canonical nested tree layout and `kind: desired-state | observed-state | transition` (with transitions structured as Preconditions, Transition, and Postconditions).
- **Nix-packaged Babashka CLI with pinned libraries:** this flake ships `packages.<system>.plans` as a Nix-wrapped Babashka CLI whose classpath is pinned through Nix (no `:deps` in `bb.edn` and zero runtime downloads), combining built-in `babashka.cli`, `clj-yaml.core`, and `babashka.fs` with Nix-pinned `metosin/malli` for schema validation and `com.stuartsierra/dependency` for DAG sorting, cycle detection, and transitive dependency queries, removing Python and `yq-go` from the runtime toolchain.
- **Audience-neutral, harness-independent prose:** `SKILL.md` speaks to both humans and coding agents and defines `plans/` as the default plan root (configurable via `Plan root:`) instead of any harness-specific plan mode, scratchpad, or artifact store.
- **Self-contained before rollout:** all Babashka tests, bats checks, treefmt checks, and package builds must pass here before retiring the predecessor skill.
