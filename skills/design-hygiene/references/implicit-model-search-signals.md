# Search signals for implicit models

A pattern finds candidates; confirm a finding only after write and read sites show one entity's model behind it.

## Lifecycles

- **Flags written together:** two or more booleans or optionals assigned in the same function or cleared in `reset`/`teardown`/`disconnect` (`is[A-Z]\w+ = (true|false)`, `has[A-Z]`, `did[A-Z]`, `should[A-Z]`).
- **Optionals standing for a phase:** `session`, `task`, `token`, or `timer` checked via `!= nil` to mean a phase.
- **Compound guards:** `if a && !b` or `guard isConnected, !isIdentified` repeated across files.
- **Parallel collections keyed by one ID:** `expanded: Set<ID>`, `userClosed: Set<ID>`, `pins: Set<ID>`, or multiple maps sharing a key type.
- **String or integer status literals** scattered across files without an enum.
- **Timestamps as state:** `startedAt`, `finishedAt`, `cancelledAt` optionals encoding phase by nil-pattern.
- **Comments naming states absent from code:** "while reconnecting", "after the handshake", "once loaded".

## Data

- **Same field stored twice:** duplicated across model, view model, cache, or settings and written separately.
- **Two-language recomputation:** total, ID, path, hash, or label computed in both backend and UI or script and app.
- **Sync code:** `sync`, `refresh`, `update…From`, `didSet`, or observers copying one value into another.
- **Stored counters or `isEmpty` flags** kept beside the collection they describe.
- **Fixtures hardcoding derived values** that drift when the derivation changes.

## Conversations

- **State-blind handlers:** top-level `switch` on message type acting without checking current phase.
- **Flag-tracked handshakes:** `didSendHello`, `receivedAck`, `awaitingAuth`.
- **Uncapped retries:** `retry`/`attempt`/`backoff` loops with no max, or a max reset on reconnect.
- **Untracked request IDs:** no table of outstanding requests, or never cleared on timeout/disconnect.
- **Unhandled duplicate or late messages** arriving after cancel or reconnect.

## Flow

- **Unbounded constructors:** `unbounded_channel`, `Channel.UNLIMITED`, `asyncio.Queue()` without `maxsize`, default `AsyncStream` buffering, arrays used as queues.
- **Append without eviction:** `append`/`push`/`insert` with no trim, cap, or eviction.
- **Unbounded caches, logs, or histories** held in memory.
- **Unthrottled producers** (timers, watchers, sockets) feeding slower consumers without backpressure.
- **Uncapped fan-out:** spawning a task per event or item with no concurrency limit.

## Failure

- **Fire-and-forget spawns:** `Task {}`, `tokio::spawn`, `asyncio.create_task`, `Process()`, `subprocess.Popen` whose handle is dropped.
- **Unreaped child processes:** no `wait`, exit handler, or shutdown kill.
- **Uncapped reconnect loops:** `while true` or recursive reconnect with no attempt cap, backoff ceiling, or surfaced error state.
- **Swallowed task-boundary errors:** top-level `catch`, `try?`, or `except: pass` hiding worker death.
- **Scattered restart logic:** multiple callers restarting the same worker under different conditions.
