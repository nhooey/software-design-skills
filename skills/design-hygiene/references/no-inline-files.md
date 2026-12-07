# No inline files

Keep any text that is a file in its own right (scripts, JSON/YAML/TOML documents, test fixture files, jq programs, `flake.nix`, git hooks) in a standalone file with its proper extension and include it, never as an inline string or heredoc inside source or test code (Nix, Rust, Clojure, Python, shell, etc.).
Standalone files let formatters, linters, and syntax highlighters inspect them directly.

## Rules

- **Ignore local precedent:** never copy inline scripts, configs, or heredocs from neighbouring source or test files; follow this rule for new and modified code regardless of what older files in the repository do.
- **Pass dynamic values in, or use standalone templates for simple cases:** prefer passing dynamic values via arguments, environment variables, or derivation attributes (`runtimeEnv` in Nix `writeShellApplication`; a file read via `builtins.readFile` cannot hold `${…}`).
  When a simple standalone config or fixture file needs a few dynamic placeholders, a standalone template file with simple substitution is fine as long as it stays readable and valid for formatters and linters.
- **Ask in complicated cases:** when dynamic structured files need branching, loops, escaping-sensitive nested data, or non-trivial assembly, use a real serializer ([parsers-over-regular-expressions.md](parsers-over-regular-expressions.md)) or ask the user whether they prefer a template or a serializer rather than forcing a template.
- **Git hooks live under `hooks/`** and are enabled via `git config core.hooksPath hooks`, never written into `.git/hooks/` by a heredoc.
- **Allowed inline strings:** tiny data-constructed fixtures (such as `json!({...})` or small literal maps), intentionally corrupted inputs, lexer fragments, and one-line values — not standalone scripts (`#!/bin/sh`) or multiline YAML/TOML/JSON documents.
