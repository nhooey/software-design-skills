# Names from precedent

Before coining a name for any tool, command, flag, config key, env var, file, package, attribute, function, type, or concept, check what the wider ecosystem and immediate stack already call it and adopt that name with its meaning.
Branch names follow `git-hygiene-and-workflows` instead.

## Rules

1. **Describe the shape in plain words first** (inputs, outputs, purpose) without inventing jargon.
2. **Check two layers of precedent:**
   - **Wider ecosystem:** what peer projects in the problem space call the same concept.
   - **Immediate stack:** what the language, framework, package set, or current repo calls the same operation (for example, Nix `mk…` builders and `buildEnv` → `mkSkillsEnv`).
3. **Adopt the name and its semantics together:** never reuse a known name (`--force`, `buildEnv`) for different behaviour.
4. **Coin a new word only when no precedent fits**, using plain descriptive words rather than jargon.
5. **Show precedent beside every proposed name:** state which precedent a winner follows, list both sides when precedents conflict and ask, or state what was searched when none exists.

## Where to check

| Kind                   | Precedent source                                                                                             |
| ---------------------- | ------------------------------------------------------------------------------------------------------------ |
| CLI flag               | GNU/POSIX (`--verbose`, `--quiet`, `--dry-run`, `--force`, `--output`, `--help`, `--version`) and peer tools |
| Subcommand             | Peer tools (`init`, `add`, `list`, `show`, `remove`, `update`, `check`, `fmt`)                               |
| Config key             | Peer applications and the format's case/nesting conventions                                                  |
| Environment variable   | Tool prefix plus standard vars to honour (`XDG_CONFIG_HOME`, `NO_COLOR`, `EDITOR`, `PAGER`)                  |
| File or directory      | Standard names (`README.md`, `CHANGELOG.md`, `LICENSE`, `.editorconfig`, `flake.nix`, XDG dirs)              |
| Package or attribute   | Package set conventions (nixpkgs `pname`, `version`, `mk…` builders) and peer packages                       |
| Function, type, module | Language stdlib and framework APIs for the same operation shape                                              |
| Doc or UI concept      | Field standard, specification, or primary documentation                                                      |
