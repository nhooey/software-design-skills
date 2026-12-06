# Declarative reconciliation

Model sync, restore, and apply tools as desired state reconciled against observed state through a semantic diff, a dependency-graph plan with postconditions, and an idempotent apply over canonical normal forms.

## Core architecture

- **Keep desired and observed state apart:** desired state (`spec`) is declared; observed state (`status`) is read fresh from the system and never written back into desired state or cached as truth.
- **Reconcile in three phases:**
  1. **Diff:** compare desired against fresh observed state by stable identity into typed changes (create, destroy, update, move).
  2. **Plan:** turn changes into a dependency DAG of operations.
  3. **Apply:** execute operations in dependency order.
- **Idempotent operations:** each operation checks its postcondition first and skips itself if it already holds, so rerunning after partial failure completes the job and a diff right after a clean apply is empty.
- **Preconditions, postconditions, and re-observation:** declare checkable preconditions and postconditions per operation, derive DAG edges from what operations need and create (running independent branches in parallel), re-observe and verify after each operation, skip only dependants on failure, and report all skipped/failed operations against desired state.
- **Canonical normal form:** serialise state deterministically (sorted keys, uniform defaults, single spelling per value, stable ordering for unordered collections) so textual diffs equal semantic diffs.
- **Total configuration with provenance:** build desired state from complete shipped defaults plus sparse layers ([shipped-defaults.md](shipped-defaults.md)) with per-value provenance so diffs explain why a value is wanted.
- **Plan preview as a product feature:** render the exact apply plan before executing, showing changes as `key: old → new` grouped by target with cost/disruption flagged (`writing-hygiene`).

When retrofitting a step-by-step tool, extract its implicit state first with [find-implicit-models.md](find-implicit-models.md).
For a worked plugin-architecture case study, see [../model-tiers/standard.md](../model-tiers/standard.md#declarative-reconciliation-plugin-architecture-case-study).
For declarative project plans under `plans/`, load `software-design-declarative-plan-graph`.

## Credit

The `spec` and `status` vocabulary is Kubernetes', from its [API conventions](https://github.com/kubernetes/community/blob/master/contributors/devel/sig-architecture/api-conventions.md#spec-and-status) (Apache-2.0).
