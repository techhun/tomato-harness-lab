#!/bin/bash
# PostToolUse 훅(Edit·Write): 앱 코드(src/main/)나 테스트(src/test/)를 고쳤을 때만 ./gradlew test 를 돌린다.
# 실패하면 테스트 출력의 끝부분을 stderr 에 쓰고 exit 2 — 클로드가 결과를 보고 이어서 고친다.
# 그 밖의 파일(문서 · 설정 · 화면 등)을 고쳤으면 아무것도 하지 않고 exit 0.

file_path=$(jq -r '.tool_input.file_path // empty')
# Windows 경로(C:\work\...)도 / 로 맞춰 비교한다
file_path=${file_path//\\//}

case "$file_path" in
  */src/main/*|src/main/*|*/src/test/*|src/test/*) ;;
  *) exit 0 ;;
esac

ROOT="${CLAUDE_PROJECT_DIR:-$(git rev-parse --show-toplevel 2>/dev/null || pwd)}"
cd "$ROOT" || exit 0

if output=$(./gradlew test --console=plain 2>&1); then
  exit 0
fi

{
  echo "테스트 실패 — $file_path 수정 뒤 ./gradlew test"
  printf '%s\n' "$output" | tail -n 40
} >&2
exit 2
