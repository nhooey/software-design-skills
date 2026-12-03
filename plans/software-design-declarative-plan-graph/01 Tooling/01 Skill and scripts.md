---
state: implemented
touches:
  - skills/software-design-declarative-plan-graph/SKILL.md
  - skills/software-design-declarative-plan-graph/README.md
  - skills/software-design-declarative-plan-graph/flake.nix
  - skills/software-design-declarative-plan-graph/scripts/plans.clj
  - skills/software-design-declarative-plan-graph/scripts/plans_check_hook.clj
  - skills/software-design-declarative-reconciliation/SKILL.md
---

# Skill and scripts

## Desired state

- `skills/software-design-declarative-plan-graph/` contains `SKILL.md`, `README.md`, `flake.nix`, `flake.lock`, `scripts/plans.clj`, `scripts/plans_check_hook.clj`, and `scripts/plans-check-hook.sh`.
- `skills/software-design-declarative-plan-graph/SKILL.md` and `skills/software-design-declarative-reconciliation/SKILL.md` reference each other in `Related skills`.
- `plans check`, `plans ready`, `plans status`, and `plans graph` validate and inspect domain-first plan trees with inline sections and a closed 6-field frontmatter schema.

## Transition

- Author `skills/software-design-declarative-plan-graph/SKILL.md` documenting the domain-first layout, inline `## Observed state` / `## Desired state` / `## Transition` sections, 6-field frontmatter, 5 lifecycle states, plan-scoped IDs, and the 4-command `plans` CLI.
- Implement `scripts/plans.clj` with `check` (`--json`, `--stale`), `ready` (parallel wave planning and `touches` conflict detection), `status` (progressive-disclosure totals, goal/transition badges, folder rollups), and `graph` (`mermaid` and `dot`).
- Implement `scripts/plans_check_hook.clj` to invoke `plans check --json` and parse structured JSON diagnostics without regex-parsing stderr.
- Add `README.md`, `flake.nix`, and `flake.lock`, and link `software-design-declarative-plan-graph` from `software-design-declarative-reconciliation/SKILL.md`.
