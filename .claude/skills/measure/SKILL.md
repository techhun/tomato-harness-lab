---
name: measure
description: 측정표 productivity.csv 끝에 작업 측정 결과 1행을 덧붙인다.
disable-model-invocation: true
allowed-tools: Bash(tail *) Bash(od *) Bash(printf *)
---

# measure — 측정표에 1행 추가

저장소 루트의 `productivity.csv` 끝에 1행만 덧붙인다. 컬럼 순서는 아래와 같다.

```
task_id,method,start,end,edits,tests_pass,cost_usd,note
```

## 1. 값을 하나씩 묻기

한 번에 하나씩 묻고, 답을 받은 뒤 다음으로 넘어간다. 형식이 틀리면 이유를 말하고 같은 값을 다시 묻는다.

| 순서 | 컬럼 | 형식 |
|---|---|---|
| 1 | `task_id` | 빈 값 불가 |
| 2 | `method` | 빈 값 불가 |
| 3 | `start` | `HH:MM` (00:00–23:59, 두 자리씩) |
| 4 | `end` | `HH:MM` (00:00–23:59, 두 자리씩) |
| 5 | `edits` | 0 이상의 정수 |
| 6 | `tests_pass` | `true` 또는 `false` (소문자) |
| 7 | `cost_usd` | 0 이상의 숫자 (예: `0.42`) |
| 8 | `note` | 자유 문장, 비워도 된다 |

- `end` 가 `start` 보다 이르면 자정을 넘긴 것인지 확인받는다.
- 값에 쉼표 · 큰따옴표 · 줄바꿈이 있으면 CSV 규칙대로 큰따옴표로 감싸고, 안의 큰따옴표는 `""` 로 바꾼다.

## 2. 확인

완성된 1행을 보여 주고 이대로 추가할지 묻는다. 고치겠다고 하면 해당 값만 다시 묻는다.

## 3. 덧붙이기

Bash 로 파일 끝에만 쓴다. 기존 행은 읽기만 하고 절대 고치지 않는다 — Edit · Write 도구, `sed -i`, `>`(덮어쓰기)는 쓰지 않는다.

1. 파일이 줄바꿈으로 끝나는지 본다: `tail -c 1 productivity.csv | od -c`
   - 마지막 글자가 `\n` 이 아니면 먼저 `printf '\n' >> productivity.csv`
2. 행을 덧붙인다: `printf '%s\n' '<완성된 행>' >> productivity.csv`
   - 행 안의 작은따옴표는 `'\''` 로 이스케이프한다.
3. `tail -n 2 productivity.csv` 로 마지막 행이 맞는지 보여 준다.
