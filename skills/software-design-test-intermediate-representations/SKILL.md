---
name: software-design-test-intermediate-representations
description: Load when designing or auditing tests for CLI/TUI/UI, report, formatter, compiler, or snapshot output via structured IR.
---

# Testing structured intermediate representations

Assert behavioral logic against a pure, typed intermediate representation (IR) or presentation model rather than regex-scraping or exact-matching rendered human-readable output [[1]](CITATIONS.md#1-test-desiderata) [[2]](CITATIONS.md#2-xunit-test-patterns-fragile-test-and-humble-object) [[3]](CITATIONS.md#3-presentation-model-passive-view-and-humble-object).
Keep *what* a system decides separate from *how* it paints pixels, ANSI sequences, Markdown, or prose, and reserve rendered-output checks for thin projection mechanics and strict wire contracts [[3]](CITATIONS.md#3-presentation-model-passive-view-and-humble-object) [[4]](CITATIONS.md#4-software-engineering-at-google-and-testing-on-the-toilet).

## Separate semantic IR from humble rendering

> "Objects to be verified are converted to strings and compared with an expected string.
> This is an example of Behavior Sensitivity in that the test is sensitive to behavior that it is not in the business of verifying."
> — Gerard Meszaros [[2]](CITATIONS.md#2-xunit-test-patterns-fragile-test-and-humble-object)

Build every non-trivial output pipeline as a pure data-producing core paired with a decision-free humble renderer [[2]](CITATIONS.md#2-xunit-test-patterns-fragile-test-and-humble-object) [[3]](CITATIONS.md#3-presentation-model-passive-view-and-humble-object) [[5]](CITATIONS.md#5-boundaries-and-data-driven-layered-testing):

- **Pure IR builder (functional core):** express grouping, sorting, filtering, counts, status classifications, error variants, and display decisions (such as truncation markers or hidden columns) as immutable typed values with zero I/O or terminal/UI calls [[5]](CITATIONS.md#5-boundaries-and-data-driven-layered-testing).
- **Humble renderer (presentation shell):** treat formatting, box-drawing, ANSI styling, HTML/Markdown serialization, localization, and widget updates as a thin projection over the IR [[2]](CITATIONS.md#2-xunit-test-patterns-fragile-test-and-humble-object) [[3]](CITATIONS.md#3-presentation-model-passive-view-and-humble-object).
  "A view then simply projects the state of the presentation model onto the glass." [[3]](CITATIONS.md#3-presentation-model-passive-view-and-humble-object)
- **Reject Sensitive Equality:** never verify domain behavior by converting structured values into display strings and checking exact text or ad-hoc regexes [[2]](CITATIONS.md#2-xunit-test-patterns-fragile-test-and-humble-object) [[7]](CITATIONS.md#7-compiler-and-pipeline-ir-testing).
  "Debug output is not a stable interface and may be reworded at any time." [[7]](CITATIONS.md#7-compiler-and-pipeline-ir-testing)
- **Keep tests structure-insensitive:** changing borders, colors, spacing, or phrasing must leave the semantic test suite green [[1]](CITATIONS.md#1-test-desiderata) [[4]](CITATIONS.md#4-software-engineering-at-google-and-testing-on-the-toilet).
  "Structure-insensitive — tests should not change their result if the structure of the code changes." [[1]](CITATIONS.md#1-test-desiderata)

## When to introduce a view or output IR

> "If you are compelled to write tests for the view this should be a clue that the view contains code that should belong in the Presentation Model."
> — Martin Fowler [[3]](CITATIONS.md#3-presentation-model-passive-view-and-humble-object)

Introduce an explicit intermediate representation whenever output mixes computation with presentation, and skip it for trivial atomic formatters:

- **Introduce a structured IR for:** CLI or TUI cards, tables, trees, and status dashboards; commands emitting multiple formats from one semantic result (`--json`, `--markdown`, terminal, HTML, GUI/TUI); multi-stage compilers, planners, linters, or differs (AST, HIR, MIR, plan/diff IR); and UI view models with conditional visibility or derived labels [[3]](CITATIONS.md#3-presentation-model-passive-view-and-humble-object) [[7]](CITATIONS.md#7-compiler-and-pipeline-ir-testing).
- **Skip an extra IR layer for:** small leaf helpers that format a single scalar value (such as a duration, byte count, or one-line error template) with no branching domain state or multi-part layout composition.

## Divide test responsibility across two layers

> "Composable — I should be able to test different dimensions of variability separately and combine the results."
> — Kent Beck [[1]](CITATIONS.md#1-test-desiderata)

Partition assertions along the IR boundary so each layer checks only the variability it owns [[1]](CITATIONS.md#1-test-desiderata) [[5]](CITATIONS.md#5-boundaries-and-data-driven-layered-testing):

| Test layer | Share of suite | What tests assert | Insensitive to |
| --- | --- | --- | --- |
| Structured IR / semantic core | Majority (unit, property, exhaustive, and fuzz tests) | Domain invariants, edge cases, sorting, filtering, error variants, and layout choices represented as data (`truncated`, `hidden_columns`, `severity`) | Border glyphs, ANSI escapes, color themes, column padding, prose wording, and markup tags |
| Thin renderer / projection | Small, focused suite | Framing mechanics, escaping, width bounds, ANSI stripping/color policy, serialization syntax, and formatter idempotence | Combinatorial domain edge cases already verified on the IR |

- **Avoid inverted pipeline suites:** in multi-stage pipelines (`L1 ← L2 ← L3 ← Renderer`), test each intermediate stage directly at its own data boundary instead of routing every lower-stage edge case through the final rendered output [[5]](CITATIONS.md#5-boundaries-and-data-driven-layered-testing) [[7]](CITATIONS.md#7-compiler-and-pipeline-ir-testing).
- **Exploit data-driven verification:** pure data-in/data-out IRs unlock property-based testing, exhaustive small-input enumeration, structured fuzzing, and pretty-printer round-trip or idempotence checks [[5]](CITATIONS.md#5-boundaries-and-data-driven-layered-testing) [[7]](CITATIONS.md#7-compiler-and-pipeline-ir-testing).

## Audit and refactor bloated snapshot suites

> "When your snapshot is more than a few dozen lines it's going to suffer major maintenance issues and slow you and your team down."
> — Kent C. Dodds [[6]](CITATIONS.md#6-snapshot-and-expectation-testing-trade-offs)

Flag these snapshot and output-testing smells during code review [[2]](CITATIONS.md#2-xunit-test-patterns-fragile-test-and-humble-object) [[4]](CITATIONS.md#4-software-engineering-at-google-and-testing-on-the-toilet) [[6]](CITATIONS.md#6-snapshot-and-expectation-testing-trade-offs):

- **Oversized rendered dumps:** multi-dozen- or multi-hundred-line box-drawn, HTML, or prose snapshots that obscure intent and train authors to rubber-stamp `UPDATE_SNAPSHOTS=1` or `-u` diffs [[6]](CITATIONS.md#6-snapshot-and-expectation-testing-trade-offs).
  As Justin Searls observes, "Most developers, upon seeing a snapshot test fail, will sooner just nuke the snapshot and record a fresh passing one instead of agonizing over what broke it." [[6]](CITATIONS.md#6-snapshot-and-expectation-testing-trade-offs)
- **Behavioral matrices via full snapshots:** duplicating near-identical rendered files for every flag, filter, or error path instead of asserting focused IR fields or diffing minimal deltas [[4]](CITATIONS.md#4-software-engineering-at-google-and-testing-on-the-toilet) [[6]](CITATIONS.md#6-snapshot-and-expectation-testing-trade-offs).
- **Change-detector text assertions:** asserting exact wording, whitespace, ANSI codes, or debug formatting to check domain behavior [[2]](CITATIONS.md#2-xunit-test-patterns-fragile-test-and-humble-object) [[4]](CITATIONS.md#4-software-engineering-at-google-and-testing-on-the-toilet) [[7]](CITATIONS.md#7-compiler-and-pipeline-ir-testing).
  "Change detectors provide negative value, since the tests do not catch any defects, and the added maintenance cost slows down development." [[4]](CITATIONS.md#4-software-engineering-at-google-and-testing-on-the-toilet)
- **Unredacted nondeterminism:** timestamps, random IDs, or host-specific paths embedded verbatim in snapshots [[6]](CITATIONS.md#6-snapshot-and-expectation-testing-trade-offs).

Refactor a brittle snapshot suite in four steps:

1. **Extract the IR:** pull sorting, filtering, formatting decisions, and error classification out of the renderer into a pure function returning typed, serializable data [[2]](CITATIONS.md#2-xunit-test-patterns-fragile-test-and-humble-object) [[3]](CITATIONS.md#3-presentation-model-passive-view-and-humble-object).
2. **Migrate behavioral coverage:** replace rendered-string assertions with direct, single-behavior checks (or property tests) on the IR [[1]](CITATIONS.md#1-test-desiderata) [[4]](CITATIONS.md#4-software-engineering-at-google-and-testing-on-the-toilet) [[5]](CITATIONS.md#5-boundaries-and-data-driven-layered-testing).
3. **Serialize structured expectations when snapshots fit:** where structured trees are complex to assert field-by-field, snapshot canonical line-based formats (such as YAML, JSON, or RON) with redactions for dynamic fields, descriptive test names, and short inline expectations [[6]](CITATIONS.md#6-snapshot-and-expectation-testing-trade-offs).
4. **Collapse rendered snapshots:** trim the rendered-output suite down to a tiny, curated set covering only framing, escaping, width wrapping, and color-policy behavior [[6]](CITATIONS.md#6-snapshot-and-expectation-testing-trade-offs).

## When exact-output or golden snapshots are justified

> "The purpose of characterization testing is to document your system’s actual behavior, not check for the behavior you wish your system had."
> — Michael Feathers [[8]](CITATIONS.md#8-characterization-testing-for-legacy-code)

Exact-output or golden snapshots earn their keep in four bounded situations:

- **Strict machine-parsed and wire contracts:** JSON Schema payloads, NDJSON streams, ABI/binary layouts, SQL/DSL codegen, lockfiles, and canonical interchange formats where exact bytes or fields form the public contract [[4]](CITATIONS.md#4-software-engineering-at-google-and-testing-on-the-toilet) [[6]](CITATIONS.md#6-snapshot-and-expectation-testing-trade-offs).
- **Curated diagnostics and source transforms:** compact compiler diagnostics or before/after AST transform snapshots where the human-readable rendering itself is the verified feature [[6]](CITATIONS.md#6-snapshot-and-expectation-testing-trade-offs) [[7]](CITATIONS.md#7-compiler-and-pipeline-ir-testing).
- **Temporary legacy characterization nets:** golden captures pinning undocumented legacy output while introducing seams and extracting a structured IR, retired once IR-level tests replace them [[8]](CITATIONS.md#8-characterization-testing-for-legacy-code).
- **Humble-renderer smoke checks:** a small set of short, reviewable snapshots verifying the renderer's own layout mechanics rather than re-testing domain logic [[6]](CITATIONS.md#6-snapshot-and-expectation-testing-trade-offs).

## Verification checklist

Confirm these invariants when designing or reviewing an output pipeline and its tests:

1. **Presentation-insensitive core suite:** changing border glyphs, ANSI colors, spacing, or prose templates breaks zero semantic core tests and touches only narrow renderer tests.
2. **Decision-free renderer:** sorting, filtering, counting, visibility, truncation policy, and error classification execute solely in the pure IR builder.
3. **Zero regex-scraped logic checks:** behavioral tests assert typed IR fields directly rather than parsing formatted text, ANSI escapes, or debug logs.
4. **Bounded, reviewable snapshots:** every retained snapshot stays short enough to review line-by-line, redacts nondeterministic values, uses a descriptive name, and covers a wire contract, diagnostic layout, or renderer smoke check.
5. **Direct per-stage pipeline tests:** multi-stage transformations assert each intermediate representation directly rather than inverting tests through the final output layer.

## Related skills

Optional companions (this skill works standalone when none are installed):

- `design-hygiene`: pure functional core with a thin effectful shell, parsers over regular expressions, and data over control flow.
- `software-design-group-by-precedence`: sharing one pure UI/TUI data projection across thin GUI and TUI renderers.
