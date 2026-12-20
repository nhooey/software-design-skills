# Overviews, portfolio README, and rationale documents

Canonical contracts and worked examples for L0 (`plans/README.md`), L1 (`plans/<plan>/_0-overview.md`), L2 (`plans/<plan>/<domain>/_0-overview.md`), and `_1-decisions.md`.

## Naming, sorting, and static versus volatile scope

- Organize folders under `plans/<plan>/` by domain or workstream rather than node role, with short 2–4 word signpost names (`01 ` prefixes optional).
- Use optional zero-padded `NN ` prefixes on plan directories when portfolio execution order matters (for example, `01 Payments service split`, `02 Checkout API v2`), keeping sentence-case titles.
- `_0-overview.md`, `_1-decisions.md`, and `_data/` sort ahead of `01 ` numbered items in directories-first file trees; never mix a numbered file beside a numbered sibling directory.

| Static scope (belongs in Layer 1 prose) | Volatile status (computed, never in prose) |
| --- | --- |
| Implementation kind (for example, `Security hardening`) | Completion ratios (`4/9 done`, `60% complete`) |
| Target repos, services, or surfaces | Per-node lifecycle states (`approved`, `in-progress`) |
| Fixed appetite budget or hard constraints [[3]](../CITATIONS.md#3-shape-up) | Full leaf checklists or "next up" lists |
| High-level `Before → After` behavioral delta | Moving commit SHAs or branch names |

## L0 portfolio map (`plans/README.md`)

1. Open with a 1–2 sentence plan-root note and optional `plans status` / `plans ready` commands.
2. Add `## Active plans` (`Plan` | `Kind` | `Essence` — strictly 1–2 sentences per row, zero volatile completion counts).
3. Close with `## Boundaries & cross-plan order` stating sibling ownership boundaries and sequencing.

````markdown
# Plans

Active multi-step engineering plans live under `plans/` as domain-first Markdown graphs.
When the `plans` CLI is available on `PATH`, run `plans status` for rollups and `plans ready` for unblocked work waves.

## Active plans

| Plan | Kind | Essence |
| --- | --- | --- |
| [01 Payments service split](01%20Payments%20service%20split/_0-overview.md) | Refactor / consolidation | Extract billing ledger and payout workers out of the core monolith into a standalone payments service with a dedicated schema. |
| [02 Checkout API v2](02%20Checkout%20API%20v2/_0-overview.md) | API / schema change | Introduce idempotent versioned checkout endpoints with structured error codes and a dual-run deprecation window for v1 clients. |
| [OAuth token rotation](OAuth%20token%20rotation/_0-overview.md) | Security hardening | Replace static 30-day signing keys with automated 24-hour JWKS rotation and refresh-token reuse detection. |
| [Dashboard table virtualization](Dashboard%20table%20virtualization/_0-overview.md) | UI interaction | Render 50k-row analytics tables with windowed scrolling and sticky column headers without breaking keyboard navigation. |
| [Cache invalidation spike](Cache%20invalidation%20spike/_0-overview.md) | Research / spike | Time-boxed evaluation of tag-based CDN purges versus event-driven surrogate keys to bound stale-read windows. |

## Boundaries & cross-plan order

- **01 Payments service split → 02 Checkout API v2:** Checkout API v2 depends on the extracted ledger boundary before public cutover.
- **OAuth token rotation vs. Checkout API v2:** Token rotation owns signing-key lifecycle and refresh validation; Checkout API v2 owns endpoint contracts and webhooks.
- **Dashboard table virtualization:** Scoped strictly to frontend rendering and accessibility; backend pagination belongs to future API plans.
- **Cache invalidation spike:** Produces a decision record and benchmark evidence only; any rollout becomes a separate plan.
````

## L1 plan overview (`plans/<plan>/_0-overview.md`)

Order every L1 overview in four layers, omitting L1 `## Observed state` when Layer 1's `Before → After` already anchors the delta [[2]](../CITATIONS.md#2-rust-rfc-process) [[8]](../CITATIONS.md#8-effective-context-engineering-for-ai-agents):

1. **Layer 1 (under `# Title`, before the first `##`):** 1–2 sentence guide-level thesis (no file-path soup), compact `Before → After` delta (`2–4` bullets or 2-column table), and static scope line (kind, targets, appetite/constraint).
2. **Layer 2 (`## Decisions needed`):** unresolved human choices or approval gates (`Decision` | `Recommended default` | `Blocks` | `Details in _1-decisions.md`); **omit completely** when zero open decisions exist.
3. **Layer 3 (`## Desired state` + `### Check` → `## Scope boundaries` → `## Architecture and domains`):** checkable top-level postconditions, `### Non-Goals` naming sibling owners [[1]](../CITATIONS.md#1-design-docs-at-google), `### Rabbit Holes` in `> [!WARNING]` [[3]](../CITATIONS.md#3-shape-up), an archetype-tailored guide sketch (see [`implementation-types.md`](implementation-types.md)), a linked domain table, and pointers to `_1-decisions.md` and `_data/`.
4. **Layer 4 (linked on-demand files):** L2 overviews, L3 leaves, `_1-decisions.md`, and `_data/`.

````markdown
---
state: approved
needs:
  - token-issuer-goal
  - client-verification-goal
  - rollout-cutover-gate
---

# OAuth token rotation

Automate 24-hour asymmetric signing-key rotation and refresh-token reuse detection so compromised tokens expire quickly without forcing user logouts.
Clients discover active and retiring keys via JWKS with zero coordinated restarts.

| Before | After |
| --- | --- |
| Single static RSA key rotated manually every 30 days | Automated Ed25519 rotation every 24 hours with 48-hour overlap |
| Stolen refresh tokens stay valid until expiry | Rotating refresh tokens revoke the token family on reuse |
| Key leaks require emergency full-fleet restarts | Compromised `kid` revocations propagate within 60 seconds |

**Scope:** Security hardening · Targets `acme/auth-service` and `acme/api-gateway` · Appetite: 2 weeks, zero forced sign-outs during steady-state rotation.

## Decisions needed

| Decision | Recommended default | Blocks | Details in `_1-decisions.md` |
| --- | --- | --- | --- |
| Reuse-detection grace window for flaky mobile retries | 10-second single-use grace window | `token-issuer-goal` | [Refresh-token retry grace window](_1-decisions.md#refresh-token-retry-grace-window) |
| Production key-cutover sign-off | Canary 5% of traffic for 24 hours before global switch | `rollout-cutover-gate` | [Canary rollout gate](_1-decisions.md#canary-rollout-gate) |

## Desired state

- `auth-service` serves a signed JWKS endpoint holding the active signing key plus the retiring key for 48 hours.
- Verifiers refresh JWKS on unknown `kid` with bounded rate limiting and reject expired or revoked key IDs.
- Replaying a spent refresh token outside the retry grace window revokes the token family and emits an audit event.

### Check

- Rotation integration test signs with key N, rotates to key N+1, verifies both during overlap, and rejects key N after expiry.
- Replay test sends a rotated refresh token twice and asserts HTTP 401 plus family revocation in the audit log.
- Staging soak completes two full rotation cycles with zero elevated 401 rate across active sessions.

## Scope boundaries

### Non-Goals

- **Checkout request signing and webhook HMACs:** owned by [02 Checkout API v2](../02%20Checkout%20API%20v2/_0-overview.md).
- **Passkey or MFA enrollment flows:** separate identity roadmap outside token lifecycle.

### Rabbit Holes

> [!WARNING]
> Do not build a custom HSM abstraction layer; use the existing KMS signing API with one rotation leader lease.
> Do not ship zero-grace refresh rotation without accounting for cellular retry timeouts, or healthy mobile clients will suffer mass logouts.

## Architecture and domains

```mermaid
flowchart LR
  Scheduler["24h rotation job"] --> Issuer["Token issuer (JWKS + KMS)"]
  Issuer --> Gateway["API gateway verifier"]
  Issuer --> Revocation["Refresh family ledger"]
  Gateway -->|"cache miss on kid"| Issuer
```

| Domain | Owns | Overview |
| --- | --- | --- |
| Token issuer | KMS key generation, 48h JWKS overlap, refresh family revocation | [Token issuer](Token%20issuer/_0-overview.md) |
| Client verification | Gateway/SDK JWKS cache, unknown-`kid` backoff, clock-skew bounds | [Client verification](Client%20verification/_0-overview.md) |

- **Settled ADRs and alternatives:** [`_1-decisions.md`](_1-decisions.md)
- **Expiry timing fixtures and retry data:** [`_data/`](_data/)
````

## L2 domain overview (`plans/<plan>/<domain>/_0-overview.md`)

Add L2 `_0-overview.md` only when a domain owns a non-trivial subsystem contract or coordinates several leaves [[9]](../CITATIONS.md#9-c4-model).

```markdown
---
state: approved
needs:
  - rotate-signing-keys
  - refresh-family-revocation
---

# Token issuer

Owns signing-key generation, overlap-window JWKS publication, and refresh-token family tracking inside `acme/auth-service`.

## Desired state

- Key rotation runs idempotently under a leader lease so concurrent cron triggers never emit duplicate active keys.
- Refresh-token exchanges validate `family_id` and single-use parent pointers atomically.

### Check

- Concurrent-rotation unit test triggers two rotation jobs simultaneously and asserts one new active `kid`.
- Database constraint test confirms parallel exchanges of the same refresh token succeed at most once.

## Scope boundaries

### Non-Goals

- Downstream verifier caching and backoff behavior (owned by `client-verification-goal`).

## Leaf split

- `01 Rotate signing keys.md`: KMS key creation, JWKS overlap publication, and leader-lease guard.
- `02 Refresh family revocation.md`: atomic refresh exchange, reuse detection, and family revocation events.
```

## Rationale document (`_1-decisions.md`)

Omit frontmatter `state:` so lifecycle state stays strictly inside the DAG; list only serious alternatives a competent engineer would propose alongside the concrete constraint rejecting each one [[1]](../CITATIONS.md#1-design-docs-at-google) [[5]](../CITATIONS.md#5-markdown-architectural-decision-records-madr).
Before finishing `Plan: create`, run `design-hygiene`'s `references/reuse-and-sustainability-ladder.md` for every non-trivial sub-capability and record the result in a compact `Sub-capability` | `Tier` | `Pinned library / tool` | `Verified public API entry point` table in `_1-decisions.md`.
During plan review, reject any plan that leaves non-trivial sub-capabilities unresearched or omits verified public API entry points.

```markdown
# Decisions — OAuth token rotation

## Reuse and dependency verification

| Sub-capability | Tier | Pinned library / tool | Verified public API entry point |
| --- | --- | --- | --- |
| Ed25519 JWT signing and JWKS export | 4 | `jose-rs` `0.8` | `jwk::JwkSet::to_json`, `jws::sign_ed25519` |
| Leader-leased rotation lock | 2 | Internal `acme-lease` crate | `lease::LeaseGuard::try_acquire` |
| Refresh-family atomic revocation | 1 | PostgreSQL `SELECT ... FOR UPDATE` | Native SQL transaction via existing `sqlx` pool |

## Asymmetric algorithm: Ed25519 over RS256

- **Decision:** Sign new access tokens with Ed25519 (`EdDSA`) while verifying legacy RS256 tokens during migration.
- **Drivers:** Smaller headers for mobile clients, constant-time verification, and fast 24-hour key generation.

### Alternatives Considered

- **Keep RS256 (2048-bit RSA):** Rejected because key generation latency and larger JWKS payloads add cold-start overhead on edge verifiers without improving security margin.
- **Symmetric HS256 shared secrets:** Rejected because every downstream verifier would hold signing capability, violating least privilege.

## Refresh-token retry grace window

- **Status:** Open (blocks `token-issuer-goal`).
- **Recommended default:** Allow a 10-second idempotent replay of the immediately previous refresh token returning the same child token, and revoke the family on any later or cross-device replay.

### Alternatives Considered

- **Zero grace window:** Rejected as default because `_data/mobile-retry-rates.csv` shows 1.8% of cellular refreshes time out post-commit and retry within 4 seconds.
- **60-second replay window:** Rejected because it leaves an unnecessarily wide abuse window for stolen tokens.
```
