---
name: software-design-group-by-precedence
description: Load when designing or building grouped tables, trees, or lists with composable facet precedence across GUI or TUI views.
---

# Group by precedence

Use composable facet precedence whenever users inspect multi-dimensional rows (events, tasks, requests, resources, or records) that need to be sliced by different hierarchies without losing spatial stability or duplicating columns.
Skip this pattern for static single-dimension lists where one fixed grouping or flat table already answers every question.

## Controls and layout

Separate active grouping precedence from available facets into two dedicated rows so controls remain predictable and never reflow when interacted with.

| Control row / widget | Behaviour                                                                                                                                               |
| -------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `Group by:` row      | Ordered facet pills from outermost to innermost (for example, `Origin › Process › Repository › Category`), a named presets picker, and a `Flat` toggle. |
| `Add group:` row     | Dedicated line below `Group by:` listing unused facets; clicking a facet appends it to `group_by` and exits `Flat` mode if active.                      |
| Named presets picker | Applies a complete, curated `group_by` chain in one action (for example, `By origin` or `By repository`) without clearing user presets.                 |
| `Flat` toggle        | Clears active grouping to render an ungrouped flat table while keeping `Add group:` visible and clickable so one click re-enters grouped mode.          |

### Zero-layout-shift pill controls

Every active pill in `Group by:` must keep a fixed rendered width across idle, hover, and focus states so neighbouring pills never jump under the pointer.

- **Reorder without permanent buttons:** support click-and-drag reordering in GUIs and `<`/`>` keyboard shortcuts on a focused pill (in both GUIs and TUIs) instead of rendering permanent left/right arrow buttons inside each pill.
- **Hover-overlay remove control:** render the `×` remove control as an overlay inside the pill's existing bounds (or reserved slot) on hover/focus so hovering never widens the pill or shifts adjacent pills.
- **Always-reachable `Add group:` row:** keep the `Add group:` row mounted on its own line below `Group by:` even in `Flat` mode; clicking any facet in `Flat` mode exits `Flat` and sets `group_by` to that facet.

## Click-stable ordering

Never reorder groups or rows under the user's cursor as new items arrive or counts change.

- **First-seen group order:** order sibling groups at every level strictly by the arrival sequence of their first matching row, never alphabetically and never by live item count.
- **Append-only leaf order:** preserve each leaf row's append-only arrival order within its enclosing group.
- **Deterministic recomputation:** changing `group_by` (reordering, adding, removing, or picking a preset) rebuilds the tree deterministically from the underlying arrival-ordered rows, still ordering each resulting group by the first-seen arrival of its members.

## Redundancy and visual hierarchy

Eliminate duplicated facet columns and use indentation and container shading to make hierarchy scannable at a glance.

- **Automatic column hiding:** automatically hide any table column whose facet is currently present in `group_by`, and restore it automatically when that facet is removed or `Flat` mode is active.
- **Indented primary column, aligned trailing columns:** indent only the primary item column under its enclosing group headers while keeping metadata, timestamp, status, and action columns aligned along the right edge across all depths.
- **Selection tree highlight:** when a row (or group header) is selected, shade or outline its enclosing group-by subtree so the active ancestry chain and sibling boundary stay visually unmistakable.

## Pure projection architecture

Model grouping, ordering, column visibility, and selection ancestry as a pure data projection shared across GUI and TUI renderers.

| Projection part    | Shape / responsibility                                                                                                     |
| ------------------ | -------------------------------------------------------------------------------------------------------------------------- |
| Inputs             | Arrival-ordered rows, ordered `group_by` facet list (empty in `Flat` mode), optional collapsed group keys, selected key.   |
| Group tree output  | Nested group nodes (key, facet, label, count, children) ordered by first-seen arrival, with append-only leaf rows at tips. |
| `hidden_columns`   | Set of table column IDs derived purely from active facets in `group_by` (empty in `Flat` mode).                            |
| Selection ancestry | Ordered set of enclosing group keys for the selected item so both GUI and TUI renderers highlight the same subtree.        |

Keep renderers thin: GUI widgets (drag-and-drop pills, hover-overlay `×`, row indentation, subtree shading) and TUI views (`<`/`>` keybindings, box-drawn tree prefixes, column omission) read the same projection output and dispatch the same state transitions (`add_facet`, `remove_facet`, `move_facet`, `apply_preset`, `set_flat`).

## Verification checklist

Confirm these invariants with unit tests on the pure projection and interaction checks on each renderer:

1. Appending rows that increase an existing group's count never changes the relative order of sibling groups or earlier leaf rows.
2. Adding a facet to `group_by` hides its matching table column; removing the facet or toggling `Flat` restores the column.
3. Clicking any facet in `Add group:` while in `Flat` mode exits `Flat` and groups by that facet.
4. Hovering or focusing a pill in `Group by:` produces zero horizontal layout shift across the bar.
5. Selecting a nested leaf row highlights its enclosing group-by subtree while keeping right-hand metadata and action columns vertically aligned.
6. GUI and TUI views consume the same pure projection module without duplicating grouping, ordering, or column-hiding logic.

## Related skills

When one of these applies and it is in your skill listing, load it without asking.
If it is not in your listing, tell the user which skill is missing and ask whether to install it rather than applying it from memory.

- `design-hygiene`: pure functional core with a thin effectful shell, data over control flow, and shipped defaults for named presets.
- `writing-hygiene`: consistent canonical labels for facets, presets, and table headers.
