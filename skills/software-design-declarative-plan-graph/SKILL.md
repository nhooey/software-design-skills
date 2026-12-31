---
name: software-design-declarative-plan-graph
description: Create, update, execute, review, validate, or close declarative Markdown plan graphs under plans/; not for single-step changes or ADRs.
---

# Declarative plan graph

Store multi-step project plans as version-controlled Markdown DAG nodes under `plans/` (or the configured `Plan root:`) instead of ephemeral chat scratchpads or harness-specific plan modes.
Use a plan graph when work spans multiple coordinated transitions, domains, or sessions with explicit dependencies; for a single self-contained change or one-off decision, write a commit message, design note, or ADR instead.
The Markdown convention works standalone with Git in any language, build system, or coding-agent harness, with an optional `plans` CLI for validation, rollups, and graph export.

## Core invariants

- **Progressive zoom (`L0 → L3`), read top-down:** read `L0` (`plans/README.md`) → `L1` (`plans/<plan>/_0-overview.md`) → `L2` (optional domain `_0-overview.md`) → `L3` (target leaf) before editing code or nodes, opening `_1-decisions.md` or `_data/` on demand; summarize concrete system, contract, and file reality at each level's resolution so a reader stopping at `L1` or `L2` holds an accurate structural picture without opening every leaf.
- **Zoom is not duplication; volatile state is:** restating a change at coarser resolution above (`L1` system/repo boundaries) and finer resolution below (`L2` wire/module contracts, `L3` file reconciliation) is intentional multi-resolution zoom; never write volatile completion counts, node states, leaf checklists, moving commit SHAs, or hand-copied leaf execution DAGs in prose (`plans status`, `plans ready`, and `plans graph` compute them).
- **Right-sized depth and highest-signal representation:** skip plans for single-step changes or standalone ADRs, keep simple `1–4` leaf single-domain plans flat (no `L2` directories), and choose only the diagrams, context-anchored `diff` blocks, file trees, or `Surface | Before | After` tables that clarify _this_ change — never draw a leaf task-wave flowchart in place of software architecture or add decorative diagrams to linear edits.
- **Browser-browsable deep links (`<path.md#heading-slug>`):** link every referenced child domain, child leaf, sibling plan, `_1-decisions.md` section, `_data/` file, gate, or `needs:` prerequisite mentioned in prose or tables using angle-bracket relative destinations (`<01 Domain/01 Leaf.md#desired-state>`) when paths contain spaces, with zero bare node slugs or unlinked backticked filenames.
- **Distinct node sections, zero leaf triplication:** `_0-overview.md` and milestone gate nodes declare `## Desired state` + `### Check` and forbid `## Transition` (non-node docs forbid frontmatter `state:`); `L3` leaves keep `## Observed state` to a `1–3` sentence delta anchor, `## Desired state` + `### Check` to timeless checkable postconditions (plus optional compact contract/signature `diff`s), and `## Transition` to non-obvious convergence steps.
- **Spec-first lifecycle and clean closure:** commit new plans before code, bundle leaf state updates with matching implementation commits/PRs, delete completed plans in Git after promoting lasting rationale to docs or ADRs, and split externally blocked tails into a lightweight follow-on node or canary.
- **Reuse-ladder gate and complexity pushback:** run `design-hygiene`'s `references/reuse-and-sustainability-ladder.md` during authoring and review, record a compact `Sub-capability | Tier | Pinned library / tool | Verified public API entry point` table in `_1-decisions.md` before finishing `Plan: create`, and push back directly on unresearched Tier-5 bespoke code or over-engineered plan ceremony.

## Reference guides

| Topic | Load when | Reference |
| --- | --- | --- |
| Portfolio README, L1/L2 overviews, `_1-decisions.md` | Drafting or auditing `plans/README.md`, `_0-overview.md`, `_1-decisions.md`, or static vs. volatile scope | [`references/overview-and-readme.md`](references/overview-and-readme.md) |
| Implementation-type lenses, diagrams/diffs toolkit, deep links | Choosing archetypes, architecture diagrams, context-anchored diffs, or GFM `#heading-slug` links | [`references/implementation-types.md`](references/implementation-types.md) |
| Leaf craft, `touches:`, gates, PRs, split-tail close | Writing L3 leaves, cross-repo `touches:`, human gates, plan PR titles, or closing a plan | [`references/leaf-craft.md`](references/leaf-craft.md) |
| Claude Code hook and inline preferences | Running in Claude Code (load `harness/<vendor>.md` for your harness when present) | [`harness/claude-code.md`](harness/claude-code.md) |

## Schema and tree

| Level | Path | Kind | Owns |
| --- | --- | --- | --- |
| L0 Portfolio | `plans/README.md` | Non-node doc | Plan-root note, `## Active plans` (`Plan`, `Kind`, `Essence`), `## Boundaries & cross-plan order`. |
| L1 Plan | `plans/<plan>/_0-overview.md` | Pure goal DAG | Four-layer overview: thesis + `Before → After` + static scope, open decisions, `## Desired state` + `### Check`, `## Scope boundaries`, `## Architecture and domains`. |
| L2 Domain | `plans/<plan>/<domain>/_0-overview.md` | Pure goal DAG | Optional subsystem contract (`## Desired state` + `### Check`, optional contract `diff`/diagram, domain `### Non-Goals`, and **linked** `## Leaves`); omit for flat `1–4` leaf single-domain plans or trivial `1–2` leaf folders without a shared contract. |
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

Pass `-C <dir>` (repeatable) to target another checkout without changing directories, run `plans check` to validate DAG invariants, overview structure, and relative Markdown links plus `#heading-slug` anchors (`--strict` fails on any warning), and use `graph --level` / `--direction` / `--open` to export scoped DAG views.

## Preferences

Read `software-design-declarative-plan-graph.preferences.md` beside this skill folder and `.agents/skills/software-design-declarative-plan-graph.preferences.md` in the project (project overrides user, user overrides `- Plan root: plans`), and load `harness/<vendor>.md` when present.

## Related skills

- **`design-hygiene` (required for plan authoring and review):** run `references/reuse-and-sustainability-ladder.md` before finishing `Plan: create` and during plan review; also covers declarative reconciliation (`spec`/`status`, diff/plan/apply) and recording accepted compromises as `state: proposed` plan nodes.
- **`writing-hygiene` (optional companion):** timeless snapshot prose, progressive disclosure, and comparison tables.
- **`markdown-hygiene` (optional companion):** safe Mermaid subset, table pipe escaping, angle-bracket link destinations, and one-sentence-per-line Markdown.
