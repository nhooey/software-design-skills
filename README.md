# software-design-skills

Agent skills for how software is designed, in any language, packaged as a Nix flake.

Each skill names one design rule an application should follow, when it applies, and how to check that it holds.
They cover what the software does for its users, such as how it reads its configuration, rather than how a coding agent works, which `coding-agent-skills` covers.

Each skill is a self-contained directory under [`skills/`](skills/) with a `SKILL.md` that an agent loads on demand.
Skills are built by [`agent-skills-nix`](https://github.com/nhooey/agent-skills-nix).

## Skills

| Skill                                                                                                                | What it does                                                                                                                                                                                                                                  |
| -------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| [`code-hygiene-line-breaks-for-reading`](skills/code-hygiene-line-breaks-for-reading/SKILL.md)                       | Break lines in code and config for the reader, never to save lines, with exceptions for short plain-name lists, aligned groups and fixed-arity tuples, one-element-per-line config lists and formatter guidance.                              |
| [`code-hygiene-no-inline-files`](skills/code-hygiene-no-inline-files/SKILL.md)                                       | Keep a script, document or program that is a file in its own right in a file with its proper extension, included from the code that uses it, never inlined as a string.                                                                       |
| [`config-hygiene-shipped-defaults`](skills/config-hygiene-shipped-defaults/SKILL.md)                                 | One complete, commented defaults file shipped with the application, and sparse user config merged over it, with layers, merge rules, validation, provenance and per-format trade-offs.                                                        |
| [`design-hygiene-data-over-control-flow`](skills/design-hygiene-data-over-control-flow/SKILL.md)                     | Fold static mappings, classification tiers, status metadata, and uniform dispatch rules into data queried by one small lookup function, with ordered tables for overlapping rules and restraint rules for when control flow wins.             |
| [`design-hygiene-find-implicit-models`](skills/design-hygiene-find-implicit-models/SKILL.md)                         | Find the lifecycles, sources of truth, message protocols, bounds and supervisors a codebase runs without naming them, write each down with evidence, and make one explicit only where that deletes branches, flags or illegal states.         |
| [`design-hygiene-ideal-then-compromise`](skills/design-hygiene-ideal-then-compromise/SKILL.md)                       | Design the ideal with no regard for the status quo, put each compromise that ships sooner to the user as a decision, and record every one taken as a plan node naming the ideal, with only a pointer to it in the code.                       |
| [`design-hygiene-language-choice`](skills/design-hygiene-language-choice/SKILL.md)                                   | Pick the language of any program, library, service, tool or script by its role and the considerations that shift the pick, functional languages first, never by popularity, and write it as a pure functional core in a thin effectful shell. |
| [`design-hygiene-names-from-precedent`](skills/design-hygiene-names-from-precedent/SKILL.md)                         | Before coining a name for a tool, option, file, package or concept, find what the wider ecosystem and the immediate stack already call it, and use that name with its meaning, showing the precedent beside each proposal.                    |
| [`design-hygiene-parsers-over-regular-expressions`](skills/design-hygiene-parsers-over-regular-expressions/SKILL.md) | Read, edit and write structured text with the format's own parser and serializer for the language at hand, never a regular expression, awk or a string template, with a table of parsers per format and checks to enforce it.                 |
| [`design-hygiene-refactoring-and-prefactoring`](skills/design-hygiene-refactoring-and-prefactoring/SKILL.md)         | Refactor at the points the project has chosen, before every change, before plans, when the change is hard, occasionally or only when asked, asking once and saving the answer, never changing behaviour and never in the change's own commit. |
| [`software-design-declarative-plan-graph`](skills/software-design-declarative-plan-graph/SKILL.md)                   | Model project plans as a domain-first tree of Markdown nodes under `plans/` with inline observed state, desired state, and transition sections, validated by the `plans` CLI.                                                                 |
| [`software-design-declarative-reconciliation`](skills/software-design-declarative-reconciliation/SKILL.md)           | Desired state reconciled against observed state, through a semantic diff, a plan of operations with postconditions and an idempotent apply, over state in a normal form.                                                                      |

## Install

```bash
# Preview what installing every skill would change, without writing anything
nix run github:nhooey/software-design-skills#preview

# Install all skills into the agent's skill directory
nix run github:nhooey/software-design-skills#install
```

Package outputs:

- `agent-skills-nhooey-software-design-all` — the aggregate of every skill (also `default`)
- `agent-skill-nhooey-code-hygiene-line-breaks-for-reading`
- `agent-skill-nhooey-code-hygiene-no-inline-files`
- `agent-skill-nhooey-config-hygiene-shipped-defaults`
- `agent-skill-nhooey-design-hygiene-data-over-control-flow`
- `agent-skill-nhooey-design-hygiene-find-implicit-models`
- `agent-skill-nhooey-design-hygiene-ideal-then-compromise`
- `agent-skill-nhooey-design-hygiene-language-choice`
- `agent-skill-nhooey-design-hygiene-names-from-precedent`
- `agent-skill-nhooey-design-hygiene-parsers-over-regular-expressions`
- `agent-skill-nhooey-design-hygiene-refactoring-and-prefactoring`
- `agent-skill-nhooey-software-design-declarative-plan-graph`
- `agent-skill-nhooey-software-design-declarative-reconciliation`
- `plans` — Nix-wrapped Babashka CLI (`plans check`, `plans ready`, `plans status`, `plans graph`) with pinned classpath
- `plans-check-hook` — self-contained post-edit hook wrapper invoking `plans`

## Development

Enter the dev shell with `nix develop`; `menu` lists its commands, each with a one-line help:

- `check`: `nix flake check`, the treefmt check and the bats suite.
- `fmt`: nixfmt over `*.nix`, prettier over `*.md` and `*.yaml`, shfmt and shellcheck over `*.sh`.
- `design-skills test`: the bats suite under `tests/` alone.
- `design-skills list`: the skills under `skills/`.
- `design-skills update-locks [SKILL...]`: each skill's own `flake.lock`.
- `update-flake`, `update-skills-devshell`: the root and dev-shell skill locks.
