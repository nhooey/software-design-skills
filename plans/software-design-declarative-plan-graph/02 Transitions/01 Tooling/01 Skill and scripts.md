---
title: Skill and scripts
state: proposed
kind: transition
part-of: format-and-cli
touches:
  [
    skills/software-design-declarative-plan-graph/SKILL.md,
    skills/software-design-declarative-plan-graph/README.md,
    skills/software-design-declarative-plan-graph/flake.nix,
    skills/software-design-declarative-plan-graph/scripts/plans.clj,
    skills/software-design-declarative-plan-graph/scripts/plans_check_hook.clj,
    skills/software-design-declarative-reconciliation/SKILL.md,
  ]
---

# Skill and scripts

Create `skills/software-design-declarative-plan-graph/` with the audience-neutral skill documentation, bidirectional cross-skill references, per-skill flake, and Babashka scripts.

## Preconditions

- `software-design-skills` builds cleanly on its default branch with `nix flake check`.
- `skills/software-design-declarative-reconciliation/SKILL.md` exists and declares a `Related skills` section.

## Transition

### Skill documentation and cross-references

- Author `skills/software-design-declarative-plan-graph/SKILL.md` with `name: software-design-declarative-plan-graph` and an audience-neutral, harness-independent plan-storage rule using `plans/` as the default plan root (configurable via `Plan root:` in `.agents/skills/software-design-declarative-plan-graph.preferences.md`).
- Document the declarative State (`{Observed, Desired}`) vs. State Transitions model and top-level role layout (`00 Observed state/` [optional], `01 Desired state/`, `02 Transitions/`), supporting strictly `kind: desired-state`, `kind: observed-state` (with required `observed-at` ISO date or timestamp and `observed-commit` SHA whenever a git commit is available), and idempotent `kind: transition` (**Preconditions** → **Transition** → **Postconditions**) in the single canonical nested tree layout.
- Document the core layout and authoring rules in `SKILL.md`:
  - Canonical paths with frontmatter `state:` as the sole source of truth.
  - One orthogonal concern per node.
  - Signpost naming (short 2–4 word topic labels that distinguish siblings without repeating ancestor words or using comma lists).
  - Directories-first indexing (enforced by `plans check`).
  - Separation between authored per-directory `readme.md` overviews and derived `plans status` trees.
- Link related skills in `skills/software-design-declarative-plan-graph/SKILL.md`:
  - `software-design-declarative-reconciliation`
  - `writing-hygiene-declarative-statements`
  - `writing-hygiene-headings-as-outline`
  - `writing-hygiene-prose-to-lists`
  - `writing-hygiene-tables-for-comparison`
  - `writing-hygiene-progressive-disclosure`
  - `design-hygiene-language-choice`
  - `clojure-hygiene-functional-core`
- Update `skills/software-design-declarative-reconciliation/SKILL.md`'s `Related skills` section to reference `software-design-declarative-plan-graph`.
- Point the preferences section to `software-design-declarative-plan-graph.preferences.md` beside the skill folder and under `.agents/skills/` in the project.
- Add a human-facing `README.md` and per-skill `flake.nix` and `flake.lock` matching the other skills in `software-design-skills`.

### Babashka scripts

- Add `scripts/plans.clj` and a self-contained post-edit hook wrapper (`scripts/plans_check_hook.clj`) in pure functional Babashka invoking `packages.<system>.plans`, with no `:deps` in `bb.edn`, zero runtime downloads, and no Python or `yq-go` dependency.
- Use built-in `babashka.cli`, `clj-yaml.core`, and `babashka.fs` for CLI parsing, YAML frontmatter, and filesystem traversal.
- Use Nix-pinned `metosin/malli` for declarative frontmatter schema validation (strictly accepting `desired-state`, `observed-state`, and `transition`, requiring `observed-at` ISO date/timestamp on `observed-state` and allowing `observed-commit` SHA) and error reporting.
- Use Nix-pinned `com.stuartsierra/dependency` for `needs` DAG topological sorting, cycle detection, and transitive dependency queries.

## Postconditions

- `skills/software-design-declarative-plan-graph/` contains:
  - `SKILL.md`
  - `README.md`
  - `flake.nix`
  - `flake.lock`
  - `scripts/plans.clj`
  - `scripts/plans_check_hook.clj`
- `skills/software-design-declarative-plan-graph/SKILL.md` and `skills/software-design-declarative-reconciliation/SKILL.md` reference each other in `Related skills`.
- `plans check --plans plans` exits `0` and `plans status --plans plans` renders the plan tree cleanly.
- `nix flake check` in `skills/software-design-declarative-plan-graph/` succeeds.
