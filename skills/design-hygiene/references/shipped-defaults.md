# Complete shipped defaults, sparse user overrides

Every setting has its default in one complete, commented file shipped inside the application package.
A user's config names only what it changes and merges over the defaults.

## Core rules

- **One complete defaults file inside the package:** list every setting with its default and a comment stating what it does, its allowed values, and its unit.
  Read it from the installed package on every start; never copy it into the user's directory.
- **No defaults in code:** read every value from the merged config with no code fallback so defaults cannot drift.
- **Sparse user layers:** hold only user overrides so new settings and updated defaults reach users automatically.
- **Uniform layers (later overrides earlier):** Defaults (shipped) → System (`/etc/<app>/`) → User (`$XDG_CONFIG_HOME/<app>/`) → Project (`.<app>.<ext>`) → Environment (`<APP>_<SECTION>_<KEY>`) → Flags.
  Include only the layers the application needs; every non-default layer shares the same shape and merge function.

## Merging

- **Maps merge key by key recursively.**
- **Lists replace whole:** never append across layers (appending leaves no way to remove defaults).
- **Scalars replace** after type checking.
- **Explicit unsetting:** use `null` where the format has one, or a documented sentinel (such as `""` or `"none"`) in formats without null (TOML); a missing key always means "use the default".

### Named things: definitions and uses

Split configurable collections of named items (rows, columns, servers, profiles) into definitions and uses:

- **Definitions are a map keyed by alias:** merge key by key across layers so changing one property of one item does not restate the rest.
- **Uses are a list or ordered map of aliases:** presence enables the item and position orders it; never add an `enabled` boolean key.
- **Uses replace whole:** a layer setting a use restates it whole (list or ordered map), and the defaults comment notes that overriding stops following later default additions.
- **Ordered-map aliases must be non-numeric words** (JavaScript objects hoist integer-like keys); in YAML, a bare `alias:` (`null`) in a use means present with no use-specific settings, never removal.
- See [../model-tiers/standard.md](../model-tiers/standard.md#shipped-defaults-definitions-and-uses) for a worked YAML/JSONC example.

## Validation, provenance, and testing

- **Quote string values in diagnostics:** format strings double-quoted with escapes (`"rows.turn.live" must be one of "never", "running", "always"`); keep `null` unquoted.
- **Validate the merged config against one schema** (JSON Schema or the language's schema library), reporting the file and key of invalid values.
- **Report unknown keys** (fail or warn per preferences) and suggest the closest known key.
- **Check aliases:** reject unknown aliases in uses, duplicate aliases in one use, and (for closed sets) unknown definition keys, suggesting the nearest known alias.
- **Support deprecated keys temporarily:** map old keys during merge with a warning naming the replacement until a stated version.
- **Ship inspection commands:** one to print the shipped defaults file with comments, and one to print the effective merged config with per-key layer provenance (`ui.theme = "dark"  # user: ~/.config/app/config.toml`), showing changes as `key: old → new` (`writing-hygiene`).
- **Test completeness and merges:** verify the defaults file parses and matches the schema 1:1 (and code accessors where centralised), every alias is defined and accounted for, every key has a comment (where supported), sparse overrides / list replacement / alias overrides / unset work, and an empty user config yields exact defaults.

## Choosing a format

Keep the application's existing format unless preferences specify otherwise.

| Format | Comments | Null   | Deep nesting               | Pitfalls for config                                                                              |
| ------ | -------- | ------ | -------------------------- | ------------------------------------------------------------------------------------------------ |
| TOML   | ✅       | ❌     | verbose past two levels    | No null (needs documented unset value); arrays of tables (`[[x]]`) are easy to misread           |
| YAML   | ✅       | ✅     | reads well                 | YAML 1.1 implicit typing (`no`, `010`, `1.10`); indentation errors; anchors; dialect differences |
| JSON   | ❌       | ✅     | reads well, noisy to write | No comments (put docs in JSON Schema `description` fields); no trailing commas                   |
| JSONC  | ✅       | ✅     | as JSON                    | Not every JSON parser reads it                                                                   |
| Others | varies   | varies | varies                     | Nix, EDN, HCL, KDL, or a host DSL fit when the application already speaks it                     |

When rewriting a user's config programmatically, use a comment-preserving parser (`tomlkit`, `ruamel.yaml`) and write only changed keys.
Never store secrets in defaults or user config files; read them through `shell-hygiene`.

## Preferences

In `design-hygiene.preferences.md`:

```markdown
- Format: keep the application's current format; TOML for a new one
- Unknown keys: fail
- List merge: replace
- Unset value: null where the format has one; otherwise documented per setting
- Layers: defaults, user, environment, flags
- Environment prefix: the application's name in capitals, then `_`
- Effective-config command: `config show`, with `--defaults` for the shipped file
```
