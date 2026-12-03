---
title: Retire predecessor
state: proposed
kind: transition
part-of: ownership-and-cutover
needs: [tests-and-packaging]
touches:
  [
    coding-agent-skills/skills/coding-agent-plans-as-graph/,
    coding-agent-skills/plugins/coding-agent-skills-hooks/,
    coding-agent-skills/flake.nix,
    coding-agent-skills/README.md,
  ]
---

# Retire predecessor

Retire `coding-agent-plans-as-graph` from `coding-agent-skills` once `software-design-declarative-plan-graph` is live in `software-design-skills`.

## Preconditions

- `tests-and-packaging` is implemented and `software-design-declarative-plan-graph` plus `packages.<system>.plans` are built and checked in `software-design-skills`.

## Transition

- Remove `skills/coding-agent-plans-as-graph/` and its old plan-check hook from `coding-agent-skills/plugins/coding-agent-skills-hooks/`, along with references to them in:
  - `coding-agent-skills/README.md`
  - `coding-agent-skills/flake.nix`
  - `coding-agent-skills` tests
- Update `Related skills` entries in the remaining `coding-agent-skills` skills (such as `coding-agent-headless-in-checkout`) to name `software-design-declarative-plan-graph`.

## Postconditions

- `nix flake check` passes in `coding-agent-skills`.
- Searching `coding-agent-skills` for `coding-agent-plans-as-graph` or the old plan-check hook returns no live references.
