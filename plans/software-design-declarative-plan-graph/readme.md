# Declarative plan graph skill

This plan moves the plan-graph methodology and its Babashka tooling into this repository as the audience-neutral `software-design-declarative-plan-graph` skill, models plans explicitly around declarative State (`{Observed, Desired}`) and idempotent State Transitions, retires `coding-agent-plans-as-graph`, and updates every downstream consumer.

## Structure and boundaries

Separate observed and desired state from the transitions that reconcile them, using the standard top-level role layout (`00 Observed state/` [optional], `01 Desired state/`, `02 Transitions/`):

- **Desired state (`01 Desired state/`):** defines the checkable target invariants for the skill, its Nix-packaged Babashka `plans` CLI, its declarative state/transition model, and its cross-skill references.
- **Transitions (`02 Transitions/`):** groups the idempotent state transitions that reconcile toward that desired state in three ordered stages: core skill and tooling here, retirement and consumer migration across downstream repositories, and end-to-end verification.

## Key decisions

- **Declarative State and Transitions:** separates timeless desired-state invariants (`kind: desired-state`) and optional dated/pinned observed-state snapshots (`kind: observed-state`) from idempotent state transitions (`kind: transition`, structured as Preconditions, Transition, and Postconditions).
- **Single canonical tree with frontmatter state:** nodes stay at their canonical paths under `plans/` (configurable via `Plan root:`) across their full lifecycle, with YAML frontmatter `state:` as the sole source of truth and optional whole-plan archival under `plans/archive/<plan>/`.
- **Authored overviews, derived status:** each directory's `readme.md` provides human-authored progressive disclosure without repeating filenames, states, dependencies, or counts; `plans status` computes live progress trees and dependency state on demand.
