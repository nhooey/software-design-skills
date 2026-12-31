# Ideal, then compromise

Design the ideal solution first with no regard for the status quo, present every shortcut that ships sooner to the user as an explicit decision, and record every accepted compromise as a proposed plan node.

## 1. Design the ideal

- **Ignore the status quo and common practice:** current code, installed tools, missing libraries, and time constraints enter only in step 2.
- **State it as a checkable end state:** concrete enough that a compromise clearly falls short of it (an `end-state` node when the repo uses a plan graph).

## 2. Identify each compromise

Compare the ideal against the fastest shippable path and name, for each departure:

- **The ideal** it falls short of.
- **What is done instead**, concretely.
- **What it saves now** and **what it costs later**.
- **Ephemeral vs spreading:** an ephemeral stopgap sits behind an interface the ideal keeps; a spreading compromise (disk format, public interface, shared dependency) grows costlier over time and must be flagged as such.
- **Missing library rule:** never switch languages to work around a missing library ([language-choice.md](language-choice.md)); offer writing the library vs a removable stopgap behind the target interface.

## 3. Put each compromise to the user

Never settle a compromise silently.
Ask about each compromise via the structured-question tool (`coding-agent-workflows`), and in final replies format as a Decide item (capital-letter options, recommended first, each with a `➕` and `➖` line) always including "stopgap now, ideal recorded".
Lead with the quick option only when the compromise stays ephemeral; choosing the ideal executes it directly with no compromise node.

## 4. Record accepted compromises

Record each accepted compromise as a `state: proposed` node in the repository's plan graph:

- **Filename/ID and `# Title` name the ideal work** (for example, `Write a Babashka TOML library.md` → `write-babashka-toml-library` under the repo's plan root, per `software-design-declarative-plan-graph`), frontmatter sets `state: proposed` and `touches:` on the stopgap files, `## Observed state` states what was done instead, and `## Desired state` + `### Check` state the ideal end state and retirement check.
- **Code holds only a pointer comment with the node ID** (`;; Compromise: plan node <id>`), never rationale, dates, or "temporary until" notes.
- **Closing:** when the ideal lands, remove the stopgap and all pointer comments in the same change and close the node as `implemented`; if judged permanent, close as `dropped`/`rejected` and remove pointer comments.
- See [../model-tiers/standard.md](../model-tiers/standard.md#ideal-then-compromise-missing-library) for a worked missing-library example.
