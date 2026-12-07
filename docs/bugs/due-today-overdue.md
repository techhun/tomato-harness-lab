---
문서명: 버그 분석 기록
문서ID: BUG-due-today-overdue
단계: 구축
방법론: 객체지향(CBD)
버전: 0.1
작성일: 2026-12-07
작성자: shleee
근거 문서: docs/analysis/요구사항추적표.md · docs/design/기능정의서.md · docs/architecture/(overview.md · modules/tasks.md · modules/notify.md · graph.txt · mismatch.md) · docs/architecture.md
---

# 버그 분석 기록 — 오늘 마감인 할 일이 목록에서 「기한 지남」으로 표시된다

<!-- 파일 위치: docs/bugs/<버그 이름>.md · 절 7개의 이름 · 순서를 바꾸지 않는다 -->
<!-- 순서: 증상 → 영향 범위 → 재현(실패 확인) → 원인 후보 · 기각 → 원인 → 수정(통과 확인). 원인 · 수정 절은 재현 테스트가 통과한 뒤에 채운다 -->

## 1. 증상

| 항목 | 내용 |
|---|---|
| 보고 내용 | 오늘 마감인 할 일이 목록에서 「기한 지남」에 뜬다(사용자 보고, 2026-12-07). |
| 처음 확인한 곳 | 목록 화면 `web/src/App.tsx:73` 의 「기한 지남」 배지 — 값은 `GET /api/tasks` 응답의 `overdue`(`TaskView.java:18` → `Due.isOverdue`, `Due.java:45`). `logs/server.log` 에는 관련 줄이 없다(`grep -n "overdue\|기한"` 결과 없음 — 예외가 아니라 값이 틀린 버그라 로그가 남지 않는다). 최근 커밋 `60479af refactor(tasks): 기한 지남 판정을 Date 비교로 단순화`(2026-12-06)가 `Due.isOverdue` 를 `due.compareTo(toDateString(now)) < 0` → `parseDate(due).isBefore(now)` 로 바꿨다. 시드의 「배포 체크리스트 점검」(`Seed.java:18`, 오늘 마감)으로 서버를 띄우면 바로 보인다. |
| 기대 동작 | 완료가 아니고 마감일이 오늘(로컬 날짜)보다 앞일 때만 「기한 지남」. 마감 당일은 표시하지 않는다(`docs/design/기능정의서.md:27` FN-004, `Due.java:44` 주석 「마감일 다음 날부터」). 기한 지남 메일 대상도 같다(기능정의서:36 FN-013). |

## 2. 영향 범위

`Due.isOverdue` 를 쓰는 곳은 모두 영향이 있고, 같은 `Due` 의 `daysUntilDue` · `parseDate` · `toDateString` 을 쓰는 곳은 날짜끼리 비교하거나 이번 커밋에서 바뀌지 않아 영향이 없다. 조사: debugger 에이전트, 근거 줄은 메인 세션에서 다시 열어 확인했다.

| 요구사항ID | 기능ID | 코드 위치 | 영향 | 근거 |
|---|---|---|---|---|
| REQ-F-011 | FN-004 | `src/main/java/tomato/tasks/Due.java:45-46` `isOverdue` | **있음(원인 코드)** — 마감일 0시와 현재 시각을 비교해, 오늘 0시 이후 모든 시각에서 오늘 마감이 `true` | 추적표 `docs/analysis/요구사항추적표.md:37` · 기능정의서 :27 · `docs/architecture/modules/tasks.md:8` · 커밋 `60479af` |
| REQ-F-011 · REQ-N-004 | FN-002 · FN-004 | `src/main/java/tomato/tasks/TaskView.java:18` `overdue` ← `TasksController.java:23-26` `GET /api/tasks` | **있음** — 목록 응답의 `overdue` 가 오늘 마감(완료 아님)이면 `true` | 추적표 :37 · :42 · `docs/architecture/modules/tasks.md:9` · `:32` · `docs/architecture.md`「서버와 화면이 함께 쓰는 코드」 |
| REQ-F-011 | FN-004 | `web/src/App.tsx:73` 「기한 지남」 배지 | **있음(표시만)** — 서버 `overdue` 를 그대로 보여 준다. 고칠 곳은 화면이 아니다 | 추적표 :37 · `docs/architecture/modules/tasks.md:32` |
| REQ-F-012 | FN-013 | `src/main/java/tomato/notify/NotifyService.java:44-49` `buildOverdueNotices`(`Due.isOverdue` :49) | **있음** — 오늘 마감인 할 일에 「[기한 지남]」 메일이 만들어진다 | 추적표 :38 · 기능정의서 :36(「대상 판정은 FN-004 와 같다」) · `docs/architecture/modules/notify.md:7` · `graph.txt`(notify → tasks) |
| REQ-F-012 | FN-012 · FN-013 | `NotifyService.java:58-63` `runDailyNotify` ← `NotifyController.java:33-35` `POST /api/notify/run` | **있음** — outbox 에 「[마감 알림]」과 「[기한 지남]」이 같은 할 일에 함께 쌓인다 | 추적표 :38 · `docs/architecture/modules/notify.md:9` · `docs/notify.md` |
| (행 없음 — T-05 · Q-22) | (없음 — Q-22) | `NotifyController.java:21-28` `GET /api/notify/preview` | **있음** — 응답 `overdue` 에 그날 마감인 할 일이 들어간다(기준 시각 그날 09:00) | 추적표 :53(T-05) · `docs/architecture/mismatch.md:17` · `modules/notify.md:9` |
| REQ-F-012 | FN-012 | `NotifyService.java:24-28` `shouldRemind`(`Due.daysUntilDueOrNull`) · :32 `buildDueReminders` | 없음 — `daysUntilDue`(`Due.java:30-32`)는 `now` 를 그날 0시로 내려 날짜끼리 센다. `isOverdue` 를 부르지 않는다 | 추적표 :38 · `Due.java:31` |
| REQ-F-011 | FN-002 | `TaskView.java:17` `daysLeft` → `App.tsx:71` `D…` | 없음 — 위와 같은 이유. 당일 `daysLeft = 0` 이 맞게 나와, 화면에 「D0」과 「기한 지남」이 함께 보인다 | 추적표 :37 · `modules/tasks.md:32` |
| (행 없음) | (없음) | `NotifyController.java:23` `Due.parseDate(date)` · `server/Dates.java:13` `Due.toDateString` | 없음 — `parseDate` · `toDateString` 은 `60479af` 에서 바뀌지 않았다(바뀐 줄은 `Due.java:46` 하나) | `git show 60479af` |

## 3. 재현

명령(기본 JVM 이 8 이라 `JAVA_HOME` 을 JDK 21 로 지정):

```bash
./gradlew test --tests 'tomato.DueTest' --tests 'tomato.TaskViewTest' --tests 'tomato.NotifyTest' --tests 'tomato.ApiTest'
# 16 tests completed, 7 failed
```

기준 시각은 `2026-12-07 09:00`(고정). 경곗값은 마감일 어제(바로 전) · 오늘(같은 값) · 내일(바로 다음)과 오늘 안의 시각 0:00 · 9:00 · 23:59.

| 재현 테스트 | 입력 | 기대 | 수정 전 결과 |
|---|---|---|---|
| `DueTest.todayIsNotOverdueInMorning` | `isOverdue("2026-12-07", 12-07 09:00)` | `false` | **실패** — `expected: <false> but was: <true>` |
| `DueTest.todayIsNotOverdueAtMidnight` | `isOverdue("2026-12-07", 12-07 00:00)` | `false` | 통과 — 0시 정각만 `isBefore` 가 거짓이라 우연히 맞는다 |
| `DueTest.todayIsNotOverdueAtLastMinute` | `isOverdue("2026-12-07", 12-07 23:59)` | `false` | **실패** — `expected: <false> but was: <true>` |
| `DueTest.yesterdayIsOverdueAtMidnight` | `isOverdue("2026-12-06", 12-07 00:00)` | `true` | 통과 |
| `DueTest.yesterdayIsOverdue` · `tomorrowIsNotOverdue`(기존) | 어제 · 내일, 09:00 | `true` · `false` | 통과 |
| `TaskViewTest.todayDueIsNotOverdue` | 마감 2026-12-07 todo, 09:00 | `daysLeft 0`, `overdue false` | **실패** — `daysLeft` 는 0 으로 맞고 `overdue` 가 `true` |
| `TaskViewTest.yesterdayDueIsOverdue` · `tomorrowDueIsNotOverdue` | 마감 12-06 · 12-08 | `true` · `false` | 통과 |
| `NotifyTest.noOverdueMailForTodayDue` | `buildOverdueNotices([마감 12-07])`, 09:00 | 0통 | **실패** — `expected: <0> but was: <1>` |
| `NotifyTest.dailyNotifySendsOnlyReminderForTodayDue` | `runDailyNotify`, 09:00 → `Mailer.sentMails()` | `[[마감 알림] 주간 보고]` | **실패** — `but was: <[[마감 알림] 주간 보고, [기한 지남] 주간 보고]>` |
| `ApiTest.todayDueIsNotOverdueInList` | `GET /api/tasks`, 마감 = 현재 시각의 오늘 날짜 | `$[0].daysLeft 0`, `$[0].overdue false` | **실패** — `JSON path "$[0].overdue" expected:<false> but was:<true>` |
| `ApiTest.todayDueIsNotOverdueInPreview` | `GET /api/notify/preview?date=2026-12-07`, 마감 12-07 | `$.overdue` 빈 목록 | **실패** — `$.overdue` 에 `[기한 지남] 주간 보고` 1통 |

- 실패 7건 모두 예외 · 컴파일 오류가 아니라 「오늘 마감인데 기한 지남으로 판정」이라는 증상과 같은 이유로 실패했다.
- `ApiTest.todayDueIsNotOverdueInList` 는 `TasksController` 가 `LocalDateTime.now()` 를 직접 써서 시각을 고정할 수 없다(`docs/testing.md` 의 고정 시각 규칙 예외). 마감일만 현재 시각의 오늘 날짜로 만든다. 정확히 0시 0분 0초에 돌면 우연히 통과할 수 있다.
- 화면(`App.tsx:73`)은 단위 테스트가 없어 `GET /api/tasks` 테스트로 대신한다.

## 4. 원인 후보

| 후보 | 확인 방법 | 결과 | 판정 |
|---|---|---|---|
| A. `Due.isOverdue`(`Due.java:46`)가 마감일 0시(`parseDate(due)`)와 시각이 붙은 `now` 를 비교한다 — 커밋 `60479af` 에서 바뀜 | 그 한 줄만 `60479af` 이전 비교 `due.compareTo(toDateString(now)) < 0`(로컬 날짜 문자열끼리)로 바꾸고 재현 테스트 실행 | 재현 4개 클래스 16개 모두 통과(수정 전 실패 7건 → 0건) | 채택 |
| B. 호출하는 쪽(`TaskView` · `TasksController`)이 잘못된 시각(UTC 등)을 넘긴다 | 코드 변경 없이 판정 — `DueTest.todayIsNotOverdueInMorning` 은 `TaskView` · 컨트롤러를 거치지 않고 고정 로컬 시각 `2026-12-07 09:00` 을 `Due.isOverdue` 에 바로 넘겨도 실패했다 | 호출하는 쪽과 관계없이 실패 | 기각 |
| C. `Due.parseDate` 가 날짜를 하루 틀리게 만든다 | 코드 변경 없이 판정 — `TaskViewTest.todayDueIsNotOverdue` 의 `daysLeft == 0`(`parseDate` 를 쓰는 `daysUntilDue`) 단정은 통과했고, `git show 60479af` 에서 `parseDate` 는 바뀌지 않았다 | `parseDate` 결과는 맞다 | 기각 |
| D. 화면(`App.tsx`)이 기한 지남을 따로 계산한다 | 코드 변경 없이 판정 — `App.tsx:73` 은 응답의 `t.overdue` 를 그대로 쓰고, 서버 쪽 `ApiTest.todayDueIsNotOverdueInList` 에서 이미 `overdue: true` 였다 | 서버 값부터 틀렸다 | 기각 |

## 5. 기각한 후보

- B(호출하는 쪽 시각) — 고정 로컬 시각으로 `Due.isOverdue` 를 바로 불러도 실패(`DueTest.java:33`, 수정 전 `expected: <false> but was: <true>`).
- C(`parseDate` 날짜 오류) — 같은 `parseDate` 를 쓰는 `daysLeft` 는 당일 0 으로 맞음(`TaskViewTest`), `60479af` 에서 바뀌지 않음.
- D(화면 계산) — `App.tsx:73` 은 표시만 하고, API 응답이 이미 `overdue: true`(`ApiTest`, 수정 전 `JSON path "$[0].overdue" expected:<false> but was:<true>`).

## 6. 원인

- 커밋 `60479af` 가 `Due.isOverdue` 를 `parseDate(due).isBefore(now)` 로 바꿔 「마감일 0시 < 지금 시각」을 판정했다. 오늘 0시만 지나면 오늘 마감도 「기한 지남」이 된다. 목록 응답(`TaskView`), 기한 지남 메일(`buildOverdueNotices` · `runDailyNotify` · `notify/preview`)이 모두 이 판정을 써서 함께 틀렸다.

## 7. 수정

| 항목 | 내용 |
|---|---|
| 수정한 코드 | `src/main/java/tomato/tasks/Due.java:46-47` — `isOverdue` 를 `due.compareTo(toDateString(now)) < 0`(로컬 날짜 문자열 비교, `60479af` 이전 판정)으로 되돌리고 이유를 주석으로 남김. 그 밖의 변경 없음 |
| 재현 테스트 결과(수정 후) | `./gradlew test --tests 'tomato.DueTest' --tests 'tomato.TaskViewTest' --tests 'tomato.NotifyTest' --tests 'tomato.ApiTest'` — 16개 통과, 실패 0(수정 전 실패 7) |
| 전체 테스트 결과 | `./gradlew test` — 19개 통과, 실패 0 · 오류 0 (`BUILD SUCCESSFUL`) |
| 커밋 | 재현 테스트 커밋 `9951db3` · 수정 커밋 — 이 기록을 담은 「fix:」 커밋(`git log -1 -- docs/bugs/due-today-overdue.md`) |
