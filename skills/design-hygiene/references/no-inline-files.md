# No inline files

Keep any text that is a file in its own right (scripts, JSON/YAML/TOML documents, jq programs, `flake.nix`, git hooks) in a standalone file with its proper extension and include it, never as an inline string or heredoc inside Nix, Clojure, Python, or shell code.
Standalone files let formatters, linters, and syntax highlighters inspect them directly.

## Rules

- **Pass dynamic values in, never interpolate the file:** pass arguments, environment variables, or derivation attributes (`runtimeEnv` in Nix `writeShellApplication`; a file read via `builtins.readFile` cannot hold `${…}`).
- **Git hooks live under `hooks/`** and are enabled via `git config core.hooksPath hooks`, never written into `.git/hooks/` by a heredoc.
- **Allowed inline strings:** test fixtures constructed from data or intentionally corrupted, lexer fragments, and one-line values.
- **Generated structured files** come from a serializer ([parsers-over-regular-expressions.md](parsers-over-regular-expressions.md)), never a string template.
