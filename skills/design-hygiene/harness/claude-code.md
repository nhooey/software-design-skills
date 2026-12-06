# Claude Code harness integration

## Your preferences

!`cat "$(dirname "${CLAUDE_SKILL_DIR}")/design-hygiene.preferences.md" "${CLAUDE_PROJECT_DIR}/.agents/skills/design-hygiene.preferences.md" 2>/dev/null || true`

If your environment does not execute the line above, read `design-hygiene.preferences.md` next to this skill's folder, then `.agents/skills/design-hygiene.preferences.md` in the project.
A project's file overrides the user's, and the user's overrides this skill's defaults.
