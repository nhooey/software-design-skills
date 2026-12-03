---
title: Format and CLI
state: proposed
kind: desired-state
---

# Format and CLI

`software-design-declarative-plan-graph` defines a declarative graph format for project plans and ships a Nix-packaged Babashka `plans` CLI that validates and inspects them.

## Declarative state and transitions

Separate observed and desired state from the transitions that reconcile them.

### Top-level role layout

Each plan under `plans/<plan>/` (configurable via `Plan root:` in `.agents/skills/software-design-declarative-plan-graph.preferences.md`) follows a standard top-level directory layout:

- `00 Observed state/` (optional): dated, commit-pinned snapshots of current reality.
- `01 Desired state/`: timeless, checkable target invariants.
- `02 Transitions/`: idempotent state transitions that reconcile observed state toward desired state.

### Node kinds

| Kind             | Role                                                                                       |
| ---------------- | ------------------------------------------------------------------------------------------ |
| `desired-state`  | Timeless, checkable goal invariants written in snapshot form.                              |
| `observed-state` | Optional dated, commit-pinned snapshot of current reality, never mixed into desired state. |
| `transition`     | Idempotent step structured as **Preconditions**, **Transition**, and **Postconditions**.   |

- Every `observed-state` node requires `observed-at` (an ISO date `YYYY-MM-DD` or timestamp) in the Malli schema so humans see staleness at a glance without looking up a hash, and includes `observed-commit` (a git commit SHA) whenever a commit is available.
- Every `transition` node is idempotent: when its postconditions already hold, it skips cleanly.
- `plans` supports strictly the single canonical nested tree layout and `kind: desired-state | observed-state | transition`.

## Canonical tree and naming

### One orthogonal concern per node

- Each plan node owns one orthogonal concern that can be reviewed, evolved, and approved independently.
- When a desired-state or transition node spans unrelated concerns (such as a tool's design and an ecosystem rollout), it splits into sibling nodes rather than growing into one monolithic document.

### Canonical paths and frontmatter state

- A plan's nodes live under `plans/<plan>/` (or the configured `Plan root:`) in nested subdirectories of arbitrary depth that mirror `part-of` decomposition, while `needs` and `after` express DAG edges in YAML frontmatter.
- Each node stays at its canonical path for its entire lifetime, with YAML frontmatter `state:` as the sole source of truth for open and closed states.
- Whole finished plans may optionally move to `plans/archive/<plan>/`.

### Signpost names, IDs, and directories-first indexing

- Directories and node files use short 2–4 word signpost labels (with optional zero-padded numeric prefixes such as `01 ...`) that name the topic with the minimal distinguishing label among siblings, avoiding full sentences, comma-separated shopping lists, and repeated ancestor words.
- A node's ID is its explicit frontmatter `id` when present, or else its filename stem with any leading numeric prefix stripped, lower-cased, and spaces replaced by dashes, so renumbering or moving a file never breaks links.
- Because file viewers sort directories before files, any indexed step that must sort alongside or before sibling directories is itself a directory rather than a numbered file beside numbered directories.
- `plans check` flags mixed indexed files and indexed directories in the same parent directory.

### Authored overviews and derived status

- Every plan directory and nested subdirectory carries a concise authored `readme.md` summarizing its descendants:
  - What they accomplish together.
  - Why they are grouped.
  - Key boundaries or decisions.
- `readme.md` files never repeat derived or tree-visible metadata:
  - Descendant filenames.
  - Frontmatter fields (`state`, `kind`, `needs`).
  - Completion counts.
- `plans status [<plan>] [--open]` computes and prints the hierarchical tree on demand:
  - Rolled-up completion counts per directory.
  - Ready or blocked state per node.
  - Dependency edges.

## Nix-packaged Babashka CLI

### Flake package and classpath

- `software-design-skills` exposes `packages.<system>.plans`, a Nix-wrapped Babashka CLI whose classpath is pinned through Nix, and ships its own self-contained post-edit hook wrapper invoking `packages.<system>.plans`.
- Runtime constraints:
  - No `:deps` in `bb.edn`.
  - Zero runtime downloads.
  - No Python or `yq-go` dependency.
- Hooks, skills, and dev shells invoke `plans check` and `plans status` directly.

### Libraries

| Library                        | Source     | Purpose                                                              |
| ------------------------------ | ---------- | -------------------------------------------------------------------- |
| `babashka.cli`                 | Built-in   | Declarative subcommand and option parsing.                           |
| `clj-yaml.core`, `babashka.fs` | Built-in   | YAML frontmatter parsing and filesystem traversal.                   |
| `metosin/malli`                | Nix-pinned | Declarative frontmatter schema validation and error reporting.       |
| `com.stuartsierra/dependency`  | Nix-pinned | `needs` DAG topological sorting, cycle detection, and graph queries. |

## Cross-skill references

`software-design-declarative-plan-graph/SKILL.md` links these skills in `Related skills`:

| Skill                                        | Role                                                                                                 |
| -------------------------------------------- | ---------------------------------------------------------------------------------------------------- |
| `software-design-declarative-reconciliation` | Underlying spec/status, diff/plan/apply, idempotency, and precondition/postcondition reconciliation. |
| `writing-hygiene-declarative-statements`     | State nodes as timeless snapshots and transitions as `before → after` deltas.                        |
| `writing-hygiene-headings-as-outline`        | Heading hierarchy for structuring multi-topic plan nodes.                                            |
| `writing-hygiene-prose-to-lists`             | Flat and nested lists for runs of three or more parallel items.                                      |
| `writing-hygiene-tables-for-comparison`      | Tables for repeated label-to-value references and item-by-property comparisons.                      |
| `writing-hygiene-progressive-disclosure`     | Authored per-directory `readme.md` summaries.                                                        |
| `design-hygiene-language-choice`             | Choosing Nix-packaged Babashka for the CLI and hook scripts.                                         |
| `clojure-hygiene-functional-core`            | Pure functional core and thin effectful shell for the Babashka implementation.                       |

`software-design-declarative-reconciliation/SKILL.md` references `software-design-declarative-plan-graph` in its own `Related skills` section.
