---
name: software-design-declarative-plan-graph
description: Load when creating, updating, starting work from, reviewing, validating, or closing declarative Markdown plans under plans/.
---

# Declarative plan graph

Store multi-step project plans as version-controlled Markdown DAG nodes under `plans/` (or the configured `Plan root:`) instead of ephemeral chat scratchpads or harness-specific plan modes [[4]](CITATIONS.md#4-oxide-rfd-process).
Use a plan graph when work spans multiple coordinated transitions, domains, or sessions with explicit dependencies; for a single self-contained change or one-off decision, write a commit message, design note, or ADR instead [[1]](CITATIONS.md#1-design-docs-at-google).
The Markdown convention works standalone with Git in any language, build system, or coding-agent harness, with an optional `plans` CLI for validation, rollups, and graph export.

## Core invariants

- **Fractal zoom, read top-down:** read `L0` (`plans/README.md`) → `L1` (`plans/<plan>/_0-overview.md`) → `L2` (optional domain `_0-overview.md`) → `L3` (target leaf) before editing code or nodes, and open `_1-decisions.md` or `_data/` only on demand [[9]](CITATIONS.md#9-c4-model) [[8]](CITATIONS.md#8-effective-context-engineering-for-ai-agents).
- **Four-layer progressive disclosure:** lead `plans/README.md` and L1 `_0-overview.md` with a plain guide-level thesis, compact `Before → After` delta, static scope, and unresolved `## Decisions needed` (omitted when zero remain) before deep detail [[2]](CITATIONS.md#2-rust-rfc-process) [[8]](CITATIONS.md#8-effective-context-engineering-for-ai-agents).
- **Static scope in prose, volatile status computed:** put fixed structural scope (kind, target repos/surfaces, appetite or hard constraints) in Layer 1, and never duplicate volatile completion counts, node states, leaf checklists, or moving commit SHAs in prose [[3]](CITATIONS.md#3-shape-up).
- **Archetype-tailored Layer 3:** pick the Layer-3 guide artifact, invariants, and `### Check` criteria matching the work archetype instead of forcing one boilerplate template onto every plan [[7]](CITATIONS.md#7-spec-driven-development).
- **Distinct node sections, zero leaf triplication:** `_0-overview.md` and milestone gate nodes declare `## Desired state` + `### Check` and forbid `## Transition` (non-node docs forbid frontmatter `state:`); L3 leaves keep `## Observed state` to a `1–3` sentence delta anchor, `## Desired state` + `### Check` to timeless behavioral postconditions, and `## Transition` to short ordered non-obvious steps [[6]](CITATIONS.md#6-kubernetes-declarative-object-management).
- **Spec-first lifecycle and clean closure:** commit new plans before code, bundle leaf state updates with matching implementation commits/PRs, delete completed plans in Git after promoting lasting rationale to docs or ADRs, and split externally blocked tails into a lightweight follow-on node or canary [[5]](CITATIONS.md#5-markdown-architectural-decision-records-madr).
- **Reuse-ladder gate before `Plan: create`:** run `design-hygiene`'s `references/reuse-and-sustainability-ladder.md` during plan authoring and review, record a compact sub-capability → tier / pinned library / verified public API entry-point table in `_1-decisions.md` before finishing `Plan: create`, and reject plans in review that leave non-trivial sub-capabilities unresearched.

## Reference guides

| Topic | Load when | Reference |
| --- | --- | --- |
| Portfolio README, L1/L2 overviews, `_1-decisions.md` | Drafting or auditing `plans/README.md`, `_0-overview.md`, `_1-decisions.md`, or static vs. volatile scope | [`references/overview-and-readme.md`](references/overview-and-readme.md) |
| Implementation-type lenses (7 archetypes) | Choosing Layer-3 guide artifacts, invariants, and `### Check` criteria | [`references/implementation-types.md`](references/implementation-types.md) |
| Leaf craft, `touches:`, gates, PRs, split-tail close | Writing L3 leaves, cross-repo `touches:`, human gates, plan PR titles, or closing a plan | [`references/leaf-craft.md`](references/leaf-craft.md) |
| Claude Code hook and inline preferences | Running in Claude Code (load `harness/<vendor>.md` for your harness when present) | [`harness/claude-code.md`](harness/claude-code.md) |

## Schema and tree

| Level | Path | Kind | Owns |
| --- | --- | --- | --- |
| L0 Portfolio | `plans/README.md` | Non-node doc | Plan-root note, `## Active plans` (`Plan`, `Kind`, `Essence`), `## Boundaries & cross-plan order`. |
| L1 Plan | `plans/<plan>/_0-overview.md` | Pure goal DAG | Four-layer overview: thesis + `Before → After` + static scope, open decisions, `## Desired state` + `### Check`, `## Scope boundaries`, `## Architecture and domains`. |
| L2 Domain | `plans/<plan>/<domain>/_0-overview.md` | Pure goal DAG | Optional subsystem contract, domain `### Non-Goals`, leaf split, `## Desired state` + `### Check` (omit for trivial 1–2 leaf folders). |
| Rationale | `_1-decisions.md` (at L1 or L2) | Non-node doc | Settled ADRs, honest `Alternatives Considered`, and the required reuse-ladder sub-capability table (omit only when a plan has no non-trivial sub-capabilities or design decisions). |
| Evidence | `_data/` (at any depth inside a plan) | Ignored tree | Optional raw inventories, benchmarks, snapshots, and fixtures exempt from DAG discovery. |
| L3 Leaf | `plans/<plan>/[<domain>/]<node>.md` | Action node | Concrete reconciliation unit with `## Observed state`, `## Desired state` + `### Check`, and `## Transition`. |

- **Naming and sorting:** use sentence-case titles (first word plus proper nouns/acronyms) with optional zero-padded `NN ` prefixes on plan or domain directories when execution order matters; never place a numbered file beside a numbered sibling directory.
- **Node IDs:** scoped as `<slug>` inside `<plan>` and `<plan>/<slug>` across plans (preserving exact plan directory spaces and capitalization); root `_0-overview.md` derives `goal`, domain `_0-overview.md` derives `<dir-slugs>-goal`, leaves strip leading `NN ` and turn spaces to dashes, and frontmatter `id:` overrides.

Every DAG node opens with YAML frontmatter and `# Title`; regular leaves require at least one inline section, and `_0-overview.md` / gate nodes require `## Desired state` and forbid `## Transition`.

| Key | Role |
| --- | --- |
| `state` | Required lifecycle state from the table below. |
| `needs` | Optional list of prerequisite node IDs (or child deliverables on approved overview goals). |
| `touches` | Optional modified targets: repo-relative paths (`src/auth/keys.rs`) or cross-repo `<owner>/<repo>` / `<owner>/<repo>:<path>`. |
| `observed-commit` | Optional 7–40 hex Git SHA anchoring `## Observed state` for mechanical `--stale` checks. |
| `id` | Rare optional slug override when renaming a file without breaking `needs:` links. |
| `superseded-by` | Optional replacement node ID; valid only when `state` is `dropped`. |

| State | Group | Meaning |
| --- | --- | --- |
| `proposed` | open | Drafted, not yet approved (also used for unresolved human approval gates). |
| `approved` | open | Agreed; actionable leaves become ready once every `needs` target is `implemented`. |
| `in-progress` | open | Actively being executed; overlapping `touches` blocks conflicting ready waves. |
| `implemented` | closed | Completed and its `## Desired state` + `### Check` invariants hold. |
| `dropped` | closed | Rejected, abandoned, or replaced (optionally via `superseded-by`). |

Blocked status is derived from unimplemented `needs`, never stored (`implemented` cannot need open or `dropped`; open cannot need `dropped`).
Model human sign-offs or rollout gates as `state: proposed` pure-goal nodes listed in `needs:` of downstream `approved` leaves.

## Optional CLI (`plans`)

When the `plans` CLI is available on `PATH`, run `plans check` after editing any plan tree:

```bash
plans [-C <dir>] check  [plan] [--plans <dir>] [--json] [--stale] [--strict]
plans [-C <dir>] ready  [plan] [--plans <dir>] [--json]
plans [-C <dir>] status [plan] [--open] [--stale] [--plans <dir>] [--json]
plans [-C <dir>] graph  [plan] [--plans <dir>] [--format mermaid|dot] [--level plan|domain|leaf] [--direction LR|TD] [--open]
```

Pass `-C <dir>` (repeatable) to target another checkout without changing directories, `--strict` to lint overview layers and non-volatile prose, and `graph --level` / `--direction` / `--open` to export scoped DAG views.

## Preferences

Read `software-design-declarative-plan-graph.preferences.md` beside this skill folder and `.agents/skills/software-design-declarative-plan-graph.preferences.md` in the project (project overrides user, user overrides `- Plan root: plans`), and load `harness/<vendor>.md` when present.

## Related skills

- **`design-hygiene` (required for plan authoring and review):** run `references/reuse-and-sustainability-ladder.md` before finishing `Plan: create` and during plan review; also covers declarative reconciliation (`spec`/`status`, diff/plan/apply) and recording accepted compromises as `state: proposed` plan nodes.
- **`writing-hygiene` (optional companion):** timeless snapshot prose, progressive disclosure, and comparison tables.
