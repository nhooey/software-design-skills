# Line breaks for reading

Break lines in source code, config, manifests, and code examples for the reader, never to save lines or strictly by column width; prose is out of scope (`writing-hygiene`).

## Rules

- **One item per line once multiline:** parameters, arguments, fields, list elements, and conditions each get their own line once a group spans lines, with the closing bracket on its own line.
- **Keep on one line when it reads better:** short plain-name lists that read as one phrase (bare enum cases, Nix `{ a, b, ... }:` patterns, `inherit a b;`), aligned rows (matrix rows, test tables), and fixed-arity tuples whose positions carry meaning (`[x, y]`, ranges, version triples).
  Once items carry values or sub-parts of their own (such as enum cases with raw values), put one per line.
- **Config and manifest list literals:** put two or more elements one per line regardless of length so diffs, merges, and `git blame` work per element; keep single-element lists on one line (`[ "a" ]`).

## Formatters

A formatter owning a file has the final word on layout:

- **nixfmt:** puts 2+ element lists and attrsets one per line and keeps single-element lists on one line.
- **Prettier:** collapses JSON/JS arrays and YAML flow sequences (including in Markdown code fences) when they fit print width while keeping YAML block sequences and newline-opened objects expanded; preserve layout with YAML block sequences, `prettier-ignore`, or excluding `.json`.
- **Black and Ruff:** keep a collection, call, or signature one item per line when it ends with a trailing comma (magic trailing comma), and join it otherwise.
