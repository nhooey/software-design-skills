# Verification

This group validates the finished migration end to end after all skill, combination, and consumer transitions land.

It is separated from the transition groups so final verification checks the entire graph as a whole: every affected repository's flake checks, canonical nested plans under `plans`, and a cross-repo sweep confirming zero active references to `coding-agent-plans-as-graph` or `plans.py`.
