# 구성도

> `graph.sh` 출력(`graph.txt`) 근거로 만든 문서. 직접 고치지 말고 `/arch-map` 을 다시 실행한다.
> 대상: `src/main/java/tomato/` 아래 패키지(`server` 제외 — 조립 모듈이라 그래프에서 뺀다).

## 의존 방향

```mermaid
flowchart LR
  comments --> tasks
  notify --> tasks
  tasks --> notify
  files
  linkStyle 1 stroke:#d33,stroke-width:2px
  linkStyle 2 stroke:#d33,stroke-width:2px
```

빨간 선은 순환에 든 화살표다. graph.sh 출력 줄:

```
comments → tasks
files → (없음)
notify → tasks
tasks → notify
```

## 모듈 목록

| 모듈 | 맡는 일 | 명세서 |
|---|---|---|
| `tasks` | 할 일 저장 · 상태 변경 · 마감일 판정(`Due`) · 목록 응답(`TaskView`) · `/api/tasks` | [tasks.md](modules/tasks.md) |
| `notify` | 마감 알림 · 기한 지남 · 상태 변경 메일, 메일 outbox · `/api/notify` | [notify.md](modules/notify.md) |
| `comments` | 할 일 댓글 — 서비스 메서드만 있고 HTTP 로 노출되지 않음 | [comments.md](modules/comments.md) |
| `files` | 첨부파일 — base64 본문을 `data/uploads/` 에 저장 · `/api/tasks/{id}/files` | [files.md](modules/files.md) |

외부 라이브러리는 [dependencies.md](dependencies.md) 에 있다.

## 순환 의존

```
순환 1: notify → tasks → notify
```

| 방향 | 근거 (graph.sh 출력 그대로) |
|---|---|
| `tasks → notify` | `tasks → notify  src/main/java/tomato/tasks/TaskService.java:5` |
| `notify → tasks` | `notify → tasks  src/main/java/tomato/notify/NotifyController.java:12, src/main/java/tomato/notify/NotifyController.java:13, src/main/java/tomato/notify/NotifyController.java:14, src/main/java/tomato/notify/NotifyService.java:6, src/main/java/tomato/notify/NotifyService.java:7, src/main/java/tomato/notify/NotifyService.java:8` |

해석 (코드를 읽고 씀):

- `tasks → notify` 는 한 곳뿐이다. `TaskService.updateStatus` 가 상태가 실제로 바뀐 때 `NotifyService.notifyStatusChange(task, before)` 를 직접 부른다(`tasks/TaskService.java`).
- `notify → tasks` 는 알림의 본래 방향이다. 마감 판정(`Due`) · `Task` · 할 일 목록(`TaskService.listTasks`)을 읽는다(`notify/NotifyService.java`, `notify/NotifyController.java`).
- 그래서 순환을 끊는 쪽은 `tasks → notify` 한 줄이다. 예: tasks 가 「상태 변경」 리스너(콜백 인터페이스)를 tasks 안에 정의하고, notify(또는 조립 모듈 `server`)가 그것을 등록하는 식. 고칠지 · 어떻게 고칠지는 정해지지 않았다 — 이 문서는 현재 상태 기록이다.
