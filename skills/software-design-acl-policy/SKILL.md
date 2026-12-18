---
name: software-design-acl-policy
description: Load when designing or auditing ACLs, RBAC, or authorization policies using role/tag virtualization and additive grants.
---

# Access control and authorization policy

Design authorization as a pure, declarative mapping from abstract subject roles and object tags to additive capabilities rather than scattered per-object ACLs or ordered firewall rules [[1]](CITATIONS.md#1-rbac-like-it-was-meant-to-be) [[3]](CITATIONS.md#3-tailscale-grants-explained).
Apply this model whenever a system governs access across multiple principals and resources; skip it only for single-owner local tools with no shared access boundary.

## Virtualize both sides of policy

> "Our first clue that things have gone wrong: those “user groups” are named after file types, not user types."
> — Avery Pennarun [[1]](CITATIONS.md#1-rbac-like-it-was-meant-to-be)

Keep policy rules decoupled from concrete user accounts, network addresses, hostnames, and individual resource IDs [[1]](CITATIONS.md#1-rbac-like-it-was-meant-to-be) [[2]](CITATIONS.md#2-how-tailscale-works):

- **Subjects → Roles:** assign principals to stable human- or domain-meaningful roles (such as `Engineering`, `Accounting`, or `Ops`) rather than resource-named groups like `report-readers` [[1]](CITATIONS.md#1-rbac-like-it-was-meant-to-be).
- **Objects → Tags:** attach zero or more semantic tags (such as `database` or `financial-report`) to each resource so effective permissions combine across every tag an object carries [[1]](CITATIONS.md#1-rbac-like-it-was-meant-to-be) [[5]](CITATIONS.md#5-tailscale-tags-and-tag-ownership).
- **Pure `(Role, Tag) → Entitlement` formula:** "A “security policy” defines a formula to translate from (Role, Tag) into Entitlements." [[1]](CITATIONS.md#1-rbac-like-it-was-meant-to-be)
- **Service tag identity:** replace a provisioning operator's personal identity with a workload's tag identity so tagged workloads receive only their tag's entitlements and cannot exercise their creator's privileges [[1]](CITATIONS.md#1-rbac-like-it-was-meant-to-be) [[5]](CITATIONS.md#5-tailscale-tags-and-tag-ownership).

## Default-deny and additive, order-independent grants

> "There are no deny rules, and no grant can block access that another grant permits."
> — Tailscale Grants documentation [[3]](CITATIONS.md#3-tailscale-grants-explained)

Model every policy rule as an unconditional allow grant over a fail-closed default-deny baseline [[3]](CITATIONS.md#3-tailscale-grants-explained) [[4]](CITATIONS.md#4-tailscale-grants-unified-network-and-application-access-control):

- **Fail closed by default:** reject every request that no grant permits, and ensure empty or missing policy sections deny everything rather than falling back to allow-all [[2]](CITATIONS.md#2-how-tailscale-works) [[3]](CITATIONS.md#3-tailscale-grants-explained).
- **No `deny` rules or priorities:** forbid negative rules, priority numbers, "first match wins", and "most specific wins" semantics so matching grants evaluate as a commutative, idempotent set union [[3]](CITATIONS.md#3-tailscale-grants-explained).
  "A grant that is more specific, or earlier in the file, has no priority." [[3]](CITATIONS.md#3-tailscale-grants-explained)
- **Narrow grants instead of subtracting:** express exceptions by splitting roles or tags and narrowing the broad grant rather than layering `deny` overrides on top [[3]](CITATIONS.md#3-tailscale-grants-explained).
- **Scoped per-grant predicates:** evaluate contextual assertions (such as device posture or authentication level) per grant before taking the union, so failing one grant removes only that grant rather than blocking unrelated grants [[3]](CITATIONS.md#3-tailscale-grants-explained).
- **Negative invariants in policy tests:** express "must never have access" guarantees as automated `deny` assertions in policy tests that atomically reject saving or deploying any regressing policy [[3]](CITATIONS.md#3-tailscale-grants-explained).

## Separate policy definition from role and tag assignment

> "Each tag owner can grant access to their objects, but which access they can grant is controlled by the overall security policy."
> — Avery Pennarun [[1]](CITATIONS.md#1-rbac-like-it-was-meant-to-be)

Split authority across three loosely coupled owners so teams can onboard principals and label resources without holding global policy-edit rights [[1]](CITATIONS.md#1-rbac-like-it-was-meant-to-be):

| Responsibility | Owns | Changes when |
| --- | --- | --- |
| Identity administration | Mapping subjects to roles | Hiring, team transfer, offboarding |
| Resource owner | Applying authorized tags to objects | Launching workloads, creating records or endpoints |
| Security / policy owner | Declaring `tagOwners` and `(Role, Tag) → Entitlement` grants | Auditing or tightening access boundaries |

- **Explicit `tagOwners` boundary:** require every tag to declare authorized owners in policy and verify ownership on every tag assignment, edit, or removal so unprivileged callers cannot self-escalate into privileged classes [[1]](CITATIONS.md#1-rbac-like-it-was-meant-to-be) [[5]](CITATIONS.md#5-tailscale-tags-and-tag-ownership).
- **Direct, non-transitive delegation:** allow automation tags (such as a deployer tag) to own target workload tags, while enforcing direct ownership checks so `A` owning `B` and `B` owning `C` never lets `A` apply `C` implicitly [[5]](CITATIONS.md#5-tailscale-tags-and-tag-ownership).

## Unify reachability and application capabilities

> "This way you have central control over policy, but efficient, distributed enforcement."
> — Avery Pennarun [[2]](CITATIONS.md#2-how-tailscale-works)

When a system enforces both coarse reachability and fine-grained in-app actions, express both in one additive grant schema rather than maintaining separate authorization databases that drift apart [[4]](CITATIONS.md#4-tailscale-grants-unified-network-and-application-access-control) [[3]](CITATIONS.md#3-tailscale-grants-explained):

- **One capability grammar:** unify transport reachability and namespaced application capabilities (`domain/capability`) under the rule that "src has capabilities when communicating with dst", keeping transport reachability explicit so an app capability alone never silently opens a port [[4]](CITATIONS.md#4-tailscale-grants-unified-network-and-application-access-control) [[3]](CITATIONS.md#3-tailscale-grants-explained).
- **Engine-opaque, app-merged capabilities:** keep the policy engine agnostic to app-specific capability schemas while requiring consuming applications to combine every delivered capability entry as an order-independent set [[4]](CITATIONS.md#4-tailscale-grants-unified-network-and-application-access-control) [[3]](CITATIONS.md#3-tailscale-grants-explained).
  "Expect repeats, and do not read the first value alone, because grant order then decides what users can do." [[3]](CITATIONS.md#3-tailscale-grants-explained)
- **Central compile, local enforcement:** compile the declarative policy in a pure evaluator, validate references and test assertions atomically before activation, and push effective entitlements to each receiving boundary for local enforcement [[1]](CITATIONS.md#1-rbac-like-it-was-meant-to-be) [[2]](CITATIONS.md#2-how-tailscale-works) [[3]](CITATIONS.md#3-tailscale-grants-explained).

## Anti-patterns to reject

- **Resource-named user groups:** creating per-object-type groups (`report-readers`, `report-writers`) instead of separating human roles from object tags [[1]](CITATIONS.md#1-rbac-like-it-was-meant-to-be).
- **Hardcoded concrete targets in rules:** naming individual user accounts, IP addresses, or hostnames directly inside policy rules [[1]](CITATIONS.md#1-rbac-like-it-was-meant-to-be) [[2]](CITATIONS.md#2-how-tailscale-works).
- **Negative rules and precedence hacks:** adding `deny` actions, numeric priorities, or "allow broad group, then carve out exceptions" overrides [[3]](CITATIONS.md#3-tailscale-grants-explained).
- **Self-assigned tags or inherited creator privileges:** letting callers attach or strip privileged tags without `tagOwners` checks, or letting tagged workloads retain their creator's personal roles [[1]](CITATIONS.md#1-rbac-like-it-was-meant-to-be) [[5]](CITATIONS.md#5-tailscale-tags-and-tag-ownership).
- **First-match capability readers:** inspecting only the first delivered app-capability entry instead of reducing the full list as a commutative union [[3]](CITATIONS.md#3-tailscale-grants-explained).
- **Split reachability and app-auth silos:** maintaining one ACL for connectivity and an unrelated, drifting role table inside each service [[4]](CITATIONS.md#4-tailscale-grants-unified-network-and-application-access-control).

## Verification checklist

Confirm these invariants with unit tests against the pure policy evaluator and enforcement boundary:

1. **Default-deny:** an empty policy, an omitted grant section, or an unmatched `(subject, resource)` pair denies reachability and yields zero capabilities.
2. **Order-independence and idempotency:** shuffling, reversing, or duplicating the grant list produces identical effective reachability and application decisions for every `(subject, resource, action)` tuple.
3. **Non-self-escalation:** a caller outside a tag's `tagOwners` cannot add, modify, or remove that tag, a tagged workload drops its creator's personal roles, and ownership chains (`A → B → C`) do not grant transitive tagging of `C` to `A`.
4. **Pure evaluator and negative policy tests:** policy compilation and evaluation run purely over `(policy, role_bindings, tag_bindings, request)` with zero I/O, and failing a `deny` policy test aborts activation atomically without partially applying rules.
5. **Commutative capability merge:** delivering duplicate or reordered app-capability entries from overlapping grants produces the same in-app authorization decision.

## Related skills

Optional companions (this skill works standalone when none are installed):

- `design-hygiene`: pure functional core with a thin effectful shell, data tables over predicate branches, and declarative reconciliation.
- `software-design-declarative-plan-graph`: staging multi-step authorization migrations and rollout gates as declarative plans.
