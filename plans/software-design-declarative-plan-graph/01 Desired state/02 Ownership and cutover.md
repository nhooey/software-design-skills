---
title: Ownership and cutover
state: proposed
kind: desired-state
---

# Ownership and cutover

`software-design-declarative-plan-graph` lives in its canonical home in `software-design-skills` and replaces `coding-agent-plans-as-graph` across the skill ecosystem.

## Canonical home and audience

- `skills/software-design-declarative-plan-graph/` in `software-design-skills` ships:
  - `SKILL.md`
  - A human-facing `README.md`
  - Its own `flake.nix` and `flake.lock`
  - Bundled Babashka scripts under `scripts/`
- The prose addresses people and coding agents neutrally.
- The plan-storage rule is audience-neutral and harness-independent: every plan lives in `plans/` by default (configurable via `Plan root:` in `.agents/skills/software-design-declarative-plan-graph.preferences.md`) rather than in harness-specific storage:
  - Built-in plan modes
  - Harness plan folders
  - Scratchpads
  - Artifact stores

## Ecosystem cutover

- `software-design-skills` ships its own self-contained post-edit hook wrapper invoking `packages.<system>.plans`.
- `coding-agent-skills` removes both `coding-agent-plans-as-graph` and its old plan-check hook.
- `agent-skills-nixpkgs` selects `software-design-declarative-plan-graph` in its base combinations, with no reference to `coding-agent-plans-as-graph`.
- All consuming repositories and skill collections update their references to `software-design-declarative-plan-graph`:
  - `Related skills` sections
  - `AGENTS.md` notes
  - `skills-devshell/` flake locks
  - Tracked preferences files (`software-design-declarative-plan-graph.preferences.md`)

## Verification and zero dangling references

- Every affected repository passes `nix flake check`.
- Cross-repo searches for `coding-agent-plans-as-graph` and `plans.py` return zero active references outside historical commit logs.
