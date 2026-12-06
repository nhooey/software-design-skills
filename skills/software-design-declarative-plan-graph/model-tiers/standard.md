---
tier: standard
min-era: 2024
---

# Worked example

Example L3 leaf node (`plans/Standalone plans CLI/01 Plan CLI validation.md`) demonstrating frontmatter and inline sections:

```markdown
---
state: approved
needs: [schema-design]
touches: [scripts/plans.clj]
observed-commit: 3961067
---

# Plan CLI validation

## Observed state

Frontmatter lacks lifecycle checks and fractal overview validation.

## Desired state

- `plans check` enforces the closed 6-field schema, pure-goal invariants, and lifecycle rules.

## Transition

- Update the schema and validation checks in `scripts/plans.clj`.
```
