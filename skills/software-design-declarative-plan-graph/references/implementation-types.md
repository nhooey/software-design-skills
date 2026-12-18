# Implementation-type content lenses

Every plan shares the same four-layer progressive-disclosure skeleton, while its Layer-3 guide artifact, invariants, and `### Check` criteria should match the kind of engineering work rather than one bloated template [[2]](../CITATIONS.md#2-rust-rfc-process) [[7]](../CITATIONS.md#7-spec-driven-development).

## Archetype matrix

| Archetype | Example | Layer-3 guide artifact | Must-have invariants | Primary `### Check` | Omit as bloat |
| --- | --- | --- | --- | --- | --- |
| 1. Greenfield feature or app | `Workspace audit export` | End-to-end usage example or user journey [[2]](../CITATIONS.md#2-rust-rfc-process) | Domain boundaries, data ownership, authorization, partial-failure behavior [[1]](../CITATIONS.md#1-design-docs-at-google) | End-to-end acceptance test covering happy and retry/error paths | Exhaustive helper lists or speculative extension hooks |
| 2. Refactor or consolidation | `Payments service split` | `Before → After` subsystem ownership diagram [[9]](../CITATIONS.md#9-c4-model) | Behavior preservation, state decoupling, old-path deletion order [[6]](../CITATIONS.md#6-kubernetes-declarative-object-management) | Unchanged regression suite plus automated import/schema boundary checks | Bundled feature additions or file-by-file prose inventories |
| 3. Cross-repo migration or rollout | `Search index migration` | Dependency wave graph (`flowchart LR`) plus cutover/rollback sequence [[4]](../CITATIONS.md#4-oxide-rfd-process) | Healthy paused intermediate waves, dual-format consumer tolerance, reversible rollback | Dual-read parity verification, canary baseline comparison, rollback drill | Large consumer checklists in prose (put inventories in `_data/`) [[8]](../CITATIONS.md#8-effective-context-engineering-for-ai-agents) |
| 4. API, protocol, or schema change | `Checkout API v2` | Before/after wire payloads, schema DDL diff, and state transitions [[2]](../CITATIONS.md#2-rust-rfc-process) | Backward/forward compatibility, idempotency, error schema, deprecation sunset | Schema validation on valid/invalid fixtures, dual-version contract tests | Internal class layouts unrelated to the wire contract [[5]](../CITATIONS.md#5-markdown-architectural-decision-records-madr) |
| 5. Perf, reliability, or security hardening | `Query latency hardening`, `OAuth token rotation` | Baseline-to-target SLO table or threat/failure-mode matrix [[1]](../CITATIONS.md#1-design-docs-at-google) | Numeric bounds or fail-closed security properties, measurement workload, regression floor | Reproducible benchmark on captured workload, fault-injection, or exploit regression test | Unquantified "faster/safer" claims or unrelated rewrites |
| 6. UI, UX, or CLI interaction | `Dashboard table virtualization` | Breadboard, interaction state matrix, or annotated terminal transcript [[3]](../CITATIONS.md#3-shape-up) | Empty/loading/error/scale states, keyboard and accessibility parity, layout stability | Browser/interaction tests, keyboard traversal check, golden or snapshot output | CSS micro-details or backend storage internals |
| 7. Research, spike, or audit | `Cache invalidation spike` | Decision question list, evaluation rubric, and fixed time-box appetite [[3]](../CITATIONS.md#3-shape-up) | Explicit stop criteria, throwaway-prototype rule, evidence artifact produced | Evidence-backed recommendation in `_1-decisions.md` and raw data in `_data/` [[5]](../CITATIONS.md#5-markdown-architectural-decision-records-madr) | Production deployment leaves or premature rollout runbooks |

## Non-obvious lens pitfalls

- **Greenfield:** anchor Layer 3 in what a caller sees before naming internal packages, so reviewers validate the external contract first.
- **Refactor:** keep moved file paths in leaf `touches:` rather than prose so the overview stays readable when files split mid-execution.
- **Cross-repo migration:** place a `state: proposed` human gate leaf ahead of irreversible cutover or old-format deletion, and qualify leaf `touches:` with `<owner>/<repo>` or `<owner>/<repo>:<path>`.
- **API / schema:** isolate wire trade-offs in `_1-decisions.md` and verify idempotent replays explicitly when endpoints mutate money, inventory, or external side effects.
- **Hardening:** name both the target ceiling (for example, `p99 <= 120ms`) and the invariant that must not regress (such as correctness, memory ceiling, or legitimate retry tolerance).
- **UI / CLI:** model non-happy states explicitly (empty data, 50k rows, slow network, keyboard-only focus) instead of sketching only the populated default screen.
- **Research / spike:** close the spike as soon as the rubric answers every question; turn any chosen implementation into a separate follow-on plan rather than mutating the spike tree into a delivery plan.

## Hybrid plans

When a plan spans two archetypes—for example, `Checkout API v2` combining a wire schema change with a cross-repo rollout—choose **one primary lens** for the L1 `_0-overview.md` (whichever carries the highest review risk) and let individual L2 domain overviews adopt the lens that fits their subsystem [[9]](../CITATIONS.md#9-c4-model).
