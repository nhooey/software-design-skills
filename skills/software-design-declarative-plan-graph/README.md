# software-design-declarative-plan-graph

A skill and Nix-packaged Babashka CLI (`plans`) for modeling project plans as declarative nested trees of Markdown nodes under `plans/`.

## What it provides

- `SKILL.md`: the declarative plan-graph methodology separating `00 Observed state/` (optional), `01 Desired state/`, and `02 Transitions/`.
- `scripts/plans.clj`: Babashka CLI supporting `check`, `ready`, and `status` with `babashka.cli`, `clj-yaml.core`, `babashka.fs`, `metosin/malli`, and `aysylu/loom`.
- `scripts/plans_check_hook.clj` and `scripts/plans-check-hook.sh`: self-contained post-edit hook wrapper invoking `plans`.
- `tests/`: Babashka unit and hook integration tests.

## Usage

```bash
plans check [plan] [--plans plans]
plans ready [--plans plans]
plans status [plan] [--open] [--plans plans]
```
