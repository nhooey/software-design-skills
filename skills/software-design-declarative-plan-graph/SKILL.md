---
name: software-design-declarative-plan-graph
description: Load when writing, updating, reviewing, or closing a project plan, starting work from one, or checking a plan tree. Models plans as a declarative graph of Markdown nodes under `plans/` separating observed state, desired state, and idempotent transitions, validated by the Nix-packaged Babashka `plans` CLI.
---

# Declarative plan graph

_Model project plans as a nested tree of small Markdown nodes under `plans/`, separating observed and desired state from the idempotent transitions that reconcile them._

Store every project plan as version-controlled Markdown nodes under `plans/` (or the configured `Plan root:`) instead of in harness-specific storage such as built-in plan modes, harness plan folders, scratchpads, or artifact stores.
Version-controlled plans stay readable, reviewable, and shared across people and tools.

## Declarative state and transitions

Separate what is true today and what must become true from the steps that reconcile them, so each layer can evolve without rewriting the others.

### Top-level role layout

```text
plans/
  readme.md                        authored overview of the repository's plans
  <plan>/readme.md                 authored overview of what the plan accomplishes
  <plan>/00 Observed state/        optional dated, commit-pinned snapshots (`kind: observed-state`)
  <plan>/01 Desired state/         timeless, checkable target invariants (`kind: desired-state`)
  <plan>/02 Transitions/           idempotent reconciliation steps (`kind: transition`), nested to any depth
  <plan>/<group>/readme.md         authored progressive-disclosure overview of its descendants
  archive/<plan>/...               optional archive for whole finished plans
```

### Node kinds

| Kind             | Role                                                                                       |
| ---------------- | ------------------------------------------------------------------------------------------ |
| `desired-state`  | Timeless, checkable goal invariants written in snapshot form, with no steps or procedures. |
| `observed-state` | Optional dated, commit-pinned snapshot of current reality, never mixed into desired state. |
| `transition`     | Idempotent step structured as **Preconditions**, **Transition**, and **Postconditions**.   |

- Every `observed-state` node requires `observed-at` (an ISO date `YYYY-MM-DD` or ISO-8601 timestamp) so readers see staleness at a glance without looking up a hash, and carries `observed-commit` (a git commit SHA) whenever a commit is available.
- Every `transition` node is idempotent: when its postconditions already hold, applying it skips cleanly.
- `plans` supports strictly this canonical nested tree layout and the three kinds `desired-state`, `observed-state`, and `transition`.

## Canonical tree and naming

### One orthogonal concern per node

- Each node owns one orthogonal concern that can be reviewed, evolved, and verified independently.
- Split a node whenever it mixes unrelated concerns, such as a tool's specification and an ecosystem rollout, or policy and mechanism.

### Canonical paths and frontmatter state

- A plan's nodes live under `plans/<plan>/` in nested subdirectories of arbitrary depth that mirror `part-of` decomposition, while `needs` and `after` express DAG edges in YAML frontmatter.
- Every node stays at its canonical path for its entire lifetime, with YAML frontmatter `state:` as the sole source of truth for open and closed states.
- Whole finished plans may optionally move to `plans/archive/<plan>/`.

### Signpost names, IDs, and directories-first indexing

- Name directories and files with short 2–4 word signpost labels (with optional zero-padded numeric prefixes such as `01 ...`) that distinguish siblings without repeating ancestor words, using full sentences, or listing deliverables with commas.
- A node's ID is its explicit frontmatter `id` when present, or else its filename stem with any leading numeric prefix (`01 `) stripped, lower-cased, and spaces turned to dashes, so renumbering or moving a file never breaks links.
- IDs stay unique across every plan and never change, because links reference bare IDs rather than paths.
- Because file viewers sort directories before files, any indexed step that sits alongside sibling indexed directories must itself be a directory rather than a numbered file beside numbered directories.
- `plans check` flags mixed indexed files and indexed directories in the same parent directory.

### Authored overviews and derived status

- Every plan directory and nested subdirectory carries a concise authored `readme.md` summarizing its descendants:
  - What they accomplish together.
  - Why they are grouped.
  - Key boundaries or decisions.
- `readme.md` files never repeat derived or tree-visible metadata such as descendant filenames, frontmatter fields (`state`, `kind`, `needs`), or completion counts.
- `plans status [<plan>] [--open]` computes and prints the hierarchical tree on demand with rolled-up completion counts per directory, ready or blocked state per node, and dependency edges.

## Node schema

```markdown
---
title: Format and CLI
state: approved
kind: desired-state
part-of: declarative-plan-graph
needs: [schema-design]
---

# Format and CLI

Timeless, checkable invariants for this concern.
```

Frontmatter is YAML parsed by `clj-yaml.core` and validated by a `metosin/malli` schema.
Quote any string value that contains `: ` or ` #` or opens on a YAML indicator character.

| Key               | Role                                                                            |
| ----------------- | ------------------------------------------------------------------------------- |
| `id`              | Explicit node ID when it differs from the derived filename slug.                |
| `title`           | Node display title; required.                                                   |
| `state`           | One of the seven lifecycle states below; required.                              |
| `kind`            | `desired-state`, `observed-state`, or `transition`; required.                   |
| `observed-at`     | ISO date (`YYYY-MM-DD`) or timestamp; required on `observed-state` only.        |
| `observed-commit` | Git commit SHA (7–40 hex characters); optional on `observed-state` only.        |
| `part-of`         | Single parent node ID that this node decomposes.                                |
| `needs`           | List of node IDs that must be `implemented` before this node can start.         |
| `after`           | List of node IDs for run ordering without logical dependency; transitions only. |
| `superseded-by`   | Replacement node ID; required when `state: superseded`.                         |
| `touches`         | List of files or modules the transition changes.                                |
| `owner`           | Person, branch, or job currently executing an `in-progress` node.               |
| `implemented-by`  | Commit or pull request that completed the node.                                 |
| `cost`            | Optional effort or resource estimate.                                           |

### States

| State         | Group  | Meaning                                                    |
| ------------- | ------ | ---------------------------------------------------------- |
| `proposed`    | open   | Drafted, not yet approved.                                 |
| `approved`    | open   | Agreed; ready once every node in `needs` is `implemented`. |
| `in-progress` | open   | Actively being executed, with `owner` named.               |
| `implemented` | closed | Completed and its postconditions hold.                     |
| `rejected`    | closed | Decided against.                                           |
| `abandoned`   | closed | Started or approved, then dropped.                         |
| `superseded`  | closed | Replaced by the node named in `superseded-by`.             |

Blocked is derived rather than stored: an `approved` node with any unimplemented `needs` entry is blocked until those dependencies are `implemented`.

### Links

- `part-of` forms a decomposition tree (one parent per node).
- `needs` forms a dependency DAG checked for cycles and transitive reachability with `aysylu/loom`.
- `after` orders `transition` nodes that have no logical dependency between them.

## CLI and hook

The Nix-packaged Babashka `plans` CLI (`packages.<system>.plans`) pins `metosin/malli` and `aysylu/loom` in the Nix store with zero runtime downloads.

```bash
plans check [plan] [--plans <dir>]              # validate schema, links, cycles, and directories-first order
plans ready [--plans <dir>]                     # print IDs of approved nodes whose needs are all implemented
plans status [plan] [--open] [--plans <dir>]    # render hierarchical tree with rolled-up completion counts
```

- Run `plans check` after every change to a plan tree.
- `scripts/plans-check-hook.sh` is a self-contained post-edit hook wrapper that filters by `Plan root:` in pure Bash and invokes `plans` via `scripts/plans_check_hook.clj` only when a plan node is edited, ignoring `readme.md` files and never blocking edits.

## Your preferences

!`cat "$(dirname "${CLAUDE_SKILL_DIR}")/software-design-declarative-plan-graph.preferences.md" "${CLAUDE_PROJECT_DIR}/.agents/skills/software-design-declarative-plan-graph.preferences.md" 2>/dev/null || true`

If your environment does not execute the line above, read `software-design-declarative-plan-graph.preferences.md` beside this skill folder and `.agents/skills/software-design-declarative-plan-graph.preferences.md` in the project.
A project file overrides the user file, and the user file overrides the defaults below.

```markdown
- Plan root: plans
```

## When to apply

- Writing, updating, reviewing, or closing a project plan.
- Starting work from a plan or checking which transition nodes are ready.
- Structuring a multi-part design into orthogonal desired-state and transition nodes.
- Migrating ad-hoc plans out of harness-specific storage into version control.

## Related skills

When one of these applies and it is in your skill listing, load it without asking.
If it is not in your listing, tell the user which skill is missing and ask whether to install it rather than applying it from memory.

- `software-design-declarative-reconciliation`: underlying spec/status, diff/plan/apply, idempotency, and precondition/postcondition reconciliation model.
- `writing-hygiene-declarative-statements`: writing desired-state nodes as timeless snapshots and transitions as `before → after` deltas.
- `writing-hygiene-headings-as-outline`: structuring multi-topic plan nodes with a clear heading hierarchy.
- `writing-hygiene-prose-to-lists`: turning parallel runs of three or more items into flat or nested lists.
- `writing-hygiene-tables-for-comparison`: formatting repeated label-to-value references and item-by-property comparisons as tables.
- `writing-hygiene-progressive-disclosure`: authoring concise per-directory `readme.md` summaries.
- `design-hygiene-language-choice`: choosing Nix-packaged Babashka for the CLI and hook scripts.
- `clojure-hygiene-functional-core`: structuring the Babashka implementation as a pure functional core in a thin effectful shell.
