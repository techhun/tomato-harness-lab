#!/usr/bin/env bash
# Edit · Write 로 측정표(productivity.csv)를 고치려 하면 막는다.
# 측정표에 행을 더할 때는 /measure 스킬을 쓴다.

input=$(cat)

# tool_input.file_path 를 꺼낸다. jq 가 없으면 sed 로 대신한다.
if command -v jq >/dev/null 2>&1; then
  file_path=$(printf '%s' "$input" | jq -r '.tool_input.file_path // empty')
else
  file_path=$(printf '%s' "$input" | sed -n 's/.*"file_path"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p')
fi

# Windows 경로의 역슬래시(JSON 에서는 \\)를 슬래시로 바꾼 뒤 파일 이름만 본다.
file_path=$(printf '%s' "$file_path" | sed 's#\\\\#/#g; s#\\#/#g')
file_name=${file_path##*/}

if [ "$file_name" = "productivity.csv" ]; then
  echo "측정표는 /measure 로 1행만 추가" >&2
  exit 2
fi

exit 0
