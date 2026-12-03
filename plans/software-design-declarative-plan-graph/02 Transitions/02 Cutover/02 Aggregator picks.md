---
title: Aggregator picks
state: proposed
kind: transition
part-of: ownership-and-cutover
needs: [tests-and-packaging, retire-predecessor]
touches: [agent-skills-nixpkgs/combinations/, agent-skills-nixpkgs/flake.lock]
---

# Aggregator picks

Update `agent-skills-nixpkgs` so its base skill combinations include `software-design-declarative-plan-graph` from `software-design-skills` instead of `coding-agent-plans-as-graph` from `coding-agent-skills`.

## Preconditions

- `tests-and-packaging` and `retire-predecessor` are implemented and pushed on their respective default branches.

## Transition

- Update `flake.lock` in `agent-skills-nixpkgs` to pull the new `software-design-skills` and `coding-agent-skills` revisions.
- Replace `coding-agent-plans-as-graph` with `software-design-declarative-plan-graph` in every combination definition and catalog reference that includes the plan skill.
- Run `nix flake check` to verify every combination evaluates and builds without broken attribute paths or collisions.

## Postconditions

- `nix flake check` passes in `agent-skills-nixpkgs`.
- Evaluating the base combinations resolves `software-design-declarative-plan-graph` and contains no reference to `coding-agent-plans-as-graph`.
