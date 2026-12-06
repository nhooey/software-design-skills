# Data over control flow

Fold static mappings, classification tiers, status metadata, and uniform dispatch rules into immutable data queried by one small lookup function rather than chains of `if`/`else-if` or `case` branches returning constants.

## Rules

- **Fold 3+ repeated-predicate branches** (`if has(k) { return v }`, `elif key == ...`, constant-returning `case` arms), parallel indexed arrays, or repeated key sets across functions into one map, attrset, or table of records.
- **Co-locate all facts per key** in one record so adding a key is one row in one place.
- **Name the fallback explicitly:** return an optional/result, a named default record, or an error when absent.
- **Extract existing chains in their own refactoring commit** per [refactoring-and-prefactoring.md](refactoring-and-prefactoring.md).
- **Prefer read-only bindings** (`MappingProxyType`, `const`, `readonly`) so callers cannot mutate shared tables.

## Idiomatic forms

| Language   | Static mapping                           | Ordered rules                                 |
| ---------- | ---------------------------------------- | --------------------------------------------- |
| Clojure    | Plain map `{:k v}`                       | Vector of maps `[{:match ... :result ...}]`   |
| Nix        | Attrset `{ k = v; }`                     | List of attrsets `[ { match = ...; ... } ]`   |
| Python     | `dict` or `types.MappingProxyType`       | `tuple` of frozen dataclasses or named tuples |
| Rust       | `const` slice `&[(&str, T)]`, `BTreeMap` | `const` slice of structs `&[Rule { ... }]`    |
| TypeScript | `Record<K, V>` or `ReadonlyMap<K, V>`    | `readonly` array of objects `readonly Rule[]` |
| Go         | `map[K]V` or package-level table slice   | Slice of structs `[]rule{...}`                |

## Overlapping rules and precedence

Use an unordered map only when keys are disjoint and tested by exact equality.
When rules can overlap (substring, prefix, or glob matching such as `flash-lite` matching both `lite` and `flash`), use an **ordered table** iterated to first match:

- **State the precedence invariant** in a one-line comment above the table.
- **Test overlap** with at least one input matching multiple rows and asserting the winner.
- **Never rely on hash-map iteration order** to break ties.

## Restraint and graduation

- **Keep control flow** for exhaustive `match`/`switch` on a closed enum/sum type (preserving compiler exhaustiveness checks per [find-implicit-models.md](find-implicit-models.md)), for 2–3 branches with genuinely distinct behaviour/side effects, or for unrelated one-off predicates.
- **Graduate growing or user-customisable tables** out of code into a shipped defaults file per [shipped-defaults.md](shipped-defaults.md).
