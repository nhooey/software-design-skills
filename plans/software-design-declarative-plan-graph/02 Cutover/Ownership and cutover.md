---
state: proposed
needs: [retire-predecessor, aggregator-picks, consumer-references]
---

# Ownership and cutover

## Desired state

- `software-design-declarative-plan-graph` lives in its canonical home in `software-design-skills` and replaces `coding-agent-plans-as-graph` across the skill ecosystem.
- `coding-agent-skills` removes `coding-agent-plans-as-graph` and its old plan-check hook.
- `agent-skills-nixpkgs` selects `software-design-declarative-plan-graph` in its base combinations.
- All consuming repositories update their references, `skills-devshell/` locks, and tracked `software-design-declarative-plan-graph.preferences.md` files.
