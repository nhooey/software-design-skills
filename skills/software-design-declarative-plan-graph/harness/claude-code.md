# Claude Code harness integration

## Post-edit hook

`scripts/plans-check-hook.sh` (packaged as `plans-check-hook`) runs `plans check --json` automatically after node edits, skips `README.md`, `_1-decisions.md`, and `_data/`, and never blocks edits.

## Your preferences

!`cat "$(dirname "${CLAUDE_SKILL_DIR}")/software-design-declarative-plan-graph.preferences.md" "${CLAUDE_PROJECT_DIR}/.agents/skills/software-design-declarative-plan-graph.preferences.md" 2>/dev/null || true`

If your environment does not execute the line above, read `software-design-declarative-plan-graph.preferences.md` beside this skill folder and `.agents/skills/software-design-declarative-plan-graph.preferences.md` in the project (project overrides user, user overrides `- Plan root: plans`).
