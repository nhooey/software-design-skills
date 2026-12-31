# Implementation-type content lenses, representations, and deep links

Every plan shares the same four-layer progressive-disclosure skeleton, while its Layer-3 guide artifact, visual or `diff` representations, invariants, and `### Check` criteria should match the kind of engineering work rather than one bloated template.

## Archetype matrix

| Archetype | Example | Layer-3 guide artifact | Must-have invariants | Primary `### Check` | Omit as bloat |
| --- | --- | --- | --- | --- | --- |
| 1. Greenfield feature or app | `Workspace audit export` | End-to-end usage example or user journey | Domain boundaries, data ownership, authorization, partial-failure behavior | End-to-end acceptance test covering happy and retry/error paths | Exhaustive helper lists or speculative extension hooks |
| 2. Refactor or consolidation | `Payments service split` | `Before → After` subsystem ownership diagram | Behavior preservation, state decoupling, old-path deletion order | Unchanged regression suite plus automated import/schema boundary checks | Bundled feature additions or file-by-file prose inventories |
| 3. Cross-repo migration or rollout | `Search index migration` | `Before → After` cross-repo topology / dataflow diagram plus cutover/rollback sequence | Healthy paused intermediate waves, dual-format consumer tolerance, reversible rollback | Dual-read parity verification, canary baseline comparison, rollback drill | Hand-copied leaf task DAGs (`plans graph` owns execution order) or giant consumer checklists in prose (put inventories in `_data/`) |
| 4. API, protocol, or schema change | `Checkout API v2` | Before/after wire payloads, schema DDL diff, and state transitions | Backward/forward compatibility, idempotency, error schema, deprecation sunset | Schema validation on valid/invalid fixtures, dual-version contract tests | Internal class layouts unrelated to the wire contract |
| 5. Perf, reliability, or security hardening | `Query latency hardening`, `OAuth token rotation` | Baseline-to-target SLO table or threat/failure-mode matrix | Numeric bounds or fail-closed security properties, measurement workload, regression floor | Reproducible benchmark on captured workload, fault-injection, or exploit regression test | Unquantified "faster/safer" claims or unrelated rewrites |
| 6. UI, UX, or CLI interaction | `Dashboard table virtualization` | Breadboard, interaction state matrix, or annotated terminal transcript | Empty/loading/error/scale states, keyboard and accessibility parity, layout stability | Browser/interaction tests, keyboard traversal check, golden or snapshot output | CSS micro-details or backend storage internals |
| 7. Research, spike, or audit | `Cache invalidation spike` | Decision question list, evaluation rubric, and fixed time-box appetite | Explicit stop criteria, throwaway-prototype rule, evidence artifact produced | Evidence-backed recommendation in `_1-decisions.md` and raw data in `_data/` | Production deployment leaves or premature rollout runbooks |

## Non-obvious lens pitfalls

- **Greenfield:** anchor Layer 3 in what a caller sees before naming internal packages, so reviewers validate the external contract first.
- **Refactor:** show coarse package, crate, or directory ownership shifts (`old/ → new/`) at `L1`/`L2` when layout changes are the point of the plan, while keeping exhaustive per-file edit lists in leaf `touches:`.
- **Cross-repo migration:** place a `state: proposed` human gate leaf ahead of irreversible cutover or old-format deletion, and qualify leaf `touches:` with `<owner>/<repo>` or `<owner>/<repo>:<path>`.
- **API / schema:** isolate wire trade-offs in `_1-decisions.md` and verify idempotent replays explicitly when endpoints mutate money, inventory, or external side effects.
- **Hardening:** name both the target ceiling (for example, `p99 <= 120ms`) and the invariant that must not regress (such as correctness, memory ceiling, or legitimate retry tolerance).
- **UI / CLI:** model non-happy states explicitly (empty data, 50k rows, slow network, keyboard-only focus) instead of sketching only the populated default screen.
- **Research / spike:** close the spike as soon as the rubric answers every question; turn any chosen implementation into a separate follow-on plan rather than mutating the spike tree into a delivery plan.

## Hybrid plans

When a plan spans two archetypes—for example, `Checkout API v2` combining a wire schema change with a cross-repo rollout—choose **one primary lens** for the L1 `_0-overview.md` (whichever carries the highest review risk) and let individual L2 domain overviews adopt the lens that fits their subsystem.

## Choosing the highest-signal representation (optional toolkit)

Treat visual artifacts and diffs as an on-demand toolkit rather than per-level ceremony: pick the representation that makes *this* plan's concrete structure or contract shift obvious, and omit any artifact that adds no signal.

| What needs clarifying | Representation | When to omit |
| --- | --- | --- |
| Parallel behavioral or SLO shifts across `2–6` surfaces (`L1` Layer 1) | `3`-column `Surface \| Before \| After` table (`1` atomic delta/row, `<= 25` words/cell) | Single-surface `1–2` leaf plans where `2` `Before → After` bullets suffice |
| Component, trust, purity, or cross-repo consolidation boundaries (`L1`/`L2`) | Mermaid `flowchart LR`/`TD` of **software architecture** (`5–14` nodes, optional `Before` / `After` or boundary `subgraph`s) | Linear `1–2` hop pipes, text/config sweeps, or leaf task-wave graphs (use `plans graph --level domain` instead; include a `<= 8`-node domain wave graph only after the system diagram when cross-domain gates branch non-linearly) |
| Multi-actor handshake, fallback lowering, or dual-run cutover (`L2`) | Mermaid `sequenceDiagram` (`2–5` actors) or `stateDiagram-v2` (`3–8` states) | Stateless CRUD or single-process function calls |
| Wire JSON, schema, CLI grammar, or trait/signature seam (`L2`/`L3`) | Context-anchored `` `diff` `` snippet (`5–18` lines, `1–3` unchanged context lines around `-`/`+`) | Internal implementation bodies (`no-inline-files`) or prose-clear behavioral rules |
| Package, crate, or directory extraction / monolith split (`L1`/`L2`) | Annotated `` `diff` `` directory or repo tree (`+` created, `-` retired, `#` 1-line role) | Formulaic edits across uniform files or routine edits inside existing files |
| `>= 3` targets implementing one contract differently (for example, `4` harnesses) | Single comparison matrix with `writing-hygiene` `old → new` / `→ new` / `old →` cells | `< 3` variants where one `diff` block is shorter |

When emitting Mermaid, follow `markdown-hygiene`'s safe subset: use only `flowchart TD`/`LR`, `sequenceDiagram`, `stateDiagram-v2`, `classDiagram`, and `erDiagram`, double-quote labels containing punctuation, slashes, or parentheses, and omit HTML tags and custom hex colors.

## Deep-linking and GFM `#heading-slug` rules

- **Angle-bracket destinations for spaces:** wrap relative paths containing spaces or unbalanced parentheses in angle brackets instead of `%20` encoding or invalid bare spaces.
- **Deep section anchors on multi-section targets:** append `#<heading-slug>` when linking into `_1-decisions.md#<adr>`, `<domain>/_0-overview.md#<section>`, or `<leaf>.md#desired-state` (for example from `## Decisions needed` `Blocks` cells or `### Non-Goals`).
- **Clickable children and zero bare slugs:** link every domain in `L1` and every leaf in `L2`, and replace bare backticked node slugs in prose or tables with linked canonical titles.
- **GFM `github-slugger` traps:** GitHub lowercases headings, strips punctuation (`&`, `→`, `/`, `:`, `@`, en-dash `–`) without collapsing adjacent spaces, turns spaces to `-`, and appends `-1`, `-2` on duplicates (`## Boundaries & order` → `#boundaries--order`; `## Stage 1–2` → `#stage-12`); prefer plain words (`and`, `to`) in link-target headings and verify with `plans check --strict`.

```markdown
- [01 Rotate signing keys](<01 Rotate signing keys.md#desired-state>)
- [Refresh-token retry grace window](../_1-decisions.md#refresh-token-retry-grace-window)
- [Client verification](<../Client verification/_0-overview.md#desired-state>)
```
