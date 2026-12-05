---
name: design-hygiene-data-over-control-flow
description: Fold static key-to-value mappings, classification tiers, status metadata, and uniform dispatch rules into data (maps, attrsets, or ordered lookup tables of records) queried by one small lookup function, rather than chains of if/else-if or case branches returning constants. Covers recognition signals (repeated predicate chains, parallel arrays, duplicated key sets), idiomatic data forms per language, ordered tables for overlapping rules and precedence invariants, when control flow wins (exhaustive enum match or genuinely distinct behaviour), and graduating growing tables to shipped defaults. Use when writing or reviewing three or more branches testing the same predicate shape, parallel lists indexed together, or the same key set repeated across functions.
---

# Data over control flow

_Fold static mappings, classification tiers, status metadata, and uniform dispatch rules into data, queried by one small lookup function. Data is inspectable, diffable, and reusable across callers; a chain of branches hides the same table inside control flow._

## When to apply

- Writing or reviewing three or more branches testing the same predicate shape (`if has(k) { return v }`, `elif key == ...`, `case` arms returning constants).
- Parallel lists or arrays indexed together (`names[i]`, `labels[i]`, `codes[i]`).
- The same key set repeated across two functions, such as validation and formatting, or parsing and display.
- Reviewing a diff that adds another `else if` arm to an existing constant-returning chain.

## The rule

1. **Represent the mapping as data** (Rule of Representation / Table-Driven Methods): put every key and its associated fields in one map, attrset, or table of records, and query it from one small lookup function.
2. **Co-locate all facts for a key** in one record rather than splitting them across parallel arrays or separate functions, so adding a key is one row in one place.
3. **Name the lookup's fallback** explicitly: return an optional/result type, a named default record, or an error when a key is absent.
4. **Extract the table in its own refactoring commit** when replacing existing branches, per `design-hygiene-refactoring-and-prefactoring`.

## Idiomatic data form per language

| Language   | Static mapping                           | Ordered rules                                 |
| ---------- | ---------------------------------------- | --------------------------------------------- |
| Clojure    | Plain map `{:k v}`                       | Vector of maps `[{:match ... :result ...}]`   |
| Nix        | Attrset `{ k = v; }`                     | List of attrsets `[ { match = ...; ... } ]`   |
| Python     | `dict` or `types.MappingProxyType`       | `tuple` of frozen dataclasses or named tuples |
| Rust       | `const` slice `&[(&str, T)]`, `BTreeMap` | `const` slice of structs `&[Rule { ... }]`    |
| TypeScript | `Record<K, V>` or `ReadonlyMap<K, V>`    | `readonly` array of objects `readonly Rule[]` |
| Go         | `map[K]V` or package-level table slice   | Slice of structs `[]rule{...}`                |

Prefer immutable or read-only bindings (`MappingProxyType`, `const`, `readonly`) so callers cannot mutate shared lookup data at runtime.

## Overlapping keys and precedence

An unordered hash map only works when keys are disjoint and tested by exact equality.
When an input can match more than one rule — such as substring, prefix, or glob matching where `flash-lite` matches both `lite` and `flash` — use an **ordered table** (a list or slice of records in precedence order) and iterate to the first match.

- **State the precedence invariant** in a one-line comment above the table (for example, "most specific token first; `flash-lite` before `flash`").
- **Test the overlap** with at least one case that matches multiple rows, asserting the winning row.
- **Never rely on hash-map iteration order** to break ties between overlapping predicates.

## Restraint: when control flow wins

Data is not always better than branches.
Keep control flow when:

- **Exhaustive `match` or `switch` on a closed `enum` or sum type:** the compiler's exhaustiveness check is the safety guarantee, and moving the cases into a runtime map trades a compile-time error for a missing-key bug (see `design-hygiene-find-implicit-models`).
- **Two or three branches with distinct behaviour:** branches that perform genuinely different control flow, early returns, or side effects rather than returning data belong in code, not a table of closures.
- **One-off predicates with no shared shape:** unrelated conditions that happen to sit in one `if`/`else` chain are not a table.

## Graduation path

A static table in code is the right starting point while the set is small and fixed at build time.
When a table grows large, needs user customisation, or varies by environment, promote it out of code into a shipped defaults file with sparse user overrides per `config-hygiene-shipped-defaults`.

## Checking it holds

In a review, for each branching chain or repeated lookup:

- Does the chain test the same predicate shape three or more times to return constants?
- Are parallel arrays or repeated key sets storing facts that belong in one record per key?
- If rules can overlap, is the table ordered with its precedence invariant stated and tested?
- If a `match` was kept instead of a table, does the compiler enforce exhaustiveness or do the arms perform distinct control flow?

## Related skills

When one of these applies and it's in your skill listing, load it without asking.
If it isn't in your listing, tell the user which skill is missing and ask whether to install it from the same collection this skill came from; don't apply it from memory.

- `config-hygiene-shipped-defaults`: promotes a growing or user-customisable lookup table out of code into a shipped defaults file.
- `design-hygiene-find-implicit-models`: models closed state enums and lifecycles where exhaustive compiler-checked `match` beats a runtime map.
- `design-hygiene-refactoring-and-prefactoring`: governs extracting a lookup table from existing branches in its own behaviour-preserving commit.
