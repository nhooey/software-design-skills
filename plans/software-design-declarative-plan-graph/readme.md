# Declarative plan graph skill

This plan establishes `software-design-declarative-plan-graph` and its Nix-packaged Babashka `plans` CLI in this repository, retires `coding-agent-plans-as-graph`, and updates every downstream consumer.

## Structure and boundaries

Nodes are organized by domain workstream, with inline `## Observed state`, `## Desired state`, and `## Transition` headings inside each node:

- **Tooling (`01 Tooling/`):** defines and delivers the skill documentation, the Nix-packaged `plans` CLI, the post-edit hook, and the test suite.
- **Cutover (`02 Cutover/`):** retires the predecessor skill, switches skill-collection aggregators, and migrates downstream consumer references.
- **Verification (`03 Verification/`):** confirms end-to-end checks and zero dangling references across affected repositories.
