# software-design-declarative-plan-graph

An agent skill for modeling project plans as domain-first nested trees of Markdown nodes under `plans/`.

## What it provides

- `SKILL.md`: the declarative plan-graph methodology using domain-first directories, inline `## Observed state` / `## Desired state` / `## Transition` sections, and a minimal 6-field frontmatter schema.
- `scripts/plans-check-hook.sh`: thin POSIX `sh` post-edit hook shim delegating to `plans-check-hook` or `plans` (exits `0` quietly when absent).

Install the standalone `plans` CLI and `plans-check-hook` from [`github:nhooey/declarative-plans`](https://github.com/nhooey/declarative-plans).

## Usage

```bash
plans [-C <dir>] check  [plan] [--plans plans] [--json] [--stale]
plans [-C <dir>] ready  [plan] [--plans plans] [--json]
plans [-C <dir>] status [plan] [--open] [--stale] [--plans plans] [--json]
plans [-C <dir>] graph  [plan] [--plans plans] [--format mermaid|dot]
```
