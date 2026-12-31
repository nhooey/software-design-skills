# Citations and provenance

Primary engineering and agent-planning sources behind the conventions in [`SKILL.md`](SKILL.md) and `references/`.
This file uses an uppercase filename so skill packagers that ship only lowercase top-level Markdown files omit it from installed agent bundles while keeping provenance readable in source repositories.

## 1. Design Docs at Google

- **Source:** Malte Ubl, [*Design Docs at Google*](https://www.industrialempathy.com/posts/design-docs-at-google/) (Industrial Empathy, 2020).
- **Key ideas:** Lead with concise context and scoping so reviewers build a mental model before reading details, state explicit Goals and Non-Goals, compare serious alternatives with trade-offs, and skip formal design docs when a small change or short note suffices.
- **Applied here:** Governs the non-plan threshold (use a commit message or ADR for single-step changes), L1/L2 `### Non-Goals`, and separating lightweight context from deep trade-off matrices.

## 2. Rust RFC Process

- **Source:** Rust Project, [*RFC Template (`0000-template.md`)*](https://github.com/rust-lang/rfcs/blob/main/0000-template.md).
- **Key ideas:** Split every proposal into a **Guide-level explanation** (plain mental model and user-facing example) and a **Reference-level explanation** (precise technical mechanics), alongside dedicated **Drawbacks**, **Rationale and alternatives**, and **Unresolved questions** sections.
- **Applied here:** Shapes Layer 1 of L1 `_0-overview.md` (guide-level thesis before file paths), Layer 2 (`## Decisions needed` for unresolved choices), Layer 3 (archetype-appropriate guide artifact), and `_1-decisions.md` (settled rationale and serious alternatives).

## 3. Shape Up

- **Source:** Ryan Singer, [*Shape Up: Stop Running in Circles and Ship Work that Matters*](https://basecamp.com/shapeup) (Basecamp, 2019), especially Chapter 6 ("Write the Pitch").
- **Key ideas:** Frame proposals around a problem, a fixed **appetite** budget rather than open-ended estimates, rough solution sketches (breadboards and fat-marker sketches) at the right abstraction level, explicit **Rabbit Holes** de-risked ahead of time, and hard **No-Gos**.
- **Applied here:** Shapes the Layer-1 static scope and appetite line, `### Non-Goals`, `> [!WARNING]` `### Rabbit Holes` callouts, and keeping L1 sketches at a guide level instead of premature implementation detail.

## 4. Oxide RFD Process

- **Source:** Oxide Computer Company, [*RFD 1: Requests for Discussion*](https://rfd.shared.oxide.computer/rfd/0001).
- **Key ideas:** Store living design documents directly in Git with explicit machine-readable lifecycle states so proposals evolve alongside code review instead of rotting in external wikis or ephemeral chat transcripts.
- **Applied here:** Shapes version-controlled Markdown plans under `plans/` and the closed 5-state lifecycle (`proposed`, `approved`, `in-progress`, `implemented`, `dropped`).

## 5. Markdown Architectural Decision Records (MADR)

- **Source:** ADR and MADR contributors (building on Michael Nygard's 2011 Architecture Decision Records), [*Markdown Architectural Decision Records*](https://adr.github.io/).
- **Key ideas:** Record architecturally significant decisions alongside code using structured context, decision drivers, considered options, chosen outcome, and consequences.
- **Applied here:** Shapes optional `_1-decisions.md` files for settled ADRs and honest `Alternatives Considered`, and the closure rule that promotes lasting architectural rationale into permanent repository docs or ADRs before deleting a finished plan.

## 6. Kubernetes Declarative Object Management

- **Source:** Kubernetes SIG Architecture, [*API Conventions — Spec and Status*](https://github.com/kubernetes/community/blob/master/contributors/devel/sig-architecture/api-conventions.md#spec-and-status).
- **Key ideas:** Separate desired state (`spec`) from observed current state (`status`) and converge through level-triggered, idempotent reconciliation rather than fragile imperative runbooks.
- **Applied here:** Shapes the three inline leaf sections (`## Observed state`, `## Desired state` + `### Check`, and `## Transition`) and pure-goal overview nodes that declare only `## Desired state`.

## 7. Spec-Driven Development

- **Source:** Birgitta Böckeler, [*Understanding Spec-Driven-Development: Kiro, spec-kit, and Tessl*](https://martinfowler.com/articles/exploring-gen-ai/sdd-3-tools.html) (martinfowler.com, 2025).
- **Key ideas:** Leading implementation with explicit, verifiable specifications improves human review and agent execution, while rigid one-size-fits-all templates and stale spec archives create review fatigue and drift.
- **Applied here:** Shapes spec-first commit ordering, checkable `### Check` postconditions, the 7 implementation-type content lenses in [`references/implementation-types.md`](references/implementation-types.md), and deleting completed plans instead of archiving stale trees.

## 8. Effective Context Engineering for AI Agents

- **Source:** Anthropic Engineering, [*Effective context engineering for AI agents*](https://www.anthropic.com/research/effective-context-engineering-for-ai-agents) (2025).
- **Key ideas:** Treat context as a finite attention budget by placing high-signal summaries up front, loading deep references just in time, avoiding duplicated restatements, and retrieving dynamic state from tools rather than caching stale snapshots in prose.
- **Applied here:** Shapes 4-layer progressive disclosure in `plans/README.md` and `_0-overview.md`, on-demand loading of `_1-decisions.md` and `_data/`, eliminating triplication across leaf sections, and computing volatile status counts dynamically instead of repeating them in Markdown.

## 9. C4 Model

- **Source:** Simon Brown, [*The C4 model for visualising software architecture*](https://c4model.com/).
- **Key ideas:** Organize architectural views as a sequence of zoom levels (System Context, Container, Component, Code) where each level serves a distinct audience and owns one level of abstraction.
- **Applied here:** Shapes the four-level fractal plan tree (`L0 Portfolio` → `L1 Plan` → `L2 Domain` → `L3 Leaf`) and the top-down agent reading protocol.

## 10. Diátaxis Documentation Framework

- **Source:** Daniele Procida, [_Diátaxis: A Systematic Approach to Technical Documentation Authoring_](https://diataxis.fr/).
- **Attribution:** Separates cognitive modes across plan artifacts so explanatory trade-offs (`_1-decisions.md`), raw reference data (`_data/`), declarative target contracts (`## Desired state`), and procedural convergence steps (`L3` `## Transition`) stay distinct.

## 11. OpenSpec

- **Source:** Fission AI, [_OpenSpec: Spec-Driven Development for AI Coding Assistants_](https://github.com/Fission-AI/OpenSpec).
- **Attribution:** Informs brownfield delta framing (`ADDED` / `MODIFIED` / `REMOVED` expressed via `+`/`-` `diff` blocks and `Surface | Before | After` tables) in transient change plans without maintaining a permanent shadow spec tree.

## 12. Superpowers (`writing-plans`)

- **Source:** Jesse Vincent, [_Superpowers — `writing-plans` skill_](https://github.com/obra/superpowers/blob/main/skills/writing-plans/SKILL.md).
- **Attribution:** Informs upfront file- and module-structure decomposition maps (`create` / `modify` / `retire` trees with one-line ownership roles) when layout boundaries shift.

## 13. GitHub Spec Kit

- **Source:** GitHub, [_Spec Kit (`plan-template.md`)_](https://github.com/github/spec-kit/blob/main/templates/plan-template.md).
- **Attribution:** Informs concrete source-tree layout sketches and upfront hard-constraint gates in technical plan overviews without adopting multi-file `- [ ]` task checklists.

## 14. gstack (`plan-eng-review`)

- **Source:** Garry Tan, [_gstack — `plan-eng-review` skill_](https://github.com/garrytan/gstack).
- **Attribution:** Informs locking down software component boundaries, runtime dataflow, and failure/trust seams via explicit architecture diagrams before implementation rather than diagramming task execution order.

## 15. Kiro Specs and EARS Postconditions

- **Source:** AWS, [_Kiro Specs Documentation (Requirements, Design, and EARS Notation)_](https://kiro.dev/docs/specs/) (building on Alistair Mavin et al., _Easy Approach to Requirements Syntax_, 2009).
- **Attribution:** Informs stimulus-response postcondition phrasing (`When <trigger>, <component> <verifiable outcome>`) for edge-case and fail-closed `## Desired state` invariants and protocol `sequenceDiagram` sketches.
