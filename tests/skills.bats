#!/usr/bin/env bats
# Repository-wide rules for the skills under skills/: the frontmatter an
# installer and a model read, and the links a reader follows.

bats_require_minimum_version 1.5.0
bats_load_library bats-support
bats_load_library bats-assert

REPO_ROOT="$(cd "$BATS_TEST_DIRNAME/.." && pwd)"

# Print the value of one key from a SKILL.md's leading `---` frontmatter,
# read as YAML by yq-go; nothing when the key is missing or null. awk
# gates on the block opening line 1 and being closed, since yq's
# front-matter mode doesn't report a missing block.
frontmatter_value() {
  awk 'NR == 1 && $0 != "---" { exit 1 } NR > 1 && $0 == "---" { closed = 1; exit } END { exit !closed }' "$1" ||
    return 0
  yq --front-matter=extract ".$2 // \"\"" "$1"
}

# Strip fenced code blocks (supporting triple- and longer backtick fences so
# nested Markdown examples stay masked) before scanning headings or links.
strip_fenced_blocks() {
  awk '
    /^[[:space:]]*`{3,}/ {
      line = $0
      sub(/^[[:space:]]*/, "", line)
      ticks = 0
      while (substr(line, ticks + 1, 1) == "`") ticks++
      rest = substr(line, ticks + 1)
      if (!fence) {
        fence = ticks
        next
      } else if (ticks >= fence && rest ~ /^[[:space:]]*$/) {
        fence = 0
        next
      }
    }
    !fence { print }
  ' "$1"
}

# Print every Markdown link target outside fenced code blocks.
extract_link_targets() {
  strip_fenced_blocks "$1" | grep -o '\]([^)]*)' | sed -e 's/^](//' -e 's/)$//' || true
}

# Print each heading's GitHub anchor: lower-cased, punctuation dropped,
# spaces turned into dashes.
heading_anchors() {
  strip_fenced_blocks "$1" |
    awk '/^#+ / { sub(/^#+ +/, ""); print }' |
    tr '[:upper:]' '[:lower:]' | sed -e 's/[^a-z0-9 _-]//g' -e 's/ /-/g'
}

@test "frontmatter_value reads a quoted value with a trailing comment as YAML" {
  local skill_md="$BATS_TEST_TMPDIR/SKILL.md"
  printf '%s\n' '---' 'name: "demo" # the skill' 'description: A demo.' '---' '' '# Demo' >"$skill_md"
  run frontmatter_value "$skill_md" name
  assert_output demo
}

@test "frontmatter_value prints nothing without a closed frontmatter block" {
  local skill_md="$BATS_TEST_TMPDIR/SKILL.md"
  printf '%s\n' '---' 'name: demo' '' '# Demo' >"$skill_md"
  run frontmatter_value "$skill_md" name
  assert_output ''
  printf '%s\n' '---' 'description: A demo.' '---' >"$skill_md"
  run frontmatter_value "$skill_md" name
  assert_output ''
}

@test "every skill's SKILL.md frontmatter name matches its directory" {
  local skill_md count=0
  for skill_md in "$REPO_ROOT"/skills/*/SKILL.md; do
    assert_equal "$(frontmatter_value "$skill_md" name)" "$(basename "$(dirname "$skill_md")")"
    count=$((count + 1))
  done
  ((count > 0))
}

@test "every skill's SKILL.md has a single-line description in its frontmatter" {
  local skill_md desc words
  for skill_md in "$REPO_ROOT"/skills/*/SKILL.md; do
    desc="$(frontmatter_value "$skill_md" description)"
    [[ ${#desc} -ge 40 && ${#desc} -le 150 ]] || fail "$skill_md description length ${#desc} outside 40..150"
    [[ "$desc" != *$'\n'* ]] || fail "$skill_md description contains embedded newline"
    words="$(wc -w <<<"$desc" | tr -d ' ')"
    ((words <= 20)) || fail "$skill_md description has $words words (max 20)"
  done
}

@test "strip_fenced_blocks omits links inside standard and nested code fences" {
  local md="$BATS_TEST_TMPDIR/sample.md"
  cat >"$md" <<'EOF'
Outside [real](SKILL.md)

```markdown
Inside [fake](missing.md)
```

````markdown
Nested [fake-outer](missing-outer.md)

```mermaid
flowchart LR
  A --> B
```

Still nested [fake-inner](missing-inner.md)
````

After [tail](README.md)
EOF
  run extract_link_targets "$md"
  assert_success
  assert_output "$(printf 'SKILL.md\nREADME.md')"
}

@test "every relative link in a tracked Markdown file reaches a file or heading" {
  local md target path anchor
  shopt -s nullglob
  for md in "$REPO_ROOT"/*.md "$REPO_ROOT"/skills/*/*.md "$REPO_ROOT"/skills/*/*/*.md; do
    while IFS= read -r target; do
      case "$target" in http://* | https://* | mailto:*) continue ;; esac
      path="${target%%#*}"
      anchor=""
      [[ "$target" == *"#"* ]] && anchor="${target#*#}"
      if [[ -n "$path" ]]; then
        [[ -e "$(dirname "$md")/$path" ]] || fail "$md links to missing $path"
      fi
      if [[ -n "$anchor" ]]; then
        local file="$md"
        [[ -n "$path" ]] && file="$(dirname "$md")/$path"
        heading_anchors "$file" | grep -qxF -- "$anchor" ||
          fail "$md links to missing heading #$anchor in $file"
      fi
    done < <(extract_link_targets "$md")
  done
}
