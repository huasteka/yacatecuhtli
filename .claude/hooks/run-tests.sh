#!/usr/bin/env bash
# Stop hook: run the test suite when source changed since the last green run.
# Exit 2 with the failure summary on stderr so Claude keeps working on it.

input="$(cat)"

# Don't loop: if we already blocked this stop once, let it through.
if printf '%s' "$input" | grep -q '"stop_hook_active"[[:space:]]*:[[:space:]]*true'; then
  exit 0
fi

cd "${CLAUDE_PROJECT_DIR:-$(git rev-parse --show-toplevel)}" || exit 0

changes="$(git diff HEAD -- src pom.xml 2>/dev/null; git ls-files --others --exclude-standard src 2>/dev/null | while read -r f; do echo "$f"; cat "$f"; done)"
[ -z "$changes" ] && exit 0

hash="$(printf '%s' "$changes" | sha1sum | cut -d' ' -f1)"
marker=".claude/.last-green-tests"
if [ -f "$marker" ] && [ "$(cat "$marker")" = "$hash" ]; then
  exit 0
fi

log="$(mktemp)"
if ./mvnw -q test -Dskip.npm >"$log" 2>&1; then
  printf '%s' "$hash" > "$marker"
  rm -f "$log"
  exit 0
fi

{
  echo "Tests failed after your changes (./mvnw test -Dskip.npm). Fix them before finishing."
  grep -E 'Tests run:|FAIL|ERROR|<<<|Exception' "$log" | head -n 60
  echo "--- last lines ---"
  tail -n 30 "$log"
} >&2
rm -f "$log"
exit 2
