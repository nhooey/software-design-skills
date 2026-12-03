---
name: software-design-declarative-plan-graph
description: Load when writing, updating, reviewing, or closing a project plan, starting work from one, or checking a plan tree. Models plans as a domain-first tree of Markdown nodes under `plans/` with inline observed state, desired state, and transition sections, validated by the `plans` CLI.
---

# Declarative plan graph

Store every project plan as version-controlled Markdown nodes under `plans/` (or the configured `Plan root:`) instead of harness-specific plan modes, scratchpads, or artifact stores.
Delete finished plans in git rather than moving them to an archive folder, because `git log` is the archive.

## Domain-first layout and inline sections

Organize directories under `plans/<plan>/` by domain or workstream rather than by node role, with one orthogonal concern per file.
Use short 2–4 word signpost names (with optional zero-padded prefixes such as `01 ...`), and never place a numbered file beside a numbered sibling directory because file viewers sort directories first.
Add an optional lowercase `readme.md` at the plan root and complex subdirectories to explain grouping and boundaries without repeating filenames, states, or counts.
Separate current reality, timeless target invariants, and idempotent steps using Markdown headings inside each node (`## Observed state`, `## Desired state`, and `## Transition`), omitting `## Transition` on pure goal nodes.

```markdown
---
state: approved
needs: [schema-design]
touches: [scripts/plans.clj]
observed-commit: 3961067
---

# Plan CLI validation

## Observed state

Frontmatter allows legacy role fields and lacks lifecycle checks.

## Desired state

- `plans check` enforces the closed 6-field schema and lifecycle invariants.

## Transition

- Update the schema and validation checks in `scripts/plans.clj`.
```

## Frontmatter and states

Every node opens with a YAML frontmatter block and a `# Title` heading (which supplies the display title), and contains at least one of `## Observed state`, `## Desired state`, or `## Transition`.
Node IDs are scoped to `<plan>`: derived from the filename stem with any leading `NN ` stripped and spaces turned to dashes (`<slug>` within the same plan, `<plan>/<slug>` across plans).

| Key               | Role                                                                                   |
| ----------------- | -------------------------------------------------------------------------------------- |
| `state`           | Required lifecycle state from the table below.                                         |
| `needs`           | Optional list of prerequisite node IDs (or deliverables for composite goals).          |
| `touches`         | Optional list of paths, repos, or modules modified; drives conflict and stale checks.  |
| `observed-commit` | Optional 7–40 hex git SHA anchoring `## Observed state` for mechanical `--stale` diff. |
| `id`              | Rare optional slug override when renaming a file without breaking links.               |
| `superseded-by`   | Optional replacement node ID; valid only when `state` is `dropped`.                    |

| State         | Group  | Meaning                                                             |
| ------------- | ------ | ------------------------------------------------------------------- |
| `proposed`    | open   | Drafted, not yet approved.                                          |
| `approved`    | open   | Agreed; actionable transitions are ready once `needs` are all done. |
| `in-progress` | open   | Actively being executed; `touches` blocks conflicting ready waves.  |
| `implemented` | closed | Completed and its `## Desired state` invariants hold.               |
| `dropped`     | closed | Rejected, abandoned, or replaced (optionally via `superseded-by`).  |

Blocked is derived from unimplemented `needs`, never stored.
An `implemented` node cannot `need` an open or `dropped` node, and an open node cannot `need` a `dropped` node.

## CLI and hook

```bash
plans check  [plan] [--plans <dir>] [--json] [--stale]     # validate schema, links, lifecycle, order, cycles
plans ready  [plan] [--plans <dir>] [--json]               # group unblocked transitions into parallel waves
plans status [plan] [--open] [--stale] [--plans <dir>] [--json]  # totals line + domain tree with rollups
plans graph  [plan] [--plans <dir>] [--format mermaid|dot] # export DAG with directory subgraphs
```

Run `plans check` after editing a plan tree; `scripts/plans-check-hook.sh` runs `plans check --json` automatically after node edits, ignores `readme.md`, and never blocks edits.

## Your preferences

!`cat "$(dirname "${CLAUDE_SKILL_DIR}")/software-design-declarative-plan-graph.preferences.md" "${CLAUDE_PROJECT_DIR}/.agents/skills/software-design-declarative-plan-graph.preferences.md" 2>/dev/null || true`

If your environment does not execute the line above, read `software-design-declarative-plan-graph.preferences.md` beside this skill folder and `.agents/skills/software-design-declarative-plan-graph.preferences.md` in the project (project overrides user, user overrides `- Plan root: plans`).

## Related skills

When one of these applies and it is in your skill listing, load it without asking.
If it is not in your listing, tell the user which skill is missing and ask whether to install it rather than applying it from memory.

- `software-design-declarative-reconciliation`: spec/status, diff/plan/apply, idempotency, and precondition/postcondition reconciliation.
- `design-hygiene-ideal-then-compromise`: recording compromises taken as proposed plan nodes that name the ideal.
- `writing-hygiene-declarative-statements`: writing desired state as timeless snapshots and transitions as deltas.
- `writing-hygiene-progressive-disclosure`: layering totals, actions, groups, and detail in overviews and status output.
- `writing-hygiene-information-shape`: choosing prose, lists, tables, or diagrams for plan content.
- `writing-hygiene-hierarchy-and-grouping`: structuring multi-topic nodes and domain directories cleanly.
