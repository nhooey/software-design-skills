# Parsers over regular expressions

Read, edit, and write any structured format with its parser and serializer, never with regex, `grep`, `sed`, `awk`, `cut`, `split`, or string templates.

## Rules

1. **Name the format first:** human-oriented CLI output (`git status`, `gh pr list`, `ls -l`) has no stable grammar; request machine output instead.
2. **Parse into data**, operate on data, and **serialize back** rather than interpolating strings.
3. **Use round-trip parsers for in-place edits** where comments and layout must survive (`ruamel.yaml`, `tomlkit`, `yq -i`, `rewrite-clj`, `libcst`).
4. **Pick the first fitting parser:** existing project dependency → language stdlib → CLI parser already in dev shell (`jq`, `yq`, `taplo`, `nix eval`) → new pinned dependency.
   In dependency-free contexts (such as stdlib-only portable scripts), shell out to a CLI parser (`yq -o=json`) rather than hand-rolling one.
5. **Regex is fine** for flat fixed-grammar scalars already extracted by a parser (semver, SHA, UUID, `^[a-z0-9-]+$`), interactive human searches (`grep -rn`), lexical lints (trailing whitespace, `TODO`), or a single-line format owned and specified by the project.

## Parsers by format

| Format                    | Command line                                                                            | Python                                                    | Clojure / JVM                             | Other                                      |
| ------------------------- | --------------------------------------------------------------------------------------- | --------------------------------------------------------- | ----------------------------------------- | ------------------------------------------ |
| YAML                      | `yq` (yq-go), `-o=json` for `jq`                                                        | PyYAML `safe_load`; `ruamel.yaml` to edit                 | `clj-yaml`                                | JS: `yaml`                                 |
| YAML frontmatter          | `yq --front-matter=extract`                                                             | split `---` lines, then YAML parser; `python-frontmatter` | split `---` lines, then `clj-yaml`        | JS: `gray-matter`                          |
| JSON                      | `jq`                                                                                    | `json`                                                    | `cheshire`, `clojure.data.json`           | JS: `JSON.parse`; Nix: `builtins.fromJSON` |
| TOML                      | `taplo get`, `yq -p toml`                                                               | `tomllib` (read); `tomlkit` (edit); `tomli-w` (write)     | `tomlj`                                   | Nix: `builtins.fromTOML`                   |
| Markdown                  | `pandoc -t json`                                                                        | `markdown-it-py`, `mistune`                               | `nextjournal/markdown`, `commonmark-java` | JS: `markdown-it`, `remark`                |
| HTML                      | `htmlq`, `xmllint --html --xpath`                                                       | `html.parser`, BeautifulSoup, `lxml`                      | `hickory`, `jsoup`                        | JS: `DOMParser`                            |
| XML                       | `xmllint --xpath`, `yq -p xml`                                                          | `xml.etree.ElementTree` (`defusedxml` for untrusted)      | `clojure.data.xml`                        | —                                          |
| Shell command line        | `shfmt --to-json`                                                                       | `shlex.split`, `shlex.join`                               | —                                         | `tree-sitter-bash`; in bash, use an array  |
| Nix / `flake.lock`        | `nix eval --json`, `nix flake metadata --json`, `jq` on `flake.lock`                    | `json` on `flake.lock`; `nix eval --json` subprocess      | `cheshire` on `flake.lock`                | Rust: `rnix`                               |
| CSV, TSV                  | DuckDB `read_csv`, Miller (`mlr`), `qsv`                                                | `csv`, DuckDB                                             | `clojure.data.csv`                        | —                                          |
| INI, `.gitconfig`         | `git config --file F --get`                                                             | `configparser`                                            | —                                         | —                                          |
| URL                       | —                                                                                       | `urllib.parse`                                            | `java.net.URI`, `lambdaisland/uri`        | JS: `URL`                                  |
| Date and time             | GNU `date --date` with explicit format                                                  | `datetime.fromisoformat`, `zoneinfo`                      | `java.time`                               | JS: `Temporal`                             |
| git output                | `--porcelain=v2 -z`, `--format` with `%x00`, `for-each-ref --format`, `rev-parse`, `-z` | same flags via `subprocess`                               | same flags                                | —                                          |
| `gh` output               | `--json FIELDS --jq EXPR`, `gh api --jq`                                                | `--json` into `json`                                      | `--json` into `cheshire`                  | —                                          |
| File and process listings | `find -print0`, `stat`, `pgrep` (never `ls` or `ps` text)                               | `pathlib`, `os.scandir`, `psutil`                         | `java.nio.file`                           | —                                          |
| Source code               | `tree-sitter`, `ast-grep`                                                               | `ast` (read); `libcst` (edit)                             | `rewrite-clj` (edit); `clj-kondo` (read)  | TypeScript compiler API, Rust `syn`        |

In bash, `read -r -a words <<< "$line"` splits on `IFS` and ignores quotes; keep commands as arrays or parse with `shlex.split` / `shfmt --to-json`.

## Enforcement checks

When proposing project checks (or when `Enforcement: propose-checks`):

- **AST lints** flagging `re.*`/`str.split` alongside structured file paths or `git`/`gh`/`ls` subprocesses, shell pipelines feeding structured files or unformatted `git`/`gh` output into `grep`/`sed`/`awk`/`cut`, and string templates writing `.yaml`/`.toml`/`.json`/`.html`.
- **Fixture and round-trip tests** covering quoted/multiline/commented values, nested fences, spaces/newlines in paths, and parse-serialize-parse equivalence.

## Preferences

In `design-hygiene.preferences.md`:

```markdown
- Parsers: the table's first fitting choice
- Enforcement: advise
```

`Parsers` overrides per-format choices (for example, `YAML: ruamel.yaml`).
`Enforcement` is `advise` or `propose-checks`.
