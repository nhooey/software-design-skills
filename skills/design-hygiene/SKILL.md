---
name: design-hygiene
description: Load for architecture, new subcommands, language choice, config defaults, parsing, data-driven dispatch, or refactoring; not for prose or git.
---

# Design hygiene

Local rules for software architecture, language selection, configuration, structured-text parsing, naming, refactoring, and code layout.
Load the matching reference file below for the decision at hand rather than relying on defaults from training data.

## Topics

| Topic                                                                                            | Load when                                                                                                            |
| ------------------------------------------------------------------------------------------------ | -------------------------------------------------------------------------------------------------------------------- |
| [Language choice](references/language-choice.md)                                                 | Picking a language, runtime, or dependency, or about to reach for Python, JS, or bash by habit                       |
| [Shipped defaults](references/shipped-defaults.md)                                               | Designing or reviewing application configuration, layers, merge rules, or format choice                              |
| [Declarative reconciliation](references/declarative-reconciliation.md)                           | Building or reviewing sync, restore, or apply tools that reconcile desired vs observed state                         |
| [Reuse and sustainability ladder](references/reuse-and-sustainability-ladder.md)                 | Deciding whether to reuse built-ins, local/shared units, third-party tools, or write bespoke code, config, or skills |
| [Ideal, then compromise](references/ideal-then-compromise.md)                                    | Designing a feature or working around a missing library, tool limit, or legacy interface                             |
| [Upstream workaround retirement canaries](references/upstream-workaround-retirement-canaries.md) | Adding or reviewing a workaround for an upstream tool, runtime, or library bug                                       |
| [Find implicit models](references/find-implicit-models.md)                                       | Untangling flag soup, duplicated state, unbounded queues, unsupervised tasks, or protocol bugs                       |
| [Data over control flow](references/data-over-control-flow.md)                                   | Writing or reviewing 3+ similar predicate branches, parallel arrays, or repeated key sets                            |
| [Parsers over regular expressions](references/parsers-over-regular-expressions.md)               | Reading, editing, or writing YAML, JSON, TOML, Markdown, HTML, shell, Nix, CSV, or CLI output                        |
| [Names from precedent](references/names-from-precedent.md)                                       | Naming a tool, command, flag, config key, file, package, function, type, or concept                                  |
| [Refactoring and prefactoring](references/refactoring-and-prefactoring.md)                       | Starting a change or plan node, or reviewing a commit that mixes refactoring with behaviour                          |
| [No inline files](references/no-inline-files.md)                                                 | Embedding a script, config document, test fixture file, jq program, flake, or git hook inside source or test code    |
| [Line breaks for reading](references/line-breaks-for-reading.md)                                 | Formatting multiline lists, calls, structs, conditions, config lists, or formatter rules                             |

## Core local invariants

- **Functional-first language choice:** Nix for config/packaging, Babashka for scripts/glue, Clojure/OCaml/Haskell/Gleam/Elixir for apps and services, Rust for systems, Swift for Apple platforms, POSIX `sh` for hot-path hand-offs, and stdlib Python 3.9 only for portable no-Nix ports.
- **Pure functional core, thin effectful shell:** immutable data, expressions over statements, errors as values in the core, and pinned Nix dependencies.
- **One complete shipped defaults file:** no defaults in code; sparse user overrides merge maps recursively and replace lists whole; named collections split into alias-keyed definitions and ordered uses without `enabled` keys.
- **Data over control flow:** fold 3+ repeated-predicate branches, switch/if-else dispatch chains, parallel arrays, or repeated key sets into one immutable map, registry, or ordered table queried by a small lookup function with an explicit fallback; keep exhaustive `match`/`switch` on closed enums and 2–3 distinct-behaviour branches as control flow.
- **Parsers over regex:** parse structured formats and machine-readable CLI output with a real parser and write them with a serializer.
- **No inline files:** keep scripts, configs, test fixture files, and hooks in standalone files with proper extensions and include them, ignoring local inline-file precedent; use standalone templates for simple dynamic cases and ask the user or use a serializer for complicated ones.
- **Reuse ladder & researched compromises:** work down the 5-tier ladder (native/built-in → existing local/estate → factor out shared unit → third-party/external → bespoke last resort) across code, config, and skills using live research rather than model memory, and disclose what was checked and why higher tiers failed whenever falling back.
- **Ideal first, recorded compromises:** design the ideal end state first, put each shortcut to the user as a decision, and record accepted compromises as proposed plan nodes with only an ID pointer comment in code.
- **Upstream workaround retirement canaries:** pair every verified upstream bug workaround with a 3-state canary probe (`0` still-broken, `1` fixed, `2` inconclusive) wired into `nix flake check` when sandbox-safe or an opt-in `tools/check-<upstream>-workarounds` script when host-dependent.
- **Prefactoring in its own commit:** keep behaviour and tests unchanged in preparatory refactorings, following the project's `Refactor when` preference.

## Preferences

Read `design-hygiene.preferences.md` next to this skill folder and `.agents/skills/design-hygiene.preferences.md` in the project (project overrides user, user overrides defaults).
For Claude Code inline preference loading, see [harness/claude-code.md](harness/claude-code.md).
Topic-specific preference keys and defaults live in their reference files (`language-choice.md`, `shipped-defaults.md`, `find-implicit-models.md`, `parsers-over-regular-expressions.md`, `refactoring-and-prefactoring.md`).

## Worked examples

For multi-step worked examples (shipped-defaults YAML/JSONC layout, missing-library compromise node, lifecycle evidence table, and reconciliation case study), see [model-tiers/standard.md](model-tiers/standard.md).

## Related skills

When one of these applies and it is in your skill listing, load it without asking.
If it is not in your listing, tell the user which skill is missing and ask whether to install it rather than applying it from memory.

- `software-design-declarative-plan-graph`: domain-first Markdown plan trees under `plans/` validated by the `plans` CLI.
- `nix-flakes`: pinning toolchains, dependencies, and treefmt in a flake.
- `python-hygiene-functional-style`: functional style and standard-library tier for portable Python ports.
- `shell-hygiene`: turning repeated shell scripts into documented, tested commands, and reading secrets via SecretSpec instead of config files.
- `writing-hygiene`: `key: old → new` delta notation, timeless snapshots, one-item-per-line prose lists, and comparison tables.
- `coding-agent-workflows`: asking compromise and refactoring-trigger decisions via the structured-question tool.
- `git-hygiene-and-workflows`: naming branches (changes rather than things).
