# Plans

This folder holds the project plans for `software-design-skills` as declarative nested trees of Markdown nodes with YAML frontmatter.

Each plan directory and nested subdirectory carries an authored `readme.md` that summarizes what its descendants accomplish together, why they are grouped, and the key boundaries or decisions they share.
Live node states, dependency edges, and completion counts are derived on demand by `plans status` rather than duplicated in `readme.md` files.

The current plan tree migrates the plan-graph methodology and its Babashka tooling into this repository as the audience-neutral `software-design-declarative-plan-graph` skill, retires `coding-agent-plans-as-graph`, and updates downstream consumers.
