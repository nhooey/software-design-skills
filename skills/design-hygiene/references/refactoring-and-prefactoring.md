# Refactoring and prefactoring

Make the change easy, then make the easy change, at the triggers the project has chosen.
Here, _prefactoring_ means Martin Fowler's preparatory refactoring (restructuring existing code immediately before a change, for that change), not upfront design.

## Triggers (`Refactor when`)

| Trigger                   | When refactoring happens                                                                               |
| ------------------------- | ------------------------------------------------------------------------------------------------------ |
| `before-every-change`     | At the start of each change, in its own commit (or its own PR below the change's in single-commit PRs) |
| `before-plans`            | Before implementing a plan or plan node, as a prefactoring node that the implementation `needs`        |
| `when-the-change-is-hard` | Only when the change would touch scattered code or require copy-paste (recommended default)            |
| `occasionally`            | In a standalone batch at the cadence named by `Occasionally means`                                     |
| `never-unasked`           | Only when the user asks                                                                                |

Under `never-unasked` or `occasionally` off-cadence, land the change as-is and note in the reply which refactoring would have made it easy.

## Asking once per project

When neither user nor project preferences set `Refactor when`, ask once before the first change that would refactor:

1. Ask via the structured-question tool (`coding-agent-workflows`, multi-select) with one option per trigger above, recommending `when-the-change-is-hard`.
2. If `occasionally` is selected, ask its cadence (after N changes, or when asked).
3. Save the answer to `.agents/skills/design-hygiene.preferences.md` in its own commit and apply it automatically thereafter (one-off overrides do not edit the file).

## Rules

- **Behaviour never changes:** existing tests must pass unchanged before and after; if a test must change, split the behaviour change out or add characterization tests against the old code first.
- **Its own commit:** never mix refactoring with the behaviour change it prepares.
- **Commit message states what it makes easy** (for example, "Extract retry loop so backoff change touches one place").
- **Scoped strictly to the coming change:** wider cleanup belongs in a separate plan node or an `occasionally` batch.

## Preferences

In `design-hygiene.preferences.md`:

```markdown
- Refactor when: none
- Occasionally means: when asked
```
