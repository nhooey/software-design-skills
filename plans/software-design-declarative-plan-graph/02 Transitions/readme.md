# Transitions

This directory holds the idempotent state transitions that reconcile the repository ecosystem from its observed state to the desired state in `01 Desired state/`.

The transitions are grouped into three sequential stages: building and testing the skill and Nix-packaged Babashka `plans` CLI in this repository, retiring `coding-agent-plans-as-graph` and updating `agent-skills-nixpkgs` and downstream consumers, and verifying the finished migration end to end.
