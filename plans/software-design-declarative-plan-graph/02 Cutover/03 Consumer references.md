---
state: in-progress
needs: [aggregator-picks]
touches:
  - skills/*/SKILL.md
  - .agents/skills/software-design-declarative-plan-graph.preferences.md
---

# Consumer references

## Desired state

- Every updated consumer repository passes `nix flake check`.
- Preferences files load under the `software-design-declarative-plan-graph.preferences.md` filename.

## Transition

- Rename any tracked `.agents/skills/coding-agent-plans-as-graph.preferences.md` files in consuming repositories to `.agents/skills/software-design-declarative-plan-graph.preferences.md`.
- Update skill collections and consumer repositories (`Related skills`, `AGENTS.md`, and `skills-devshell/` flake locks) to install and reference `software-design-declarative-plan-graph`.
- Replace any scripts or instructions that invoke `plans.py` with the Nix-packaged `plans` CLI.
