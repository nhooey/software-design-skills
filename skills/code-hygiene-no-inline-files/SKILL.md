---
name: code-hygiene-no-inline-files
description: Keep text that is a file in its own right, such as a script, a JSON, YAML or TOML document, a jq program, a flake.nix or a git hook, in a file with its extension and include it, never as a string or heredoc inside Nix, Clojure, Python or shell code. Use when writing or reviewing code that embeds one.
---

# No inline files

_Text that is a file in its own right lives in a file with its extension and is included, so its language's formatter, linter and highlighting see it._

- Values the file needs come in as arguments, environment variables or attributes. A file read by Nix's `builtins.readFile` is never interpolated, so `${…}` can't live in it: pass a derivation attribute, which the builder sees as `$name`, or `writeShellApplication`'s `runtimeEnv`.
- A git hook is a file under `hooks/`, enabled with `git config core.hooksPath hooks`, never written into `.git/hooks/` by a heredoc.
- A string is fine for text a test builds from data or corrupts on purpose, a lexer's fragments and one-line values.

## Your preferences

!`cat "$(dirname "${CLAUDE_SKILL_DIR}")/code-hygiene-no-inline-files.preferences.md" "${CLAUDE_PROJECT_DIR}/.agents/skills/code-hygiene-no-inline-files.preferences.md" 2>/dev/null || true`

If your agent doesn't run the line above, read these files yourself if they
exist: `code-hygiene-no-inline-files.preferences.md` next to this skill's folder, then
`.agents/skills/code-hygiene-no-inline-files.preferences.md` in the project. A project's
file overrides the user's, and the user's overrides this skill's defaults.

## Related skills

When one of these applies and it's in your skill listing, load it
without asking. If it isn't in your listing, tell the user which skill is
missing and ask whether to install it from the same collection this skill
came from; don't apply it from memory.

- `design-hygiene-parsers-over-regular-expressions`: text a program writes comes from a serializer, never a string template.
- `coding-agent-scratchpad-scripts`: an agent's one-off command, run inline in one tool call rather than kept in a project file.
- `shell-hygiene-commands-as-cli-tools`: a script people run becomes a documented, tested command.
- `coding-agent-skill-references`: the preferences files this skill reads.
