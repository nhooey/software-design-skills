---
tier: standard
min-era: 2024
---

# Worked examples

Concrete examples supplementing the rules in `references/`.

## Shipped defaults: definitions and uses

A shipped defaults file defining `rows` by alias and referencing them in an ordered-map use (`band`) and a plain-list use (`footer`):

```yaml
# Definitions: each row's own settings, merged key by key.
rows:
  cpu:
    label: CPU
    format: percent
  memory:
    label: Memory
    format: bytes
  disk:
    label: Disk
    format: bytes

# A use as an ordered map: the rows shown in the band, in order, each
# with settings for the band only. A layer that sets `band` replaces it
# whole, and stops following rows added to it by later defaults.
band:
  cpu:
    width: 12
  memory:

# A use as a plain list: the rows shown in the footer, in order. A layer
# that sets `footer` replaces it whole. Also available: memory.
footer:
  - disk
  - cpu
```

A sparse user override that changes memory formatting and drops `cpu` from the footer:

```yaml
rows:
  memory:
    format: percent
footer:
  - disk
```

In JSONC the shape is the same: `"band": { "cpu": { "width": 12 }, "memory": null }` for the ordered map (`{}` serving as well as `null` for no use-specific settings), and `"footer": ["disk", "cpu"]` for the list.

## Ideal, then compromise: missing library

When presenting a missing-library compromise as a Decide item:

```text
1. **Read TOML in the release tool with a TOML library, or with a stopgap**
   No TOML library for Babashka is packaged in Nix here; the release tool reads `release.toml`.
   🔘 A. **Stopgap now, ideal recorded**: read `release.toml` through `taplo get -o json`, and add plan node `write-babashka-toml-library`
      ➕ the release tool ships today, and the stopgap sits behind one function the library later replaces.
      ➖ the tool needs `taplo` on its path until the library lands.
   🔘 B. **Ideal now**: write a Babashka TOML library in its own repository, packaged in Nix, then the release tool on it
      ➕ every Babashka program here reads TOML properly, with nothing to remove later.
      ➖ a day or more before the release tool ships.
```

The recorded proposed plan node:

```markdown
---
title: Write a Babashka TOML library
state: proposed
kind: implementation
part-of: release-tool-reads-its-config
touches: [src/release/config.clj]
---

# Write a Babashka TOML library

## The ideal

Babashka programs read and write TOML with a library in its own
repository, packaged in Nix, and the release tool reads
`release.toml` through it.

## Done instead

`release.config/read-config` runs `taplo get -o json` on `release.toml` and
parses the JSON, so the release tool needs `taplo` on its path.

## Done when

`release.config/read-config` calls the library, `taplo` is gone from the
release tool's runtime inputs, and no comment names this node.
```

The pointer comment in code (only the node ID, never prose or dates):

```clojure
;; Compromise: plan node write-babashka-toml-library
(defn read-config [path] ...)
```

## Implicit model: lifecycle evidence table

Derive reachable states from write sites, recording `file:line` evidence for every transition:

| From         | Event         | To           | Evidence                             |
| ------------ | ------------- | ------------ | ------------------------------------ |
| disconnected | `connect()`   | connecting   | `Conn.swift:41` sets `isConnecting`  |
| connecting   | socket opened | unidentified | `Conn.swift:88` sets `isConnected`   |
| unidentified | `identify` ok | ready        | `Conn.swift:120` sets `isIdentified` |

## Declarative reconciliation: plugin architecture case study

`browsicle`'s `docs/plugin-architecture.md` applies declarative reconciliation to desktop and session state across plugins:

- §2, principles 5 and 6: capabilities declared up front, and ambiguity reported rather than guessed.
- §6.2: the operations `observe`, `plan`, `apply`, and `verify`, with `apply` idempotent.
- §9.1: the diff by permanent identity.
- §9.2: the plan as a dependency graph, joined from what each operation needs and creates.
- §9.3: applying in dependency order, observing again after each operation, failures skipping only their dependants.
- §10.2: inherited preferences shown with their effective value and its source, provenance in a user interface.
- §10.3: closing and opening as plans, previewed as a diff.
- §11, Testing: a conformance suite checking that capture, close, apply, and observe give an equal node, and that `apply` is idempotent.
