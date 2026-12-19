# software-design-skills

Agent skills for how software is designed, in any language, packaged as a Nix flake.

Each skill names the design rules an application should follow, when they apply, and how to verify they hold.
They cover what software does for its users, such as how it reads configuration and models state, rather than how a coding agent operates, which `coding-agent-skills` covers.

Each skill is a self-contained directory under [`skills/`](skills/) with a `SKILL.md` that an agent loads on demand.
Skills are built by [`agent-skills-nix`](https://github.com/nhooey/agent-skills-nix).

## Skills

| Skill                                                                                              | What it does                                                                                                                                                                                                                                                                                                                                                                                     |
| -------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| [`design-hygiene`](skills/design-hygiene/SKILL.md)                                                 | Router skill with on-demand topic references for functional-first language choice, complete shipped defaults with sparse overrides, declarative reconciliation, ideal-then-compromise decisions, upstream workaround retirement canaries, implicit model discovery, data over control flow, parsers over regex, precedent-based naming, prefactoring, no inline files, and readable line breaks. |
| [`software-design-acl-policy`](skills/software-design-acl-policy/SKILL.md)                         | Design authorization policies with dual-side role/tag virtualization, fail-closed default-deny additive grants, separated `tagOwners` delegation, unified transport and application capabilities, and source provenance in [`CITATIONS.md`](skills/software-design-acl-policy/CITATIONS.md).                                                                                                   |
| [`software-design-declarative-plan-graph`](skills/software-design-declarative-plan-graph/SKILL.md) | Model project plans as a domain-first tree of Markdown nodes under `plans/` with four-layer progressive disclosure, implementation-type lenses, inline observed/desired/transition sections, optional `plans` CLI validation, and source provenance in [`CITATIONS.md`](skills/software-design-declarative-plan-graph/CITATIONS.md). |
| [`software-design-group-by-precedence`](skills/software-design-group-by-precedence/SKILL.md)       | Design grouped tables, trees, and lists with composable facet precedence bars, zero-layout-shift pill controls, click-stable arrival ordering, automatic column hiding, and a pure projection shared across GUI and TUI renderers.                                                                                                                                                               |
| [`software-design-test-intermediate-representations`](skills/software-design-test-intermediate-representations/SKILL.md) | Design and audit test suites around pure, typed intermediate representations and humble renderers, avoiding brittle string-equality and bloated snapshot tests, with source provenance in [`CITATIONS.md`](skills/software-design-test-intermediate-representations/CITATIONS.md). |

## Install

```bash
# Preview what installing every skill would change, without writing anything
nix run github:nhooey/software-design-skills#preview

# Install all skills into the agent's skill directory
nix run github:nhooey/software-design-skills#install
```

Package outputs:

- `agent-skills-nhooey-software-design-all` — the aggregate of every skill (also `default`)
- `agent-skill-nhooey-design-hygiene`
- `agent-skill-nhooey-software-design-acl-policy`
- `agent-skill-nhooey-software-design-declarative-plan-graph`
- `agent-skill-nhooey-software-design-group-by-precedence`
- `agent-skill-nhooey-software-design-test-intermediate-representations`

The standalone `plans` CLI and `plans-check-hook` live in [`github:nhooey/declarative-plans`](https://github.com/nhooey/declarative-plans).

## Development

Enter the dev shell with `nix develop`; `menu` lists its commands, each with a one-line help:

- `check`: `nix flake check`, the treefmt check and the bats suite.
- `fmt`: nixfmt over `*.nix`, prettier over `*.md` and `*.yaml`, shfmt and shellcheck over `*.sh`.
- `design-skills test`: the bats suite under `tests/` alone.
- `design-skills list`: the skills under `skills/`.
- `design-skills update-locks [SKILL...]`: each skill's own `flake.lock`.
- `update-flake`: update the root `flake.lock`.
