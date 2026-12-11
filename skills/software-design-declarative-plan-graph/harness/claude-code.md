# Claude Code harness integration

## Post-edit hook

`scripts/plans-check-hook.sh` is a thin POSIX shim that delegates to `plans-check-hook` (from `github:nhooey/declarative-plans`) or `plans` (`PLANS_BIN` or `PATH`) after node edits, never blocks edits, and exits `0` quietly when neither tool is installed.

## Your preferences

!`cat "$(dirname "${CLAUDE_SKILL_DIR}")/software-design-declarative-plan-graph.preferences.md" "${CLAUDE_PROJECT_DIR}/.agents/skills/software-design-declarative-plan-graph.preferences.md" 2>/dev/null || true`

If your environment does not execute the line above, read `software-design-declarative-plan-graph.preferences.md` beside this skill folder and `.agents/skills/software-design-declarative-plan-graph.preferences.md` in the project (project overrides user, user overrides `- Plan root: plans`).
