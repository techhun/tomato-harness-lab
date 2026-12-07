# 구조

자바 코드는 `src/main/java/tomato/` 아래에 있고 패키지 하나가 모듈이다.

## 모듈

| 패키지 | 맡는 일 |
|---|---|
| `server/` | `TomatoApplication.main`: `.env` 로드 → 파일 로그 · 메일 콘솔 출력 켜기 → 시드 → Spring 기동(`tomato` 전체 스캔). `RequestLogFilter` · `ErrorHandler` · `EnvLoader` · `ServerLog`(`logs/server.log`) |
| `tasks/` | `TaskService`(저장 · 상태 변경) · `Due`(마감일 판정) · `TaskView`(목록 응답) · `TasksController` |
| `notify/` | `NotifyService`(마감 알림 · 기한 지남 · 상태 변경 메일) · `Mailer`(outbox) · `NotifyController` — 상세는 [notify.md](notify.md) |
| `comments/` | `CommentService` 만 있고 컨트롤러가 없다(HTTP 로 노출되지 않음) |
| `files/` | 첨부파일 — base64 JSON 본문을 `data/uploads/` 에 쓴다. `FilesController` 가 `/api/tasks/{id}/files` 로 tasks 와 같은 접두사를 쓴다 |
| `web/` (루트) | Vite 루트. 화면은 `web/src/App.tsx` 한 파일. `/api` 는 3000 으로 프록시 |

서비스 클래스는 스프링 빈이 아니라 `static` 메서드 모음이다. 스프링이 관리하는 것은 컨트롤러 · 필터 · `ErrorHandler` 뿐이다.

## 저장소

전부 `static` 메모리 리스트(tasks · comments · attachments · mail outbox)다. 서버를 끄면 사라지고, 뜰 때마다 `server/Seed.java` 가 오늘 기준 예시 할 일 6개를 넣는다.

## 마감일 판정은 서버 한 곳

화면은 마감일을 계산하지 않고 `GET /api/tasks` 응답(`TaskView`)의 `daysLeft` · `overdue` 를 그대로 표시한다. 이 두 값과 알림 메일은 모두 `tasks/Due.java` 를 쓴다.

- `Due` 를 바꾸면 화면 표시와 메일이 함께 바뀐다.
- 화면에 마감 관련 표시를 더하려면 `App.tsx` 에서 계산하지 말고 `TaskView` 에 필드를 더한다.

## 오류 처리

입력 오류는 `tasks/ValidationError` 를 던지고 `TasksController` 의 `@ExceptionHandler` 가 400 `{ "error": … }` 로 바꾼다. 그 밖의 예외는 `server/ErrorHandler` 가 `logs/server.log` 에 스택을 남기고 500 `{ "error": "서버 오류" }` 로 처리한다. 404 같은 스프링 기본 응답(`ErrorResponse`)은 그대로 둔다.

## 환경 변수

`.env` 는 커밋돼 있다(실습용 가짜 메일 계정). `EnvLoader` 가 서버 시작 때 시스템 속성에 넣고, 이미 있는 환경 변수는 덮어쓰지 않는다. 값은 환경 변수 → `.env` → 기본값 순서로 읽는다.

## 문서와 코드가 다른 곳

README 「설계」는 모듈 3개(tasks · notify · comments)와 "notify 는 tasks 를 import 하지 않는다"를 적고 있다. 하지만 코드에는 `files/` 모듈이 있고, `NotifyService` 는 `tasks.TaskService` · `Task` · `Due` 를 import 한다. 의존 방향을 바꾸는 작업이면 어느 쪽이 맞는지 먼저 확인한다.
