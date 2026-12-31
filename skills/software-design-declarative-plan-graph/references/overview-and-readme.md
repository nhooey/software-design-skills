# Overviews, portfolio README, and rationale documents

Canonical contracts and worked examples for L0 (`plans/README.md`), L1 (`plans/<plan>/_0-overview.md`), L2 (`plans/<plan>/<domain>/_0-overview.md`), and `_1-decisions.md`.

## Naming, sorting, and static versus volatile scope

- Organize folders under `plans/<plan>/` by domain or workstream rather than node role, with short 2–4 word signpost names (`01 ` prefixes optional).
- Use optional zero-padded `NN ` prefixes on plan directories when portfolio execution order matters (for example, `01 Payments service split`, `02 Checkout API v2`), keeping sentence-case titles.
- `_0-overview.md`, `_1-decisions.md`, and `_data/` sort ahead of `01 ` numbered items in directories-first file trees; never mix a numbered file beside a numbered sibling directory.

| Keep (static scope & intentional zoom) | Forbid (volatile execution state) | Forbid (mechanical boilerplate) |
| --- | --- | --- |
| Implementation kind, target repos/surfaces, fixed appetite or hard constraints | Completion ratios (`4/9 done`, `60% complete`) or wave status notes | Hand-copied leaf dependency flowcharts (`01/01 --> 01/02`) duplicating `plans graph` |
| Coarse repo/module ownership shifts at `L1` zooming into wire/schema contracts at `L2` and file edits at `L3` | Per-node lifecycle badges (`[approved]`, `[in-progress]`) or `- [ ]` leaf checklists | Copy-pasting the same prose paragraph across `L1`, `L2`, and `L3` `Desired state` |
| Concrete `Surface \| Before \| After` rows and context-anchored contract `diff`s where interfaces shift | Moving branch names or implementation commit SHAs outside `observed-commit` | Full-file source dumps (`design-hygiene` `no-inline-files`) or decorative diagrams on linear edits |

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
| [01 Payments service split](<01 Payments service split/_0-overview.md>) | Refactor / consolidation | Extract billing ledger and payout workers out of the core monolith into a standalone payments service with a dedicated schema. |
| [02 Checkout API v2](<02 Checkout API v2/_0-overview.md>) | API / schema change | Introduce idempotent versioned checkout endpoints with structured error codes and a dual-run deprecation window for v1 clients. |
| [OAuth token rotation](<OAuth token rotation/_0-overview.md>) | Security hardening | Replace static 30-day signing keys with automated 24-hour JWKS rotation and refresh-token reuse detection. |
| [Dashboard table virtualization](<Dashboard table virtualization/_0-overview.md>) | UI interaction | Render 50k-row analytics tables with windowed scrolling and sticky column headers without breaking keyboard navigation. |
| [Cache invalidation spike](<Cache invalidation spike/_0-overview.md>) | Research / spike | Time-boxed evaluation of tag-based CDN purges versus event-driven surrogate keys to bound stale-read windows. |

## Boundaries & cross-plan order

- **01 Payments service split → 02 Checkout API v2:** Checkout API v2 depends on the extracted ledger boundary before public cutover.
- **OAuth token rotation vs. Checkout API v2:** Token rotation owns signing-key lifecycle and refresh validation; Checkout API v2 owns endpoint contracts and webhooks.
- **Dashboard table virtualization:** Scoped strictly to frontend rendering and accessibility; backend pagination belongs to future API plans.
- **Cache invalidation spike:** Produces a decision record and benchmark evidence only; any rollout becomes a separate plan.
````

## L1 plan overview (`plans/<plan>/_0-overview.md`)

Order every L1 overview in four layers, omitting L1 `## Observed state` when Layer 1's `Before → After` already anchors the delta:

1. **Layer 1 (under `# Title`, before the first `##`):** 1–2 sentence guide-level thesis (no file-path soup), compact `Before → After` delta (`2–4` bullets or `Surface | Before | After` table), and static scope line (kind, targets, appetite/constraint).
2. **Layer 2 (`## Decisions needed`):** unresolved human choices or approval gates (`Decision` | `Recommended default` | `Blocks` | `Details in _1-decisions.md`); **omit completely** when zero open decisions exist.
3. **Layer 3 (`## Desired state` + `### Check` → `## Scope boundaries` → `## Architecture and domains`):** checkable top-level postconditions, `### Non-Goals` naming sibling owners, `### Rabbit Holes` in `> [!WARNING]`, an archetype-tailored guide sketch (see [`implementation-types.md`](implementation-types.md)), a linked domain table, and pointers to `_1-decisions.md` and `_data/`.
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

| Surface | Before | After |
| --- | --- | --- |
| Signing-key lifecycle | Single static RSA key rotated manually every 30 days | Automated Ed25519 rotation every 24 hours with 48-hour overlap |
| Refresh-token replay | Stolen refresh tokens stay valid until expiry | Rotating refresh tokens revoke the token family on reuse |
| Compromised key revocation | Key leaks require emergency full-fleet restarts | Compromised `kid` revocations propagate within 60 seconds |

**Scope:** Security hardening · Targets `acme/auth-service` and `acme/api-gateway` · Appetite: 2 weeks, zero forced sign-outs during steady-state rotation.

## Decisions needed

| Decision | Recommended default | Blocks | Details in `_1-decisions.md` |
| --- | --- | --- | --- |
| Reuse-detection grace window for flaky mobile retries | 10-second single-use grace window | [Token issuer](<Token issuer/_0-overview.md#desired-state>) | [Refresh-token retry grace window](_1-decisions.md#refresh-token-retry-grace-window) |
| Production key-cutover sign-off | Canary 5% of traffic for 24 hours before global switch | [Rollout cutover gate](<03 Rollout cutover gate.md#desired-state>) | [Canary rollout gate](_1-decisions.md#canary-rollout-gate) |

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

- **Checkout request signing and webhook HMACs:** owned by [02 Checkout API v2](<../02 Checkout API v2/_0-overview.md>).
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

| Domain | Owns | Leaves & contracts |
| --- | --- | --- |
| [Token issuer](<Token issuer/_0-overview.md>) | KMS key generation, 48h JWKS overlap, refresh family revocation | [01 Rotate signing keys](<Token issuer/01 Rotate signing keys.md>), [02 Refresh family revocation](<Token issuer/02 Refresh family revocation.md>) |
| [Client verification](<Client verification/_0-overview.md>) | Gateway/SDK JWKS cache, unknown-`kid` backoff, clock-skew bounds | [01 Gateway JWKS cache](<Client verification/01 Gateway JWKS cache.md>), [02 SDK retry backoff](<Client verification/02 SDK retry backoff.md>) |

- **Settled ADRs and alternatives:** [`_1-decisions.md`](_1-decisions.md)
- **Expiry timing fixtures and retry data:** [`_data/`](_data/)
````

## L2 domain overview (`plans/<plan>/<domain>/_0-overview.md`)

Omit `L2` directories on `1–4` leaf single-domain plans; add `<domain>/_0-overview.md` only when a domain coordinates `>= 3` leaves or owns a shared wire, schema, state-machine, or module-boundary contract.

````markdown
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

```diff
 GET /.well-known/jwks.json
-  keys: [{ kid: "static-rsa", alg: "RS256" }]
+  keys: [{ kid: "ed25519-active", alg: "EdDSA" }, { kid: "ed25519-retiring", alg: "EdDSA" }]
 POST /oauth/token (grant_type=refresh_token)
-  validates token_hash only
+  validates (family_id, parent_hash) atomically; revokes family_id on reuse after grace_seconds
```

### Check

- Concurrent-rotation unit test triggers two rotation jobs simultaneously and asserts one new active `kid`.
- Database constraint test confirms parallel exchanges of the same refresh token succeed at most once.

## Scope boundaries

### Non-Goals

- Downstream verifier caching and backoff behavior (owned by [Client verification](<../Client verification/_0-overview.md#desired-state>)).

## Leaves

- [01 Rotate signing keys](<01 Rotate signing keys.md>): KMS key creation, JWKS overlap publication, and leader-lease guard.
- [02 Refresh family revocation](<02 Refresh family revocation.md>): atomic refresh exchange, reuse detection, and family revocation events.
````

## Rationale document (`_1-decisions.md`)

Omit frontmatter `state:` so lifecycle state stays strictly inside the DAG; list only serious alternatives a competent engineer would propose alongside the concrete constraint rejecting each one.
Write link-target headings in `_1-decisions.md` and `_0-overview.md` with plain words rather than symbol shorthand (`## Asymmetric algorithm Ed25519 over RS256` or `## Stage 1 to 2 parsing` instead of `&`, `→`, `/`, or en-dash `–`), because GitHub's `github-slugger` strips symbols without collapsing spaces (`&` → `--`, `1–2` → `12`).
During plan authoring and review, challenge unnecessary architectural layers, premature abstractions, or multi-file ceremony directly in `_1-decisions.md` (and review findings) and propose the simpler alternative whenever an idea does not earn its complexity.
Before finishing `Plan: create`, run `design-hygiene`'s `references/reuse-and-sustainability-ladder.md` for every non-trivial sub-capability and record the result in a compact `Sub-capability` | `Tier` | `Pinned library / tool` | `Verified public API entry point` table in `_1-decisions.md`.
During plan review, reject any plan that leaves non-trivial sub-capabilities unresearched or omits verified public API entry points.

````markdown
# Decisions — OAuth token rotation

## Reuse and dependency verification

| Sub-capability | Tier | Pinned library / tool | Verified public API entry point |
| --- | --- | --- | --- |
| Ed25519 JWT signing and JWKS export | 4 | `jose-rs` `0.8` | `jwk::JwkSet::to_json`, `jws::sign_ed25519` |
| Leader-leased rotation lock | 2 | Internal `acme-lease` crate | `lease::LeaseGuard::try_acquire` |
| Refresh-family atomic revocation | 1 | PostgreSQL `SELECT ... FOR UPDATE` | Native SQL transaction via existing `sqlx` pool |

## Asymmetric algorithm Ed25519 over RS256

- **Decision:** Sign new access tokens with Ed25519 (`EdDSA`) while verifying legacy RS256 tokens during migration.
- **Drivers:** Smaller headers for mobile clients, constant-time verification, and fast 24-hour key generation.

### Alternatives Considered

- **Keep RS256 (2048-bit RSA):** Rejected because key generation latency and larger JWKS payloads add cold-start overhead on edge verifiers without improving security margin.
- **Symmetric HS256 shared secrets:** Rejected because every downstream verifier would hold signing capability, violating least privilege.

## Refresh-token retry grace window

- **Status:** Open (blocks [Token issuer](<Token issuer/_0-overview.md#desired-state>)).
- **Recommended default:** Allow a 10-second idempotent replay of the immediately previous refresh token returning the same child token, and revoke the family on any later or cross-device replay.

### Alternatives Considered

- **Zero grace window:** Rejected as default because [`_data/mobile-retry-rates.csv`](_data/mobile-retry-rates.csv) shows 1.8% of cellular refreshes time out post-commit and retry within 4 seconds.
- **60-second replay window:** Rejected because it leaves an unnecessarily wide abuse window for stolen tokens.
````
