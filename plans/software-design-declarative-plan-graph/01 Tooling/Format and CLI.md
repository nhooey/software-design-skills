---
state: implemented
needs: [skill-and-scripts, tests-and-packaging]
---

# Format and CLI

## Desired state

- Plans live in domain-first directories under `plans/<plan>/` (configurable via `Plan root:`), with finished plans deleted in git rather than archived.
- Each node uses a closed 6-field YAML frontmatter (`state`, `needs`, `touches`, `observed-commit`, `id`, `superseded-by`), a `# Title` heading, and inline `## Observed state`, `## Desired state`, and `## Transition` sections.
- Node IDs are scoped to `<plan>` (`<slug>` within a plan, `<plan>/<slug>` across plans), with directories-first indexing enforced by `plans check`.
- The Nix-packaged Babashka `plans` CLI provides `check`, `ready`, `status`, and `graph` with zero runtime downloads, and `plans-check-hook` parses `plans check --json`.
