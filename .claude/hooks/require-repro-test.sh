#!/bin/bash
# Stop 훅: start-4 이후 바뀐 파일에 앱 코드(src/main/java/tomato/ 의 tasks · notify)는 있는데
# src/test/ 는 하나도 없으면 「재현 테스트를 먼저 추가」를 stderr 에 쓰고 exit 2 로 종료를 막는다.
#
#   바뀐 파일 = start-4 이후 커밋 + 커밋하지 않은 변경(스테이지 포함) + 새 파일(.gitignore 대상 제외)
#   start-4 태그가 없거나, 이 훅 때문에 이미 한 번 이어진 응답(stop_hook_active=true)이면 막지 않는다.

INPUT="$(cat 2>/dev/null || true)"
if [ "$(printf '%s' "$INPUT" | jq -r '.stop_hook_active // false' 2>/dev/null)" = "true" ]; then
  exit 0
fi

ROOT="${CLAUDE_PROJECT_DIR:-$(git rev-parse --show-toplevel 2>/dev/null || pwd)}"
cd "$ROOT" || exit 0

git rev-parse --verify -q start-4 >/dev/null || exit 0

# git diff start-4 = start-4 와 작업 트리의 차이(커밋 · 스테이지 · 미스테이지 모두), ls-files --others = 새 파일
changed=$( { git diff --name-only start-4; git ls-files --others --exclude-standard; } | sort -u )

app=$(printf '%s\n' "$changed" | grep -E '^src/main/java/tomato/(tasks|notify)/')
tests=$(printf '%s\n' "$changed" | grep -E '^src/test/')

if [ -n "$app" ] && [ -z "$tests" ]; then
  {
    echo "재현 테스트를 먼저 추가"
    echo "start-4 이후 앱 코드만 바뀌었고 src/test/ 변경이 없습니다:"
    printf '%s\n' "$app" | sed 's/^/  /'
  } >&2
  exit 2
fi

exit 0
