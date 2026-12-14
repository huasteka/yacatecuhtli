#!/usr/bin/env bash
# PreToolUse hook: refuse edits to Flyway migrations that already exist.
# Applied migrations are checksummed by Flyway; changing one breaks prod deploys.
# Creating a new migration file is allowed.

input="$(cat)"

# Extract tool_input.file_path without jq (not always present on Windows Git Bash).
file_path="$(printf '%s' "$input" | sed -n 's/.*"file_path"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p' | head -n 1)"
[ -z "$file_path" ] && exit 0

# Normalize Windows separators (JSON escapes backslashes as \\).
normalized="$(printf '%s' "$file_path" | sed 's#\\\\#/#g; s#\\#/#g')"

case "$normalized" in
  *src/main/resources/db/migration/*)
    if [ -e "$normalized" ] || [ -e "$file_path" ]; then
      echo "Blocked: $normalized is an existing Flyway migration. Applied migrations are immutable; add a new V<next>__<description>.sql file instead." >&2
      exit 2
    fi
    ;;
esac

exit 0
