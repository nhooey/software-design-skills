# Language choice

Pick the language of every program, library, service, tool, and script by its role and considerations, functional-first, never by popularity or familiarity.
Write every program as a pure functional core inside a thin effectful shell.

## Non-negotiable rules

- **Never pick a language, library, or tool for popularity or familiarity.**
- **When the right choice is unfamiliar, load a skill for it** (or ask the user / propose writing one) instead of falling back to Python, JavaScript, or bash.
- **Stop on habit defaults:** when reaching for Python, JavaScript, or bash out of habit, check the role table first.
- **Never switch languages because a library is missing:** either write the library in its own repo/package, or take a recorded compromise per [ideal-then-compromise.md](ideal-then-compromise.md).

## Suggestions by role

The user's `Languages by role` preference overrides a role's defaults.

| Role                                 | Suggested                         | Shifted by a consideration                                                                 |
| ------------------------------------ | --------------------------------- | ------------------------------------------------------------------------------------------ |
| Configuration and packaging          | Nix                               | Code only where a declaration cannot say it                                                |
| Scripts and glue                     | Babashka                          | Static types: OCaml<br/>JVM libraries: Clojure                                             |
| Applications and CLI tools           | Clojure, OCaml, Haskell           | Start-up: Clojure native, OCaml, Rust<br/>Static types: OCaml, Haskell                     |
| Libraries                            | The language of the code using it | Used from many languages: Rust                                                             |
| Long-running services                | Clojure, Elixir, Gleam            | Concurrency: Elixir, Gleam<br/>Static types: Gleam, Haskell, OCaml<br/>Native binary: Rust |
| Data processing                      | Clojure, Babashka                 | Static types: OCaml, Haskell<br/>Speed: Rust                                               |
| Systems and speed-critical code      | Rust                              | —                                                                                          |
| Apple platforms                      | Swift                             | Logic shared with other platforms: Rust                                                    |
| Hot paths such as git hooks          | POSIX sh, handing off at once     | Real logic: a native binary in Rust, OCaml, or Clojure native                              |
| Portable port for people without Nix | Stdlib Python 3.9                 | Only for programs other people install without Nix, such as skills and plugins             |
| Forced platforms                     | What the platform requires        | Claude Code mods: TypeScript<br/>.NET: F#<br/>JVM frameworks such as Spark: Scala          |

"Clojure native" is Clojure compiled to a native binary through GraalVM and `clj-nix`.

- **Hot paths:** use POSIX `sh` only where interpreter start-up costs too much (git hooks, hook shims); turn bash beyond small glue into a named tool (`shell-hygiene`).
- **Babashka dependencies:** pin all dependencies through Nix with zero runtime downloads, so `bb.edn` holds no `:deps`.
- **Portable port (stdlib Python 3.9):** write in functional style (`python-hygiene-functional-style`), calling only ubiquitous shell tools (`jq`, `git`, `curl`, POSIX `sed`, `awk`, `grep`, `find`, `sort`) and never tools most people must install (`cmark-gfm`, `shfmt`).
  Only for software installed by others without Nix; software that ships through Nix uses the other roles.
- **Programs that get ported:** write a small/simple portable program once in functional-style stdlib Python; for larger programs, structure the primary implementation for piece-by-piece porting and back equivalence with shared test cases covering edge cases and errors.

## Libraries and style

- **Use language libraries over shelling out** for structured formats (Markdown, JSON, TOML, shell syntax); parse with parsers per [parsers-over-regular-expressions.md](parsers-over-regular-expressions.md).
  Shelling out is fine in shell glue, dev-shell commands, and Nix where orchestrating tools is the job.
- **Pure functional core, thin effectful shell:** immutable data, expressions over statements, errors as values in the core, imperative code only in a measured inner loop behind a pure interface.
- **Typed data and declared interfaces** (schemas, command specs) over ad hoc string handling.
- **Checkable rules become programs, hooks, or tests**, not advice.
- **Pin toolchains and dependencies through Nix** (`nix-flakes`).

## Preferences

In `design-hygiene.preferences.md`:

```markdown
- Languages by role: none
```

`Languages by role` maps role names from the table above to ordered language lists (for example, `Scripts and glue: Babashka, OCaml; Long-running services: Elixir`), replacing only the named roles.
