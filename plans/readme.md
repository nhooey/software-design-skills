# Plans

This folder holds the project plans for `software-design-skills` as domain-first trees of Markdown nodes with YAML frontmatter and inline state/transition sections.

Optional `readme.md` files at the plan root and complex subdirectories summarize what their descendants accomplish together and why they are grouped.
Live node states, dependency edges, and completion counts are derived on demand by `plans status` rather than duplicated in `readme.md` files.

The current plan tree establishes `software-design-declarative-plan-graph` and its Nix-packaged Babashka `plans` CLI in this repository, retires `coding-agent-plans-as-graph`, and updates downstream consumers.
