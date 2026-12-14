# Reuse and sustainability ladder

Work down the reuse ladder from highest to lowest long-term sustainability before writing anything bespoke, verify every tier with live research rather than model memory, and disclose any fallback to a lower tier explicitly.

Skip this ladder only for tiny local edits such as typos, renames, or trivial formatting changes.

## The 5-tier ladder

Stop at the highest tier that cleanly fits the requirements across every domain:

| Tier | Sustainability level           | Software / Code                                                                                              | Config / OS / Nix                                                                                     | Skills / Workflows                                                                          |
| ---- | ------------------------------ | ------------------------------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------- |
| 1    | **Native / built-in**          | Language standard library or built-in subcommands of the tool already in use                                 | Upstream OS, NixOS, `nix-darwin`, or Home Manager module option, or the tool's native config format   | Existing installed skill or reference file                                                  |
| 2    | **Existing local / estate**    | Existing function, helper, internal CLI, or package in the current repository or sibling estate repositories | Existing shared module, flake overlay, or reusable configuration in the local estate                  | Extending or refining an existing skill or reference file in place                          |
| 3    | **Factor out shared unit**     | Extract a shared function, library module, or internal package across this and similar call sites            | Extract a shared Nix module, option set, or flake input across hosts or projects                      | Extract a shared reference document or common workflow step across related skills           |
| 4    | **Third-party / external**     | Maintained external library or CLI tool pulled through Nix or the language's package ecosystem               | Maintained third-party Nix module, flake, or CLI tool                                                 | Maintained upstream or community skill                                                      |
| 5    | **Bespoke code (last resort)** | Custom implementation or script written only after live research rules out Tiers 1–4                         | Custom module, activation script, or glue config written only after live research rules out Tiers 1–4 | Brand-new standalone skill or workflow written only after live research rules out Tiers 1–4 |

Apply **Take → Borrow → Build** at Tier 4 and Tier 5 so any bespoke code covers only the verified gap rather than duplicating solved logic.

## Live research, not model memory

Never claim that an option, built-in, module, library, or skill does not exist based on training data alone.
Scale live verification to the size of the task before stepping down a tier:

- **Current repository and local estate (Tiers 2–3):** search tracked files and sibling checkouts with `rg` before introducing parallel helpers, modules, or skills.
- **Installed tools and built-ins (Tier 1):** inspect `<tool> --help`, `man <tool>`, subcommand help, and the language standard library documentation rather than assuming a flag or subcommand is missing.
- **Packages and Nix options (Tiers 1 and 4):** run `nix search` or query the module option tree for nixpkgs, NixOS, `nix-darwin`, and Home Manager options before writing custom wrappers or glue.
- **External ecosystems (Tier 4):** check package registries, upstream repositories, and documentation on the web; evaluate candidates by code fit, maintenance health, and license rather than star counts.

When a brief asks for a bespoke implementation and live research finds a higher-tier fit, report the fit to the brief's author before departing from it.

## Explicit compromise disclosure

Whenever a task falls back to a lower-sustainability tier (especially Tier 5 bespoke code or an unfactored workaround), never take the fallback silently.
State the fallback explicitly in the decision, review summary, or commit message:

- **What was researched:** name the concrete built-ins, local units, packages, modules, or upstream candidates checked during live research.
- **Why higher tiers did not fit:** give the specific missing capability, incompatibility, or constraint for each candidate ruled out.
- **What compromise is taken:** describe the lower-tier fallback, its maintenance surface, and whether it stays ephemeral behind a clean interface or spreads across files or contracts.

When the fallback is a lasting stopgap rather than the desired end state, put the trade-off to the user and record the accepted compromise as a `state: proposed` plan node following [ideal-then-compromise.md](ideal-then-compromise.md).
