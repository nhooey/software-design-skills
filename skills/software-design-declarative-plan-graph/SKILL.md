---
name: software-design-declarative-plan-graph
description: Load when creating, updating, starting work from, reviewing, validating, or closing declarative Markdown plans under plans/.
---

# Declarative plan graph

Store multi-step project plans as version-controlled Markdown nodes under `plans/` (or the configured `Plan root:`) instead of harness-specific plan modes, scratchpads, or artifact stores.
Use a declarative plan graph when work spans multiple coordinated transitions, domains, or sessions with explicit dependencies.
For a single self-contained change or one-off architectural decision, write a commit message, design note, or ADR instead of a plan graph.

## Fractal zoom contract (L0 to L3)

Every plan tree zooms from portfolio boundaries down to individual reconciliation leaves, with each level owning one level of abstraction.

| Level        | Path                                   | Kind          | Owns                                                                                                           |
| ------------ | -------------------------------------- | ------------- | -------------------------------------------------------------------------------------------------------------- |
| L0 Portfolio | `plans/README.md`                      | Non-node doc  | Active plan index, ownership boundaries between sibling plans, and `plans` CLI commands.                       |
| L1 Plan      | `plans/<plan>/_0-overview.md`          | Pure goal DAG | Problem statement, Non-Goals and Rabbit Holes, architecture and domain split, `## Desired state`, `### Check`. |
| L2 Domain    | `plans/<plan>/<domain>/_0-overview.md` | Pure goal DAG | Optional subsystem contract, domain Non-Goals, why it splits into leaves, `## Desired state`, `### Check`.     |
| Rationale    | `_1-decisions.md` (at L1 or L2)        | Non-node doc  | Optional honest Alternatives Considered and bulky trade-off matrices or ADRs.                                  |
| Evidence     | `_data/` (at any depth inside a plan)  | Ignored tree  | Optional raw inventories, snapshots, and fixtures exempt from DAG discovery and frontmatter.                   |
| L3 Leaf      | `plans/<plan>/[<domain>/]<node>.md`    | Action node   | Concrete reconciliation unit with `## Observed state`, `## Desired state`, and `## Transition`.                |

Omit L2 `_0-overview.md` for trivial grouping folders whose leaves are self-explanatory.
Never repeat volatile counts, node states, leaf inventories, or git SHAs in prose at any level, because `plans status` and `plans ready` compute them from the DAG.

## Reserved filenames and reading order

Name plan directories under `plans/` in sentence case, capitalizing only the first word plus proper nouns and acronyms (for example, `plans/Standalone plans CLI/_0-overview.md` or `plans/Composable CLI wrappers/_0-overview.md`).
Organize directories under `plans/<plan>/` by domain or workstream rather than by node role, with one orthogonal concern per file.
Use short 2–4 word signpost names (with optional zero-padded prefixes such as `01 `), and never place a numbered file beside a numbered sibling directory because file viewers sort directories first.
The `_0-overview.md`, `_1-decisions.md`, and `_data/` names sort in reading order inside alpha-sorted directories-first trees without colliding with `01 ` numbering.

- `plans/README.md`: portfolio map rendered automatically by GitHub.
- `_0-overview.md`: pure goal DAG node with `state:` and `needs:`, a `## Desired state` section with `### Check`, and no `## Transition` section.
- `_1-decisions.md`: optional non-node rationale document at L1 or L2.
- `_data/`: optional non-node directory at any depth inside a plan for raw supporting data.

Non-node documents (`README.md` and `_1-decisions.md`) must never declare a frontmatter `state:` key; `plans check` flags one as an error so state cannot drift outside the DAG.

## Non-Goals, Rabbit Holes, and Alternatives Considered

State **Non-Goals** explicitly in every L1 and L2 `_0-overview.md`, naming what is out of scope and which sibling plan owns adjacent work.
Call out **Rabbit Holes** when an open-ended subproblem, edge case, or perfection trap could derail the plan.
Keep brief one- or two-sentence design choices inline in `_0-overview.md`.
Put **Alternatives Considered** in `_1-decisions.md` when a choice warrants comparison: list only serious options a competent engineer would propose alongside the concrete constraint that rejects each one.

## Agent reading protocol

Read a plan tree top-down in four deterministic steps before editing code or nodes:

1. Read `plans/README.md` to confirm which plan owns the work and where sibling boundaries sit.
2. Read `plans/<plan>/_0-overview.md` for the plan architecture, Non-Goals, and top-level acceptance criteria.
3. Read `plans/<plan>/<domain>/_0-overview.md` (when present) for the subsystem contract and leaf split.
4. Read the target leaf node for its observed state, desired invariants, and transition steps.

Open `_1-decisions.md` and `_data/` only on demand when a question requires design rationale or raw evidence.

## Inline sections, frontmatter, and states

Separate current reality, timeless target invariants, and idempotent steps using Markdown headings inside each node (`## Observed state`, `## Desired state`, and `## Transition`).
Pure goal nodes (`_0-overview.md`, plus any optional secondary milestone node) omit `## Transition` and require `## Desired state`.
For a worked leaf example, see [model-tiers/standard.md](model-tiers/standard.md).

Every node opens with a YAML frontmatter block and a `# Title` heading (which supplies the display title).
Regular nodes must contain at least one of `## Observed state`, `## Desired state`, or `## Transition`; `_0-overview.md` nodes must contain `## Desired state` and must not contain `## Transition`.
Node IDs are scoped to `<plan>` (`<slug>` within the same plan, `<plan>/<slug>` across plans):

- `<plan>` is the exact plan directory name, preserving spaces and capitalization (for example, `Standalone plans CLI/goal` in cross-plan `needs:` or `plans status "Standalone plans CLI"`).
- Standard leaf files derive `<slug>` from the filename stem with any leading `NN ` stripped and spaces turned to dashes.
- Plan-root `_0-overview.md` derives `goal` (`<plan>/goal`).
- Domain `_0-overview.md` derives `<dir-slugs>-goal` by slugifying each parent directory inside `<plan>/` (stripping `NN ` prefixes), joining with `-`, and appending `-goal`.
- An explicit frontmatter `id:` always overrides the derived slug.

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

## Spec-first and lifecycle discipline

Write or update the relevant plan nodes before writing implementation code so the spec leads the diff.
Slice any leaf whose transition is too large to review carefully into smaller, independently verifiable leaves.
Once a plan or domain is approved, wire its `_0-overview.md` `needs:` list to its child domain overviews or leaf deliverables so the goal closes only when every deliverable is implemented.
Delete completed plans in git rather than moving them to an archive folder, promoting any lasting architectural rationale into repository docs or ADRs (`git log` is the plan archive).

- **Shape on the first pass:** apply `writing-hygiene` while drafting overviews and leaves: draw branching domain DAGs as Mermaid `flowchart LR`, put multi-target comparisons and option specs in tables, convert three-plus inline runs into lists, and isolate Rabbit Holes or breaking caveats in `> [!WARNING]` callouts.

### Commit timing and PR titles

1. **Commit new plans before implementation:** commit (and open a PR in PR-gated repos) a new plan before writing implementation code so the spec is reviewed separately from code diffs.
2. **Commit plan updates with their matching implementation:** when executing a plan, commit leaf state transitions (`approved` -> `in-progress` -> `implemented`) and leaf refinements in the same commit or PR as the implementation that satisfies them, rather than opening separate status-only PRs.
3. **Prefix plan-only PRs with `Plan: <action>: <Plan name>`:** use parallel imperative verbs for plan-only PRs, and keep normal Conventional Commit titles for implementation PRs that include plan updates alongside code.

| PR title                    | Use when                                                                             |
| --------------------------- | ------------------------------------------------------------------------------------ |
| `Plan: create: <Plan name>` | Drafting a new plan before implementation.                                           |
| `Plan: update: <Plan name>` | Revising plan scope, nodes, or approvals with no code changes.                       |
| `Plan: close: <Plan name>`  | Deleting a completed plan after all deliverables land (promoting lasting rationale). |
| `Plan: drop: <Plan name>`   | Abandoning or removing a rejected or superseded plan.                                |

In repos that enforce Conventional Commits on commit subjects, keep the commit subject as `docs(plans): ...` while the plan-only PR title uses `Plan: <action>: <Plan name>`.

## CLI

Install the standalone `plans` CLI and `plans-check-hook` from `github:nhooey/declarative-plans` (`packages.<system>.plans`, `packages.<system>.plans-check-hook`, or `nix run github:nhooey/declarative-plans -- ...`).

```bash
plans [-C <dir>] check  [plan] [--plans <dir>] [--json] [--stale]     # validate schema, links, lifecycle, order, cycles
plans [-C <dir>] ready  [plan] [--plans <dir>] [--json]               # group unblocked transitions into parallel waves
plans [-C <dir>] status [plan] [--open] [--stale] [--plans <dir>] [--json]  # totals line + domain tree with rollups
plans [-C <dir>] graph  [plan] [--plans <dir>] [--format mermaid|dot] # export DAG with directory subgraphs
```

Pass `-C <dir>` (repeatable, matching `git -C <dir>`) to run against another repository or worktree without changing directories.
Run `plans check` after editing a plan tree.
For Claude Code post-edit hook wiring and inline preference loading, see [harness/claude-code.md](harness/claude-code.md).

## Preferences

Read `software-design-declarative-plan-graph.preferences.md` beside this skill folder and `.agents/skills/software-design-declarative-plan-graph.preferences.md` in the project (project overrides user, user overrides `- Plan root: plans`).

## Related skills

When one of these applies and it is in your skill listing, load it without asking.
If it is not in your listing, tell the user which skill is missing and ask whether to install it rather than applying it from memory.

- `design-hygiene`: declarative reconciliation (`spec`/`status`, diff/plan/apply) and recording compromises as proposed plan nodes.
- `writing-hygiene`: writing desired state as timeless snapshots and transitions as deltas, layering totals, actions, groups, and detail in overviews and status output, choosing prose, lists, tables, or diagrams, and structuring multi-topic nodes and domain directories cleanly.
