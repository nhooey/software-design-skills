# Leaf craft, touches, gates, PRs, and split-tail closure

Canonical guidance for writing non-redundant L3 action leaves, scoping `touches:`, modeling human approval gates, titling plan PRs, and closing completed plans cleanly.

## Stopping leaf triplication

Each inline section in an L3 leaf owns one distinct concern:

| Section | Owns | Length and tense | Avoid |
| --- | --- | --- | --- |
| `## Observed state` | Only what is currently missing, broken, or different (delta anchor) | `1–3` sentences anchored by `observed-commit` | Full codebase tours or restating what already works |
| `## Desired state` + `### Check` | Timeless behavioral postconditions, optional compact contract/signature `diff`s, and exact checks proving them | Bullets in timeless present tense (no "new", "now", or "updated") | Repeating step-by-step edit instructions |
| `## Transition` | Non-obvious ordering, migrations, or gotchas needed to converge | Short ordered list (`2–5` steps) | Copy-pasting `## Desired state` bullets with "Add" or "Update" prepended |

- **Compact contract diffs and stimulus-response postconditions:** when a leaf changes a wire payload, schema, CLI flag, or public function signature, a `5–15` line context-anchored `diff` block or `old → new` table inside `## Desired state` is clearer and shorter than a `90`-word prose bullet; for failure modes, guard boundaries, or state transitions, state postconditions in stimulus-response form (`When <trigger>, <component> <verifiable outcome>`).
- **Inline deep links without breadcrumb boilerplate:** whenever `## Observed state`, `## Desired state`, or `## Transition` references a prerequisite node, human gate, parent contract, ADR, or `_data/` fixture, make it a deep Markdown link (`<../_1-decisions.md#...>`, `<02 Gate.md#desired-state>`) rather than a bare slug; do not add redundant header breadcrumbs duplicating frontmatter `needs:`.

### Worked L3 leaf (`plans/OAuth token rotation/Token issuer/01 Rotate signing keys.md`)

````markdown
---
state: approved
needs:
  - jwks-key-schema
touches:
  - src/auth/keys.rs
  - src/auth/jwks.rs
  - tests/auth/rotation_test.rs
observed-commit: a4c91f2
---

# Rotate signing keys

## Observed state

`src/auth/keys.rs` loads one static PEM key at startup and exposes no rotation schedule or multi-key JWKS endpoint.

## Desired state

- A leader-leased rotation job generates a fresh Ed25519 key in KMS every 24 hours (per [Asymmetric algorithm Ed25519 over RS256](../_1-decisions.md#asymmetric-algorithm-ed25519-over-rs256)) and serves active plus retiring keys on `GET /.well-known/jwks.json` for a 48-hour overlap window matching the [Token issuer](_0-overview.md#desired-state) contract.
- When two rotation jobs trigger concurrently, the leader lease ensures at most one new `kid` is created and activated.

### Check

- Unit test runs two concurrent rotation jobs against an in-memory lease store and asserts one active `kid`.
- Integration test confirms tokens signed with key N validate during the 48-hour overlap and fail after expiry.

## Transition

1. Acquire the rotation lease in `src/auth/keys.rs` before creating the KMS key so crashed jobs never orphan active keys.
2. Publish the new public key in `src/auth/jwks.rs` and wait for cache propagation before flipping the active signing `kid`.
3. Add concurrent-lease and overlap-expiry tests in `tests/auth/rotation_test.rs`.
````

## Canonical `touches:` syntax and `observed-commit`

`touches:` drives parallel wave scheduling (an `in-progress` node holds conflicting ready nodes out of the same wave) and scopes `--stale` drift detection.

- **Single-repo plans:** repo-relative paths without leading `./` or `/` (for example, `src/auth/keys.rs`, `services/payments/migrations/`).
- **Cross-repo plans:** `<owner>/<repo>` for repo-wide changes or `<owner>/<repo>:<path>` for targeted files/modules (for example, `acme/auth-service:src/auth/keys.rs`, `acme/sdk-typescript`).
- **`observed-commit`:** anchor `## Observed state` to the inspected 7–40 hex Git SHA so `plans check --stale` / `plans status --stale` detects drift in `touches:` paths; refresh after re-inspection, and omit on greenfield or pure-goal nodes rather than fabricating a SHA.

## Milestone and human approval gates

Represent a human sign-off, rollout boundary, or external checkpoint as a `state: proposed` **pure-goal node** (`## Desired state` + `### Check`, no `## Transition`) listed in `needs:` on downstream `approved` leaves.

````markdown
---
state: proposed
needs:
  - dual-run-shadow-comparison
  - sdk-v2-release
---

# Production cutover gate

## Desired state

- Engineering and product owners have reviewed 7 days of v1/v2 shadow parity metrics and approved shifting default checkout traffic to v2.
- Rollback flag `checkout.v2.enabled` is verified in production config and documented in the on-call runbook.

### Check

- Zero unexplained payload mismatches in [`_data/shadow-parity.md`](_data/shadow-parity.md).
- Explicit sign-off recorded in the cutover PR before downstream [03 Retire v1 endpoints](<03 Retire v1 endpoints.md>) executes.
````

Downstream leaf `03 Retire v1 endpoints.md` declares `state: approved` and `needs: [production-cutover-gate]`, staying blocked until a human marks the gate `implemented`.

## Commits, pull requests, and split-tail closure

- **Spec before code:** commit (and open a PR in PR-gated repos) a new plan before writing code so reviewers check the spec separately.
- **Wire goal dependencies on approval:** connect each approved `_0-overview.md`'s `needs:` list to its child domain overviews or leaf deliverables so the goal closes only when every deliverable is `implemented`.
- **Bundle leaf updates with code:** commit leaf state transitions (`approved` → `in-progress` → `implemented`) and refinements with the implementation commit/PR that satisfies them, slicing any oversized leaf into independently verifiable pieces.

| Plan-only PR title | Use when |
| --- | --- |
| `Plan: create: <Plan name>` | Drafting a new plan before implementation. |
| `Plan: update: <Plan name>` | Revising scope, nodes, or approvals with no code changes. |
| `Plan: close: <Plan name>` | Deleting a completed plan after deliverables land (or after split-tail extraction). |
| `Plan: drop: <Plan name>` | Abandoning or removing a rejected or superseded plan. |

For implementation PRs that include plan updates alongside code, follow the repository's normal commit and PR title style (plain imperative or Conventional Commits where configured).
In repos enforcing Conventional Commits on commit subjects, use `docs(plans): ...` for plan-only commits while keeping `Plan: <action>: <Plan name>` on the PR title.

### Split-tail close rule

When every executable deliverable in a plan is `implemented` and only an external- or upstream-blocked tail remains, do not leave the finished plan open indefinitely:

1. Promote lasting architecture notes and settled ADRs into permanent repo docs (for example, `docs/architecture/` or `docs/adr/`).
2. Extract the single blocked remainder into a lightweight standalone follow-on node or retirement canary naming the unblock trigger (for example, moving `08 Remove v3 shard fallback.md` from `Search index migration` into `plans/Upstream cleanups/Retire search v3 shard fallback.md` with `state: proposed`).
3. Delete the completed plan directory and update `plans/README.md` in a `Plan: close: <Plan name>` PR (`git log` preserves full history).
