# notify 모듈 명세서

> graph.sh 출력 근거로 만든 문서. 직접 고치지 말고 `/arch-map` 을 다시 실행한다.

## 맡는 일

- 마감 알림(마감 하루 전 이내) · 기한 지남 메일을 만들고, 일일 알림을 실행한다 — `notify/NotifyService.java`
- 할 일 상태가 바뀌면 상태 변경 메일을 보낸다(`notifyStatusChange` — tasks 가 호출) — `notify/NotifyService.java`
- 메일은 실제로 보내지 않고 메모리 outbox 에 쌓는다. `/api/notify/preview` · `/api/notify/run` API — `notify/Mailer.java`, `notify/NotifyController.java`

## 의존

```
notify → tasks
```

— 순환 (`순환 1: notify → tasks → notify`)

## 의존받음

```
tasks → notify
```

## 규칙

- 기한 판정은 직접 계산하지 않고 `tasks.Due` 를 쓴다 — 화면 「기한 지남」 표시와 같은 판정이어야 한다(`NotifyService.buildOverdueNotices`).
- 날짜 로직은 `LocalDateTime now` 를 인자로 받는다. 테스트는 고정 시각을 넘기고 `Mailer.clearOutbox()` 로 outbox 를 비운다.
- `NOTIFY_ENABLED=false` 면 일일 알림 · 상태 변경 알림이 모두 꺼진다(`NotifyService.notifyEnabled`). 받는 사람은 `TEAM_MAIL` 하나다(`Mailer.mailConfig`).
