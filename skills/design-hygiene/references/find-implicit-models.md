# Find implicit models

Code often runs an unnamed state machine, source of truth, protocol, queue bound, or supervisor.
Find it across the codebase, document it with `file:line` evidence before editing, and make it explicit only when doing so deletes flags, branches, sync code, or reachable illegal states.

## 1. Search five kinds across the codebase

| Kind         | Unnamed model                  | First signals                                                                           |
| ------------ | ------------------------------ | --------------------------------------------------------------------------------------- |
| Lifecycle    | states and legal transitions   | booleans/optionals assigned together; parallel ID-keyed sets (`expanded`, `userClosed`) |
| Data         | single source of truth         | value stored twice or recomputed across layers/languages; sync/refresh code             |
| Conversation | message order and retry limits | state-blind message handlers; uncapped retries; flag-tracked handshakes                 |
| Flow         | capacity bound and policy      | unbounded queues/channels/arrays; producers without backpressure                        |
| Failure      | task/process supervisor        | fire-and-forget spawns; unreaped children; uncapped reconnect loops                     |

See [implicit-model-search-signals.md](implicit-model-search-signals.md) for full search patterns.
Group hits by the entity they describe across modules, not by file.

## 2. Document before changing code

Write one entry per finding (to reply or plan per preferences):

- **Name and kind.**
- **Observed model:** transitions (derived from write sites, not the full $2^n$ product), data copies, accepted messages per state, flow bound/policy, or supervisor/restart limits.
- **Evidence:** `file:line` for every flag, write, read, and guard.
- **Illegal states:** representable combinations never produced by valid transitions, and whether any path reaches one.
- **Deletion count:** flags, branches, guards, and sync code an explicit form would remove.
- See [../model-tiers/standard.md](../model-tiers/standard.md#implicit-model-lifecycle-evidence-table) for an example lifecycle table.

## 3. Restraint and language form

Change only when the explicit form deletes code or a reachable illegal state; record leave decisions too.

- **No tidiness-only rewrites**, no state-machine library for small machines, and no typestate for internal objects built once.
- **Derive instead of syncing** (compute in one place or generate from one definition).
- **Bounds require an explicit policy** (block, drop oldest, drop newest, or fail); **supervisors require limits** (restart cap, backoff ceiling, error surfacing).
- **One model per change.**
- **Default form:** one tagged enum / discriminated union carrying per-state data plus a pure transition function `(state, event) -> (state, effects)` (Rust `enum` + `match`, Swift TCA child reducer, TypeScript discriminated union + `never` exhaustiveness check, Python `Enum`/frozen dataclasses + `match`).

## 4. Prove equivalence and review diffs

1. Write a property test driving the old code through random event sequences (including repeats and out-of-order events) and commit it passing as the oracle (`trailofbits-property-based-testing`).
2. Refactor and run the same sequences step by step against the new code (or recorded seed fixture), classifying every difference as a bug or a previously reachable illegal state.
3. For concurrent interleavings across actors, model-check the protocol (`tla-check` or `create-formal-verification-skill`).

In diff reviews, flag with `file:line` and the illegal combination allowed: new booleans/optionals on a type with a state enum, stored fields that could be derived, parallel ID-keyed sets, state data duplicated outside the enum, state-blind message handlers, uncapped retries, unbounded queues/caches, unowned spawned tasks, catch-all `_ =>` / `default:` arms in transition switches, and tests asserting illegal states.

## Preferences

In `design-hygiene.preferences.md`:

```markdown
- Findings go to: reply
```

Set `Findings go to` to `reply` or `plan` (proposed nodes in the project plan graph).
