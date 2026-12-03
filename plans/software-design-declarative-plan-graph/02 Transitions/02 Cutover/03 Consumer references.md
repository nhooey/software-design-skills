---
title: Consumer references
state: proposed
kind: transition
part-of: ownership-and-cutover
needs: [aggregator-picks]
touches:
  [
    skills/*/SKILL.md,
    .agents/skills/software-design-declarative-plan-graph.preferences.md,
  ]
---

# Consumer references

Update every consuming repository and skill collection that references `coding-agent-plans-as-graph` or carries a `coding-agent-plans-as-graph.preferences.md` file.

## Preconditions

- `aggregator-picks` is implemented so consumers can pull `software-design-declarative-plan-graph` through their `skills-devshell/` locks.

## Transition

- Rename any tracked `.agents/skills/coding-agent-plans-as-graph.preferences.md` files in consuming repositories to `.agents/skills/software-design-declarative-plan-graph.preferences.md`.
- Update skill collections and consumer repositories so they install and reference `software-design-declarative-plan-graph`:
  - `Related skills` sections
  - `AGENTS.md` notes
  - `skills-devshell/` flake locks
- Replace any scripts or instructions that invoke `plans.py` with the Nix-packaged `plans` CLI.

## Postconditions

- Every updated consumer repository passes `nix flake check`.
- Preferences files load under the `software-design-declarative-plan-graph.preferences.md` filename.
