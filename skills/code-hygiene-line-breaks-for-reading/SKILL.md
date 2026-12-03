---
name: code-hygiene-line-breaks-for-reading
description: Load before writing or editing parameter lists, calls, structs, conditions, list literals in code, config, manifests, or code examples, or configuring a formatter. Breaks lines for the reader rather than by width or to save lines, with exceptions for short plain-name lists, aligned rows, and fixed-arity tuples, one-element-per-line config lists, and nixfmt, Prettier, Black, and Ruff guidance.
---

# Line breaks for reading

_Break lines in source code, config, manifests, and code examples for the reader, never to save lines or by width; prose is out of scope._

- **One item per line once multiline:** parameters, arguments, fields, list elements, and conditions each get their own line once a group spans lines, with the closing bracket on its own line.
- **Keep on one line when it reads better:** short plain-name lists that read as one phrase (bare enum cases, Nix `{ a, b, ... }:` patterns, `inherit a b;`), aligned rows (matrix rows, test-case tables), and fixed-arity tuples whose positions carry meaning (`[x, y]`, ranges, version triples).
  Once items carry values or parts of their own (such as enum cases with raw values), put one per line.
- **Config and manifest list literals:** put two or more elements one per line regardless of length so diffs, merges, and `git blame` work per element; keep single-element lists on one line (`[ "a" ]`).

## Formatters

A formatter that owns a file has the last word on its layout:

- **nixfmt:** puts 2+ element lists and attribute sets one per line and keeps single-element lists on one line.
- **Prettier:** collapses JSON/JS arrays and YAML flow sequences (including in `json`/`yaml`/`js` Markdown fences) when they fit print width, while keeping YAML block sequences and newline-opened objects expanded.
  Preserve layout with YAML block sequences, `// prettier-ignore`, `# prettier-ignore`, `<!-- prettier-ignore -->`, or excluding `.json`.
- **Black and Ruff:** keep a collection, call, or signature one item per line when it ends with a trailing comma (magic trailing comma), and join it otherwise.

## Related skills

When one of these applies and it's in your skill listing, load it without asking.
If it isn't in your listing, tell the user which skill is missing and ask whether to install it from the same collection this skill came from; don't apply it from memory.

- `writing-hygiene-information-shape`: the same one-item-per-line choice in prose, where an inline run of parallel items becomes a list.
- `nix-flakes`: setting up treefmt and its formatters in a flake.
