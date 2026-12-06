# software-design-declarative-plan-graph

A skill and Nix-packaged Babashka CLI (`plans`) for modeling project plans as domain-first nested trees of Markdown nodes under `plans/`.

## What it provides

- `SKILL.md`: the declarative plan-graph methodology using domain-first directories, inline `## Observed state` / `## Desired state` / `## Transition` sections, and a minimal 6-field frontmatter schema.
- `scripts/plans.clj`: Babashka CLI supporting `check`, `ready`, `status`, and `graph` (with `--json`, `--stale`, `--open`, and `--format mermaid|dot`).
- `scripts/plans_check_hook.clj` and `scripts/plans-check-hook.sh`: self-contained post-edit hook wrapper invoking `plans check --json`.
- `tests/`: Babashka unit and hook integration tests.

## Usage

```bash
plans [-C <dir>] check  [plan] [--plans plans] [--json] [--stale]
plans [-C <dir>] ready  [plan] [--plans plans] [--json]
plans [-C <dir>] status [plan] [--open] [--stale] [--plans plans] [--json]
plans [-C <dir>] graph  [plan] [--plans plans] [--format mermaid|dot]
```
