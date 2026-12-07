# tasks 모듈 명세서

> graph.sh 출력 근거로 만든 문서. 직접 고치지 말고 `/arch-map` 을 다시 실행한다.

## 맡는 일

- 할 일 저장 · 조회 · 상태 변경(`todo` · `doing` · `done`)을 `static` 메모리 리스트로 처리한다 — `tasks/TaskService.java`, `tasks/Task.java`
- 마감일(`'YYYY-MM-DD'` 문자열) 판정 — 남은 날 수 · 기한 지남을 로컬 날짜 기준으로 계산한다. 화면 응답과 알림 메일이 함께 쓴다 — `tasks/Due.java`, `tasks/TaskView.java`
- `/api/tasks` 목록 · 생성 · 상태 변경 API와 입력 오류(`ValidationError`) → 400 변환 — `tasks/TasksController.java`, `tasks/ValidationError.java`

## 의존

```
tasks → notify
```

— 순환 (`순환 1: notify → tasks → notify`)

## 의존받음

```
comments → tasks
notify → tasks
```

## 규칙

- `Due` 판정을 바꾸면 화면 표시(`TaskView.daysLeft` · `overdue`)와 알림 메일(`NotifyService`)이 함께 바뀐다. 마감 관련 표시를 더할 때는 화면이 아니라 `TaskView` 에 필드를 더한다 — `tasks/TaskView.java`
- notify 로 가는 import 는 `TaskService.java:5` 한 곳(`notifyStatusChange` 호출)뿐이고, 이것이 순환을 만든다. tasks 에서 notify 를 새로 import 하지 않는다.
- 입력 오류는 `ValidationError` 로 던진다(400). 테스트는 `@BeforeEach` 에서 `TaskService.resetTasks()` 를 부른다.
