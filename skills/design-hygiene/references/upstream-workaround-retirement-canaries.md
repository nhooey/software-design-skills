# Upstream workaround retirement canaries

Whenever a repository adds a workaround for a verified upstream tool, runtime, or library bug, pair it with a small self-contained retirement canary probe (`tools/check-<upstream>-workarounds` or a dedicated test) so the workaround is flagged for removal as soon as the upstream bug is fixed.

## Core rule

- **Test the unworked-around behavior directly:** exercise the upstream tool, runtime, or library in isolation without the repository's workaround in the path, against the currently installed upstream version.
- **Pair every workaround with a probe in the same commit:** a workaround without a retirement canary silently outlives the bug it was written for.
- **Name the deletion surface in the probe:** when the probe detects a fix, print the installed upstream version and the exact workaround files, functions, or symbols to delete.
- **Retire both together:** when a canary reports `fixed`, remove the workaround and its canary in the same change, and close any linked compromise plan node ([ideal-then-compromise.md](ideal-then-compromise.md)).

## Three-state exit contract

Every canary probe uses a consistent 3-state exit contract so callers can distinguish a live bug, a confirmed fix, and an environment problem:

| Exit code | State          | Meaning                                                                  | Required action                                                                            |
| --------- | -------------- | ------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------ |
| `0`       | `still-broken` | Upstream bug still reproduces against the installed version              | Keep the workaround; check passes                                                          |
| `1`       | `fixed`        | Upstream bug no longer reproduces against the installed version          | Print the upstream version and exact workaround files/symbols to delete; fail the check    |
| `2`       | `inconclusive` | Missing binary, missing auth, network failure, or unexpected probe error | Do not treat as fixed; report the diagnostic reason without triggering workaround deletion |

When a single probe script checks multiple workarounds for the same upstream tool, report each workaround's state (`still-broken`, `fixed`, or `inconclusive`) in a summary table and return `1` if any workaround is `fixed`, else `2` if any is `inconclusive`, else `0`.

## Execution tier split

Place each canary in the execution tier that matches its runtime requirements so deterministic checks run automatically while host-dependent checks never break sandboxed builds:

| Tier                        | When to use                                                                       | Where to wire it                                                                   | When it runs                                        |
| --------------------------- | --------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------- | --------------------------------------------------- |
| Sandbox-safe, deterministic | Probe runs offline using only pinned inputs and temp directories                  | Directly inside `nix flake check` or the repository's CI test suite                | Automatically on every commit and dependency bump   |
| Host-binary, OAuth, network | Probe needs an unpinned host binary, live credentials, PTY/GUI, or network access | Opt-in flake app or `tools/check-<upstream>-workarounds` script outside the checks | On demand during upstream upgrades and tool updates |

## Concrete examples

| Repository      | Probe path                                        | Execution tier   | Upstream bug probed                                                                           |
| --------------- | ------------------------------------------------- | ---------------- | --------------------------------------------------------------------------------------------- |
| `nix-flakes`    | `scripts/check-symlinked-parent-path-flakeref.sh` | Sandbox-safe     | Nix `path:` flakeref resolution failing when a parent directory is a symlink                  |
| `agentelegraph` | `tools/check-agy-workarounds`                     | Host-binary/live | `agy` `/exit` PTY shutdown hang (PTY watcher workaround) and turn-1 MCP-ready race (injector) |

## Authoring checklist

- **Pin the probe scope:** keep each probe focused on the minimal reproduction of the upstream bug so unrelated regressions surface as `2` (`inconclusive`) rather than a false `1` (`fixed`).
- **Avoid mutating user state:** run probes against temporary directories, throwaway configs, or ephemeral sessions and clean up on exit.
- **Record the upstream version:** print the detected tool or library version in every outcome so upgrade logs show when a bug was last confirmed broken and when it first passed.
