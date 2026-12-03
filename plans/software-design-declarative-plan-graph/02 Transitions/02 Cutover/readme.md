# Cutover

This group performs the ordered cutover across the skill ecosystem once the new `software-design-declarative-plan-graph` skill and `plans` package are built and checked here.

The transitions are grouped together because they form a single dependency chain: retiring `coding-agent-plans-as-graph` from `coding-agent-skills`, switching the base combination pick in `agent-skills-nixpkgs`, and updating cross-repo references, dev-shell locks, and preferences files.

## Boundaries and decisions

- **No duplicate skill in combinations:** `coding-agent-plans-as-graph` is removed before or alongside the `agent-skills-nixpkgs` combination update so no consumer installs both skills at once.
- **Self-contained hook ownership:** `software-design-skills` ships its own post-edit hook wrapper invoking `packages.<system>.plans`, so `coding-agent-skills` removes both `coding-agent-plans-as-graph` and its old plan-check hook.
- **Consistent preferences naming:** tracked project preferences files are renamed to `software-design-declarative-plan-graph.preferences.md` across consuming repositories so user overrides carry forward cleanly.
