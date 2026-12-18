#!/bin/sh
# Thin PostToolUse (Write|Edit) hook shim: delegates to `plans-check-hook`
# when on PATH, or falls back to `plans check` via `PLANS_BIN` or `plans`
# on PATH. Never blocks edits and exits 0 quietly when neither tool is
# available or the project has no configured plan root.

set -eu

if command -v plans-check-hook >/dev/null 2>&1; then
	exec plans-check-hook "$@"
fi

if [ -n "${PLANS_BIN:-}" ]; then
	[ -x "$PLANS_BIN" ] || exit 0
	plans_bin=$PLANS_BIN
elif command -v plans >/dev/null 2>&1; then
	plans_bin=$(command -v plans)
else
	exit 0
fi

project_dir=${CLAUDE_PROJECT_DIR:-$PWD}
if [ ! -d "$project_dir/plans" ] &&
	[ ! -d "$project_dir/agents/plans" ] &&
	[ ! -f "$project_dir/.agents/skills/software-design-declarative-plan-graph.preferences.md" ]; then
	exit 0
fi

cat >/dev/null || true
"$plans_bin" -C "$project_dir" check || true
exit 0
