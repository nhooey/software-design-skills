# Citations and provenance

Primary sources behind the authorization policy design rules in [`SKILL.md`](SKILL.md).
This file uses an uppercase filename so skill packagers that ship only lowercase top-level Markdown files omit it from installed agent bundles while keeping full provenance and verified verbatim excerpts readable in source repositories.

## 1. RBAC like it was meant to be

- **Source:** Avery Pennarun, [*RBAC like it was meant to be*](https://tailscale.com/blog/rbac-like-it-was-meant-to-be) (Tailscale Blog, August 27, 2021), building on David Ferraiolo and Richard Kuhn, *Role-Based Access Controls* (1992).
- **Key ideas:** Common commercial "RBAC" implementations strip away object tagging and leave either scattered per-object ACLs or hundreds of resource-named groups (`report-readers`, `report-writers`).
  Restoring one level of indirection on both sides (`Subjects → Roles`, `Objects → Tags`, and a policy formula mapping `(Role, Tag) → Entitlements`) makes policies compact, auditable, and cleanly partitioned across three owners: identity/HR (role membership), object owners (applying authorized tags), and security (tag ownership and `(Role, Tag)` policy rules).
  Enforcing tag ownership restores Mandatory Access Control boundaries without funneling every resource creation through a central IAM admin, and tagging a workload replaces the provisioning user's identity so the workload inherits only its tag's entitlements.
- **Verified verbatim excerpts:**
  - "The most common “RBAC” systems today have been stripped down in ways that make them considerably weaker than the original concept."
  - "Our first clue that things have gone wrong: those “user groups” are named after file types, not user types."
  - "It says the same thing as our original flat model, but suddenly it says what we’re really trying to express, by adding exactly one level of indirection."
  - "Instead of a single type, an object can have zero or more tags."
  - "Secondly, only an “owner” of a given tag is allowed to apply that tag to any object."
  - "Each tag owner can grant access to their objects, but which access they can grant is controlled by the overall security policy."
  - "Someone in Ops can launch a node and tag it prod-api-server."
    "It will then get the permissions and entitlements associated with prod-api-server instead of Ops."
  - "A “security policy” defines a formula to translate from (Role, Tag) into Entitlements."
  - "An enforcement layer compiles the security policy and generates the effective list of entitlements (ACL) for each object."
  - "Oddly, this model is not really harder to build than the common users+groups model… as long as we do it in the core of a system, from the start."
  - "The result is a deceptively clean design in which a device or container owner can apply a tag; the security team can decide who owns which tags and which permissions that tag grants to which roles; and the identity/HR team can decide which users are in which roles."
- **Applied here:** Anchors dual-side virtualization (`Subjects → Roles`, `Objects → Tags`), the pure `(Role, Tag) → Entitlement` formula, service-tag identity replacement, and the three-way separation of responsibilities in [`SKILL.md`](SKILL.md).

## 2. How Tailscale works

- **Source:** Avery Pennarun, [*How Tailscale works*](https://tailscale.com/blog/how-tailscale-works) (Tailscale Blog, March 20, 2020), section "Bonus: ACLs and security policies".
- **Key ideas:** IP-based firewall rules scattered across perimeter devices are awkward to configure safely and drift out of sync.
  Storing a single centralized declarative security policy, compiling it, and distributing effective rules to every receiving node provides central policy control with efficient, fail-closed local enforcement.
- **Verified verbatim excerpts:**
  - "First of all, firewall rules are usually based on IP addresses, not users or roles, so they can be very awkward to configure safely."
  - "This way you have central control over policy, but efficient, distributed enforcement."
  - "Central ACL policies are enforced by each Tailscale node’s incoming packet filter."
    "If an ‘accept’ rule doesn’t exist, the traffic is rejected."
- **Applied here:** Anchors rejecting IP-hardcoded rules, fail-closed incoming enforcement, and separating central policy compilation from distributed local enforcement in [`SKILL.md`](SKILL.md).

## 3. Tailscale Grants explained

- **Source:** Tailscale Documentation, [*Grants explained*](https://tailscale.com/docs/features/access-control/grants/grants-explained) and [*Grants*](https://tailscale.com/docs/features/access-control/grants).
- **Key ideas:** Unlike top-down firewalls with `allow`/`deny` rules and precedence order, every grant is an unconditional allow rule over a default-deny baseline, and matching grants combine strictly by set union (like keys on a keyring).
  Rule order and specificity have no priority over access; narrowing access requires narrowing or removing the broad grant rather than adding a negative rule.
  Contextual posture checks gate individual grants before the union, negative "must stay blocked" invariants live in policy `tests` that atomically abort saving on regression, and consuming applications must merge delivered app-capability lists as sets rather than reading only the first entry.
- **Verified verbatim excerpts:**
  - "In the tailnet policy file, every grant is an allow rule, and Tailscale adds together every grant that matches a connection."
    "No grant can remove, override, or narrow access that another grant gives."
  - "A grant that is more specific, or earlier in the file, has no priority."
  - "There are no deny rules, and no grant can block access that another grant permits."
    "To remove access, you change or remove the grant that permits it."
  - 'Moving a grant up or down in the file does not change who can connect.'
    'There is no "first match wins" rule and no "most specific wins" rule.'
  - "A useful model is a keyring, a ring that holds several keys, where each key opens a different lock."
  - "Expect repeats, and do not read the first value alone, because grant order then decides what users can do."
- **Applied here:** Anchors default-deny, purely additive order-independent grants, per-grant predicate scoping, atomic validation with negative `deny` policy tests, and order-independent app-capability merging in [`SKILL.md`](SKILL.md).

## 4. Tailscale Grants unified network and application access control

- **Source:** Maisem Ali and Ben Lee-Cohen, [*Tailscale Grants: Unified Network & Application Access Control*](https://tailscale.com/blog/acl-grants) (Tailscale Blog, December 14, 2023), alongside Sam Linville, [*A new generation of Tailscale access controls*](https://tailscale.com/blog/grants-ga) (Tailscale Blog, May 29, 2025) and Tailscale Documentation, [*Grants vs. ACLs*](https://tailscale.com/docs/reference/grants-vs-acls).
- **Key ideas:** Network reachability rules and application-level permissions share one underlying structure (`src` holds capabilities when communicating with `dst`).
  Unifying both in one additive grammar drops redundant `"action": "accept"` boilerplate, eliminates separate drifting per-app user-role tables, and keeps the central policy engine decoupled from application semantics by treating namespaced capability payloads (`domain/capability`) as opaque structured data interpreted by the destination application.
- **Verified verbatim excerpts:**
  - "src has capabilities when communicating with dst."
  - "All ACLs today require you to add the action field, yet the only possible value is accept."
    "Tailscale access rules are default deny and access needs to be explicitly granted."
    "We felt that was redundant as we moved to the new grammar, as each grant may only grant access and not restrict it."
  - "From the perspective of the policy engine, the parameters associated with tailscale.com/cap/tailsql are an opaque JSON blob."
    "The policy engine does not interpret them, nor does it have any a priori knowledge of the syntax."
  - "Instead of managing network access to Golink in Tailscale and implementing user role management inside the Golink app, we can centralize both policies in Tailscale."
- **Applied here:** Anchors unifying reachability and application-level capabilities in one additive schema, keeping app capability payloads engine-opaque, and rejecting split authorization silos in [`SKILL.md`](SKILL.md).

## 5. Tailscale tags and tag ownership

- **Source:** Tailscale Documentation, [*Group devices with tags*](https://tailscale.com/docs/features/tags) and Maisem Ali, Joe Tsai, Alessandro Mingione, and Sonia Appasamy, [*ACL Tags: Simplify Device Access in Tailscale Networks*](https://tailscale.com/blog/acl-tags-ga) (Tailscale Blog, February 1, 2022).
- **Key ideas:** Tags act like composable service accounts whose effective identity is the union (not intersection) of all assigned tags and mutually exclusive with human user identity.
  Tags exist only via `tagOwners` declarations, every tag change requires authenticated authorization so subjects cannot self-escalate or strip restrictive tags, and delegated tag-owns-tag automation checks direct ownership only (non-transitive).
- **Verified verbatim excerpts:**
  - "Only owners of a tag can apply that tag to devices in your Tailscale network (known as a tailnet)."
  - "A tagged device's identity is the combination of all its tags (not the intersection)."
  - "ACL tags are ACL’d by tagOwners—this means that only an authenticated and authorized user can make a change to tags."
  - "To apply a different tag, the original tag must directly own the different tag."
- **Applied here:** Anchors multi-tag union semantics, mandatory `tagOwners` enforcement on tag mutations, non-self-escalation checks, and direct (non-transitive) delegated tag ownership in [`SKILL.md`](SKILL.md).
