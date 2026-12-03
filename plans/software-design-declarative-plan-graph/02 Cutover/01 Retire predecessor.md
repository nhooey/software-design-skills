---
state: implemented
needs: [tests-and-packaging]
touches:
  - coding-agent-skills/skills/coding-agent-plans-as-graph/
  - coding-agent-skills/plugins/coding-agent-skills-hooks/
  - coding-agent-skills/flake.nix
  - coding-agent-skills/README.md
---

# Retire predecessor

## Desired state

- `nix flake check` passes in `coding-agent-skills`.
- Searching `coding-agent-skills` for `coding-agent-plans-as-graph` or the old plan-check hook returns no live references.

## Transition

- Remove `skills/coding-agent-plans-as-graph/` and its old plan-check hook from `coding-agent-skills/plugins/coding-agent-skills-hooks/`, along with references in `README.md`, `flake.nix`, and tests.
- Update `Related skills` entries in remaining `coding-agent-skills` skills to name `software-design-declarative-plan-graph`.
